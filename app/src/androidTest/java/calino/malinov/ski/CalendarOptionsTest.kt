package calino.malinov.ski

import androidx.compose.ui.test.*
import androidx.test.espresso.Espresso
import calino.malinov.ski.data.CalinoContainer
import calino.malinov.ski.data.model.PartialBirthday
import calino.malinov.ski.util.CalinoDefaultView
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarOptionsTest : CalinoUiTest() {
    private fun enable(label: String) {
        compose.openRoute("Settings")
        compose.onNodeWithContentDescription("Display settings").performScrollTo().performClick()
        compose.onNodeWithContentDescription("$label toggle").performScrollTo().assertIsOff().performClick()
        compose.waitForIdle()
    }

    @Test fun backStillStepsThroughZoomByDefault() {
        zoomTo(2)
        Espresso.pressBack()
        compose.waitForIdle()
        assertEquals(1, currentZoomLevel())
        Espresso.pressBack()
        compose.waitForIdle()
        assertEquals(0, currentZoomLevel())
    }

    @Test fun directBackLeavesTheCalendarWithoutSteppingThroughZoom() {
        enable("Exit calendar on Back")
        compose.openRoute("Month")
        compose.activityRule.scenario.recreate()
        zoomTo(2)
        val scenario = compose.activityRule.scenario
        Espresso.pressBackUnconditionally()
        compose.waitUntil(5000) { !scenario.state.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED) }
    }

    @Test fun tasksRootStillStartsUndated() {
        compose.openRoute("Tasks")
        compose.onNodeWithContentDescription("New task. Swipe up for views").performClick()
        compose.onNodeWithContentDescription("Title, task").performTextInput("Buy milk")
        compose.onNodeWithContentDescription("Due date: Add due date").assertExists()
    }

    @Test fun taskTapFocusesTheTitleWhenEnabled() {
        enable("Edit tasks on tap")
        compose.openRoute("Tasks")
        compose.onNodeWithContentDescription("Open task: Review calendar notes").performTouchInput { click() }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Task title").assertIsFocused().performTextReplacement("Modified title")
        compose.onNodeWithContentDescription("Save task").assertIsDisplayed()
    }

    @Test fun monthOnlyBirthdayIsSavedWithoutAYear() {
        compose.openRoute("Contacts")
        compose.onNodeWithContentDescription("Open contact Ada Lovelace").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Edit contact").performClick()
        compose.onNodeWithContentDescription("Birthday").performScrollTo().performTextReplacement("03")
        Espresso.closeSoftKeyboard()
        compose.onNodeWithContentDescription("Save contact").performClick()
        val repo = CalinoContainer.get(compose.activity).fixtureRepository
        compose.waitUntil(5000) { repo.snapshot().contacts.any { it.partialBirthday == PartialBirthday(3) } }
        compose.waitUntil(5000) { !compose.hasDescribedNode("Cancel contact editing") }
        if (!compose.hasDescribedNode("Edit contact")) {
            compose.onNodeWithContentDescription("Open contact Ada Lovelace").performScrollTo().performClick()
        }
        compose.onNodeWithText("March").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Calendar reminders use the first of the month.").assertIsDisplayed()
    }

    @Test fun journalsCanSwitchBetweenTagAndDate() {
        compose.openRoute("Journal")
        compose.onNodeWithContentDescription("Group by tag").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Ideas · 1").assertIsDisplayed()
        compose.onNodeWithText("Personal · 3").assertIsDisplayed()
        compose.onNodeWithContentDescription("Group by date").assertIsDisplayed().performClick()
        compose.onNodeWithContentDescription("Group by tag").assertIsDisplayed()
    }
}

class AgendaTaskDateTest : CalinoUiTest(CalinoDefaultView.Agenda) {
    @Test fun taskKeepsTheDayHighlightedOnThePill() {
        compose.onNodeWithTag("agenda-month-list").performScrollToIndex(0)
        compose.waitForIdle()
        val pill = compose.onNodeWithContentDescription(". Swipe up for views", substring = true)
        val label = pill.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.ContentDescription].first()
        val day = label.substringAfter("Add on ").substringBefore(".")
        val date = LocalDate.of(2026, 5, day.substringAfter(", ").substringBefore(" ").toInt())
        compose.onNodeWithContentDescription("Views, current: Agenda").performTouchInput { longClick() }
        compose.onNodeWithContentDescription("Add").performClick()
        compose.onNodeWithContentDescription("New task").performClick()
        compose.onNodeWithContentDescription("Due date: $day").assertExists()
        val repo = CalinoContainer.get(compose.activity).fixtureRepository
        val title = "Buy milk for Max"
        compose.onNodeWithContentDescription("Title, task").performTextInput(title)
        compose.onNodeWithContentDescription("Save editor").performClick()
        compose.waitUntil(5000) { repo.snapshot().tasks.any { it.title == title } }
        assertEquals(date, repo.snapshot().tasks.single { it.title == title }.due)
    }
}
