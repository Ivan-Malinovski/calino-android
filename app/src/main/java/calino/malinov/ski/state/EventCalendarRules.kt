package calino.malinov.ski.state

import calino.malinov.ski.data.model.RecurrenceEditScope
import calino.malinov.ski.data.repository.CalinoCalendar
import calino.malinov.ski.data.repository.accepts
import calino.malinov.ski.platform.AndroidCalendarId

/**
 * Which calendars the event editor offers.
 *
 * One rule for the Calendar row, the default a new event is filed in and the
 * "nothing to file it in" state, so they cannot disagree. A calendar is offered
 * only when a Save into it can succeed: writable, accepting events, and not a
 * sample calendar the person turned off. [currentCalendarId] is the calendar a
 * saved event already lives in; it stays in the list so the row can name it,
 * even when it is no longer an eligible destination.
 *
 * Device-calendar (imported) events keep their own calendar as the only
 * choice, because moving between them and CalDAV is deliberately unsupported.
 * An event from any other calendar is never offered an imported one for the
 * same reason.
 */
fun eventDestinationCalendars(
    calendars: List<CalinoCalendar>,
    currentCalendarId: String?,
    hiddenSampleCalendarIds: Set<String> = emptySet(),
): List<CalinoCalendar> {
    if (currentCalendarId != null && AndroidCalendarId.isImported(currentCalendarId)) {
        return calendars.filter { it.id == currentCalendarId }
    }
    return calendars.filter { calendar ->
        calendar.id == currentCalendarId || (
            !calendar.readOnly &&
                calendar.accepts("VEVENT") &&
                calendar.id !in hiddenSampleCalendarIds &&
                (currentCalendarId == null || !AndroidCalendarId.isImported(calendar.id))
            )
    }
}

/**
 * The calendar a new event is filed in until the person chooses another: the
 * draft's own choice if it is still on offer, otherwise the first one on offer,
 * otherwise null when there is nowhere to file it.
 */
fun defaultEventCalendarId(offered: List<CalinoCalendar>, preferredId: String?): String? =
    offered.firstOrNull { it.id == preferredId }?.id ?: offered.firstOrNull()?.id

/**
 * Whether choosing [chosenCalendarId] for an event that lives in
 * [originalCalendarId] relocates the whole series. A move carries the complete
 * server resource, master and exceptions together, so for a repeating event it
 * is only honest as an entire-series edit.
 */
fun calendarChangeMovesSeries(originalCalendarId: String, chosenCalendarId: String, repeats: Boolean): Boolean =
    repeats && originalCalendarId != chosenCalendarId

/** The scope a repeating event's draft takes once its calendar changes (or reverts). */
fun scopeAfterCalendarChange(
    startingScope: RecurrenceEditScope,
    currentScope: RecurrenceEditScope,
    movesSeries: Boolean,
): RecurrenceEditScope = when {
    movesSeries -> RecurrenceEditScope.All
    else -> startingScope.takeIf { currentScope == RecurrenceEditScope.All } ?: currentScope
}
