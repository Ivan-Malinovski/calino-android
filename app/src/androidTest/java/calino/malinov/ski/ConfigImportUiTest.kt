package calino.malinov.ski

import androidx.compose.ui.test.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ConfigImportUiTest : CalinoUiTest() {
    @Test fun insecureSourceCanBeCorrectedOrDismissedWithoutConnecting() {
        compose.openRoute("Settings")
        compose.onNodeWithTag("Settings section rail").performScrollToIndex(3)
        compose.onNodeWithContentDescription("Calendars & sync settings").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Open calendars and accounts").performScrollTo().performClick()
        compose.onNodeWithTag("Calendar accounts").performScrollToNode(hasText("Import accounts"))
        compose.onNodeWithText("Import accounts").performClick()
        awaitDescribed("Close account import")
        compose.onNodeWithText("Choose file").assertHasClickAction()
        val field = compose.onNodeWithContentDescription("HTTPS instance or config URL")
        field.performTextInput("http://calendar.invalid")
        compose.onNodeWithText("Load configuration").performScrollTo().performClick()
        val message = "Enter an HTTPS address without credentials, query or fragment."
        compose.waitUntil(5_000) { compose.onAllNodesWithText(message).fetchSemanticsNodes().isNotEmpty() }
        field.performTextReplacement("https://calendar.invalid/prefix")
        compose.onNodeWithText(message).assertDoesNotExist()
        compose.onNodeWithContentDescription("Close account import").performClick()
        awaitNoDescribed("Close account import")
        compose.onNodeWithText("Import accounts").performClick()
        awaitDescribed("Close account import")
        compose.onNodeWithText("Load configuration").assertIsNotEnabled()
    }
}
