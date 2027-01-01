package calino.malinov.ski.data.repository

import androidx.compose.runtime.mutableStateOf
import calino.malinov.ski.data.model.EventAttachment
import calino.malinov.ski.data.model.Attendee
import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.data.model.Contact
import calino.malinov.ski.data.model.ContactAddressBook
import calino.malinov.ski.data.model.ContactEmail
import calino.malinov.ski.data.model.ContactPhone
import calino.malinov.ski.data.model.ContactPhoneType
import calino.malinov.ski.data.model.ContactType
import calino.malinov.ski.data.model.NewContact
import calino.malinov.ski.data.model.JournalEntry
import calino.malinov.ski.data.model.NewEvent
import calino.malinov.ski.data.model.NewJournal
import calino.malinov.ski.data.model.NewTask
import calino.malinov.ski.data.model.RecurrenceEditScope
import calino.malinov.ski.data.model.RecurrenceRules
import calino.malinov.ski.data.model.placementDate
import calino.malinov.ski.data.model.occursOn
import calino.malinov.ski.data.model.upcomingOccurrences
import calino.malinov.ski.state.withNewSubtaskOrder
import java.io.Closeable
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

/** A writable calendar the editor can file a record under. */
data class CalinoCalendar(
    val id: String,
    val name: String,
    val color: Long,
    /**
     * True when the server grants no write privilege on the collection, or when
     * it is a subscription. Surfaced so the editor can decline before a PUT is
     * attempted rather than after it is refused. Fixtures are always writable.
     */
    val readOnly: Boolean = false,
    /**
     * The component kinds the collection accepts, upper-case (`VEVENT`,
     * `VTODO`, `VJOURNAL`). Empty means the server did not say, which RFC 4791
     * defines as "all of them". Writing a VTODO into a VEVENT-only collection is
     * a 403 on some servers and silent data loss on others.
     */
    val components: Set<String> = emptySet(),
    /** Display visibility is independent from whether the collection is synced. */
    val visible: Boolean = true,
    /** Whether VTODOs from this collection appear on calendar views. */
    val showTasksInViews: Boolean = true,
    /**
     * Whether this collection's VALARMs may fire. Writable CalDAV defaults
     * to true. Webcal subscriptions default to false: an overlay is for
     * seeing events, not being paged by the publisher's alarms.
     */
    val notifyReminders: Boolean = true,
    /**
     * Whether the editor may embed a picked file as an inline attachment. A JMAP
     * account has no blob transport here yet, so its calendars say no and links
     * stay the only way to attach something.
     */
    val inlineAttachments: Boolean = true,
    /**
     * False when the account's server does not advertise invitation
     * scheduling (CalDAV `calendar-auto-schedule`, or a JMAP account that may
     * not send scheduling messages). Calino never mails invitations itself, so
     * attendees on such a calendar may not hear about the event; the editor
     * says so. "Not advertised" is not "unsupported", hence the hedged wording.
     */
    val invitationsDelivered: Boolean = true,
)

/**
 * The ids whose records a calendar surface may show.
 *
 * Written out identically in four places before this existed -- the calendar
 * root, the agenda, the reminder planner and the widget -- and the two that are
 * off by a rule are exactly the kind of divergence that makes a reminder fire
 * for something the grid does not draw. The Compose call sites additionally
 * subtract the fixture-only in-memory hidden sets, which are not durable and so
 * cannot be part of a rule a receiver or a widget also has to apply.
 */
fun visibleCalendarIds(calendars: List<CalinoCalendar>): Set<String> =
    calendars.asSequence().filter { it.visible }.map { it.id }.toSet()

/** Visible calendars whose alarms the user has opted to hear. */
fun reminderCalendarIds(calendars: List<CalinoCalendar>): Set<String> =
    calendars.asSequence().filter { it.visible && it.notifyReminders }.map { it.id }.toSet()

/** As [visibleCalendarIds], further restricted to collections that show tasks. */
fun taskCalendarIds(calendars: List<CalinoCalendar>): Set<String> =
    calendars.asSequence().filter { it.visible && it.showTasksInViews }.map { it.id }.toSet()

/** Whether this collection will accept a component of [component]. */
fun CalinoCalendar.accepts(component: String): Boolean =
    components.isEmpty() || component.uppercase() in components

/**
 * How current the snapshot is.
 *
 * The fixture repository is always [Idle]: it has nothing to load and nothing
 * that can fail. Only the CalDAV-backed repository moves through the other
 * states, so every existing consumer can ignore this field.
 */
sealed interface SyncState {
    data object Idle : SyncState
    /**
     * A read is in flight. [cachedAt] is when the copy currently on screen was
     * read from the server, or null when there is nothing to show yet -- the
     * difference between "refreshing" and "blank until this returns".
     */
    data class Loading(val cachedAt: java.time.Instant? = null) : SyncState
    /**
     * [warnings] name what could not be read, in words a person can act on.
     * A read that is short of the whole calendar must say which part is
     * missing -- reporting it as complete is the worse failure.
     */
    data class Ready(
        val fetchedAt: java.time.Instant,
        val warnings: List<String> = emptyList(),
    ) : SyncState {
        val partial: Boolean get() = warnings.isNotEmpty()
    }
    data class Failed(val message: String, val hadPreviousData: Boolean = false) : SyncState
}

data class CalinoSnapshot(
    val events: List<CalEvent>,
    val tasks: List<CalTask>,
    val journals: List<JournalEntry>,
    val contacts: List<Contact> = emptyList(),
    val addressBooks: List<ContactAddressBook> = emptyList(),
    val revision: Long = 0,
    val calendars: List<CalinoCalendar> = FixtureCalendars,
    val categories: List<String> = FixtureCategories,
    val sync: SyncState = SyncState.Idle,
    /** Per-record state for writes that are waiting for, or failed against, DAV. */
    val writeStatus: Map<String, RecordWriteStatus> = emptyMap(),
    /** In-memory only. Display deduplication and reminder eligibility differ. */
    val birthdays: BirthdayOccurrences? = null,
)

enum class RecordWriteState { Pending, Failed }

data class RecordWriteStatus(
    val state: RecordWriteState,
    val reason: String? = null,
)

/** The fixture calendar set. Settings and the editor read the same list. */
val FixtureCalendars: List<CalinoCalendar> = listOf(
    CalinoCalendar("personal", "Personal", 0xFFC2697F),
    CalinoCalendar("work", "Work", 0xFF5B7FB5),
    CalinoCalendar("travel", "Travel", 0xFFBF944E),
)

val FixtureCategories: List<String> = listOf("Work", "Personal", "Travel", "Admin", "Health", "Friends", "Sports")

interface CalinoRepository {
    fun snapshot(): CalinoSnapshot
    fun events(): List<CalEvent> = snapshot().events
    fun tasks(): List<CalTask> = snapshot().tasks
    fun journals(): List<JournalEntry> = snapshot().journals
    fun contacts(): List<Contact> = snapshot().contacts
    fun observe(listener: (CalinoSnapshot) -> Unit): Closeable
    suspend fun addEvent(input: NewEvent): WriteResult<CalEvent>
    suspend fun updateEvent(id: String, input: NewEvent): WriteResult<CalEvent>
    suspend fun respondToEvent(
        id: String,
        status: String,
        scope: RecurrenceEditScope = RecurrenceEditScope.All,
    ): WriteResult<CalEvent> = WriteResult.Rejected(WriteRejectionCode.INVITATIONS_REQUIRE_SCHEDULING_CALENDAR)
    /**
     * [occurrenceDate] is the occurrence the person was actually looking at,
     * and it is what makes [RecurrenceEditScope.This] and
     * [RecurrenceEditScope.Future] answerable at all: a fixture-backed series
     * is one record drawn on many days, so the id alone names the whole
     * series and nothing narrower. Null falls back to the series anchor.
     */
    suspend fun deleteEvent(
        id: String,
        scope: RecurrenceEditScope = RecurrenceEditScope.All,
        occurrenceDate: LocalDate? = null,
    ): WriteResult<UndoableChange?>
    suspend fun addTask(input: NewTask): WriteResult<CalTask>
    suspend fun updateTask(id: String, input: NewTask, done: Boolean): WriteResult<CalTask>
    suspend fun deleteTask(id: String, scope: RecurrenceEditScope = RecurrenceEditScope.All): WriteResult<UndoableChange?>
    suspend fun addJournal(input: NewJournal): WriteResult<JournalEntry>
    suspend fun updateJournal(id: String, input: NewJournal): WriteResult<JournalEntry>
    suspend fun deleteJournal(id: String): WriteResult<UndoableChange?>
    suspend fun addContact(input: NewContact): WriteResult<Contact>
    suspend fun updateContact(id: String, input: NewContact): WriteResult<Contact>
    suspend fun deleteContact(id: String): WriteResult<UndoableChange?>
    /** Contact-derived reminder events intentionally remain local-only in v1. */
    fun addLocalEvent(input: NewEvent): CalEvent
    /** Bytes of an inline `ATTACH`, decoded from the stored resource; null when there are none. */
    fun inlineAttachment(event: CalEvent, attachment: EventAttachment): ByteArray? = null
    suspend fun setTaskDone(id: String, done: Boolean): WriteResult<UndoableChange>
    suspend fun rescheduleTask(id: String, due: LocalDate?): WriteResult<UndoableChange>
    suspend fun undo(change: UndoableChange): WriteResult<Unit>
}

/** Outcome of a repository mutation; the live DAV repository may return [Queued]. */
sealed interface WriteResult<out T> {
    data class Applied<T>(val record: T) : WriteResult<T>
    data class Queued<T>(val record: T) : WriteResult<T>
    data class Rejected(
        val reason: String,
        val presentationCode: WriteRejectionCode? = null,
    ) : WriteResult<Nothing> {
        constructor(code: WriteRejectionCode) : this(code.englishFallback, code)
    }
}

enum class ChangeKind { Task, Deleted }

sealed interface ChangeValue {
    data class Task(val value: CalTask) : ChangeValue
    data object Missing : ChangeValue

    /** A deleted record held in the on-device trash (CalDAV); [entryId] names the trash entry. */
    data class Trashed(val entryId: String, val title: String) : ChangeValue

    /** Fixture-only: the rows a delete removed, kept in memory so Undo can put them back. */
    data class Removed(
        val title: String,
        val events: List<CalEvent> = emptyList(),
        val tasks: List<CalTask> = emptyList(),
        val journals: List<JournalEntry> = emptyList(),
        val contacts: List<Contact> = emptyList(),
    ) : ChangeValue
}

/** The title shown in "Deleted <title>", or null when this is not a delete. */
internal val UndoableChange.deletedTitle: String?
    get() = when (val value = before) {
        is ChangeValue.Trashed -> value.title
        is ChangeValue.Removed -> value.title
        else -> null
    }

internal fun deletedChange(id: String, before: ChangeValue, title: String) = UndoableChange(
    description = "Deleted $title",
    kind = ChangeKind.Deleted,
    id = id,
    before = before,
    after = ChangeValue.Missing,
)

/** A one-step reversible local mutation, intentionally not a production history model. */
data class UndoableChange internal constructor(
    val description: String,
    internal val kind: ChangeKind,
    internal val id: String,
    internal val before: ChangeValue,
    internal val after: ChangeValue,
)

/** Fixture-only local repository. It has no CalDAV, accounts, or network path. */
class FixtureRepository(
    /**
     * The Monday the sample data is laid out around. Every sample date is the
     * frozen May 2026 layout moved by whole weeks, so weekdays (and every
     * weekly rule) stay as authored. The default is the frozen date the tests
     * assert against; the app passes the current week.
     */
    private val anchor: LocalDate = FixtureDate,
    /**
     * Start without the sample records: the calendar a person gets when they
     * chose, on first run, not to see sample events. Everything else about
     * sample mode (local edits, trash, the notice) works as before.
     */
    startEmpty: Boolean = false,
    private val includePreviewSamples: Boolean = false,
) : CalinoRepository {
    companion object {
        /** A fixture series is expanded this far ahead of its first day, in years. */
        private const val TaskSeriesSpan = 1L
        private const val MaxTaskSeriesRows = 400

        /** The frozen anchor: Monday 2026-05-18, the layout the sample was authored on. */
        val FixtureDate: LocalDate = LocalDate.of(2026, 5, 18)
    }

    private val state = mutableStateOf(
        if (startEmpty) {
            CalinoSnapshot(events = emptyList(), tasks = emptyList(), journals = emptyList(), addressBooks = FixtureAddressBooks)
        } else {
            CalinoSnapshot(
                events = fixtureEvents(anchor),
                tasks = sampleTasks(),
                journals = sampleJournals(),
                contacts = sampleContacts(),
                addressBooks = FixtureAddressBooks,
            )
        },
    )
    private val listeners = CopyOnWriteArrayList<(CalinoSnapshot) -> Unit>()

    /** Sample mode's Recently deleted: what each delete removed, in memory only, oldest first. */
    private class FixtureTrashed(val entry: TrashEntry, val change: UndoableChange)
    private val trash = ArrayList<FixtureTrashed>()
    private var nextEventId = 1
    private var nextTaskId = 1
    private var nextJournalId = 1
    private var nextContactId = 1

    override fun snapshot(): CalinoSnapshot = state.value

    override fun observe(listener: (CalinoSnapshot) -> Unit): Closeable {
        listeners += listener
        listener(snapshot())
        return Closeable { listeners.remove(listener) }
    }

    override suspend fun addEvent(input: NewEvent): WriteResult<CalEvent> {
        val event = eventFromInput("local-event-${nextEventId++}", input)
        update { it.copy(events = it.events + event) }
        return WriteResult.Applied(event)
    }

    override suspend fun updateEvent(id: String, input: NewEvent): WriteResult<CalEvent> {
        val existing = snapshot().events.firstOrNull { it.id == id } ?: error("Unknown fixture event: $id")
        if (existing.recurrence != null && input.recurrenceScope == RecurrenceEditScope.This) {
            val occurrence = input.recurrenceDate ?: input.date
            if (!existing.occursOn(occurrence)) return WriteResult.Rejected(WriteRejectionCode.OCCURRENCE_NO_LONGER_IN_SERIES)
            val detached = eventFromInput("local-event-${nextEventId++}", input.copy(recurrence = null))
                .copy(conferenceUrl = existing.conferenceUrl)
                .let { if (input.attachments == null) it.copy(attachments = existing.attachments) else it }
            val remaining = existing.withoutOccurrence(occurrence)
            update { current ->
                current.copy(events = current.events.mapNotNull { event ->
                    if (event.id == id) remaining else event
                } + detached)
            }
            return WriteResult.Applied(detached)
        }
        if (existing.recurrence != null && input.recurrenceScope == RecurrenceEditScope.Future) {
            return WriteResult.Rejected(WriteRejectionCode.FUTURE_FIXTURE_OCCURRENCES_UNSUPPORTED)
        }
        val event = eventFromInput(id, input)
            .copy(conferenceUrl = existing.conferenceUrl)
            .let { if (input.attachments == null) it.copy(attachments = existing.attachments) else it }
        update { current ->
            current.copy(events = current.events.map { if (it.id == id) event else it })
        }
        return WriteResult.Applied(event)
    }

    override suspend fun deleteEvent(
        id: String,
        scope: RecurrenceEditScope,
        occurrenceDate: LocalDate?,
    ): WriteResult<UndoableChange?> {
        val current = snapshot().events.firstOrNull { it.id == id } ?: return WriteResult.Applied(null)
        val rewritten = when {
            // A one-off has no narrower reading of "delete this", and neither
            // does a series the caller asked to remove entirely.
            current.recurrence == null || scope == RecurrenceEditScope.All -> null
            scope == RecurrenceEditScope.This -> current.withoutOccurrence(occurrenceDate)
            else -> current.endedBefore(occurrenceDate)
        }
        update { snapshot ->
            snapshot.copy(
                events = if (rewritten == null) {
                    snapshot.events.filterNot { it.id == id }
                } else {
                    snapshot.events.map { if (it.id == id) rewritten else it }
                },
            )
        }
        // The original row is what Undo puts back, whichever scope removed
        // part of it; restoring replaces whatever the delete left behind.
        return WriteResult.Applied(trashed(deletedChange(id, ChangeValue.Removed(current.title, events = listOf(current)), current.title)))
    }

    private fun eventFromInput(id: String, input: NewEvent): CalEvent = CalEvent(
            id = id,
            title = input.title,
            color = input.color,
            start = if (input.allDay) null else input.startTime?.let { input.date.atTime(it) },
            durationMinutes = if (input.allDay) null else input.durationMinutes ?: 60,
            allDay = input.allDay,
            recurrence = input.recurrence,
            location = input.location,
            notes = input.notes,
            attendees = input.attendees,
            calendarId = input.calendarId,
            date = if (input.allDay) input.date else null,
            endDate = if (input.allDay) input.endDate else null,
            availability = input.availability,
            categories = input.categories,
            reminders = input.reminders,
            travelTimeMinutes = input.travelTimeMinutes,
            attachments = input.attachments.orEmpty(),
            attachmentsEdited = input.attachments != null,
            attachmentsRemoved = if (input.attachments != null) input.removedAttachments else emptyList(),
            attachmentsAdded = if (input.attachments != null) input.addedAttachments else emptyList(),
            zoneId = input.zoneId,
            endZoneId = input.endZoneId,
            relatedTo = input.relatedTo,
            url = input.url,
            uid = input.uid,
        )

    override suspend fun addTask(input: NewTask): WriteResult<CalTask> {
        val ordered = input.withNewSubtaskOrder(tasks())
        recurringTaskValidationCode(ordered, tasks())?.let { return WriteResult.Rejected(it) }
        val id = "local-task-${nextTaskId++}"
        val anchor = ordered.due
        if (ordered.recurrence != null && anchor != null) {
            val rows = expandedTaskSeries(id, ordered, anchor, emptyMap(), anchor, done = false)
            update { it.copy(tasks = it.tasks + rows) }
            return WriteResult.Applied(rows.first())
        }
        val task = taskFromInput(id, ordered, done = false)
        update { it.copy(tasks = it.tasks + task) }
        return WriteResult.Applied(task)
    }

    private val cancelledSeries = mutableMapOf<String, List<CalTask>>()

    override suspend fun updateTask(id: String, input: NewTask, done: Boolean): WriteResult<CalTask> {
        recurringTaskValidationCode(input, tasks(), id)?.let { return WriteResult.Rejected(it) }
        val existing = task(id)
        val seriesId = existing.uid ?: existing.id.substringBefore('@')
        if (existing.cancelled && input.status != "CANCELLED") {
            cancelledSeries.remove(id)?.let { previous ->
                update { state -> state.copy(tasks = state.tasks.filterNot { it.id == id } + previous) }
                return WriteResult.Applied(previous.first())
            }
        }
        if (input.status == "CANCELLED" && input.recurrenceScope == RecurrenceEditScope.All &&
            (existing.recurrenceDate != null || existing.recurrenceId != null)) {
            val rows = tasks().filter { (it.uid ?: it.id.substringBefore('@')) == seriesId }
            cancelledSeries[seriesId] = rows
            val master = rows.first().copy(id = seriesId, uid = seriesId, recurrenceId = null, recurrenceDate = null,
                recurrenceScope = RecurrenceEditScope.All, status = "CANCELLED", done = false, completedAt = null, percentComplete = 0)
            update { state -> state.copy(tasks = state.tasks - rows.toSet() + master) }
            return WriteResult.Applied(master)
        }
        if (input.recurrence != null && input.recurrenceChanged && input.parentTaskId == null) {
            // Connected mode expands a changed rule into one record per
            // occurrence, so the fixture must too, or the series shows once.
            val uid = existing.uid ?: existing.id.substringBefore('@')
            val previous = tasks().filter {
                it.id == uid || (it.id.substringBefore('@') == uid && it.recurrenceDate != null)
            }
            val anchor = previous.mapNotNull { it.recurrenceDate }.minOrNull() ?: input.due ?: existing.due
            if (anchor != null) {
                val target = input.recurrenceDate ?: input.due ?: anchor
                val doneByDate = previous.mapNotNull { row -> (row.recurrenceDate ?: row.due)?.let { it to row.done } }.toMap()
                val rows = expandedTaskSeries(uid, input, anchor, doneByDate, target, done)
                val replaced = previous.map { it.id }.toSet().ifEmpty { setOf(id) }
                update { current -> current.copy(tasks = current.tasks.filterNot { it.id in replaced } + rows) }
                return WriteResult.Applied(rows.firstOrNull { it.due == target } ?: rows.first())
            }
        }
        val updated = taskFromInput(id, input, done).copy(uid = existing.uid)
        replaceTask(updated)
        return WriteResult.Applied(updated)
    }

    /**
     * One row per occurrence across [TaskSeriesSpan], the way connected mode
     * hands out a CalDAV series. [target] is the occurrence being edited, which
     * takes [input] and [done] as given; the others keep the completion they
     * had on the same date.
     */
    private fun expandedTaskSeries(
        uid: String,
        input: NewTask,
        anchor: LocalDate,
        doneByDate: Map<LocalDate, Boolean>,
        target: LocalDate,
        done: Boolean,
    ): List<CalTask> {
        val rule = input.recurrence.orEmpty()
        val dates = RecurrenceRules
            .nextOccurrences(rule, anchor.atStartOfDay(), true, anchor.minusDays(1), MaxTaskSeriesRows)
            .takeWhile { !it.isAfter(anchor.plusYears(TaskSeriesSpan)) }
            .ifEmpty { listOf(anchor) }
        val neutral = input.copy(percentComplete = 0, status = null, completedAt = null)
        return dates.map { date ->
            val isTarget = date == target
            val base = taskFromInput(
                "$uid@$date", if (isTarget) input else neutral,
                done = if (isTarget) done else doneByDate[date] == true,
            )
            base.copy(
                due = date,
                startDate = input.startDate?.plusDays(ChronoUnit.DAYS.between(anchor, date)),
                uid = uid,
                recurrenceDate = date,
                recurrenceId = null,
                recurrenceScope = RecurrenceEditScope.This,
                recurrenceChanged = false,
            )
        }
    }

    override suspend fun deleteTask(id: String, scope: RecurrenceEditScope): WriteResult<UndoableChange?> {
        val target = snapshot().tasks.firstOrNull { it.id == id } ?: return WriteResult.Applied(null)
        // A fixture series is one row per occurrence, so a scope is a filter
        // over the rows that share this one's series.
        val series = target.recurrenceDate?.let { target.id.substringBefore('@') }
        val removed: (CalTask) -> Boolean = { task ->
            when {
                series == null || task.id.substringBefore('@') != series -> task.id == id
                scope == RecurrenceEditScope.All -> true
                scope == RecurrenceEditScope.Future -> task.recurrenceDate?.isBefore(target.recurrenceDate) == false
                else -> task.id == id
            }
        }
        val gone = snapshot().tasks.filter(removed)
        update { current -> current.copy(tasks = current.tasks.filterNot(removed)) }
        return WriteResult.Applied(trashed(deletedChange(id, ChangeValue.Removed(target.title, tasks = gone), target.title)))
    }

    private fun taskFromInput(id: String, input: NewTask, done: Boolean): CalTask = CalTask(
        id = id,
        title = input.title,
        color = input.color,
        due = input.due,
        done = done || input.percentComplete >= 100 || input.status.equals("COMPLETED", ignoreCase = true),
        priority = input.priority,
        percentComplete = if (done || input.percentComplete >= 100 || input.status.equals("COMPLETED", ignoreCase = true)) 100 else input.percentComplete.coerceIn(0, 99),
        status = if (done || input.percentComplete >= 100 || input.status.equals("COMPLETED", ignoreCase = true)) "COMPLETED" else input.status ?: if (input.percentComplete > 0) "IN-PROCESS" else "NEEDS-ACTION",
        completedAt = if (done || input.percentComplete >= 100 || input.status.equals("COMPLETED", ignoreCase = true)) input.completedAt ?: java.time.Instant.now() else null,
        category = input.category,
        dueTime = input.dueTime,
        startDate = input.startDate,
        startTime = input.startTime,
        notes = input.notes,
        reminder = input.reminder,
        calendarId = input.calendarId,
        parentTaskId = input.parentTaskId,
        sortOrder = input.sortOrder,
        recurrence = input.recurrence,
        recurrenceId = input.recurrenceId,
        recurrenceDate = input.recurrenceDate,
        sequence = input.sequence,
        recurrenceChanged = input.recurrenceChanged,
        recurrenceScope = input.recurrenceScope,
    )

    override suspend fun addJournal(input: NewJournal): WriteResult<JournalEntry> {
        val journal = JournalEntry(
            id = "local-journal-${nextJournalId++}",
            date = input.date,
            title = input.title,
            body = input.body,
            categories = input.categories.map(String::trim).filter(String::isNotEmpty).distinct(),
        )
        update { it.copy(journals = it.journals + journal) }
        return WriteResult.Applied(journal)
    }

    override suspend fun updateJournal(id: String, input: NewJournal): WriteResult<JournalEntry> {
        snapshot().journals.firstOrNull { it.id == id } ?: error("Unknown fixture journal: $id")
        val journal = JournalEntry(
            id = id,
            date = input.date,
            title = input.title,
            body = input.body,
            categories = input.categories.map(String::trim).filter(String::isNotEmpty).distinct(),
        )
        update { current -> current.copy(journals = current.journals.map { if (it.id == id) journal else it }) }
        return WriteResult.Applied(journal)
    }

    override suspend fun deleteJournal(id: String): WriteResult<UndoableChange?> {
        val journal = snapshot().journals.firstOrNull { it.id == id } ?: return WriteResult.Applied(null)
        update { current -> current.copy(journals = current.journals.filterNot { it.id == id }) }
        val title = journal.title.ifBlank { journal.date.toString() }
        return WriteResult.Applied(trashed(deletedChange(id, ChangeValue.Removed(title, journals = listOf(journal)), title)))
    }

    override suspend fun addContact(input: NewContact): WriteResult<Contact> {
        val contact = contactFrom("local-contact-${nextContactId++}", input)
        update { it.copy(contacts = it.contacts + contact) }
        return WriteResult.Applied(contact)
    }

    override suspend fun updateContact(id: String, input: NewContact): WriteResult<Contact> {
        val current = snapshot().contacts.firstOrNull { it.id == id } ?: error("Unknown contact: $id")
        val contact = contactFrom(id, input).copy(uid = current.uid, href = current.href, etag = current.etag)
        update { state -> state.copy(contacts = state.contacts.map { if (it.id == id) contact else it }) }
        return WriteResult.Applied(contact)
    }

    override suspend fun deleteContact(id: String): WriteResult<UndoableChange?> {
        val contact = snapshot().contacts.firstOrNull { it.id == id } ?: return WriteResult.Applied(null)
        val markers = setOf("calino:contact:$id", "calino:contact:$id:anniversary")
        val derived = snapshot().events.filter { it.url in markers }
        update { state ->
            state.copy(
                contacts = state.contacts.filterNot { it.id == id },
                events = state.events.filterNot { it.url in markers },
            )
        }
        val label = contact.displayName
        return WriteResult.Applied(
            trashed(deletedChange(id, ChangeValue.Removed(label, events = derived, contacts = listOf(contact)), label)),
        )
    }

    override fun inlineAttachment(event: CalEvent, attachment: EventAttachment): ByteArray? =
        FixtureReviewNotes.takeIf { event.id == "evt-code-review" && attachment.fileName == "review-notes.txt" }

    override fun addLocalEvent(input: NewEvent): CalEvent {
        val event = eventFromInput("local-event-${nextEventId++}", input)
        update { it.copy(events = it.events + event) }
        return event
    }

    private fun contactFrom(id: String, input: NewContact): Contact = Contact(
        id = id,
        addressBookId = input.addressBookId,
        displayName = input.displayName.trim(),
        givenName = input.givenName.trim(),
        familyName = input.familyName.trim(),
        organization = input.organization.trim(),
        department = input.department.trim(),
        title = input.title.trim(),
        nickname = input.nickname.trim(),
        emails = input.emails,
        phones = input.phones,
        urls = input.urls,
        birthday = input.birthday,
        partialBirthday = input.partialBirthday,
        anniversary = input.anniversary,
        note = input.note.trim(),
        categories = input.categories,
    )

    override suspend fun setTaskDone(id: String, done: Boolean): WriteResult<UndoableChange> {
        val current = task(id)
        val changed = current.copy(
            done = done,
            percentComplete = if (done) 100 else 0,
            status = if (done) "COMPLETED" else "NEEDS-ACTION",
            completedAt = if (done) java.time.Instant.now() else null,
        )
        val change = UndoableChange(
            description = if (done) "Completed ${current.title}" else "Reopened ${current.title}",
            kind = ChangeKind.Task,
            id = id,
            before = ChangeValue.Task(current),
            after = ChangeValue.Task(changed),
        )
        replaceTask(changed)
        return WriteResult.Applied(change)
    }

    override suspend fun rescheduleTask(id: String, due: LocalDate?): WriteResult<UndoableChange> {
        val current = task(id)
        val changed = current.copy(due = due)
        val destination = due?.toString() ?: "no date"
        val change = UndoableChange(
            description = "Rescheduled ${current.title} to $destination",
            kind = ChangeKind.Task,
            id = id,
            before = ChangeValue.Task(current),
            after = ChangeValue.Task(changed),
        )
        replaceTask(changed)
        return WriteResult.Applied(change)
    }

    override suspend fun undo(change: UndoableChange): WriteResult<Unit> {
        if (change.kind == ChangeKind.Deleted) return restoreRemoved(change)
        if (change.kind != ChangeKind.Task) return WriteResult.Rejected(WriteRejectionCode.CHANGE_CANNOT_BE_UNDONE)
        val current = snapshot().tasks.firstOrNull { it.id == change.id }
            ?: return WriteResult.Rejected(WriteRejectionCode.TASK_UNAVAILABLE)
        val expected = (change.after as? ChangeValue.Task)?.value
            ?: return WriteResult.Rejected(WriteRejectionCode.CHANGE_CANNOT_BE_UNDONE)
        if (current != expected) return WriteResult.Rejected(WriteRejectionCode.TASK_CHANGE_NOT_UNDONE)
        val before = (change.before as? ChangeValue.Task)?.value
            ?: return WriteResult.Rejected(WriteRejectionCode.CHANGE_CANNOT_BE_UNDONE)
        replaceTask(before)
        return WriteResult.Applied(Unit)
    }

    /** Put the rows a delete removed back, replacing any partial rewrite a scoped delete left. */
    private fun restoreRemoved(change: UndoableChange): WriteResult<Unit> {
        val removed = change.before as? ChangeValue.Removed
            ?: return WriteResult.Rejected(WriteRejectionCode.CHANGE_CANNOT_BE_UNDONE)
        update { state ->
            state.copy(
                events = state.events.filterNot { e -> removed.events.any { it.id == e.id } } + removed.events,
                tasks = state.tasks.filterNot { t -> removed.tasks.any { it.id == t.id } } + removed.tasks,
                journals = state.journals.filterNot { j -> removed.journals.any { it.id == j.id } } + removed.journals,
                contacts = state.contacts.filterNot { c -> removed.contacts.any { it.id == c.id } } + removed.contacts,
            )
        }
        trash.removeAll { it.change == change }
        return WriteResult.Applied(Unit)
    }

    /** Remember a delete for Settings > Recently deleted, then hand the change back unchanged. */
    private fun trashed(change: UndoableChange): UndoableChange {
        val removed = change.before as ChangeValue.Removed
        val kind = when {
            removed.contacts.isNotEmpty() -> TrashKind.Contact
            removed.journals.isNotEmpty() -> TrashKind.Journal
            removed.tasks.isNotEmpty() -> TrashKind.Task
            else -> TrashKind.Event
        }
        trash += FixtureTrashed(
            TrashEntry(
                id = TrashStore.newId(),
                kind = kind,
                title = removed.title,
                accountId = "fixture",
                collectionUrl = "",
                href = "",
                uid = change.id,
                recordIds = listOf(change.id),
                body = "",
                deletedAt = Instant.now(),
            ),
            change,
        )
        while (trash.size > TrashStore.MaxEntries) trash.removeAt(0)
        return change
    }

    /** Newest first, like the CalDAV trash. */
    fun trashedItems(): List<TrashEntry> = trash.map { it.entry }.asReversed()

    suspend fun restoreFromTrash(entryId: String): WriteResult<Unit> {
        val item = trash.firstOrNull { it.entry.id == entryId }
            ?: return WriteResult.Rejected(WriteRejectionCode.CHANGE_CANNOT_BE_UNDONE)
        return restoreRemoved(item.change)
    }

    fun deleteTrashed(entryId: String) {
        trash.removeAll { it.entry.id == entryId }
    }

    fun emptyTrash() = trash.clear()

    private fun task(id: String): CalTask = snapshot().tasks.firstOrNull { it.id == id }
        ?: error("Unknown fixture task: $id")

    private fun replaceTask(task: CalTask) = update { current ->
        current.copy(tasks = current.tasks.map { if (it.id == task.id) task else it })
    }

    /** Both settings choices replace the whole demo, including any edits and trash. */
    var hasSampleEdits = false
        private set

    /**
     * Settings' "Sample events" switch. On puts the sample records back (and
     * drops local edits, which sample mode never persisted anyway); off leaves an
     * empty calendar that is still in sample mode, so adding an event works.
     */
    fun setSamplesShown(shown: Boolean) {
        if (shown) { resetToFixtures(); return }
        trash.clear()
        nextEventId = 1
        nextTaskId = 1
        nextJournalId = 1
        nextContactId = 1
        update(reset = true) {
            CalinoSnapshot(
                events = emptyList(),
                tasks = emptyList(),
                journals = emptyList(),
                addressBooks = FixtureAddressBooks,
                revision = it.revision,
            )
        }
    }

    /**
     * Restore the sample dataset around the repository's anchor.
     *
     * The container is process-scoped and instrumented tests share one process,
     * so a test that completes a task or files an event would otherwise be
     * visible to every test that runs after it. This is the seam the device
     * harness resets through, also used to enable sample events.
     *
     * The revision keeps climbing rather than returning to zero: observers key
     * off it, and handing them a number they have already seen would let a
     * stale snapshot look current.
     */
    fun resetToFixtures() {
        cancelledSeries.clear()
        trash.clear()
        nextEventId = 1
        nextTaskId = 1
        nextJournalId = 1
        nextContactId = 1
        update(reset = true) {
            CalinoSnapshot(
                events = fixtureEvents(anchor),
                tasks = sampleTasks(),
                journals = sampleJournals(),
                contacts = sampleContacts(),
                addressBooks = FixtureAddressBooks,
                revision = it.revision,
            )
        }
    }

    private fun sampleTasks() = fixtureTasks(anchor) + if (includePreviewSamples) previewCategoryTasks(anchor) else emptyList()

    private fun sampleJournals() = fixtureJournals(anchor) + if (includePreviewSamples) listOf(
        JournalEntry("journal-undated-ideas", null, "Ideas for the courtyard", "Ask the neighbors what they'd like to plant."),
        JournalEntry("journal-undated-reading", null, "Reading list", "Find a good book about city gardens."),
    ) else emptyList()

    private fun sampleContacts() = fixtureContacts() + if (includePreviewSamples) listOf(
        previewContact("alex", "Alex", "Rivera", "Field Studio"),
        previewContact("sofia", "Sofia", "Chen", "Field Studio"),
        previewContact("morgan", "Morgan", "Lee", "North Block Co-op"),
        previewContact("jamie", "Jamie", "Brooks", ""),
        previewContact("nora", "Nora", "Rivera", "Garden House"),
        previewContact("sam", "Sam", "Anders", ""),
    ) else emptyList()

    private fun previewContact(key: String, given: String, family: String, org: String): Contact {
        val id = "contact-preview-$key"
        return Contact(id = id, uid = id, addressBookId = "fixture-contacts", displayName = "$given $family",
            givenName = given, familyName = family, organization = org)
    }

    private fun update(reset: Boolean = false, transform: (CalinoSnapshot) -> CalinoSnapshot) {
        val current = snapshot()
        val next = transform(current).copy(revision = current.revision + 1)
        hasSampleEdits = !reset
        state.value = next
        listeners.forEach { it(next) }
    }
}

private const val Rose = 0xFFC2697F
private const val Blue = 0xFF5B7FB5
private const val Green = 0xFF5D9A78
private const val Amber = 0xFFBF944E
private const val Plum = 0xFF8A6AA8

val FixtureAddressBooks: List<ContactAddressBook> = listOf(
    ContactAddressBook(
        id = "fixture-contacts",
        accountId = "fixture",
        url = "fixture://contacts",
        name = "Neighbors",
        description = "A few people nearby",
    ),
)

private fun timed(
    id: String,
    title: String,
    date: LocalDate,
    color: Long,
    time: LocalTime,
    durationMinutes: Int,
    recurrence: String? = null,
    location: String? = null,
    notes: String? = null,
    attendees: List<Attendee> = emptyList(),
    calendarId: String = "personal",
    travelTimeMinutes: Int? = null,
) = CalEvent(
    id = id,
    title = title,
    color = color,
    start = LocalDateTime.of(date, time),
    durationMinutes = durationMinutes,
    recurrence = recurrence,
    location = location,
    notes = notes,
    attendees = attendees,
    calendarId = calendarId,
    travelTimeMinutes = travelTimeMinutes,
)

private fun allDay(
    id: String,
    title: String,
    date: LocalDate,
    color: Long,
    calendarId: String = "personal",
    endDate: LocalDate? = null,
    recurrence: String? = null,
) = CalEvent(
    id = id,
    title = title,
    color = color,
    start = null,
    durationMinutes = null,
    allDay = true,
    calendarId = calendarId,
    date = date,
    endDate = endDate,
    recurrence = recurrence,
)

/**
 * A date authored on the May 2026 layout, moved to sit around [anchor].
 * [FixtureRepository.FixtureDate] is Monday, so a whole-week shift keeps every
 * weekday and every BYDAY rule as written.
 */
private fun LocalDate.moved(anchor: LocalDate): LocalDate =
    plusDays(ChronoUnit.DAYS.between(FixtureRepository.FixtureDate, anchor))

private fun fixtureDate(anchor: LocalDate, year: Int, month: Int, day: Int): LocalDate =
    LocalDate.of(year, month, day).moved(anchor)

private fun fixtureEvents(anchor: LocalDate): List<CalEvent> {
    val may = { day: Int -> fixtureDate(anchor, 2026, 5, day) }
    val april = { day: Int -> fixtureDate(anchor, 2026, 4, day) }
    val june = { day: Int -> fixtureDate(anchor, 2026, 6, day) }
    // The authored series ran to 30 June, 43 days after the anchor.
    val until = fixtureDate(anchor, 2026, 6, 30).format(FixtureExceptionDate) + "T235959Z"
    val weeklyGym = "FREQ=WEEKLY;BYDAY=TU;UNTIL=$until"
    val weeklyCall = "FREQ=WEEKLY;BYDAY=TH;UNTIL=$until"
    return listOf(
        // Existing POC identity and May 18 records stay stable.
        timed(
            "evt-design", "Design review", anchor, Blue, LocalTime.of(10, 0), 60,
            "FREQ=WEEKLY;BYDAY=MO;UNTIL=$until", "Studio",
            notes = """## Review checklist

- [x] Share the prototype
- [ ] Capture decisions
- [ ] Send the follow-up

Open the [design brief](https://example.com/calino-design-brief) before the meeting.

Studio front desk: +45 20 26 18 15 (or 20 26 18 15 from inside Denmark).
Questions? Write to studio@example.com.""",
            attendees = listOf(Attendee("Maya", "maya@example.com"), Attendee("Ivo", "ivo@example.com")),
            calendarId = "work",
        ),
        timed(
            "evt-lunch", "Lunch with Maya", anchor, Rose, LocalTime.of(12, 30), 90,
            location = "Café Lumen",
            notes = "**Booking:** [View the reservation](https://example.com/reservation)\n\nCall the café on **+45 31 44 08 77** if we are late, or mail lumen@example.com.",
            calendarId = "personal",
            travelTimeMinutes = 30,
        ),
        allDay("evt-flight", "Flight to Berlin", may(24), Amber, "travel"),

        // Adjacent dates make the horizontal month pager useful at its edges.
        timed("evt-apr-planning", "April planning", april(27), Plum, LocalTime.of(11, 0), 60, calendarId = "work"),
        timed("evt-apr-retro", "April retrospective", april(30), Rose, LocalTime.of(15, 0), 90, location = "Studio", calendarId = "work"),
        timed("evt-jun-kickoff", "June kickoff", june(1), Blue, LocalTime.of(9, 0), 60, calendarId = "work"),
        timed("evt-jun-call", "Client Call · Acme Corp", june(4), Rose, LocalTime.of(11, 0), 30, weeklyCall, "Google Meet", calendarId = "work"),
        allDay("evt-jun-holiday", "Summer holiday", june(5), Amber, "personal"),
        timed("evt-jun-brunch", "Brunch with Friends", june(6), Blue, LocalTime.of(12, 0), 120, location = "Cafe Rouge"),

        // The resolved May handoff dataset. Only the first event in a recurring
        // series owns the RRULE; already-materialized records remain one-offs so
        // the series anchor cannot render them a second time.
        timed("evt-may-kickoff", "March Kickoff Meeting", may(1), Rose, LocalTime.of(9, 0), 60, calendarId = "work"),
        timed("evt-dentist", "Dentist Appointment", may(5), Rose, LocalTime.of(8, 30), 60, location = "North Clinic"),
        timed("evt-gym-05", "Gym Session", may(5), Blue, LocalTime.of(7, 0), 60, weeklyGym),
        timed("evt-client-05-07", "Client Call · Acme Corp", may(7), Rose, LocalTime.of(11, 0), 30, location = "Google Meet", calendarId = "work"),
        allDay("evt-daylight-saving", "Daylight Saving Time", may(8), Amber),
        timed("evt-dinner", "Dinner with Sarah", may(10), Rose, LocalTime.of(19, 0), 120, location = "Café Lumen"),
        allDay("evt-birthday", "Tom's Birthday", may(12), Rose),
        timed("evt-retreat", "Work Retreat", may(14), Rose, LocalTime.of(9, 0), 480, location = "Harbor House", calendarId = "work"),
        timed("evt-client-05-14", "Client Call · Acme Corp", may(14), Rose, LocalTime.of(11, 0), 30, location = "Google Meet", calendarId = "work"),
        timed("evt-gym-05-14", "Gym Session", may(14), Blue, LocalTime.of(7, 0), 60),
        timed("evt-lunch-mom", "Lunch with Mom", may(15), Rose, LocalTime.of(12, 30), 90, location = "The Garden"),
        allDay("evt-design-sprint", "Design Sprint", may(16), Plum, "work", endDate = may(17)),
        // A recurring multi-day all-day span: the emulator's coverage of the
        // day-2..n-of-a-later-occurrence bug that `occurrenceStartCovering`
        // fixes. Its master is April 24; the band must still show May 22-23.
        allDay(
            "evt-studio-residency", "Studio Residency", april(24), Plum, "work",
            endDate = april(25), recurrence = "FREQ=WEEKLY;BYDAY=FR;UNTIL=$until",
        ),
        timed("evt-st-patricks-lunch", "St. Patrick's Lunch", may(17), Amber, LocalTime.of(12, 0), 90, location = "The Green Room"),
        // A CONFERENCE link only: it adds a Join action without changing any
        // text the calendar surfaces show.
        timed("evt-code-review", "Code Review Session", anchor, Rose, LocalTime.of(14, 0), 60, calendarId = "work")
            .copy(
                conferenceUrl = "https://meet.google.com/cal-inoc-rev",
                // One link and one inline file: the detail card's two ways to open.
                attachments = listOf(
                    EventAttachment(uri = "https://example.org/review/checklist.pdf", fileName = "checklist.pdf", mimeType = "application/pdf"),
                    EventAttachment(fileName = "review-notes.txt", mimeType = "text/plain", inlineIndex = 1, sizeBytes = FixtureReviewNotes.size),
                ),
            ),
        // Written for New York's clock: 09:00 there, wherever the device is.
        // Shows the detail card's "in New York" line and the editor's zone.
        may(19).atTime(9, 0).atZone(java.time.ZoneId.of("America/New_York"))
            .withZoneSameInstant(java.time.ZoneId.systemDefault()).toLocalDateTime().let { start ->
                timed("evt-ny-sync", "New York office sync", start.toLocalDate(), Blue, start.toLocalTime(), 45, calendarId = "work")
                    .copy(zoneId = "America/New_York")
            },
        allDay("evt-national-day", "National Day · No Work", may(20), Amber, "work"),
        timed("evt-project-review", "Project Review", may(21), Rose, LocalTime.of(14, 0), 60, location = "Conference Room C", calendarId = "work"),
        timed("evt-client-05-21", "Client Call · Acme Corp", may(21), Rose, LocalTime.of(11, 0), 30, location = "Google Meet", calendarId = "work"),
        timed("evt-gym-05-21", "Gym Session", may(21), Blue, LocalTime.of(7, 0), 60),
        timed("evt-planning-workshop", "Product Planning Workshop", may(22), Plum, LocalTime.of(10, 0), 120, location = "Studio", calendarId = "work"),
        allDay("evt-family-vacation", "Family Vacation", may(24), Amber, "travel", endDate = may(26)),
        timed("evt-doctor", "Doctor Checkup", may(24), Rose, LocalTime.of(9, 30), 60, location = "North Clinic"),
        timed("evt-brunch", "Brunch with Friends", may(27), Blue, LocalTime.of(12, 0), 120, location = "Cafe Rouge"),
        timed("evt-yoga", "Yoga Class", may(27), Blue, LocalTime.of(18, 0), 60, "FREQ=WEEKLY;BYDAY=WE;UNTIL=$until"),
        timed("evt-client-05-28", "Client Call · Acme Corp", may(28), Rose, LocalTime.of(11, 0), 30, location = "Google Meet", calendarId = "work"),
        timed("evt-gym-05-28", "Gym Session", may(28), Blue, LocalTime.of(7, 0), 60),
        timed("evt-manager", "One-on-One with Manager", may(29), Rose, LocalTime.of(16, 0), 30, "FREQ=WEEKLY;BYDAY=FR;UNTIL=$until", calendarId = "work"),
        timed("evt-retrospective", "Q1 Retrospective", may(30), Rose, LocalTime.of(15, 0), 90, location = "Conference Room C", calendarId = "work"),
        timed("evt-report", "Monthly Report Deadline", may(31), Rose, LocalTime.of(11, 0), 60, calendarId = "work"),
    ).map { event -> fixtureCategories[event.id]?.let { event.copy(categories = it) } ?: event }
}

/**
 * Categories for a few sample events, so "Style by category" has something to
 * show with no account: the default rules draw "Important" with a pen loop and
 * the "not confirmed / tentative / maybe" names with diagonal hatching.
 */
private val fixtureCategories = mapOf(
    "evt-design" to listOf("Important"),
    "evt-lunch" to listOf("Maybe"),
    "evt-flight" to listOf("Tentative"),
    "evt-retreat" to listOf("Important"),
    "evt-dentist" to listOf("Not confirmed"),
    "evt-report" to listOf("Important"),
    "evt-brunch" to listOf("Maybe"),
)

private fun fixtureTasks(anchor: LocalDate): List<CalTask> {
    val day = anchor
    val may = { d: Int -> fixtureDate(anchor, 2026, 5, d) }
    return listOf(
        CalTask(
            "task-inbox", "Review calendar notes", Green, day, category = "Work",
            notes = "Read the [CalDAV notes](https://example.com/caldav-notes) and add comments.",
        ),
        CalTask("task-overdue", "Send itinerary", Amber, day.minusDays(2), category = "Travel", priority = 1),
        CalTask(
            "task-buy", "Buy flowers", Rose, null, category = "Personal",
            notes = """### Groceries

- [ ] Tulips
- [ ] Oat milk
- [x] Coffee beans

Florist: 555-123-4567""",
        ),
        CalTask("task-done", "Book accommodation", Blue, day.minusDays(1), done = true, category = "Travel"),
        CalTask("task-renew", "Renew car insurance", Rose, may(28), category = "Admin", priority = 6),
        CalTask("task-dentist", "Schedule dentist appointment", Blue, may(25)),
        CalTask("task-documentation", "Update documentation", Green, may(20), done = true, category = "Work"),
        CalTask("task-weekend", "Plan weekend trip", Green, day, done = true),
        CalTask("task-goals", "Review Q1 goals", Plum, may(15), category = "Work"),
        CalTask("task-week-plumber", "Call the plumber", Amber, day.plusDays(6), startDate = day,
            notes = "Find a convenient time this week. Hold and drag to schedule, or use Schedule from the menu."),
        CalTask("task-week-flights", "Book summer flights", Blue, day.plusDays(9), startDate = day.plusDays(3), category = "Travel"),
        CalTask("task-week-done", "Choose a birthday gift", Rose, day.plusDays(6), done = true, startDate = day),
        CalTask("task-expense", "Submit expense report", Rose, null, category = "Finance"),
        // Two days after their parent, so the sample carries the case the
        // stand-in parent row exists for: subtasks on a day the parent is not.
        CalTask("task-ferry", "Book the ferry", Green, day.plusDays(2), category = "Travel", parentTaskId = "task-weekend"),
        CalTask("task-pack", "Pack the wetsuits", Green, day.plusDays(2), parentTaskId = "task-weekend"),
    ) +
        // Sample repeating tasks. Connected mode hands out one record per
        // occurrence, so the sample does too: the series has no row of its own.
        fixtureRepeatingTask(
            "task-plants", "Water the plants", Green, "FREQ=WEEKLY;BYDAY=MO,TH", "Personal",
            listOf(day.plusDays(3), day.plusDays(7), day.plusDays(10), day.plusDays(14)),
        ) +
        fixtureRepeatingTask(
            "task-review", "Weekly review", Plum, "FREQ=WEEKLY;BYDAY=FR", "Work",
            listOf(day.plusDays(4), day.plusDays(11)),
        )
}

private fun previewCategoryTasks(day: LocalDate): List<CalTask> = listOf(
    CalTask("task-preview-courtyard", "Plan the courtyard cleanup", Green, day.plusWeeks(1), category = "Home"),
    CalTask("task-preview-gloves", "Buy gloves for the cleanup", Amber, day.plusWeeks(1), category = "Errands", parentTaskId = "task-preview-courtyard"),
    CalTask("task-preview-neighbors", "Ask the neighbors for help", Green, day.plusWeeks(1), category = "Home", parentTaskId = "task-preview-courtyard"),
    CalTask("task-preview-bike", "Book the bike service", Amber, day.minusDays(1), category = "Errands"),
    CalTask("task-preview-quotes", "Compare insulation quotes", Green, null, category = "Home"),
    CalTask("task-preview-links", "Review saved links", Blue, null),
    CalTask("task-preview-bulb", "Replace hall bulb", Green, day.minusDays(2), done = true, category = "Home"),
)

private fun fixtureRepeatingTask(
    uid: String,
    title: String,
    color: Long,
    rule: String,
    category: String,
    dates: List<LocalDate>,
): List<CalTask> = dates.map { date ->
    CalTask(
        id = "$uid@$date", title = title, color = color, due = date, category = category,
        uid = uid, recurrence = rule, recurrenceDate = date, recurrenceScope = RecurrenceEditScope.This,
    )
}

private fun fixtureJournals(anchor: LocalDate): List<JournalEntry> {
    val may = { d: Int -> fixtureDate(anchor, 2026, 5, d) }
    fun entry(
        id: String,
        date: LocalDate,
        title: String,
        body: String,
        categories: List<String> = emptyList(),
    ) = JournalEntry(id, date, title, body, categories = categories)
    return listOf(
        entry("journal-1", anchor, "A clear Monday", "A small, useful beginning to the week.", listOf("Personal")),
        entry("journal-may-08", may(8), "", "A quiet day to reset and notice what is working."),
        entry("journal-may-15", may(15), "Lunch with Mom", "Good food, familiar stories, and time away from the screen.", listOf("Personal")),
        entry("journal-may-16", may(16), "Design Sprint — Day 1", "The first sketches made the problem feel smaller.", listOf("Work", "Ideas")),
        entry("journal-may-22", may(22), "Product Planning Workshop", "The team left with three decisions and one useful question.", listOf("Work")),
        entry("journal-may-27", may(27), "Brunch with Friends", "A sunny table and no rush to leave.", listOf("Personal")),
        entry("journal-may-30", may(30), "Q1 Retrospective", "Keep the small rituals; remove the needless handoffs.", listOf("Work")),
    )
}

private fun fixtureContacts(): List<Contact> = listOf(
    Contact(
        id = "contact-ada",
        uid = "contact-ada",
        addressBookId = "fixture-contacts",
        displayName = "Ada Lovelace",
        givenName = "Ada",
        familyName = "Lovelace",
        organization = "Analytical Neighbors",
        emails = listOf(ContactEmail("ada@example.com", ContactType.Work, isPrimary = true)),
        phones = listOf(ContactPhone("+45 20 26 18 15", ContactPhoneType.Cell, isPrimary = true)),
        birthday = LocalDate.of(1988, 5, 24),
        categories = listOf("Design", "Neighbors"),
        note = "Brings excellent cake to the courtyard table.\nCake orders: +45 20 26 18 15 or ada.cakes@example.com",
    ),
    Contact(
        id = "contact-chen",
        uid = "contact-chen",
        addressBookId = "fixture-contacts",
        displayName = "Chen Wei",
        givenName = "Chen",
        familyName = "Wei",
        organization = "North Block Co-op",
        emails = listOf(ContactEmail("chen@example.com", ContactType.Home, isPrimary = true)),
        phones = listOf(ContactPhone("+45 31 44 08 77", ContactPhoneType.Home)),
        categories = listOf("Neighbors"),
    ),
    Contact(
        id = "contact-rooftop",
        uid = "contact-rooftop",
        addressBookId = "fixture-contacts",
        displayName = "# Rooftop group",
        isGroup = true,
        memberUids = listOf("contact-ada", "contact-chen"),
        categories = listOf("Neighbors"),
    ),
    Contact(
        id = "contact-no-photo",
        uid = "contact-no-photo",
        addressBookId = "fixture-contacts",
        givenName = "Mira",
        familyName = "Sol",
        displayName = "",
        organization = "Garden House",
        emails = listOf(ContactEmail("mira@example.com", ContactType.Other, isPrimary = true)),
    ),
)

/**
 * The same series with one occurrence taken out of it.
 *
 * Two different edits, because an occurrence is excluded two different ways.
 * Any occurrence after the first is an EXDATE, which the shared recurrence
 * engine already understands inside the rule text. The *first* one cannot be:
 * `occurrenceStartCovering` answers "yes" for the anchor date before it ever
 * consults the rule, so an EXDATE on the anchor is drawn anyway. That one is
 * removed by moving the series onto its next occurrence instead.
 *
 * Null means the series has nothing left and the record should simply go.
 */
private fun CalEvent.withoutOccurrence(occurrenceDate: LocalDate?): CalEvent? {
    val rule = recurrence ?: return null
    val anchor = placementDate() ?: return null
    val target = occurrenceDate ?: anchor
    if (target != anchor) {
        val stamp = if (allDay) {
            target.format(FixtureExceptionDate)
        } else {
            target.atTime(start?.toLocalTime() ?: LocalTime.MIDNIGHT).format(FixtureExceptionDateTime)
        }
        return copy(recurrence = "$rule;EXDATE=$stamp")
    }
    val next = upcomingOccurrences(anchor, limit = 1).firstOrNull() ?: return null
    val shift = ChronoUnit.DAYS.between(anchor, next)
    return copy(
        start = start?.plusDays(shift),
        date = date?.plusDays(shift),
        endDate = endDate?.plusDays(shift),
    )
}

/**
 * The same series, stopped before [occurrenceDate].
 *
 * Cutting at the anchor leaves no occurrence at all, so that is a deletion
 * rather than a rule with an impossible UNTIL. Any existing UNTIL is replaced:
 * two of them in one rule is not a narrower series, it is a broken one.
 */
private fun CalEvent.endedBefore(occurrenceDate: LocalDate?): CalEvent? {
    val rule = recurrence ?: return null
    val anchor = placementDate() ?: return null
    val target = occurrenceDate ?: anchor
    if (!target.isAfter(anchor)) return null
    val until = target.minusDays(1).format(FixtureExceptionDate)
    val kept = rule.split(';')
        .filter { it.isNotBlank() }
        .filterNot { it.uppercase(Locale.US).startsWith("UNTIL=") }
    return copy(recurrence = (kept + "UNTIL=${until}T235959Z").joinToString(";"))
}

private val FixtureExceptionDate: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd", Locale.US)
private val FixtureExceptionDateTime: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss", Locale.US)

private val FixtureReviewNotes: ByteArray = "Check the pager epoch before merging.\n".toByteArray()
