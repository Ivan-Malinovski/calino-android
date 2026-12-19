package calino.malinov.ski.qa

import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.data.model.Reminder
import calino.malinov.ski.data.repository.CalinoCalendar
import calino.malinov.ski.data.repository.CalinoSnapshot
import calino.malinov.ski.notify.NagResolution
import calino.malinov.ski.notify.ReminderKind
import calino.malinov.ski.notify.TaskNagCadence
import calino.malinov.ski.notify.localReminderKey
import calino.malinov.ski.notify.ReminderPlanOptions
import calino.malinov.ski.notify.ReminderPlanner
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What fires, and when.
 *
 * Everything here is fixed in time on purpose: a planner that depends on the
 * wall clock is a test that fails once a year, in March, for reasons nobody
 * remembers. The zone is Copenhagen because that is where the DST case has to
 * be, and using it throughout keeps the arithmetic in one frame of reference.
 */
class ReminderPlannerTest {

    private val zone: ZoneId = ZoneId.of("Europe/Copenhagen")

    /** Monday 14 September 2026, 08:00 local. */
    private val now: Instant = LocalDateTime.of(2026, 9, 14, 8, 0).atZone(zone).toInstant()

    private val visible = setOf("work", "personal")

    private fun instantAt(date: LocalDate, time: LocalTime): Instant =
        date.atTime(time).atZone(zone).toInstant()

    private fun plan(
        events: List<CalEvent> = emptyList(),
        tasks: List<CalTask> = emptyList(),
        options: ReminderPlanOptions = ReminderPlanOptions(),
        calendars: Set<String> = visible,
        at: Instant = now,
    ) = ReminderPlanner.plan(events, tasks, calendars, at, zone, options)

    @Test
    fun `a timed reminder fires its lead time before the start`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val firings = plan(events = listOf(event(start = start, reminders = listOf(Reminder(10)))))

        assertEquals(1, firings.size)
        val firing = firings.single()
        assertEquals(ReminderKind.Event, firing.kind)
        assertEquals("evt-1", firing.recordId)
        assertEquals(instantAt(start.toLocalDate(), LocalTime.of(9, 50)), firing.at)
        assertEquals(instantAt(start.toLocalDate(), LocalTime.of(10, 0)), firing.anchor)
        assertEquals(start.toLocalDate().toEpochDay(), firing.occurrenceDay)
        assertEquals(10, firing.minutesBefore)
        assertEquals("Studio", firing.location)
    }

    @Test
    fun `blank event locations do not produce a directions target`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val firing = plan(
            events = listOf(event(start = start, location = "  ", reminders = listOf(Reminder(10)))),
        ).single()

        assertEquals(null, firing.location)
    }

    @Test
    fun `two reminders on one event become two firings, earliest first`() {
        val start = LocalDateTime.of(2026, 9, 14, 14, 0)
        val firings = plan(events = listOf(event(start = start, reminders = listOf(Reminder(10), Reminder(60)))))

        assertEquals(2, firings.size)
        assertEquals(2, firings.map { it.key }.toSet().size)
        assertEquals(listOf(60, 10), firings.map { it.minutesBefore })
        assertTrue(firings[0].at.isBefore(firings[1].at))
    }

    @Test
    fun `an all-day event anchors at the all-day hour, not midnight`() {
        val day = LocalDate.of(2026, 9, 15)
        val firings = plan(
            events = listOf(
                event(start = null, allDay = true, date = day, reminders = listOf(Reminder(0))),
            ),
        )

        assertEquals(instantAt(day, LocalTime.of(9, 0)), firings.single().at)
        assertEquals(instantAt(day, LocalTime.of(9, 0)), firings.single().anchor)
    }

    @Test
    fun `already expanded occurrences are used as they are, not re-expanded`() {
        val first = LocalDateTime.of(2026, 9, 14, 9, 30)
        val second = LocalDateTime.of(2026, 9, 16, 9, 30)
        val firings = plan(
            events = listOf(
                event(id = "uid-1@2026-09-14T07:30:00Z", start = first, reminders = listOf(Reminder(15))),
                event(id = "uid-1@2026-09-16T07:30:00Z", start = second, reminders = listOf(Reminder(15))),
            ),
        )

        assertEquals(2, firings.size)
        assertEquals(
            listOf(
                instantAt(first.toLocalDate(), LocalTime.of(9, 15)),
                instantAt(second.toLocalDate(), LocalTime.of(9, 15)),
            ),
            firings.map { it.at },
        )
    }

    @Test
    fun `an unexpanded weekly master produces one firing per matching day in the horizon`() {
        // Mondays inside a week of Monday 14 September: the 14th itself is
        // already past at 08:00 for an 07:00 event, so anchor the series later
        // in the day and expect the 14th and the 21st to be out of range.
        val start = LocalDateTime.of(2026, 9, 7, 17, 0)
        val firings = plan(
            events = listOf(
                event(start = start, recurrence = "FREQ=WEEKLY;BYDAY=MO", reminders = listOf(Reminder(30))),
            ),
        )

        assertEquals(1, firings.size)
        assertEquals(instantAt(LocalDate.of(2026, 9, 14), LocalTime.of(16, 30)), firings.single().at)
    }

    @Test
    fun `a task anchors at its due time or midnight for a DATE value`() {
        val due = LocalDate.of(2026, 9, 15)
        val timed = plan(tasks = listOf(task(due = due, dueTime = LocalTime.of(17, 0), reminder = Reminder(30))))
        assertEquals(instantAt(due, LocalTime.of(16, 30)), timed.single().at)

        val dateOnly = plan(tasks = listOf(task(due = due, reminder = Reminder(0))))
        assertEquals(instantAt(due, LocalTime.MIDNIGHT), dateOnly.single().at)
        assertEquals(ReminderKind.Task, dateOnly.single().kind)
    }

    @Test
    fun `a repeating task reminder schedules each firing once`() {
        val due = LocalDate.of(2026, 9, 15)
        val firings = plan(tasks = listOf(task(due = due, dueTime = LocalTime.of(17, 0),
            reminder = Reminder(60, repeatCount = 1, repeatIntervalMinutes = 10))))
        assertEquals(listOf(LocalTime.of(16, 0), LocalTime.of(16, 10)),
            firings.map { it.at.atZone(zone).toLocalTime() })
        assertEquals(2, firings.map { it.key }.toSet().size)
    }

    @Test
    fun `an undated task can fire an exact-time reminder`() {
        val exact = instantAt(LocalDate.of(2026, 9, 15), LocalTime.of(12, 0))
        val firings = plan(tasks = listOf(task(due = null, reminder = Reminder(0, absoluteAt = exact))))
        assertEquals(exact, firings.single().at)
        assertEquals("Task reminder", firings.single().subtitle)
    }

    @Test
    fun `a recurring task absolute alarm fires once across expanded instances`() {
        val exact = instantAt(LocalDate.of(2026, 9, 15), LocalTime.of(12, 0))
        val first = task(due = LocalDate.of(2026, 9, 15), reminder = Reminder(0, absoluteAt = exact))
            .copy(id = "series@first", uid = "series")
        val second = first.copy(id = "series@second", due = LocalDate.of(2026, 9, 16))
        assertEquals(1, plan(tasks = listOf(first, second)).size)
    }

    @Test
    fun `a START task alarm fires from DTSTART instead of DUE`() {
        val day = LocalDate.of(2026, 9, 15)
        val task = task(due = day, dueTime = LocalTime.of(17, 0),
            reminder = Reminder(60, relativeToStart = true))
            .copy(startDate = day, startTime = LocalTime.of(9, 0))
        val firing = plan(tasks = listOf(task)).single()
        assertEquals(instantAt(day, LocalTime.of(8, 0)), firing.at)
    }

    @Test
    fun `a task with no date, and a completed task, produce nothing`() {
        assertTrue(plan(tasks = listOf(task(due = null, reminder = Reminder(10)))).isEmpty())
        assertTrue(
            plan(
                tasks = listOf(task(due = LocalDate.of(2026, 9, 15), reminder = Reminder(10), done = true)),
            ).isEmpty(),
        )
    }

    @Test
    fun `a firing in the past, or exactly now, is excluded`() {
        val past = LocalDateTime.of(2026, 9, 14, 7, 0)
        assertTrue(plan(events = listOf(event(start = past, reminders = listOf(Reminder(10))))).isEmpty())

        // Lead time chosen so the firing lands exactly on `now`.
        val boundary = LocalDateTime.of(2026, 9, 14, 8, 30)
        assertTrue(plan(events = listOf(event(start = boundary, reminders = listOf(Reminder(30))))).isEmpty())
    }

    @Test
    fun `a record on a hidden calendar is excluded`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val events = listOf(event(start = start, calendarId = "hidden", reminders = listOf(Reminder(10))))
        assertTrue(plan(events = events).isEmpty())
        assertEquals(1, plan(events = events, calendars = visible + "hidden").size)
    }

    @Test
    fun `the horizon excludes a reminder beyond it`() {
        val start = LocalDateTime.of(2026, 9, 20, 10, 0)
        assertEquals(1, plan(events = listOf(event(start = start, reminders = listOf(Reminder(10))))).size)
        assertTrue(
            plan(
                events = listOf(event(start = start, reminders = listOf(Reminder(10)))),
                options = ReminderPlanOptions(horizon = Duration.ofDays(2)),
            ).isEmpty(),
        )
    }

    @Test
    fun `the cap keeps the earliest firings`() {
        val events = (1..5).map { day ->
            event(
                id = "evt-$day",
                start = LocalDateTime.of(2026, 9, 14 + day - 1, 12, 0),
                reminders = listOf(Reminder(10)),
            )
        }
        val firings = plan(events = events, options = ReminderPlanOptions(maxFirings = 2))

        assertEquals(2, firings.size)
        assertEquals(listOf("evt-1", "evt-2"), firings.map { it.recordId })
    }

    @Test
    fun `the same input plans the same list twice`() {
        val events = listOf(
            event(id = "evt-b", start = LocalDateTime.of(2026, 9, 15, 9, 0), reminders = listOf(Reminder(10))),
            event(id = "evt-a", start = LocalDateTime.of(2026, 9, 15, 9, 0), reminders = listOf(Reminder(10))),
        )
        assertEquals(plan(events = events), plan(events = events))
    }

    @Test
    fun `a reminder across the spring-forward boundary keeps its wall clock`() {
        // Copenhagen moves 02:00 to 03:00 on 29 March 2026. An event at 10:00
        // that morning is 08:00 UTC, not 09:00.
        val springForward = LocalDate.of(2026, 3, 29)
        val at = LocalDateTime.of(springForward, LocalTime.of(10, 0))
        val before = LocalDateTime.of(2026, 3, 28, 8, 0).atZone(zone).toInstant()
        val firings = plan(
            events = listOf(event(start = at, reminders = listOf(Reminder(10)))),
            at = before,
        )

        assertEquals(Instant.parse("2026-03-29T07:50:00Z"), firings.single().at)
        assertEquals(Instant.parse("2026-03-29T08:00:00Z"), firings.single().anchor)
    }

    @Test
    fun `a muted webcal calendar does not fire its VALARMs`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val snapshot = CalinoSnapshot(
            events = listOf(event(calendarId = "webcal:1", start = start, reminders = listOf(Reminder(10)))),
            tasks = emptyList(),
            journals = emptyList(),
            calendars = listOf(
                CalinoCalendar("webcal:1", "Katrina", 0xFF5B7FB5, readOnly = true, notifyReminders = false),
            ),
        )
        assertTrue(ReminderPlanner.plan(snapshot, now, zone).isEmpty())
    }

    @Test
    fun `an opted-in webcal calendar fires its VALARMs`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val snapshot = CalinoSnapshot(
            events = listOf(event(calendarId = "webcal:1", start = start, reminders = listOf(Reminder(10)))),
            tasks = emptyList(),
            journals = emptyList(),
            calendars = listOf(
                CalinoCalendar("webcal:1", "Katrina", 0xFF5B7FB5, readOnly = true, notifyReminders = true),
            ),
        )
        assertEquals(1, ReminderPlanner.plan(snapshot, now, zone).size)
    }

    @Test
    fun `each switch suppresses only its own kind`() {
        val events = listOf(event(start = LocalDateTime.of(2026, 9, 14, 10, 0), reminders = listOf(Reminder(10))))
        val tasks = listOf(task(due = LocalDate.of(2026, 9, 15), reminder = Reminder(10)))

        val withoutEvents = plan(events, tasks, ReminderPlanOptions(eventRemindersEnabled = false))
        assertEquals(listOf(ReminderKind.Task), withoutEvents.map { it.kind })

        val withoutTasks = plan(events, tasks, ReminderPlanOptions(taskRemindersEnabled = false))
        assertEquals(listOf(ReminderKind.Event), withoutTasks.map { it.kind })
    }

    // ------------------------------------------- handing delivery to another app

    @Test
    fun `an event on a calendar another app owns is not reminded for twice`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val firings = plan(
            events = listOf(event(start = start, reminders = listOf(Reminder(10)))),
            options = ReminderPlanOptions(providerOwnedCalendarIds = setOf("work")),
        )

        assertTrue(firings.isEmpty())
    }

    @Test
    fun `a calendar not handed over keeps its own reminders`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val firings = plan(
            events = listOf(
                event(id = "evt-1", start = start, calendarId = "work", reminders = listOf(Reminder(10))),
                event(id = "evt-2", start = start, calendarId = "personal", reminders = listOf(Reminder(10))),
            ),
            options = ReminderPlanOptions(providerOwnedCalendarIds = setOf("work")),
        )

        assertEquals(listOf("evt-2"), firings.map { it.recordId })
    }

    @Test
    fun `a device-only reminder fires on a read-only calendar its own app or mute would silence`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val feed = event(id = "evt-1", start = start, calendarId = "feed")
        val firings = plan(
            events = listOf(feed, event(id = "evt-2", start = start, calendarId = "feed")),
            options = ReminderPlanOptions(
                providerOwnedCalendarIds = setOf("feed"),
                localEventReminders = mapOf(localReminderKey(feed) to listOf(Reminder(15))),
                localReminderCalendarIds = setOf("feed"),
            ),
        )

        assertEquals(listOf("evt-1"), firings.map { it.recordId })
        assertEquals(instantAt(start.toLocalDate(), LocalTime.of(9, 45)), firings.single().at)
    }

    @Test
    fun `a device-only reminder is ignored once its calendar is not read-only`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val own = event(start = start, calendarId = "work", reminders = listOf(Reminder(10)))
        val firings = plan(
            events = listOf(own),
            options = ReminderPlanOptions(localEventReminders = mapOf(localReminderKey(own) to listOf(Reminder(30)))),
        )

        assertEquals(listOf(10), firings.map { it.minutesBefore })
    }

    @Test
    fun `a task is never handed over`() {
        // CalendarContract has no task table, so there is no other app that
        // could deliver this. Handing it over would deliver it to nobody.
        val firings = plan(
            tasks = listOf(
                task(due = LocalDate.of(2026, 9, 15), dueTime = LocalTime.of(17, 0), reminder = Reminder(30)),
            ),
            options = ReminderPlanOptions(providerOwnedCalendarIds = setOf("personal", "work")),
        )

        assertEquals(1, firings.size)
        assertEquals(ReminderKind.Task, firings.single().kind)
    }

    @Test
    fun `nothing is handed over by default`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val firings = plan(events = listOf(event(start = start, reminders = listOf(Reminder(10)))))

        assertEquals(1, firings.size)
    }

    // ---- Overdue nags ----

    private fun nagOptions(cadence: TaskNagCadence, base: ReminderPlanOptions = ReminderPlanOptions()) =
        base.copy(taskNagCadence = cadence)

    private val overdue = task(due = LocalDate.of(2026, 9, 12), reminder = Reminder(0))

    @Test
    fun `daily nags land at nine local, after the task became overdue`() {
        val nags = plan(tasks = listOf(overdue), options = nagOptions(TaskNagCadence.Daily)).filter { it.nag }

        assertTrue(nags.isNotEmpty())
        assertEquals(instantAt(LocalDate.of(2026, 9, 14), LocalTime.of(9, 0)), nags.first().at)
        assertTrue(nags.all { it.at.atZone(zone).toLocalTime() == LocalTime.of(9, 0) })
        assertTrue(nags.all { it.at > now })
        assertEquals(nags.size, nags.map { it.key }.toSet().size)
        assertEquals(1, nags.map { it.notificationId }.toSet().size)
    }

    @Test
    fun `hourly nags stay inside the waking window and the next 24 hours`() {
        val nags = plan(tasks = listOf(overdue), options = nagOptions(TaskNagCadence.Hourly)).filter { it.nag }

        assertTrue(nags.isNotEmpty())
        assertTrue(nags.all { it.at.atZone(zone).hour in 8..21 && it.at.atZone(zone).minute == 0 })
        assertTrue(nags.all { it.at <= now.plus(Duration.ofHours(24)) })
        assertEquals(instantAt(LocalDate.of(2026, 9, 14), LocalTime.of(9, 0)), nags.first().at)
    }

    @Test
    fun `with nagging off an overdue task produces nothing`() {
        assertTrue(plan(tasks = listOf(overdue)).isEmpty())
        assertTrue(plan(tasks = listOf(overdue), options = nagOptions(TaskNagCadence.Off)).isEmpty())
    }

    @Test
    fun `only open tasks with a reminder on a visible calendar are nagged`() {
        val options = nagOptions(TaskNagCadence.Daily)
        val noReminder = task(id = "t-none", due = LocalDate.of(2026, 9, 12), reminder = null)
        val done = task(id = "t-done", due = LocalDate.of(2026, 9, 12), reminder = Reminder(0), done = true)
        val hidden = task(id = "t-hidden", due = LocalDate.of(2026, 9, 12), reminder = Reminder(0), calendarId = "elsewhere")

        val cancelled = done.copy(id = "cancelled", done = false, status = "CANCELLED")
        assertTrue(plan(tasks = listOf(noReminder, done, hidden, cancelled), options = options).isEmpty())
        assertTrue(
            plan(tasks = listOf(overdue), options = options.copy(taskRemindersEnabled = false)).isEmpty(),
        )
    }

    @Test
    fun `a task that is not overdue yet is not nagged, and a date-only task starts the next day`() {
        val options = nagOptions(TaskNagCadence.Daily)
        val future = task(id = "t-future", due = LocalDate.of(2026, 9, 20), reminder = Reminder(0))
        assertTrue(plan(tasks = listOf(future), options = options).none { it.nag && it.at < instantAt(LocalDate.of(2026, 9, 21), LocalTime.of(9, 0)) })

        val today = task(id = "t-today", due = LocalDate.of(2026, 9, 14), reminder = Reminder(0))
        val nags = plan(tasks = listOf(today), options = options).filter { it.nag }
        assertEquals(instantAt(LocalDate.of(2026, 9, 15), LocalTime.of(9, 0)), nags.first().at)
    }

    @Test
    fun `a timed task nags from its due time, not from the end of the day`() {
        val timed = task(
            id = "t-timed",
            due = LocalDate.of(2026, 9, 14),
            dueTime = LocalTime.of(7, 0),
            reminder = Reminder(0),
        )
        val nags = plan(tasks = listOf(timed), options = nagOptions(TaskNagCadence.Hourly)).filter { it.nag }
        assertEquals(instantAt(LocalDate.of(2026, 9, 14), LocalTime.of(9, 0)), nags.first().at)
    }

    @Test
    fun `nags never displace real reminders when the cap is tight`() {
        val start = LocalDateTime.of(2026, 9, 14, 10, 0)
        val events = (1..3).map { event(id = "evt-$it", start = start.plusHours(it.toLong()), reminders = listOf(Reminder(10))) }
        val firings = plan(
            events = events,
            tasks = listOf(overdue),
            options = nagOptions(TaskNagCadence.Hourly, ReminderPlanOptions(maxFirings = 3)),
        )

        assertEquals(3, firings.count { !it.nag })
        assertTrue(firings.any { it.nag })
    }

    @Test
    fun `nag keys are stable across plans of the same snapshot`() {
        val options = nagOptions(TaskNagCadence.Daily)
        val first = plan(tasks = listOf(overdue), options = options).filter { it.nag }
        val later = plan(tasks = listOf(overdue), options = options, at = now.plusSeconds(1800)).filter { it.nag }

        assertEquals(first.map { it.key }, later.map { it.key })
    }

    @Test
    fun `daily nags keep their local hour across the autumn clock change`() {
        val before = LocalDateTime.of(2026, 10, 24, 20, 0).atZone(zone).toInstant()
        val old = task(id = "t-dst", due = LocalDate.of(2026, 10, 20), reminder = Reminder(0))
        val nags = plan(tasks = listOf(old), options = nagOptions(TaskNagCadence.Daily), at = before).filter { it.nag }

        assertTrue(nags.any { it.at.atZone(zone).toLocalDate() == LocalDate.of(2026, 10, 26) })
        assertTrue(nags.all { it.at.atZone(zone).toLocalTime() == LocalTime.of(9, 0) })
    }

    @Test
    fun `a task leaving the plan resolves its nag notification`() {
        val options = nagOptions(TaskNagCadence.Daily)
        val a = task(id = "a", due = LocalDate.of(2026, 9, 12), reminder = Reminder(0))
        val b = task(id = "b", due = LocalDate.of(2026, 9, 12), reminder = Reminder(0))
        val stored = plan(tasks = listOf(a, b), options = options)
        val aOnly = plan(tasks = listOf(a), options = options)

        val partly = NagResolution.between(stored, aOnly)
        assertEquals(listOf(stored.first { it.recordId == "b" }.notificationId), partly.notificationIds)
        assertEquals(false, partly.allGone)

        val none = NagResolution.between(stored, emptyList())
        assertEquals(2, none.notificationIds.size)
        assertEquals(true, none.allGone)

        assertEquals(NagResolution(emptyList(), allGone = false), NagResolution.between(emptyList(), stored))
    }

    private fun event(
        id: String = "evt-1",
        start: LocalDateTime? = null,
        allDay: Boolean = false,
        date: LocalDate? = null,
        recurrence: String? = null,
        calendarId: String = "work",
        location: String? = "Studio",
        reminders: List<Reminder> = emptyList(),
    ) = CalEvent(
        id = id,
        title = "Design review",
        color = 0xFF5B7FB5,
        start = start,
        durationMinutes = if (allDay) null else 60,
        allDay = allDay,
        date = date,
        recurrence = recurrence,
        location = location,
        calendarId = calendarId,
        reminders = reminders,
        uid = id.substringBefore('@'),
    )

    private fun task(
        id: String = "task-1",
        due: LocalDate?,
        dueTime: LocalTime? = null,
        reminder: Reminder? = null,
        done: Boolean = false,
        calendarId: String = "personal",
    ) = CalTask(
        id = id,
        title = "Buy flowers",
        color = 0xFFC2697F,
        due = due,
        done = done,
        category = "Personal",
        dueTime = dueTime,
        reminder = reminder,
        uid = id,
        calendarId = calendarId,
    )
}
