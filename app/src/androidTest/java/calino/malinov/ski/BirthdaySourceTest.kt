package calino.malinov.ski

import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.database.MatrixCursor
import android.net.Uri
import android.provider.CalendarContract
import android.provider.ContactsContract.CommonDataKinds.Event
import android.provider.ContactsContract.Data
import android.provider.ContactsContract.RawContacts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.filters.SdkSuppress
import calino.malinov.ski.data.BirthdaySource
import calino.malinov.ski.data.CalinoContainer
import calino.malinov.ski.data.model.BirthdayCalendarId
import calino.malinov.ski.data.model.BirthdaySettings
import calino.malinov.ski.data.repository.CalinoSnapshot
import calino.malinov.ski.design.CalinoTheme
import calino.malinov.ski.notify.birthdayFirings
import calino.malinov.ski.notify.LocalNotificationPermission
import calino.malinov.ski.notify.NotificationPermissionState
import calino.malinov.ski.notify.ReminderPlanOptions
import calino.malinov.ski.notify.ReminderPlanner
import calino.malinov.ski.notify.ReminderNotifier
import calino.malinov.ski.platform.AndroidCalendarId
import calino.malinov.ski.state.SharedPreferencesPreferenceStore
import calino.malinov.ski.ui.surfaces.BirthdaysCard
import calino.malinov.ski.wear.PhoneWearCommandCoordinator
import calino.malinov.ski.wear.WearProjection
import calino.malinov.ski.widget.WidgetAgendaBuilder
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** The resolver is bound exclusively to an in-process synthetic provider.
 * These tests never grant a permission, query a system contact or write one.
 */
class BirthdaySourceTest {
    @get:Rule val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Context>()
    private val today = LocalDate.now()
    private val provider = SyntheticContacts()
    private val resolver = ContentResolver.wrap(provider)
    private val prefs = app.getSharedPreferences("birthday_source_test", Context.MODE_PRIVATE)
    private val context = object : ContextWrapper(app) {
        override fun getContentResolver() = resolver
        override fun getSharedPreferences(name: String?, mode: Int) = prefs
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val empty = CalinoSnapshot(emptyList(), emptyList(), emptyList(), calendars = emptyList())
    @Volatile private var granted = false
    @Volatile private var observer: ContentObserver? = null
    @Volatile private var snapshot = empty
    private val source: BirthdaySource

    init {
        prefs.edit().clear().commit()
        source = BirthdaySource(
            context, scope, ::publish, permitted = { granted },
            monitor = { listener, enabled -> observer = listener.takeIf { enabled } },
        )
    }

    private fun publish() {
        snapshot = source.overlay()?.applyTo(empty) ?: empty
    }

    @After fun reset() {
        provider.release.countDown()
        scope.cancel()
        prefs.edit().clear().commit()
    }

    @Test fun noQueryUntilGrantedThenUpdatesCoalesceAndRevocationDropsWidgetAndPlan() = runBlocking {
        val enabled = BirthdaySettings(android = true, notify = true)
        source.refresh()
        source.set(enabled)
        assertFalse(source.settings.value.android)
        assertNull(observer)
        assertEquals(0, provider.reads)

        granted = true
        source.set(enabled)
        source.awaitRead()
        assertEquals(1, provider.reads)
        assertEquals(0, provider.idReads)
        assertEquals(2, snapshot.events.count { it.date == today })
        assertTrue(snapshot.contacts.isEmpty())
        val zone = ZoneId.systemDefault()
        val now = today.atStartOfDay(zone).toInstant()
        assertEquals(today, birthdayFirings(snapshot, enabled, now, zone).first().displayDate)
        assertFalse(WidgetAgendaBuilder.build(snapshot, today).empty)

        provider.name = "Changed"
        repeat(5) { checkNotNull(observer).onChange(false) }
        source.awaitRead()
        assertEquals(2, provider.reads)
        assertTrue(snapshot.events.any { it.title == "🎂 Changed" })
        assertFalse(prefs.all.toString().contains("Changed"))

        provider.deleted = true
        checkNotNull(observer).onChange(false)
        source.awaitRead()
        assertTrue(snapshot.events.isEmpty())
        assertTrue(birthdayFirings(snapshot, enabled, now, zone).isEmpty())
        provider.deleted = false
        source.set(enabled.copy(calino = true))
        source.awaitRead()
        assertEquals(1, provider.idReads)
        assertFalse(snapshot.events.isEmpty())

        val before = provider.reads
        granted = false
        source.refresh()
        assertFalse(source.settings.value.android)
        assertTrue(source.settings.value.calino)
        assertNull(observer)
        assertTrue(WidgetAgendaBuilder.build(snapshot, today).empty)
        assertTrue(birthdayFirings(snapshot, source.settings.value, now, zone).isEmpty())
        granted = true
        source.refresh()
        assertEquals(before, provider.reads)
    }

    @Test fun coldRestoreReconcilesAnEmptyProviderOnceAfterLastBirthdayWasDeleted() = runBlocking {
        prefs.edit().putBoolean("android", true).putBoolean("notify", true).commit()
        provider.deleted = true
        var updates = 0
        val restored = BirthdaySource(context, scope, { updates++ },
            permitted = { true }, monitor = { _, _ -> })
        restored.refresh()
        restored.awaitRead()
        assertEquals(1, updates)
        assertTrue(restored.overlay()!!.applyTo(empty).events.isEmpty())
        restored.refresh()
        restored.awaitRead()
        assertEquals(1, updates)
    }

    @Test fun coldWorkerKeepsImportedCalendarInWidgetAndPlanAndEmptyWearInboxStaysOffline() = runBlocking {
        val isolated = object : ContextWrapper(context) {
            override fun getApplicationContext() = this
            override fun getSystemService(name: String): Any? =
                if (name == ALARM_SERVICE) null else super.getSystemService(name)
            override fun checkPermission(permission: String, pid: Int, uid: Int) =
                if (permission == android.Manifest.permission.READ_CONTACTS) PackageManager.PERMISSION_GRANTED
                else PackageManager.PERMISSION_DENIED
        }
        val imported = AndroidCalendarId.calendar(42)
        val selections = SharedPreferencesPreferenceStore(isolated)
        selections.saveImportedCalendarIds(setOf(imported))
        selections.saveImportedReminderCalendarIds(setOf(imported))
        selections.saveWritableImportedCalendarIds(emptySet())
        prefs.edit().putBoolean("android", true).commit()
        val container = CalinoContainer(isolated) { _, _ -> }
        val coordinator = PhoneWearCommandCoordinator.get(app)
        var connections = 0
        val subscription = container.activeRepository.observe {
            coordinator.retry { connections++; container }
        }
        try {
            // Same local refresh as BirthdayRefreshWorker, without an Activity
            // resume to repair a missed CalendarContract read.
            container.refreshBirthdays()
            container.awaitImportedCalendars()
            container.awaitBirthdays()
            assertEquals(0, connections)
            assertEquals(1, provider.reads)
            assertEquals(1, provider.calendarReads)
            assertEquals(setOf(imported), container.importedReminderCalendarIds)
            val live = container.activeRepository.snapshot()
            val meeting = live.events.single { it.calendarId == imported }
            val widgetIds = WidgetAgendaBuilder.build(live, today).days.first().rows.map { it.recordId }
            assertTrue(meeting.id in widgetIds)
            assertEquals(2, live.events.count { it.calendarId == BirthdayCalendarId && it.id in widgetIds })
            val zone = ZoneId.systemDefault()
            val plan = ReminderPlanner.plan(live, today.atStartOfDay(zone).toInstant(), zone,
                ReminderPlanOptions(providerOwnedCalendarIds = container.importedCalendarsRemindedElsewhere()))
            assertEquals(meeting.id, plan.single().recordId)
            val watch = WearProjection.build(live, today, zone, "test", 1, true)
            assertEquals(listOf(meeting.id), watch.events.map { it.recordId })
        } finally {
            subscription.close()
            container.scope.cancel()
        }
    }

    @Test fun slowStartupQueryIsSharedAndRevocationBeforeCompletionRemovesRows() = runBlocking {
        prefs.edit().putBoolean("android", true).putBoolean("notify", true).commit()
        granted = true
        provider.block = true
        val cold = BirthdaySource(context, scope, {}, permitted = { granted }, monitor = { _, _ -> })
        cold.refresh()
        assertTrue(provider.started.await(5, TimeUnit.SECONDS))
        assertTrue(cold.overlay()!!.loading)
        val waiter = async(start = CoroutineStart.UNDISPATCHED) {
            cold.refreshAndAwait()
        }
        granted = false
        provider.release.countDown()
        waiter.await()
        assertEquals(1, provider.reads)
        assertNull(cold.overlay())
        assertFalse(cold.settings.value.notify)
    }

    @Test fun optOutDuringAnInFlightQueryCannotRestorePrivateRows() = runBlocking {
        granted = true
        provider.block = true
        source.set(BirthdaySettings(android = true, notify = true))
        assertTrue(provider.started.await(5, TimeUnit.SECONDS))
        source.set(source.settings.value.copy(android = false))
        provider.release.countDown()
        assertTrue(provider.finished.await(5, TimeUnit.SECONDS))
        assertNull(observer)
        assertNull(source.overlay())
        assertEquals(BirthdaySettings(), source.settings.value)
        assertTrue(snapshot.events.isEmpty())
        source.refresh()
        assertEquals(1, provider.reads)
    }

    @Test fun permissionFailureWhileReadingIsSafeAndClearsPreviousResults() = runBlocking {
        granted = true
        source.set(BirthdaySettings(android = true))
        source.awaitRead()
        assertFalse(snapshot.events.isEmpty())
        provider.denied = true
        source.refresh()
        source.awaitRead()
        assertTrue(snapshot.events.isEmpty())
        assertFalse(source.settings.value.android)
        assertNull(observer)
    }

    @Test fun transientProviderFailureIsNotAnAuthoritativeDeletion() = runBlocking {
        granted = true
        source.set(BirthdaySettings(android = true, notify = true))
        source.awaitRead()
        assertFalse(source.overlay()!!.loading)
        val known = snapshot.events
        provider.unavailable = true
        source.refreshAndAwait()
        assertEquals(known, snapshot.events)
        assertTrue(snapshot.birthdays!!.androidPending)
        granted = false
        assertTrue(source.overlay()!!.device.isEmpty())
        granted = true
        assertTrue(source.overlay()!!.loading)
        assertTrue(source.settings.value.android)
        provider.unavailable = false
        source.refreshAndAwait()
        assertFalse(source.overlay()!!.loading)
        assertFalse(snapshot.events.isEmpty())
    }

    @Test @SdkSuppress(minSdkVersion = 33)
    fun notifierReportsDeniedPostWithoutSendingAnything() = runBlocking {
        granted = true
        source.set(BirthdaySettings(android = true, notify = true))
        source.awaitRead()
        val zone = ZoneId.systemDefault()
        val slot = birthdayFirings(snapshot, source.settings.value, today.atStartOfDay(zone).toInstant(), zone).first()
        val denied = object : ContextWrapper(app) {
            override fun checkPermission(permission: String, pid: Int, uid: Int) = PackageManager.PERMISSION_DENIED
        }
        assertFalse(ReminderNotifier(denied).post(slot))
    }

    @Test fun switchesRequestOnlyAndroidOnEnableAndHandleDenialGrantAndRemoval() {
        var requests = 0
        compose.setContent {
            val settings by source.settings.collectAsState()
            var denied by remember { mutableStateOf(false) }
            CalinoTheme {
                BirthdaysCard(settings, denied, source::set) {
                    requests++
                    denied = !granted
                    if (granted) source.set(settings.copy(android = true))
                }
            }
        }
        fun toggle(id: Int) = compose.onNode(
            isToggleable() and hasAnyAncestor(hasContentDescription(app.getString(id))),
            useUnmergedTree = true,
        )
        toggle(R.string.set_birthday_calino).assertIsOff().performClick()
        toggle(R.string.set_birthday_calino).assertIsOn()
        assertEquals(0, requests)
        toggle(R.string.set_birthday_android).assertIsOff().performClick()
        compose.onNodeWithText(app.getString(R.string.set_birthday_denied)).assertExists()
        toggle(R.string.set_birthday_android).assertIsOff()
        assertEquals(0, provider.reads)
        granted = true
        toggle(R.string.set_birthday_android).performClick()
        toggle(R.string.set_birthday_android).assertIsOn()
        toggle(R.string.set_birthday_notify).assertIsOff().performClick()
        toggle(R.string.set_birthday_notify).assertIsOn()
        compose.runOnIdle { source.set(source.settings.value.copy(time = LocalTime.of(8, 15))) }
        assertEquals(495, prefs.getInt("minute", -1))
        toggle(R.string.set_birthday_android).performClick()
        toggle(R.string.set_birthday_android).assertIsOff()
        toggle(R.string.set_birthday_calino).performClick()
        assertEquals(2, requests)
        assertFalse(source.settings.value.notify)
        assertTrue(snapshot.events.isEmpty())
    }

    @Test fun birthdayRemindersExposePermissionRequestAndSettingsAfterDenial() {
        source.set(BirthdaySettings(calino = true))
        var requests = 0
        var opened = 0
        compose.setContent {
            val settings by source.settings.collectAsState()
            var requestable by remember { mutableStateOf(true) }
            var allowed by remember { mutableStateOf(false) }
            val permission = NotificationPermissionState(allowed, requestable,
                request = { requests++; requestable = false },
                openSystemSettings = { opened++; allowed = true })
            CalinoTheme {
                CompositionLocalProvider(LocalNotificationPermission provides permission) {
                    BirthdaysCard(settings, false, source::set) {}
                }
            }
        }
        val off = app.getString(R.string.set_notifications_are_off)
        compose.onNodeWithText(off).assertDoesNotExist()
        compose.onNode(
            isToggleable() and hasAnyAncestor(hasContentDescription(app.getString(R.string.set_birthday_notify))),
            useUnmergedTree = true,
        ).performClick()
        compose.onNodeWithText(off).assertExists()
        compose.onNodeWithText(app.getString(R.string.set_allow)).performClick()
        assertEquals(1, requests)
        compose.onNodeWithText(app.getString(R.string.set_settings)).performClick()
        assertEquals(1, opened)
        compose.onNodeWithText(off).assertDoesNotExist()
    }

    private inner class SyntheticContacts : ContentProvider() {
        @Volatile var reads = 0
        @Volatile var calendarReads = 0
        @Volatile var idReads = 0
        @Volatile var name = "Synthetic"
        @Volatile var deleted = false
        @Volatile var denied = false
        @Volatile var unavailable = false
        @Volatile var block = false
        val started = CountDownLatch(1)
        val release = CountDownLatch(1)
        val finished = CountDownLatch(1)

        override fun onCreate() = true
        override fun getType(uri: Uri): String? = null
        override fun insert(uri: Uri, values: ContentValues?): Uri = error("No writes")
        override fun update(uri: Uri, values: ContentValues?, where: String?, args: Array<out String>?): Int =
            error("No writes")
        override fun delete(uri: Uri, where: String?, args: Array<out String>?): Int = error("No writes")

        override fun query(
            uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?,
            sortOrder: String?,
        ): MatrixCursor {
            val columns = requireNotNull(projection).toList()
            val cursor = MatrixCursor(columns.toTypedArray())
            if (uri.authority == CalendarContract.AUTHORITY) {
                when {
                    uri == CalendarContract.Calendars.CONTENT_URI -> {
                        calendarReads++
                        cursor.addRow(listOf(42, "Test", "synthetic", "Imported", 1, 200, "Test"))
                    }
                    uri.toString().startsWith(CalendarContract.Instances.CONTENT_URI.toString()) -> {
                        val begin = today.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
                        cursor.addRow(listOf(15, begin, begin + 86_400_000, 42, "Meeting", null, null, 1, 0, null, 1))
                    }
                    uri == CalendarContract.Reminders.CONTENT_URI -> cursor.addRow(listOf(15))
                }
                return cursor
            }
            if (uri == RawContacts.CONTENT_URI) {
                idReads++
                assertEquals(listOf(RawContacts._ID, RawContacts.SOURCE_ID), columns)
                assertEquals(setOf("10", "11", "12"), selectionArgs!!.toSet())
                return cursor
            }
            assertEquals(Data.CONTENT_URI, uri)
            assertEquals("${Data.MIMETYPE} = ? AND ${Event.TYPE} = ?", selection)
            assertEquals(listOf(Event.CONTENT_ITEM_TYPE, Event.TYPE_BIRTHDAY.toString()), selectionArgs!!.toList())
            assertEquals(listOf(Data.CONTACT_ID, Data.DISPLAY_NAME_PRIMARY, Event.START_DATE) +
                if (columns.size == 4) listOf(Data.RAW_CONTACT_ID) else emptyList(), columns)
            reads++
            started.countDown()
            if (block) check(release.await(5, TimeUnit.SECONDS))
            if (denied) throw SecurityException()
            if (unavailable) throw IllegalStateException()
            if (!deleted) {
                fun row(id: Long, date: String, raw: Long) =
                    cursor.addRow(listOf(id, name, date, raw).take(columns.size))
                row(1, today.toString(), 10)
                row(1, "--" + today.toString().substring(5), 11)
                row(2, "--" + today.toString().substring(5), 12)
                row(3, "not a date", 13)
            }
            finished.countDown()
            return cursor
        }
    }
}
