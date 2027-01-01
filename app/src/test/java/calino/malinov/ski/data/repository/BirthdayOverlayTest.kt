package calino.malinov.ski.data.repository

import calino.malinov.ski.data.caldav.VCardMapper
import calino.malinov.ski.data.jmap.JsContactToVCard
import calino.malinov.ski.data.model.*
import calino.malinov.ski.data.search.appSearchRecords
import calino.malinov.ski.notify.*
import calino.malinov.ski.platform.ProviderIdentity
import calino.malinov.ski.platform.assistant.AssistantCalendar
import calino.malinov.ski.state.eventDestinationCalendars
import calino.malinov.ski.ui.components.sidebarCalendarRows
import calino.malinov.ski.util.EventDateIndex
import calino.malinov.ski.wear.WearProjection
import calino.malinov.ski.widget.WidgetAgendaBuilder
import java.time.*
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class BirthdayOverlayTest {
    private val today = LocalDate.of(2026, 5, 18)
    private val uid = "d845995d-263f-47c6-8115-21d14172cf5e"
    private val book = ContactAddressBook("book", accountId = "account")
    private val card = Contact(uid, book.id, book.accountId, displayName = "Jo", uid = uid,
        birthday = LocalDate.of(1980, 5, 18))
    private val device = DeviceBirthday(12, "Jo", BirthdayDate(MonthDay.from(today)))
    private val both = BirthdaySettings(calino = true, android = true)
    private val base = CalinoSnapshot(emptyList(), emptyList(), emptyList(), listOf(card), listOf(book))
    private fun overlay(settings: BirthdaySettings = both, rows: List<DeviceBirthday> = listOf(device)) =
        BirthdayOverlay(settings, rows, today.year, "Birthdays")

    private fun CalinoSnapshot.on(date: LocalDate = today) =
        EventDateIndex.build(events).eventsOn(date).filter { it.calendarId == BirthdayCalendarId }

    @Test fun strictFullAndPartialDatesHaveNoInventedYearOrDay() {
        for (text in listOf("1980-05-18", "19800518")) {
            assertEquals(BirthdayDate(MonthDay.from(today), 1980), BirthdayDate.parse(text))
        }
        for (text in listOf("--05-18", "--0518", "05-18", "0518", "0000-05-18")) {
            assertEquals(device.date, BirthdayDate.parse(text))
        }
        for (text in listOf(null, "", "--05", "1980-05", "--00-02", "2021-02-29", "19801312",
                "--02-30", "12/31", "2020-05-18T23:00Z", "bday")) {
            assertNull(text, BirthdayDate.parse(text))
        }
        val leap = requireNotNull(BirthdayDate.parse("--02-29"))
        assertNull(leap.year)
        assertEquals(LocalDate.of(2027, 3, 1), leap.inYear(2027))
        assertEquals(LocalDate.of(2028, 2, 29), leap.inYear(2028))
        assertNull(BirthdayDate.from(today).inYear(2025))
    }

    @Test fun calinoUsesEnabledSyncedBooksOnlyAndPreservesWirePrecision() {
        val mapped = VCardMapper()
        val dav = mapped.map("BEGIN:VCARD\r\nVERSION:4.0\r\nUID:one\r\nFN:Pat\r\nBDAY:19900518\r\nEND:VCARD",
            book.id, book.accountId)!!
        val jmap = mapped.map(JsContactToVCard.convert(JSONObject("""{
          "uid":"two","name":{"full":"Kim"},
          "anniversaries":{"a":{"kind":"birth","date":{"month":5,"day":18}}}
        }""")), book.id, book.accountId)!!
        val contacts = listOf(dav, jmap, card.copy(isGroup = true), card.copy(accountId = ""),
            card.copy(addressBookId = "disabled"), card.copy(birthday = null, partialBirthday = PartialBirthday(5)))
        val snapshot = base.copy(contacts = contacts, addressBooks = listOf(book, book.copy(id = "disabled", enabled = false)))
        assertSame(snapshot, overlay(BirthdaySettings()).applyTo(snapshot))
        val calino = overlay(BirthdaySettings(calino = true)).applyTo(snapshot)
        assertEquals(setOf("🎂 Pat", "🎂 Kim"), calino.on().map { it.title }.toSet())
        assertEquals(2, calino.on(today.plusYears(1)).size)
        assertTrue(calino.on().all { it.allDay && it.start == null && it.availability == Availability.Free })
        assertTrue(calino.on().all { it.uid == null && it.href == null && it.url == null && it.reminders.isEmpty() })
        assertEquals(1, overlay(BirthdaySettings(android = true)).applyTo(snapshot).on().size)
    }

    @Test fun duplicatePrimaryCardsCollapseBeforeDeviceMatchingButOtherPeopleKeepTheirKeys() {
        val rows = listOf(device.copy(sourceId = uid))
        val repeated = base.copy(contacts = listOf(card, card.copy(href = "another.vcf")))
        val view = overlay(rows = rows)
        assertEquals(view.applyTo(base).events, view.applyTo(repeated).events)
        val otherBook = book.copy(id = "other")
        val otherAccount = book.copy(accountId = "second")
        val result = overlay(rows = emptyList()).applyTo(repeated.copy(
            contacts = repeated.contacts + listOf(card.copy(id = "namesake"),
                card.copy(addressBookId = otherBook.id), card.copy(accountId = otherAccount.accountId)),
            addressBooks = listOf(book, otherBook, otherAccount),
        ))
        assertEquals(4, result.on().size)
        assertEquals(result.events.size, result.events.distinctBy { it.id }.size)
        val manual = LocalOverlay().addEvent(contactReminderEvent(card, today, "personal"))
        assertTrue(view.applyTo(repeated.copy(events = listOf(manual))).on().isEmpty())
    }

    @Test fun aggregationAndCrossSourceMatchingRequireIdentity() {
        val synced = device.copy(sourceId = "$uid.vcf")
        val duplicate = device.copy(date = BirthdayDate.from(card.birthday!!))
        val namesake = device.copy(contactId = 13)
        val rows = listOf(duplicate, synced, namesake, namesake)
        val result = overlay(rows = rows).applyTo(base)
        assertEquals(2, result.on().map { it.id }.distinct().size)
        assertEquals(result.on().map { it.id }.toSet(),
            overlay(rows = rows.reversed().map { it.copy(name = "Renamed") }).applyTo(base).on().map { it.id }.toSet())
        assertEquals(3, overlay(rows = listOf(duplicate, namesake)).applyTo(base).on().size)
        assertEquals(3, overlay(rows = listOf(synced, synced.copy(contactId = 14))).applyTo(base).on().size)
        assertEquals(2, overlay(rows = listOf(synced.copy(date = device.date.copy(year = 1995)))).applyTo(base).on().size)
        assertEquals(2, overlay(rows = listOf(synced.copy(date = BirthdayDate(MonthDay.of(3, 1)))))
            .applyTo(base).events.count { it.date?.year == today.year })
    }

    @Test fun onlyAnExactManualBirthdayOnTheSameDaySuppressesTheVirtualOccurrence() {
        val manual = CalEvent("local", "Kept", 1, null, null, true, calendarId = "personal", date = today,
            url = contactEventMarker(card.id))
        val view = overlay(rows = listOf(device.copy(sourceId = uid)))
        val result = view.applyTo(base.copy(events = listOf(manual)))
        assertTrue(result.on().isEmpty())
        assertSame(manual, result.events.first())
        assertEquals(1, result.on(today.plusYears(1)).size)
        for (different in listOf(manual.copy(url = contactEventMarker(card.id, true)),
                manual.copy(date = today.plusDays(1)), manual.copy(url = null))) {
            assertEquals(1, view.applyTo(base.copy(events = listOf(different))).on().size)
        }
    }

    @Test fun legacyMarkerWithoutAccountCannotDisambiguateTwoBooks() {
        val manual = CalEvent("local", "Kept", 1, null, null, true, calendarId = "personal", date = today,
            url = contactEventMarker(card.id))
        val other = book.copy(accountId = "other", enabled = false)
        val snapshot = base.copy(events = listOf(manual), addressBooks = listOf(book, other),
            contacts = listOf(card, card.copy(accountId = other.accountId)))
        val view = overlay(BirthdaySettings(calino = true))
        assertEquals(1, view.applyTo(snapshot).on().size)
        val bothEnabled = snapshot.copy(addressBooks = listOf(book, other.copy(enabled = true)))
        assertEquals(2, view.applyTo(bothEnabled).on().map { it.id }.distinct().size)
    }

    @Test fun retainedSnapshotRechecksEachSourceBeforeDisplayingOrBuildingAWidget() {
        val stale = overlay(rows = listOf(device.copy(name = "Device"))).applyTo(base)
        assertSame(stale, stale.forBirthdayDisplay(both, true))
        val revoked = stale.forBirthdayDisplay(both, false)
        assertEquals("🎂 Jo", revoked.on().single().title)
        assertEquals("🎂 Device", stale.forBirthdayDisplay(both.copy(calino = false), true).on().single().title)
        assertEquals(revoked.events, stale.forBirthdayDisplay(both.copy(android = false), true).events)
        assertTrue(WidgetAgendaBuilder.build(stale.forBirthdayDisplay(BirthdaySettings(), true), today).empty)
        assertTrue(stale.forBirthdayDisplay(both.copy(visible = false), true).on().isEmpty())
    }

    @Test fun readOnlyRoutingAndWidgetFollowRepublishAndRemoval() = runBlocking {
        val primary = FixtureRepository(startEmpty = true)
        val initial = primary.snapshot()
        val repo = ImportingRepository(primary, birthdays = overlay(BirthdaySettings(android = true)))
        var seen = initial
        repo.observe { seen = it }
        val event = seen.on().single()
        assertTrue(seen.calendars.single { it.id == BirthdayCalendarId }.readOnly)
        assertFalse(eventDestinationCalendars(seen.calendars, null).any { it.id == BirthdayCalendarId })
        assertTrue(WidgetAgendaBuilder.build(seen, today).days.first().rows.any { it.recordId == event.id })
        val input = NewEvent("Test", today, calendarId = BirthdayCalendarId)
        assertTrue(repo.addEvent(input) is WriteResult.Rejected)
        assertTrue(repo.updateEvent(event.id, input.copy(calendarId = "personal")) is WriteResult.Rejected)
        assertTrue(repo.updateEvent("ordinary", input) is WriteResult.Rejected)
        assertTrue(repo.deleteEvent(event.id) is WriteResult.Rejected)
        assertTrue(repo.respondToEvent(event.id, "ACCEPTED") is WriteResult.Rejected)
        assertTrue(repo.moveEventToDate(event, today.plusDays(1)) is WriteResult.Rejected)
        assertTrue(repo.duplicateEvent(event) is WriteResult.Rejected)
        assertTrue(repo.convertEventToTask(event) is WriteResult.Rejected)
        assertEquals(initial, primary.snapshot())
        repo.setBirthdays(overlay(both.copy(visible = false)))
        assertTrue(WidgetAgendaBuilder.build(seen, today).empty)
        repo.setBirthdays(overlay(rows = listOf(device.copy(name = "Updated"))))
        assertEquals("🎂 Updated", seen.on().single().title)
        assertEquals(event.id, seen.on().single().id)
        repo.setBirthdays(null)
        assertTrue(seen.on().isEmpty())
        assertTrue(WidgetAgendaBuilder.build(seen, today).empty)
        assertEquals(initial.contacts, seen.contacts)
        repo.close()
    }

    @Test fun privateOccurrencesNeverReachProviderIndexAssistantPhoneOrWear() {
        val snapshot = overlay().applyTo(base)
        val zone = ZoneId.of("Europe/Copenhagen")
        val account = CalDavAccount("account", "Synthetic", "", "",
            listOf(CalDavCalendar(BirthdayCalendarId, "Birthdays", 1)))
        assertTrue(sidebarCalendarRows(snapshot, listOf(account.copy(calendars = listOf(
            CalDavCalendar("work", "Work", 2))))).any { it.calendar.id == BirthdayCalendarId })
        assertTrue(ProviderIdentity.project(snapshot, listOf(account), setOf(BirthdayCalendarId), zone,
            today.atStartOfDay(zone).toInstant()).calendars.isEmpty())
        assertNull(ProviderIdentity.projectEvent(snapshot.on().first(), zone))
        assertTrue(appSearchRecords(snapshot, journalsEnabled = true, contactsEnabled = false).isEmpty())
        assertTrue(AssistantCalendar.agenda(snapshot, today, 1).single().items.isEmpty())
        assertTrue(AssistantCalendar.search(snapshot, "Jo", today).isEmpty())
        assertTrue(WearProjection.build(snapshot, today, zone, "epoch", 1, true).events.isEmpty())
    }

    @Test fun oneDailyDigestUsesLocalTimeAndRetainsNoNamesOrContactIds() {
        assertFalse(BirthdaySettings().enabled)
        assertFalse(both.notify)
        val zone = ZoneId.of("Europe/Copenhagen")
        val now = today.atStartOfDay(zone).toInstant()
        val active = both.copy(notify = true, time = LocalTime.of(10, 15))
        val snapshot = overlay(active).applyTo(base)
        assertTrue(birthdayFirings(snapshot, both, now, zone).isEmpty())
        assertTrue(birthdayFirings(snapshot, active.copy(visible = false), now, zone).isEmpty())
        assertTrue(ReminderPlanner.plan(snapshot, now, zone).isEmpty())
        val plan = birthdayFirings(snapshot, active, now, zone)
        val slot = plan.single { it.displayDate == today }
        assertEquals(Instant.parse("2026-05-18T08:15:00Z"), slot.at)
        assertTrue(slot.isBirthday)
        assertTrue(plan.any { it.displayDate == today.plusYears(1) })
        assertEquals(Instant.parse("2026-05-18T10:15:00Z"),
            birthdayFirings(snapshot, active, now, ZoneOffset.UTC).first().at)
        val store = ReminderScheduleStore.InMemory()
        store.replace(plan, now, zone)
        assertEquals(slot, store.next(now))
        assertFalse(store.load().toString().contains("Jo"))
        assertFalse(store.load().toString().contains(uid))
        val later = birthdayFirings(snapshot, active.copy(time = LocalTime.NOON), now, zone)
        store.replace(later, now, zone)
        assertEquals(today.atTime(12, 0).atZone(zone).toInstant(), store.next(now)?.at)
        assertTrue(store.due(slot.at, Duration.ofHours(2)).isEmpty())
        store.markDelivered(later.first().key, later.first().at)
        store.replace(emptyList(), later.first().at, zone)
        assertTrue(store.load().firings.isEmpty())
        assertTrue(store.load().delivered.isEmpty())
        assertNull(store.next(now))
    }

    @Test fun leapDayAndDstGapUseTheSameLocalDateAsTheWidget() {
        val settings = BirthdaySettings(android = true, notify = true, time = LocalTime.of(2, 30))
        val view = overlay(settings, listOf(device.copy(date = BirthdayDate(MonthDay.of(2, 29))),
            device.copy(contactId = 15, date = BirthdayDate(MonthDay.of(3, 29)))))
        val snapshot = view.applyTo(base)
        val zone = ZoneId.of("Europe/Copenhagen")
        val march = LocalDate.of(2026, 3, 1)
        assertFalse(WidgetAgendaBuilder.build(snapshot, march).empty)
        assertTrue(snapshot.on(march.minusDays(1)).isEmpty())
        assertEquals(1, snapshot.on(LocalDate.of(2028, 2, 29)).size)
        val plan = birthdayFirings(snapshot, settings, march.atStartOfDay(zone).toInstant(), zone)
        assertEquals(march, plan.first().displayDate)
        assertEquals(LocalTime.of(3, 30), plan[1].at.atZone(zone).toLocalTime())
    }

    @Test fun deliveryAfterProcessDeathChecksConsentTimeAndCurrentRowsAgain() {
        val settings = BirthdaySettings(android = true, notify = true)
        val snapshot = overlay(settings).applyTo(base)
        val zone = ZoneId.of("Europe/Copenhagen")
        val early = today.atStartOfDay(zone).toInstant()
        val slot = birthdayFirings(snapshot, settings, early, zone).first()
        val store = ReminderScheduleStore.InMemory()
        store.replace(listOf(slot), early, zone)
        val persisted = ReminderScheduleJson.encode(store.load())
        assertFalse(persisted.contains("Jo"))
        assertFalse(persisted.contains(uid))
        val restored = requireNotNull(ReminderScheduleJson.decode(persisted))
        val due = restored.firings.single()
        val now = due.at.plusSeconds(5)
        fun notification(
            current: CalinoSnapshot = snapshot,
            prefs: BirthdaySettings = settings,
            granted: Boolean = true,
            master: Boolean = true,
            currentZone: ZoneId = zone,
        ) = birthdayNotification(due, current, prefs, granted, master, now, currentZone)
        assertEquals("🎂 Jo", notification()?.title)
        val changed = overlay(settings, listOf(device.copy(name = "New name"))).applyTo(base)
        assertEquals("🎂 New name", notification(current = changed)?.title)
        assertNull(notification(granted = false))
        assertNull(notification(master = false))
        assertNull(notification(prefs = settings.copy(android = false)))
        assertNull(notification(prefs = settings.copy(notify = false)))
        assertNull(notification(prefs = settings.copy(time = LocalTime.NOON)))
        assertNull(notification(current = overlay(settings, emptyList()).applyTo(base)))
        assertNull(notification(currentZone = ZoneOffset.UTC))
        val calino = settings.copy(android = false, calino = true)
        assertEquals("🎂 Jo", notification(overlay(calino).applyTo(base), calino, granted = false)?.title)
    }

    @Test fun legacyManualAddKeepsItsOwnMarkerAndIsNeitherEditedNorDuplicated() {
        val legacy = LocalOverlay().addEvent(contactReminderEvent(card, today, "personal"))
        val snapshot = overlay(BirthdaySettings(calino = true)).applyTo(base.copy(events = listOf(legacy)))
        assertTrue(hasContactEvent(card.id, snapshot.events))
        assertTrue(snapshot.on(today).isEmpty())
        assertTrue(snapshot.on(today.plusYears(1)).isEmpty())
        assertTrue(legacy.occursOn(today.plusYears(1)))
        assertSame(legacy, snapshot.events.first())
    }

    @Test fun manualDisplayRowOnlyTakesOverDeliveryWithItsOwnAlarm() {
        val settings = both.copy(notify = true)
        val view = overlay(settings, listOf(device.copy(sourceId = "$uid.vcf")))
        val legacy = LocalOverlay().addEvent(contactReminderEvent(card, today, "personal"))
        val early = today.atStartOfDay().toInstant(ZoneOffset.UTC)
        val silent = view.applyTo(base.copy(events = listOf(legacy)))
        assertTrue(silent.on().isEmpty())
        assertTrue(ReminderPlanner.plan(silent, early, ZoneOffset.UTC).isEmpty())
        val slot = birthdayFirings(silent, settings, early, ZoneOffset.UTC).single { it.displayDate == today }
        assertEquals("🎂 Jo", birthdayNotification(slot, silent, settings, true, true, slot.at, ZoneOffset.UTC)?.title)
        assertFalse(slot.toString().contains("Jo"))

        val explicit = legacy.copy(reminders = listOf(Reminder(30)))
        val withAlarm = view.applyTo(base.copy(events = listOf(legacy, explicit)))
        assertTrue(withAlarm.on().isEmpty())
        assertEquals(explicit.id, ReminderPlanner.plan(withAlarm, early, ZoneOffset.UTC).single().recordId)
        assertTrue(birthdayFirings(withAlarm, settings, early, ZoneOffset.UTC).none { it.displayDate == today })
        assertNull(birthdayNotification(slot, withAlarm, settings, true, true, slot.at, ZoneOffset.UTC))

        val readOnly = silent.copy(calendars = silent.calendars.map { it.copy(readOnly = true) })
        assertTrue(birthdayFirings(readOnly, settings, early, ZoneOffset.UTC,
            localAlarms = setOf(localReminderKey(legacy))).none { it.displayDate == today })
    }

    @Test fun staleBirthdayWidgetLinkFallsBackToItsDayEvenWithNoRemainingEvents() {
        val settings = BirthdaySettings(android = true)
        val live = overlay(settings).applyTo(base)
        val row = WidgetAgendaBuilder.build(live, today).days.first().rows.single()
        val uri = ReminderDeepLinks.uri(ReminderDeepLink(ReminderKind.Event, row.recordId, occurrenceDay = today.toEpochDay()))
        val link = requireNotNull(ReminderDeepLinks.parse(uri))
        fun resolve(snapshot: CalinoSnapshot, current: BirthdaySettings = settings, granted: Boolean = true) =
            ReminderDeepLinks.resolveEvent(link, snapshot.events,
                ReminderDeepLinks.birthdaysVisible(snapshot, current, granted))
        assertEquals(live.on().single(), resolve(live))
        val hidden = overlay(settings.copy(visible = false)).applyTo(base)
        assertTrue(hidden.events.any { it.id == row.recordId })
        assertNull(resolve(hidden, settings.copy(visible = false)))
        assertNull(resolve(live, settings.copy(visible = false)))
        assertNull(resolve(live, BirthdaySettings(calino = true)))
        assertNull(resolve(live, granted = false))
        assertNull(resolve(base, BirthdaySettings()))
        assertEquals(today, link.fallbackDate)
    }
}
