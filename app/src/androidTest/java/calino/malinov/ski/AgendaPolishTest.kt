package calino.malinov.ski

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import calino.malinov.ski.data.model.CalEvent
import calino.malinov.ski.design.CalinoTheme
import calino.malinov.ski.state.CalinoPreferences
import calino.malinov.ski.state.LocalCalinoPreferences
import calino.malinov.ski.ui.components.AgendaRow
import calino.malinov.ski.ui.surfaces.AgendaDayBlock
import calino.malinov.ski.ui.surfaces.AgendaScreen
import calino.malinov.ski.util.CalinoDefaultView
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

class AgendaPolishTest : CalinoUiTest(CalinoDefaultView.Agenda) {
    private val todayHeader = hasAnyAncestor(hasTestTag("agenda-month-list")) and
        hasContentDescription("Add on May 18, 2026")

    @Test fun todayRepositionsTheListAndTheAddPillAfterScrolling() {
        compose.onNodeWithTag("agenda-month-list").performScrollToIndex(0)
        compose.onNode(todayHeader).assertDoesNotExist()
        compose.onNodeWithContentDescription("Go to today").performClick()
        assertToday()

        // A second jump should also work when May is a retained neighbour.
        compose.onNodeWithTag("agenda-month-list").performScrollToIndex(0)
        compose.onNodeWithContentDescription("Next month").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Go to today").performClick()
        assertToday()
    }

    private fun assertToday() {
        compose.waitForIdle()
        compose.onNode(todayHeader).assertIsDisplayed()
        compose.onNodeWithContentDescription("Add on Mon, 18 May. Swipe up for views").assertIsDisplayed()
        compose.onNodeWithContentDescription("Go to today").assertDoesNotExist()
    }
}

class EmptyAgendaTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(CalinoResetRule()).around(compose)

    @Test fun requestedDayOwnsAddUntilTheListMoves() {
        val today = CalinoTestActions.FixtureDate
        var selected = today
        compose.setContent {
            CalinoTheme {
                AgendaScreen(
                    events = emptyList(),
                    tasks = emptyList(),
                    initialDate = today,
                    onDateChanged = { selected = it },
                )
            }
        }
        compose.onNodeWithContentDescription("Add on May 18, 2026").assertIsDisplayed()
        compose.onNodeWithContentDescription("Go to today").assertDoesNotExist()
        compose.runOnIdle { assertEquals(today, selected) }

        compose.onNodeWithTag("agenda-month-list").performScrollToIndex(0)
        compose.onNodeWithContentDescription("Go to today").assertIsDisplayed().performClick()
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(today, selected) }
    }
}

class AgendaSubtitleTest {
    private val compose = createAndroidComposeRule<ComponentActivity>()
    @get:Rule val rules: RuleChain = RuleChain.outerRule(CalinoResetRule()).around(compose)

    @Test fun hiddenLocationsAreReplacedWithAccurateRecurrencesInTextAndSpeech() {
        val showLocations = mutableStateOf(true)
        val day = CalinoTestActions.FixtureDate
        val daily = CalEvent(
            id = "daily", title = "Planning", color = 0xff5b7fb5, calendarId = "work",
            start = day.atTime(10, 0), durationMinutes = 30, location = "Meeting room",
            recurrence = "FREQ=DAILY",
        )
        val custom = daily.copy(
            id = "custom", title = "Review", location = " ", recurrence = "FREQ=WEEKLY;INTERVAL=2",
        )
        compose.setContent {
            CalinoTheme {
                CompositionLocalProvider(
                    LocalCalinoPreferences provides CalinoPreferences(showLocations = showLocations.value),
                ) {
                    Column {
                        AgendaDayBlock(
                            day = day, events = listOf(daily), tasks = emptyList(),
                            onEventClick = null, onEventAction = null, onEventDrop = { _, _ -> },
                            onTaskClick = null, onTaskAction = { _, _ -> }, onTaskDrop = { _, _ -> },
                            onTaskDone = { _, _ -> }, onAdd = {},
                        )
                        AgendaRow(custom)
                    }
                }
            }
        }
        compose.onNodeWithText("Meeting room").assertIsDisplayed()
        compose.onNodeWithText("Repeating event").assertIsDisplayed()
        compose.runOnIdle { showLocations.value = false }
        compose.onNodeWithText("Meeting room").assertDoesNotExist()
        compose.onNodeWithContentDescription("Meeting room", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Every day").assertIsDisplayed()
        compose.onNodeWithContentDescription("Every day", substring = true).assertIsDisplayed()
    }
}
