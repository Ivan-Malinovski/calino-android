package calino.malinov.ski.qa

import calino.malinov.ski.data.model.placementDate
import calino.malinov.ski.data.repository.FixtureRepository
import calino.malinov.ski.state.SampleClock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The sample calendar follows the current week instead of sitting in May 2026.
 * A whole-week shift must leave every weekday, weekly rule and relative offset
 * exactly as authored; the frozen default is what the rest of the suite uses.
 */
class SampleAnchorTest {
    private val frozen = FixtureRepository()
    private val later = LocalDate.of(2026, 12, 7) // a Monday
    private val shifted = FixtureRepository(anchor = later)
    private val days = java.time.temporal.ChronoUnit.DAYS.between(FixtureRepository.FixtureDate, later)

    @After
    fun unfreeze() {
        SampleClock.frozen = false
    }

    @Test
    fun `the default sample is the frozen May 2026 layout`() {
        assertEquals(LocalDate.of(2026, 5, 18), FixtureRepository.FixtureDate)
        assertEquals(DayOfWeek.MONDAY, FixtureRepository.FixtureDate.dayOfWeek)
        val design = frozen.events().first { it.id == "evt-design" }
        assertEquals(FixtureRepository.FixtureDate, design.start!!.toLocalDate())
    }

    @Test
    fun `every event moves by the same whole weeks`() {
        assertEquals(0L, days % 7)
        val before = frozen.events().associateBy { it.id }
        val after = shifted.events().associateBy { it.id }
        assertEquals(before.keys, after.keys)
        before.forEach { (id, old) ->
            val new = after.getValue(id)
            // The New York event is converted through the device zone, so a DST
            // change between the two dates may move its wall-clock time but not its day count.
            if (id == "evt-ny-sync") return@forEach
            assertEquals(id, old.placementDate()!!.plusDays(days), new.placementDate())
            assertEquals(id, old.endDate?.plusDays(days), new.endDate)
            assertEquals(id, old.start?.toLocalTime(), new.start?.toLocalTime())
            assertEquals(id, old.placementDate()!!.dayOfWeek, new.placementDate()!!.dayOfWeek)
        }
    }

    @Test
    fun `weekly series end the same distance ahead`() {
        val format = DateTimeFormatter.ofPattern("yyyyMMdd")
        val rule = shifted.events().first { it.id == "evt-design" }.recurrence!!
        assertTrue(rule, rule.contains("UNTIL=${LocalDate.of(2026, 6, 30).plusDays(days).format(format)}T235959Z"))
        assertTrue(rule, rule.contains("BYDAY=MO"))
    }

    @Test
    fun `tasks and journal entries keep their offsets from the anchor`() {
        val tasks = shifted.snapshot().tasks.associateBy { it.id }
        assertEquals(later, tasks.getValue("task-inbox").due)
        assertEquals(later.minusDays(2), tasks.getValue("task-overdue").due)
        assertEquals(LocalDate.of(2026, 5, 28).plusDays(days), tasks.getValue("task-renew").due)
        val journals = shifted.snapshot().journals.associateBy { it.id }
        assertEquals(later, journals.getValue("journal-1").date)
        assertEquals(LocalDate.of(2026, 5, 22).plusDays(days), journals.getValue("journal-may-22").date)
    }

    @Test
    fun `the clock follows the week in the app and freezes for the device suite`() {
        SampleClock.frozen = false
        val live = SampleClock.anchor()
        assertEquals(DayOfWeek.MONDAY, live.dayOfWeek)
        assertTrue(!live.isAfter(SampleClock.today()) && SampleClock.today().isBefore(live.plusDays(7)))

        SampleClock.frozen = true
        assertEquals(FixtureRepository.FixtureDate, SampleClock.anchor())
        assertEquals(LocalDate.of(2026, 5, 18), SampleClock.today())
    }
}
