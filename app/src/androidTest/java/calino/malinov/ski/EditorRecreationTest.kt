package calino.malinov.ski

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

/** A change in the system font scale recreates the Activity while the editor is open. */
@RunWith(AndroidJUnit4::class)
class EditorRecreationTest : CalinoUiTest() {
    private val add = "Add on Mon, 18 May. Swipe up for views"

    @Test fun recreationPreservesTitleTimesAndUnsavedChangesUntilDiscard() {
        val title = "Book club tomorrow at 10:00 for 90 min"
        compose.onNodeWithContentDescription(add).performClick()
        compose.onNodeWithContentDescription("Title, event").performTextInput(title)
        Espresso.closeSoftKeyboard()
        awaitDescribed("End time, 11:30 AM")

        compose.activityRule.scenario.recreate()

        awaitDescribed("Title, event")
        compose.onNodeWithContentDescription("Title, event").assertTextContains(title)
        compose.onNodeWithContentDescription("Start date, Tue, 19 May").assertIsDisplayed()
        compose.onNodeWithContentDescription("Start time, 10:00 AM").assertIsDisplayed()
        compose.onNodeWithContentDescription("End time, 11:30 AM").assertIsDisplayed()
        compose.onNodeWithContentDescription("Cancel editor").performClick()
        compose.onNodeWithText("Save your changes?").assertIsDisplayed()
        compose.onNodeWithContentDescription("Discard changes and close").performClick()
        awaitNoDescribed("Title, event")

        awaitDescribed(add)
        compose.onNodeWithContentDescription(add).performClick()
        awaitDescribed("Title, event")
        compose.onNodeWithText(title).assertDoesNotExist()
        compose.onNodeWithContentDescription("Cancel editor").performClick()
        awaitNoDescribed("Title, event")
    }

    @Test fun recreationKeepsTheOriginalBaselineForAPrefilledEvent() {
        compose.onNodeWithContentDescription("Design review, 10:00 AM, Studio").performClick()
        awaitDescribed("Open event")
        compose.onNodeWithContentDescription("Open event").performClick()
        awaitDescribed("Title, event")

        compose.activityRule.scenario.recreate()

        awaitDescribed("Title, event")
        compose.onNodeWithContentDescription("Title, event").assertTextContains("Design review")
        compose.onNodeWithContentDescription("Cancel editor").performClick()
        awaitNoDescribed("Title, event")
        compose.onNodeWithText("Save your changes?").assertDoesNotExist()
    }
}
