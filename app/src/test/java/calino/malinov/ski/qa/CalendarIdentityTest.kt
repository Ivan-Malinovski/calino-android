package calino.malinov.ski.qa

import calino.malinov.ski.data.model.CalDavAccount
import calino.malinov.ski.data.model.CalDavCalendar
import calino.malinov.ski.data.model.CalDavForm
import calino.malinov.ski.data.repository.CalDavAccountPersistence
import calino.malinov.ski.data.repository.CalDavAccountStore
import calino.malinov.ski.data.repository.CalinoCalendar
import calino.malinov.ski.ui.components.CalendarVisibilityChange
import calino.malinov.ski.ui.components.SidebarCalendarRow
import calino.malinov.ski.ui.components.calendarVisibilityChanges
import calino.malinov.ski.ui.surfaces.eventCalendarToName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Issue 32: naming an event's calendar, and changing many calendars' visibility at once. */
class CalendarIdentityTest {
    private val work = CalinoCalendar("work", "Work", 0xFFBF944E)
    private val family = CalinoCalendar("family", "Family", 0xFFC2697F)

    @Test
    fun `an event's calendar is named only when there is more than one to tell apart`() {
        assertEquals(work, eventCalendarToName(listOf(work, family), "work"))
        assertNull(eventCalendarToName(listOf(work), "work"))
        assertNull(eventCalendarToName(emptyList(), "work"))
    }

    @Test
    fun `hidden calendars still count towards there being more than one`() {
        val hidden = family.copy(visible = false)
        assertEquals(work, eventCalendarToName(listOf(work, hidden), "work"))
    }

    @Test
    fun `an event in a calendar the list does not know gets no row`() {
        assertNull(eventCalendarToName(listOf(work, family), "gone"))
    }

    private fun row(id: String, accountId: String? = "dav") =
        SidebarCalendarRow(accountId, CalinoCalendar(id, id, 0xFF5B7FB5))

    private val rows = listOf(row("a"), row("b"), row("c"), row("fixture", accountId = null))

    @Test
    fun `show all changes only the calendars that were hidden`() {
        val visible = mapOf("a" to true, "b" to false, "c" to false, "fixture" to true)
        val changes = calendarVisibilityChanges(rows, { visible.getValue(it.calendar.id) }) { true }
        assertEquals(
            listOf(CalendarVisibilityChange("dav", "b", true), CalendarVisibilityChange("dav", "c", true)),
            changes,
        )
    }

    @Test
    fun `show only one hides every other calendar and keeps that one`() {
        val visible = mapOf("a" to true, "b" to true, "c" to false, "fixture" to true)
        val changes = calendarVisibilityChanges(rows, { visible.getValue(it.calendar.id) }) { it.calendar.id == "b" }
        assertEquals(
            listOf(
                CalendarVisibilityChange("dav", "a", false),
                CalendarVisibilityChange(null, "fixture", false),
            ),
            changes,
        )
    }

    @Test
    fun `nothing to change gives no changes and so no write`() {
        assertEquals(emptyList<CalendarVisibilityChange>(), calendarVisibilityChanges(rows, { true }) { true })
    }

    @Test
    fun `undoing a solo restores the previous visibility exactly`() {
        val before = mapOf("a" to true, "b" to false, "c" to true, "fixture" to false)
        var now = before.toMutableMap()
        calendarVisibilityChanges(rows, { now.getValue(it.calendar.id) }) { it.calendar.id == "c" }
            .forEach { now[it.calendarId] = it.visible }
        assertEquals(mapOf("a" to false, "b" to false, "c" to true, "fixture" to false), now)
        calendarVisibilityChanges(rows, { now.getValue(it.calendar.id) }) { before.getValue(it.calendar.id) }
            .forEach { now[it.calendarId] = it.visible }
        assertEquals(before, now)
    }

    @Test
    fun `the store sets many calendars in one persisted write`() {
        var saves = 0
        var saved = emptyList<CalDavAccount>()
        val persistence = object : CalDavAccountPersistence {
            override fun load() = saved
            override fun save(accounts: List<CalDavAccount>) { saves++; saved = accounts }
        }
        val store = CalDavAccountStore(persistence)
        val account = store.addAccount(
            CalDavForm("https://dav.example.test/", "user", "pass"),
            listOf(
                CalDavCalendar("https://dav.example.test/a/", "A", 0xFF5B7FB5),
                CalDavCalendar("https://dav.example.test/b/", "B", 0xFFC2697F),
                CalDavCalendar("https://dav.example.test/c/", "C", 0xFF5D9A78),
            ),
        )
        val before = saves
        store.updateCalendarsVisibility(
            mapOf(
                account.id to mapOf(
                    "https://dav.example.test/a/" to false,
                    "https://dav.example.test/c/" to false,
                ),
                "unknown-account" to mapOf("x" to false),
            ),
        )
        assertEquals(1, saves - before)
        assertEquals(
            listOf(false, true, false),
            saved.single().calendars.map { it.visible },
        )
    }

    @Test
    fun `an empty change is not written at all`() {
        var saves = 0
        val store = CalDavAccountStore(object : CalDavAccountPersistence {
            override fun load() = emptyList<CalDavAccount>()
            override fun save(accounts: List<CalDavAccount>) { saves++ }
        })
        store.updateCalendarsVisibility(emptyMap())
        assertEquals(0, saves)
    }
}
