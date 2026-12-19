package calino.malinov.ski.data.repository

import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.data.model.NewEvent
import calino.malinov.ski.data.model.NewTask
import calino.malinov.ski.data.model.RecurrenceEditScope
import calino.malinov.ski.data.model.placementDate
import java.time.LocalDateTime

/** Standards-safe recurring VTODO eligibility shared by both repositories. */
fun recurringTaskValidationCode(
    input: NewTask,
    tasks: List<CalTask>,
    editingId: String? = null,
): WriteRejectionCode? {
    if (input.recurrenceScope == RecurrenceEditScope.Future &&
        (input.recurrence != null || input.recurrenceId != null || input.recurrenceDate != null)
    ) {
        return WriteRejectionCode.RECURRING_TASK_SCOPE_UNSUPPORTED
    }
    if (input.recurrence == null) return null
    if (input.due == null) return WriteRejectionCode.REPEATING_TASK_NEEDS_DUE_DATE
    if (input.parentTaskId != null) return WriteRejectionCode.SUBTASK_CANNOT_REPEAT
    if (editingId != null && tasks.any { it.parentTaskId == editingId }) {
        return WriteRejectionCode.TASK_WITH_SUBTASKS_CANNOT_REPEAT
    }
    return null
}

/** Existing string API remains stable for callers and repository tests. */
fun recurringTaskValidation(input: NewTask, tasks: List<CalTask>, editingId: String? = null): String? =
    recurringTaskValidationCode(input, tasks, editingId)?.englishFallback

/** Builds a complete task update so a hierarchy edit cannot drop task fields. */
fun CalTask.asUpdate(parentTaskId: String? = this.parentTaskId, due: java.time.LocalDate? = this.due): NewTask =
    NewTask(
        title = title,
        due = due,
        color = color,
        category = category,
        dueTime = dueTime,
        startDate = startDate,
        startTime = startTime,
        notes = notes,
        reminder = reminder,
        priority = priority,
        percentComplete = percentComplete,
        status = status,
        completedAt = completedAt,
        recurrence = recurrence,
        uid = uid,
        href = href,
        etag = etag,
        calendarId = calendarId,
        parentTaskId = parentTaskId,
        sortOrder = sortOrder,
        recurrenceId = recurrenceId,
        recurrenceDate = recurrenceDate,
        sequence = sequence,
        recurrenceChanged = recurrenceChanged,
        recurrenceScope = recurrenceScope,
    )

suspend fun CalinoRepository.setCancelled(
    task: CalTask,
    cancelled: Boolean,
    scope: RecurrenceEditScope = task.recurrenceScope,
): WriteResult<CalTask> = updateTask(
    task.id,
    task.asUpdate().copy(
        status = if (cancelled) "CANCELLED" else "NEEDS-ACTION",
        completedAt = null,
        percentComplete = 0,
        recurrenceScope = scope,
        recurrenceChanged = false,
    ),
    done = false,
)

suspend fun CalinoRepository.reparentTask(task: CalTask, parentTaskId: String?): WriteResult<CalTask> {
    if (TaskTreeValidation.wouldCycle(tasks(), task.id, parentTaskId)) {
        return WriteResult.Rejected(WriteRejectionCode.TASK_CANNOT_CONTAIN_ITSELF)
    }
    if (task.parentTaskId == parentTaskId) return WriteResult.Applied(task)
    return updateTask(task.id, task.asUpdate(parentTaskId = parentTaskId), task.done)
}

suspend fun CalinoRepository.duplicateTask(task: CalTask, copySuffix: String = " (copy)"): WriteResult<CalTask> = addTask(
    task.asUpdate(parentTaskId = task.parentTaskId).copy(title = "${task.title}$copySuffix", uid = null, href = null, etag = null),
)

suspend fun CalinoRepository.duplicateEvent(event: CalEvent, copySuffix: String = " (copy)"): WriteResult<CalEvent> = addEvent(
    NewEvent(
        title = "${event.title}$copySuffix",
        date = event.placementDate() ?: java.time.LocalDate.now(),
        startTime = event.start?.toLocalTime(),
        durationMinutes = event.durationMinutes,
        allDay = event.allDay,
        color = event.color,
        recurrence = event.recurrence,
        location = event.location,
        notes = event.notes,
        attendees = event.attendees,
        calendarId = event.calendarId,
        availability = event.availability,
        categories = event.categories,
        reminders = event.reminders,
        travelTimeMinutes = event.travelTimeMinutes,
        zoneId = event.zoneId,
        endZoneId = event.endZoneId,
        relatedTo = event.relatedTo,
        url = event.url,
    ),
)

suspend fun CalinoRepository.moveEventToDate(event: CalEvent, date: java.time.LocalDate): WriteResult<CalEvent> {
    if (event.recurrence != null || event.recurrenceId != null || event.recurrenceDate != null) {
        return WriteResult.Rejected(WriteRejectionCode.RECURRING_EVENT_MOVE_SINGLE_OCCURRENCE)
    }
    return updateEvent(
        event.id,
        NewEvent(
            title = event.title,
            date = date,
            startTime = event.start?.toLocalTime(),
            durationMinutes = event.durationMinutes,
            allDay = event.allDay,
            color = event.color,
            location = event.location,
            notes = event.notes,
            attendees = event.attendees,
            calendarId = event.calendarId,
            availability = event.availability,
            categories = event.categories,
            reminders = event.reminders,
            travelTimeMinutes = event.travelTimeMinutes,
            zoneId = event.zoneId,
            endZoneId = event.endZoneId,
            relatedTo = event.relatedTo,
            url = event.url,
            uid = event.uid,
            href = event.href,
            etag = event.etag,
        ),
    )
}

/**
 * Moves a timed event on the day rail. Its duration is preserved unless
 * [durationMinutes] is given, which is how dragging its end edge resizes it.
 */
suspend fun CalinoRepository.moveEventToDateTime(
    event: CalEvent,
    start: LocalDateTime,
    durationMinutes: Int? = event.durationMinutes,
): WriteResult<CalEvent> {
    if (event.recurrence != null || event.recurrenceId != null || event.recurrenceDate != null) {
        return WriteResult.Rejected(WriteRejectionCode.RECURRING_EVENT_MOVE_SINGLE_OCCURRENCE)
    }
    if (event.allDay || event.start == null) return moveEventToDate(event, start.toLocalDate())
    return updateEvent(
        event.id,
        NewEvent(
            title = event.title,
            date = start.toLocalDate(),
            startTime = start.toLocalTime(),
            durationMinutes = durationMinutes,
            allDay = false,
            color = event.color,
            location = event.location,
            notes = event.notes,
            attendees = event.attendees,
            calendarId = event.calendarId,
            availability = event.availability,
            categories = event.categories,
            reminders = event.reminders,
            travelTimeMinutes = event.travelTimeMinutes,
            zoneId = event.zoneId,
            endZoneId = event.endZoneId,
            relatedTo = event.relatedTo,
            url = event.url,
            uid = event.uid,
            href = event.href,
            etag = event.etag,
        ),
    )
}

/** Changes a timed event's length, keeping where it starts. */
suspend fun CalinoRepository.resizeEvent(event: CalEvent, durationMinutes: Int): WriteResult<CalEvent> {
    val start = event.start
    if (event.allDay || start == null) return WriteResult.Rejected(WriteRejectionCode.ONLY_TIMED_EVENTS_CAN_BE_RESIZED)
    return moveEventToDateTime(event, start, durationMinutes)
}

/** Converts through the repository so fixture and CalDAV surfaces share behavior. */
suspend fun CalinoRepository.convertEventToTask(event: CalEvent): WriteResult<CalTask> {
    if (event.recurrence != null || event.recurrenceId != null || event.recurrenceDate != null) {
        return WriteResult.Rejected(WriteRejectionCode.RECURRING_EVENT_EDIT_FROM_DETAIL)
    }
    val date = event.placementDate() ?: return WriteResult.Rejected(WriteRejectionCode.EVENT_NO_DATE_FOR_DUE)
    val created = addTask(
        NewTask(
            title = event.title,
            due = date,
            color = event.color,
            category = event.categories.firstOrNull(),
            dueTime = event.start?.toLocalTime(),
            notes = event.notes,
            calendarId = event.calendarId,
        ),
    )
    if (created is WriteResult.Applied || created is WriteResult.Queued) {
        deleteEvent(event.id, RecurrenceEditScope.All)
    }
    return created
}

suspend fun CalinoRepository.convertTaskToEvent(task: CalTask): WriteResult<CalEvent> {
    val date = task.due ?: return WriteResult.Rejected(WriteRejectionCode.TASK_NO_DUE_DATE_FOR_EVENT)
    val created = addEvent(
        NewEvent(
            title = task.title,
            date = date,
            startTime = task.dueTime,
            durationMinutes = 60,
            allDay = task.dueTime == null,
            color = task.color,
            notes = task.notes,
            categories = listOfNotNull(task.category),
            calendarId = task.calendarId,
        ),
    )
    if (created is WriteResult.Applied || created is WriteResult.Queued) deleteTask(task.id)
    return created
}

object TaskTreeValidation {
    fun wouldCycle(tasks: List<CalTask>, taskId: String, parentTaskId: String?): Boolean {
        if (parentTaskId == null) return false
        if (taskId == parentTaskId) return true
        val parentById = tasks.associateBy { it.id }
        val visited = mutableSetOf<String>()
        var current: String? = parentTaskId
        while (current != null && visited.add(current)) {
            if (current == taskId) return true
            current = parentById[current]?.parentTaskId
        }
        return false
    }
}
