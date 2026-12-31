package calino.malinov.ski.notify

import calino.malinov.ski.data.model.BirthdayCalendarId
import calino.malinov.ski.data.model.BirthdaySettings
import calino.malinov.ski.data.repository.CalinoSnapshot
import calino.malinov.ski.data.repository.forBirthdayDisplay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

val ReminderFiring.isBirthday get() = recordId == BirthdayCalendarId && key.startsWith("birthdays:")

private data class BirthdayRow(val date: LocalDate, val title: String, val android: Boolean)

/** Manual rows already carrying an alarm were excluded when merging the view.
 * A read-only manual event can also have an alarm stored only on this phone. */
private fun CalinoSnapshot.birthdayRows(localAlarms: Set<String>): Sequence<BirthdayRow> = sequence {
    val view = birthdays ?: return@sequence
    for (event in events) {
        if (event.calendarId != BirthdayCalendarId) continue
        val date = event.date ?: continue
        yield(BirthdayRow(date, event.title, event.id in view.androidEventIds))
    }
    for (row in view.manual) {
        val local = row.events.any { event ->
            localReminderKey(event) in localAlarms && calendars.any { it.id == event.calendarId && it.readOnly }
        }
        if (!local) yield(BirthdayRow(row.date, row.title, android = false))
    }
}

private const val NameSeparator = " · "
private const val NameLimit = 4

private fun CalinoSnapshot.digestRows(day: LocalDate, localAlarms: Set<String>) =
    birthdayRows(localAlarms).filter { it.date == day && (!it.android || birthdays?.androidPending == false) }
        .sortedBy { it.title }.toList()

/**
 * One daily digest. The durable plan needs dates only, never contact identifiers,
 * names or birth years. Keep upcoming dates even beyond the normal horizon:
 * a device-only user may go months between reminders without a single DAV sync.
 */
fun birthdayFirings(
    snapshot: CalinoSnapshot,
    settings: BirthdaySettings,
    now: Instant,
    zone: ZoneId,
    previous: List<ReminderFiring> = emptyList(),
    localAlarms: Set<String> = emptySet(),
): List<ReminderFiring> {
    if (!settings.enabled || !settings.notify || !settings.visible) return emptyList()
    val calendar = snapshot.calendars.firstOrNull {
        it.id == BirthdayCalendarId && it.visible && it.notifyReminders
    } ?: return emptyList()
    val today = now.atZone(zone).toLocalDate()
    // Until the first provider answer, absence from the view proves nothing.
    // Keep the generic dates even when the DAV half is already available.
    val pending = previous.filter { it.isBirthday }
    val loadingDates = if (snapshot.birthdays?.androidPending == true) pending.mapNotNull { it.displayDate } else emptyList()
    return (snapshot.birthdayRows(localAlarms).map { it.date } + loadingDates)
        .filter { it >= today }.distinct().sorted()
        .mapNotNull { date ->
            val at = date.atTime(settings.time).atZone(zone).toInstant()
            val key = "birthdays:${date.toEpochDay()}:${settings.time}"
            // Preserve a due slot during a cold restore or a sync racing an alarm.
            if (at <= now && pending.none { it.key == key }) return@mapNotNull null
            ReminderFiring(
                key = key, kind = ReminderKind.Event, recordId = BirthdayCalendarId,
                title = calendar.name, subtitle = date.toString(), occurrenceDay = date.toEpochDay(),
                displayDate = date, displayAllDay = true, displayTime = settings.time,
                anchor = at, at = at, minutesBefore = 0,
            )
        }.take(3).toList()
}

/** Resolve a due digest from current data. No names go back to the schedule store. */
internal fun birthdayNotification(
    firing: ReminderFiring,
    snapshot: CalinoSnapshot,
    settings: BirthdaySettings,
    contactsPermitted: Boolean,
    eventRemindersEnabled: Boolean,
    now: Instant,
    zone: ZoneId,
    localAlarms: Set<String> = emptySet(),
    enabledBooks: Set<Pair<String, String>>? = null,
): PostedBirthday? {
    if (!firing.isBirthday || !eventRemindersEnabled) return null
    if (snapshot.birthdays?.settings != settings) return null
    if (firing.at > now || firing.displayDate != now.atZone(zone).toLocalDate()) return null
    val checked = snapshot.forBirthdayDisplay(settings, contactsPermitted, enabledBooks)
    val current = birthdayFirings(checked, settings, now, zone, listOf(firing), localAlarms)
    if (current.none { it.key == firing.key && it.at == firing.at }) return null
    val rows = checked.digestRows(firing.displayDate, localAlarms)
    if (rows.isEmpty()) return null
    return PostedBirthday(
        firing.at,
        rows.joinToString(NameSeparator, limit = NameLimit) { it.title },
        rows.take(NameLimit).map { it.android },
    )
}

/** Read from our own active notification only. Never persisted in the schedule. */
data class PostedBirthday(val at: Instant, val title: String, val androidNames: List<Boolean> = emptyList())

interface BirthdayNotifications {
    fun postedBirthday(): PostedBirthday?
    fun cancelBirthdays()
    fun postBirthday(firing: ReminderFiring, digest: PostedBirthday): Boolean
}

internal fun PostedBirthday.stillCurrent(
    snapshot: CalinoSnapshot,
    settings: BirthdaySettings,
    now: Instant,
    zone: ZoneId,
    localAlarms: Set<String>,
    contactsPermitted: Boolean,
): Boolean {
    val view = snapshot.birthdays ?: return false
    val day = now.atZone(zone).toLocalDate()
    if (!settings.enabled || !settings.visible || !settings.notify ||
        at != day.atTime(settings.time).atZone(zone).toInstant()
    ) return false
    if (view.settings != settings) return false
    // A cold Android read says nothing about a Calino removal. Only defer
    // checking names known to be from Android, even after process death.
    val remaining = snapshot.digestRows(day, localAlarms).toMutableList()
    val shown = title.removeSuffix("${NameSeparator}...").split(NameSeparator)
    return shown.withIndex().all { (index, name) ->
        val android = androidNames.getOrNull(index) ?: !settings.calino
        when {
            android && (!settings.android || !contactsPermitted) -> false
            android && view.androidPending -> true
            else -> remaining.remove(BirthdayRow(day, name, android))
        }
    }
}
