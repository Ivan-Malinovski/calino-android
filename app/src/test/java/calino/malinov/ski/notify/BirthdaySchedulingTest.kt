package calino.malinov.ski.notify

import calino.malinov.ski.data.model.BirthdayDate
import calino.malinov.ski.data.model.BirthdaySettings
import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.data.model.Reminder
import calino.malinov.ski.data.model.Contact
import calino.malinov.ski.data.model.ContactAddressBook
import calino.malinov.ski.data.model.DeviceBirthday
import calino.malinov.ski.data.model.contactEventMarker
import calino.malinov.ski.data.repository.BirthdayOverlay
import calino.malinov.ski.data.repository.CalinoRepository
import calino.malinov.ski.data.repository.CalinoSnapshot
import calino.malinov.ski.data.repository.FixtureRepository
import calino.malinov.ski.data.repository.ImportingRepository
import calino.malinov.ski.state.CalinoPreferenceStore
import java.io.Closeable
import java.time.Instant
import java.time.LocalDate
import java.time.MonthDay
import java.time.ZoneOffset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class BirthdaySchedulingTest {
    private val zone = ZoneOffset.UTC
    private val day = LocalDate.of(2026, 5, 18)
    private val early = day.atStartOfDay().toInstant(zone)
    private var now = early
    private var settings = BirthdaySettings(android = true, notify = true)
    private val row = DeviceBirthday(1, "Synthetic", BirthdayDate(MonthDay.from(day)))
    private val base = CalinoSnapshot(emptyList(), emptyList(), emptyList(), calendars = emptyList())
    private fun overlay(rows: List<DeviceBirthday> = listOf(row), loading: Boolean = false) =
        BirthdayOverlay(settings, rows, day.year, "Birthdays", loading)

    private val store = ReminderScheduleStore.InMemory()
    private var armed: Instant? = null
    private var permitted = true
    private var enabledBooks = setOf("account" to "book")
    private var eventReminders = true
    private var canPost = true
    private var posted: PostedBirthday? = null
    private var count = 0

    private fun bridge() = ReminderSchedulerBridge(
        preferences = object : CalinoPreferenceStore by CalinoPreferenceStore.InMemory {
            override fun loadEventRemindersEnabled() = eventReminders
        },
        store = store,
        syncNextAlarm = { armed = store.load().nextAlarmAt(it) },
        notifications = object : BirthdayNotifications {
            override fun postedBirthday() = posted
            override fun cancelBirthdays() { posted = null }
            override fun postBirthday(firing: ReminderFiring, digest: PostedBirthday): Boolean {
                if (!canPost) return false
                posted = digest
                count++
                return true
            }
        },
        contactsPermitted = { permitted },
        birthdayBooks = { enabledBooks },
        birthdaySettings = { settings },
        now = { now },
        zone = { zone },
    )

    private fun due(snapshot: CalinoSnapshot): ReminderFiring {
        val plan = birthdayFirings(snapshot, settings, early, zone)
        store.replace(plan, early, zone)
        now = plan.first().at
        return plan.first()
    }

    @Test fun coldFullAndPartialReplansRetainTheSlotUntilASlowProviderFinishes() = runTest {
        val slot = due(overlay().applyTo(base))
        val repository = ImportingRepository(FixtureRepository(startEmpty = true),
            birthdays = overlay(emptyList(), loading = true))
        val bridge = bridge()
        val handle = bridge.attach(repository, backgroundScope)
        try {
            bridge.refresh()
            assertEquals(slot, store.due(now, ReminderGrace).single())
            assertEquals(now.plusSeconds(60), armed)
            assertFalse(bridge.deliverBirthday(slot.key, snapshot = repository::snapshot))

            val query = async {
                delay(9_000)
                repository.setBirthdays(overlay())
                bridge.refreshBirthdays(repository::snapshot)
            }
            var queued = false
            deliverWithinBroadcast(
                deliver = { query.await(); bridge.deliverBirthday(slot.key, snapshot = repository::snapshot) },
                retry = { queued = true },
            )
            assertTrue(queued)
            assertNull(posted)
            now = slot.at.plusSeconds(9)
            query.await()
            assertEquals(slot.at.plusSeconds(60), armed)
            // A worker and a late alarm can both reach delivery during a replan.
            val attempts = List(3) { async(Dispatchers.Default) {
                bridge.refresh()
                bridge.deliverBirthday(slot.key, snapshot = repository::snapshot)
            } }
            assertEquals(1, attempts.awaitAll().count { it })
            assertEquals(1, count)
            assertEquals("🎂 Synthetic", posted?.title)
            assertTrue(store.due(now, ReminderGrace).isEmpty())
            assertEquals(store.next(now)?.at, armed)
            assertFalse(ReminderScheduleJson.encode(store.load()).contains("Synthetic"))
        } finally {
            handle.close()
            repository.close()
        }
    }

    @Test fun dueOrdinarySurvivesColdRefreshAndObservedBirthdayOnlyPublicationEvenWithDigestsOff() = runTest {
        settings = settings.copy(notify = false)
        val meeting = CalEvent("work", "Meeting", 1, day.atTime(9, 0), 30, calendarId = "work",
            reminders = listOf(Reminder(0)))
        val primary = object : CalinoRepository by FixtureRepository(startEmpty = true) {
            override fun snapshot() = CalinoSnapshot(listOf(meeting), emptyList(), emptyList())
        }
        val repo = ImportingRepository(primary, birthdays = overlay(emptyList(), loading = true))
        val bridge = bridge()
        val handle = bridge.attach(repo, backgroundScope)
        try {
            testScheduler.runCurrent()
            val ordinary = store.load().firings.single()
            now = ordinary.at.plusSeconds(12)
            bridge.refreshBirthdays(repo::snapshot)
            val catchUp = requireNotNull(armed)
            assertTrue(catchUp > now && catchUp <= now.plusSeconds(5))
            repo.setBirthdays(overlay())
            testScheduler.runCurrent()
            assertEquals(ordinary, store.due(now, ReminderGrace).single())
            assertEquals(catchUp, armed)

            now = catchUp
            store.deliverOrdinary(now) { false } // blocked notification channel
            bridge.refresh()
            assertTrue(requireNotNull(armed) > now)
            assertTrue(store.load().delivered.isEmpty())
            now = requireNotNull(armed)
            var posts = 0
            repeat(2) {
                store.deliverOrdinary(now) { posts++; true }
                bridge.refreshBirthdays(repo::snapshot)
                bridge.refresh()
            }
            assertEquals(1, posts)
            assertEquals(now, store.load().delivered[ordinary.key])
            assertNull(armed)
        } finally {
            handle.close()
            repo.close()
        }
    }

    @Test fun ordinaryAndBirthdayDueTogetherAreDeliveredOnceAcrossAlarmReplacement() {
        val live = overlay().applyTo(base)
        val slot = due(live)
        val ordinary = slot.copy(key = "ordinary", recordId = "task", kind = ReminderKind.Task)
        store.replace(listOf(slot, ordinary), early, zone)
        val bridge = bridge()
        now = slot.at.plusSeconds(2)
        bridge.refreshBirthdays { live }
        assertEquals(slot.at.plusSeconds(5), armed)
        now = requireNotNull(armed)
        var posts = 0
        val remaining = store.deliverOrdinary(now) { posts++; assertEquals(ordinary, it); true }
        assertEquals(listOf(slot), remaining)
        assertTrue(bridge.deliverBirthday(slot.key) { live })
        bridge.refreshBirthdays { live }
        assertTrue(store.deliverOrdinary(now) { posts++; true }.isEmpty())
        assertFalse(bridge.deliverBirthday(slot.key) { live })
        assertEquals(1, count)
        assertEquals(1, posts)
    }

    @Test fun snoozedOrdinaryHasFiniteRetriesAndAFullPlanStillHonorsRemovalAndMute() {
        val meeting = CalEvent("id", "Meeting", 1, day.atTime(1, 0), 30, calendarId = "work",
            reminders = listOf(Reminder(0)))
        val live = CalinoSnapshot(listOf(meeting), emptyList(), emptyList())
        val original = ReminderPlanner.plan(live, early, zone).single()
        val snoozed = original.at.plusSeconds(10_800)
        store.replace(listOf(original), early, zone)
        store.snooze(original.key, snoozed)
        now = snoozed.plusSeconds(1)
        val options = ReminderPlanOptions()
        fun replan(snapshot: CalinoSnapshot, config: ReminderPlanOptions = options) =
            ReminderPlanner.planWithPending(store.load(), snapshot, now, zone, config)
        assertEquals(listOf(original), replan(live))
        assertTrue(replan(live.copy(events = emptyList())).isEmpty())
        assertTrue(replan(live, options.copy(eventRemindersEnabled = false)).isEmpty())
        var attempts = 0
        while (true) {
            val next = store.load().nextAlarmAt(now) ?: break
            assertTrue(next > now && next <= snoozed.plus(ReminderGrace))
            assertTrue(++attempts < 32)
            now = next
            store.deliverOrdinary(now) { false }
        }
        assertTrue(attempts > 0)
        assertTrue(store.load().delivered.isEmpty())
        now = snoozed.plus(ReminderGrace).plusSeconds(1)
        assertTrue(replan(live).isEmpty())
    }

    @Test fun inexactAlarmReplacementRetainsEarlierOrdinaryAlarmsAndHasBoundedRetries() {
        val live = overlay().applyTo(base)
        val slot = due(live)
        val other = slot.copy(key = "ordinary", recordId = "other", at = now.plusSeconds(45))
        store.replace(listOf(slot, other), now, zone)
        val bridge = bridge()
        now = slot.at.plusSeconds(12)
        bridge.refreshBirthdays { live }
        assertEquals(other.at, armed)
        store.markDelivered(other.key, other.at)
        now = slot.at.plusSeconds(52)
        bridge.refreshBirthdays { live }
        assertEquals(slot.at.plusSeconds(60), armed)
        now = slot.at.plusSeconds(60)
        bridge.refreshBirthdays { live }
        assertEquals(slot.at.plusSeconds(300), armed)
        now = slot.at.plus(ReminderGrace).plusSeconds(1)
        bridge.refreshBirthdays { live }
        assertNull(armed?.takeIf { it <= now.plusSeconds(3600) })
        assertFalse(bridge.deliverBirthday(slot.key) { live })
        assertNull(posted)
    }

    @Test fun permissionDenialLeavesDeliveryOutstandingUntilASuccessfulRetry() {
        val live = overlay().applyTo(base)
        val slot = due(live)
        val bridge = bridge()
        canPost = false
        assertFalse(bridge.deliverBirthday(slot.key) { live })
        assertEquals(slot, store.due(now, ReminderGrace).single())
        assertFalse(store.load().delivered.containsKey(slot.key))
        now = requireNotNull(armed)
        bridge.refreshBirthdays { live }
        canPost = true
        assertTrue(bridge.deliverBirthday(slot.key) { live })
        assertEquals(now, store.load().delivered[slot.key])
        assertFalse(bridge.deliverBirthday(slot.key) { live })
        assertEquals(1, count)
    }

    @Test fun withdrawalDuringColdLoadOrBeforePostCannotDeliverAnOldSlot() {
        val live = overlay().applyTo(base)
        val slot = due(live)
        val bridge = bridge()
        permitted = false
        assertFalse(bridge.deliverBirthday(slot.key) { live })
        bridge.refreshBirthdays { overlay(emptyList(), loading = true).applyTo(base) }
        assertTrue(store.load().firings.isEmpty())
        permitted = true
        bridge.refreshBirthdays { live }
        assertFalse(bridge.deliverBirthday(slot.key) { live })
        assertNull(posted)
    }

    @Test fun deletionOrPermissionLossWhileResolvingNamesStopsTheFinalPost() {
        val live = overlay().applyTo(base)
        val removed = overlay(emptyList()).applyTo(base)
        val slot = due(live)
        val bridge = bridge()
        var reads = 0
        assertFalse(bridge.deliverBirthday(slot.key) { if (++reads == 1) live else removed })
        reads = 0
        assertFalse(bridge.deliverBirthday(slot.key) {
            if (++reads == 2) permitted = false
            live
        })
        assertNull(posted)
        assertEquals(slot, store.due(now, ReminderGrace).single())
    }

    @Test fun identicalColdReadPreservesPostedNamesUntilAnAuthoritativeRemovalOrOptOut() {
        val rows = listOf(row, row.copy(contactId = 2, name = "Another"))
        val live = overlay(rows).applyTo(base)
        val slot = due(live)
        assertTrue(bridge().deliverBirthday(slot.key) { live })
        val original = requireNotNull(posted)
        val cold = bridge()
        cold.refreshBirthdays { overlay(emptyList(), loading = true).applyTo(base) }
        assertSame(original, posted)
        cold.refreshBirthdays { overlay(rows.reversed()).applyTo(base) }
        assertSame(original, posted)
        cold.refreshBirthdays { overlay(rows + row.copy(contactId = 3, name = "Addition")).applyTo(base) }
        assertSame(original, posted)
        cold.refreshBirthdays { overlay().applyTo(base) }
        assertNull(posted)
        posted = original
        eventReminders = false
        cold.refreshBirthdays { live }
        assertNull(posted)
        assertTrue(store.load().firings.isEmpty())
    }

    @Test fun unavailableAndroidDoesNotBlockCalinoOrProtectRemovedCalinoNames() {
        settings = settings.copy(calino = true)
        val book = ContactAddressBook("book", accountId = "account")
        val card = Contact("id", book.id, book.accountId, displayName = "Calino", birthday = day)
        val primary = base.copy(contacts = listOf(card), addressBooks = listOf(book))
        val live = overlay().applyTo(primary)
        val slot = due(live)
        val pending = overlay(loading = true)
        val staleDevice = pending.applyTo(primary)
        val bridge = bridge()
        bridge.refreshBirthdays { staleDevice }
        assertTrue(bridge.deliverBirthday(slot.key) { staleDevice })
        assertEquals("🎂 Calino", posted?.title)
        val calino = requireNotNull(posted)
        bridge.refreshBirthdays { pending.applyTo(base) }
        assertNull(posted)
        posted = calino
        bridge.refreshBirthdays { pending.copy(enabledBooks = emptySet()).applyTo(primary) }
        assertNull(posted)
        assertFalse(bridge.deliverBirthday(slot.key) { live })
        assertEquals(1, count)
    }

    @Test fun permissionLossBeforeSettingsCatchUpKeepsOnlyIndependentlyEnabledCalino() {
        settings = settings.copy(calino = true)
        val book = ContactAddressBook("book", accountId = "account")
        val card = Contact("id", book.id, book.accountId, displayName = "Calino", birthday = day)
        val primary = base.copy(contacts = listOf(card), addressBooks = listOf(book))
        val live = overlay().applyTo(primary)
        val slot = due(live)
        val bridge = bridge()
        permitted = false
        bridge.refreshBirthdays { live }
        assertTrue(bridge.deliverBirthday(slot.key) { live })
        assertEquals("🎂 Calino", posted?.title)
        settings = settings.copy(android = false)
        bridge.refreshBirthdays { overlay().applyTo(primary) }
        assertEquals("🎂 Calino", posted?.title)
        assertEquals(1, count)
    }

    @Test fun stalledWarmReadCannotSupplyOldDeviceNamesOrDelayVerifiedCalinoBirthdays() {
        settings = settings.copy(calino = true)
        val book = ContactAddressBook("book", accountId = "account")
        val card = Contact("id", book.id, book.accountId, displayName = "Verified", birthday = day)
        val lastRead = overlay().applyTo(base.copy(contacts = listOf(card), addressBooks = listOf(book)))
        val slot = due(lastRead)
        val bridge = bridge()
        assertTrue(bridge.deliverBirthday(slot.key, androidReadComplete = false) { lastRead })
        assertEquals("🎂 Verified", posted?.title)
        assertFalse(bridge.deliverBirthday(slot.key) { lastRead })
        assertEquals(1, count)
    }

    @Test fun mixedDigestChecksEachDisplayedSourceAcrossColdRestartEvenForNamesakes() {
        settings = settings.copy(calino = true)
        val book = ContactAddressBook("book", accountId = "account")
        val card = Contact("id", book.id, book.accountId, displayName = row.name, birthday = day)
        val primary = base.copy(contacts = listOf(card), addressBooks = listOf(book))
        val live = overlay().applyTo(primary)
        val slot = due(live)
        assertTrue(bridge().deliverBirthday(slot.key) { live })
        val both = requireNotNull(posted)
        assertEquals(listOf(false, true), both.androidNames)
        val cold = bridge()
        val unknown = overlay(emptyList(), loading = true)
        cold.refreshBirthdays { unknown.applyTo(primary) }
        assertSame(both, posted)
        cold.refreshBirthdays { unknown.applyTo(base) }
        assertNull(posted)
        posted = both
        cold.refreshBirthdays { unknown.copy(enabledBooks = setOf("other" to book.id)).applyTo(primary) }
        assertNull(posted)
        posted = both
        cold.refreshBirthdays { overlay(emptyList()).applyTo(primary) }
        assertNull(posted)
        assertFalse(ReminderScheduleJson.encode(store.load()).contains(row.name))
    }

    @Test fun androidOnlyNamesAndOwedDatesSurviveMixedProviderOutageButNeverPostFromStaleRows() {
        settings = settings.copy(calino = true)
        val live = overlay().applyTo(base)
        val slot = due(live)
        val cold = bridge()
        val pending = overlay(loading = true).applyTo(base)
        cold.refreshBirthdays { pending }
        assertFalse(cold.deliverBirthday(slot.key) { pending })
        assertEquals(slot, store.due(now, ReminderGrace).single())
        assertTrue(cold.deliverBirthday(slot.key) { live })
        val original = requireNotNull(posted)
        cold.refreshBirthdays { overlay(emptyList(), loading = true).applyTo(base) }
        assertSame(original, posted)
        permitted = false
        cold.refreshBirthdays { pending }
        assertNull(posted)
    }

    @Test fun retainedSnapshotCannotDeliverOrKeepNamesFromADisabledBook() {
        settings = BirthdaySettings(calino = true, notify = true)
        val book = ContactAddressBook("book", accountId = "account")
        val card = Contact("id", book.id, book.accountId, displayName = "Hidden", birthday = day)
        val other = book.copy(accountId = "other")
        val kept = card.copy(id = "kept", accountId = other.accountId, displayName = "Kept")
        val manual = CalEvent("local", "Manual", 1, null, null, true, calendarId = "personal", date = day,
            url = contactEventMarker(card.id))
        val retained = overlay().applyTo(CalinoSnapshot(
            events = listOf(manual), tasks = emptyList(), journals = emptyList(),
            contacts = listOf(card, kept), addressBooks = listOf(book, other),
        ))
        assertEquals("🎂 Hidden", retained.birthdays!!.manual.single().title)
        val slot = due(retained)
        val bridge = bridge()
        enabledBooks = setOf("other" to book.url, book.accountId to "unrelated")
        assertTrue(bridge.deliverBirthday(slot.key) { retained })
        assertEquals("🎂 Kept", posted?.title)
        enabledBooks = emptySet()
        bridge.refreshBirthdays { retained }
        assertNull(posted)
        assertTrue(store.load().firings.isEmpty())
    }

    @Test fun publishedCalinoContactDeletionAndAccountRemovalWithdrawPostedDigest() = runTest {
        settings = BirthdaySettings(calino = true, notify = true)
        val book = ContactAddressBook("book", accountId = "account")
        val card = Contact("id", book.id, book.accountId, displayName = "Calino", birthday = day)
        val initial = base.copy(contacts = listOf(card), addressBooks = listOf(book))
        val primary = object : CalinoRepository by FixtureRepository(startEmpty = true) {
            private var listener: ((CalinoSnapshot) -> Unit)? = null
            var current = initial
                set(value) {
                    field = value
                    listener?.invoke(value)
                }
            override fun snapshot() = current
            override fun observe(listener: (CalinoSnapshot) -> Unit): Closeable {
                this.listener = listener
                listener(current)
                return Closeable { this.listener = null }
            }
        }
        val repository = ImportingRepository(primary, birthdays = overlay())
        val bridge = bridge()
        val slot = due(repository.snapshot())
        val handle = bridge.attach(repository, backgroundScope)
        try {
            assertTrue(bridge.deliverBirthday(slot.key, snapshot = repository::snapshot))
            val original = requireNotNull(posted)
            testScheduler.runCurrent()
            primary.current = base.copy(addressBooks = listOf(book))
            testScheduler.runCurrent()
            assertNull(posted)
            primary.current = initial
            posted = original
            // An account was removed while another account remains connected.
            // The primary cache has not republished its rows yet.
            repository.setBirthdays(overlay().copy(enabledBooks = setOf("remaining" to book.id)))
            testScheduler.runCurrent()
            assertNull(posted)
            posted = original
            bridge.clear()
            assertNull(posted)
        } finally {
            handle.close()
            repository.close()
        }
    }
}
