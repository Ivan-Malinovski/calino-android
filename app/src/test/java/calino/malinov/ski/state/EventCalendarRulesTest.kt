package calino.malinov.ski.state

import calino.malinov.ski.data.model.RecurrenceEditScope
import calino.malinov.ski.data.repository.CalinoCalendar
import calino.malinov.ski.data.repository.FixtureCalendars
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventCalendarRulesTest {
    private val work = CalinoCalendar("https://dav.invalid/work/", "Work", 0xFF5B7FB5)
    private val home = CalinoCalendar("https://dav.invalid/home/", "Home", 0xFFC2697F)
    private val holidays = CalinoCalendar("https://dav.invalid/holidays/", "Holidays", 0xFF6E8F72, readOnly = true)
    private val tasksOnly = CalinoCalendar("https://dav.invalid/tasks/", "Tasks", 0xFFBF944E, components = setOf("VTODO"))
    private val device = CalinoCalendar("android:7", "Phone", 0xFF000000)

    private fun ids(list: List<CalinoCalendar>) = list.map { it.id }

    @Test fun onlyWritableEventCalendarsAreOfferedAsMoveDestinations() {
        val offered = eventDestinationCalendars(
            listOf(work, home, holidays, tasksOnly, device),
            currentCalendarId = work.id,
        )
        assertEquals(listOf(work.id, home.id), ids(offered))
    }

    @Test fun theCalendarAnEventAlreadyLivesInStaysNamedEvenWhenItIsNoLongerAnEligibleDestination() {
        val offered = eventDestinationCalendars(listOf(work, holidays), currentCalendarId = holidays.id)
        assertEquals(listOf(work.id, holidays.id), ids(offered))
    }

    @Test fun aDeviceCalendarEventKeepsOnlyItsOwnCalendar() {
        val offered = eventDestinationCalendars(listOf(work, device), currentCalendarId = device.id)
        assertEquals(listOf(device.id), ids(offered))
    }

    @Test fun aNewEventMayStillBeFiledInAWritableDeviceCalendar() {
        val offered = eventDestinationCalendars(listOf(work, device), currentCalendarId = null)
        assertEquals(listOf(work.id, device.id), ids(offered))
    }

    @Test fun aSampleCalendarTheyTurnedOffIsNotOfferedButTheOnesLeftAre() {
        val offered = eventDestinationCalendars(
            FixtureCalendars,
            currentCalendarId = null,
            hiddenSampleCalendarIds = setOf("personal"),
        )
        assertEquals(listOf("work", "travel"), ids(offered))
    }

    @Test fun anEventInATurnedOffSampleCalendarStillShowsItsOwnCalendarForEditing() {
        val offered = eventDestinationCalendars(
            FixtureCalendars,
            currentCalendarId = "personal",
            hiddenSampleCalendarIds = setOf("personal"),
        )
        assertTrue("personal" in ids(offered))
    }

    @Test fun turningEverySampleCalendarOffLeavesNothingToFileANewEventIn() {
        val offered = eventDestinationCalendars(
            FixtureCalendars,
            currentCalendarId = null,
            hiddenSampleCalendarIds = FixtureCalendars.map { it.id }.toSet(),
        )
        assertTrue(offered.isEmpty())
        assertNull(defaultEventCalendarId(offered, "personal"))
    }

    @Test fun noCalendarsAtAllIsAnEmptyListNotTheSampleCalendars() {
        // What a connected account with every calendar switched off reports.
        assertTrue(eventDestinationCalendars(emptyList(), currentCalendarId = null).isEmpty())
    }

    @Test fun theDefaultIsThePreferredCalendarIfOfferedOtherwiseTheFirst() {
        val offered = listOf(work, home)
        assertEquals(home.id, defaultEventCalendarId(offered, home.id))
        // The editor's stale placeholder ("personal") must not survive.
        assertEquals(work.id, defaultEventCalendarId(offered, "personal"))
        assertEquals(work.id, defaultEventCalendarId(offered, null))
    }

    @Test fun changingTheCalendarOfARepeatingEventMovesTheSeriesButChangingNothingDoesNot() {
        assertTrue(calendarChangeMovesSeries(work.id, home.id, repeats = true))
        assertFalse(calendarChangeMovesSeries(work.id, work.id, repeats = true))
        assertFalse(calendarChangeMovesSeries(work.id, home.id, repeats = false))
    }

    @Test fun movingSelectsTheEntireSeriesAndRevertingRestoresTheStartingScope() {
        // An occurrence opens on "this event"; picking another calendar must not leave it there.
        val moving = scopeAfterCalendarChange(RecurrenceEditScope.This, RecurrenceEditScope.This, movesSeries = true)
        assertEquals(RecurrenceEditScope.All, moving)
        val reverted = scopeAfterCalendarChange(RecurrenceEditScope.This, moving, movesSeries = false)
        assertEquals(RecurrenceEditScope.This, reverted)
        // A scope the person chose themselves while not moving is left alone.
        assertEquals(
            RecurrenceEditScope.Future,
            scopeAfterCalendarChange(RecurrenceEditScope.This, RecurrenceEditScope.Future, movesSeries = false),
        )
    }
}
