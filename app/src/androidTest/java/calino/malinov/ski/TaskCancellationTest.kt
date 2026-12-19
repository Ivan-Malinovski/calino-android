package calino.malinov.ski

import androidx.compose.ui.test.*
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Test

class TaskCancellationTest : CalinoUiTest() {
    private fun capture(name: String) {
        if (InstrumentationRegistry.getArguments().getString("captureTasks") != "true") return
        compose.waitForIdle()
        Thread.sleep(400)
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("screencap -p /sdcard/Download/android-$name.png").use {
                android.os.ParcelFileDescriptor.AutoCloseInputStream(it).readBytes()
            }
    }

    private fun tasks() {
        compose.openRoute("Tasks")
        compose.waitForIdle()
        if (compose.hasDescribedNode("Dismiss sample calendar notice")) {
            compose.onNodeWithContentDescription("Dismiss sample calendar notice").performClick()
        }
    }

    @Test fun cancelAndReopen() {
        tasks()
        val title = "Review calendar notes"
        compose.onNodeWithContentDescription("Open task: $title").performClick()
        compose.waitForIdle()
        capture("header")
        compose.onNodeWithContentDescription("Status").performClick()
        compose.waitForIdle()
        capture("status")
        compose.onNodeWithText("Cancelled").performClick()
        capture("editor")
        compose.onNodeWithContentDescription("Save task").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Task filter: Closed").performClick()
        compose.waitForIdle()
        val reopen = "Cancelled, Reopen $title"
        compose.onNodeWithTag("task-list").performScrollToNode(hasContentDescription(reopen))
        compose.onNodeWithContentDescription(reopen).assertIsDisplayed()
        capture("closed")
        compose.onNodeWithContentDescription(reopen).performClick()
        compose.waitUntil(5000) { !compose.hasDescribedNode(reopen) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Task filter: Active").performClick()
        compose.onNodeWithTag("task-list").performScrollToNode(hasContentDescription("Complete $title"))
        compose.onNodeWithContentDescription("Complete $title").assertIsDisplayed()
        capture("reopened")
    }

    @Test fun recurringCancellationMenu() {
        tasks()
        val row = hasContentDescription("Open task: Water the plants")
        compose.onNodeWithTag("task-list").performScrollToNode(row)
        compose.onAllNodes(row)[0].performTouchInput { longClick() }
        capture("recurrence")
        compose.onNodeWithText("Cancel entire series").assertIsDisplayed()
        compose.onNodeWithText("Cancel this occurrence").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Task filter: Closed").performClick()
        val reopen = "Cancelled, Reopen Water the plants"
        compose.onNodeWithTag("task-list").performScrollToNode(hasContentDescription(reopen))
        compose.onNodeWithContentDescription(reopen).assertIsDisplayed()
        capture("occurrence")
        compose.onNodeWithContentDescription(reopen).performClick()
        compose.waitUntil(5000) { !compose.hasDescribedNode(reopen) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription(reopen).assertDoesNotExist()
    }

    @Test fun cancelledSeriesCanBeReopened() {
        tasks()
        val row = hasContentDescription("Open task: Water the plants")
        compose.onNodeWithTag("task-list").performScrollToNode(row)
        compose.onAllNodes(row)[0].performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Status").performClick()
        compose.onNodeWithText("Cancelled").performClick()
        compose.onNodeWithText("Entire series").performScrollTo().performClick()
        capture("scope")
        compose.onNodeWithContentDescription("Save task").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Task filter: Closed").performClick()
        compose.waitForIdle()
        val reopen = "Cancelled, Reopen Water the plants"
        compose.onNodeWithTag("task-list").performScrollToNode(hasContentDescription(reopen))
        compose.onNodeWithContentDescription(reopen).performClick()
        compose.waitUntil(5000) { !compose.hasDescribedNode(reopen) }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Cancel task editing").assertDoesNotExist()
        compose.onNodeWithContentDescription("Task filter: Active").performClick().assertIsSelected()
        compose.waitForIdle()
        capture("series-reopened")
        compose.onNodeWithTag("task-list").performScrollToNode(row)
        compose.onAllNodes(row)[0].assertIsDisplayed()
    }

    @Test fun hideClosedSetting() {
        compose.openRoute("Settings")
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Events & tasks settings").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Hide completed or cancelled tasks toggle").performScrollTo().assertIsDisplayed()
        capture("settings")
    }

    @Test fun cancellationMenu() {
        tasks()
        compose.onNodeWithContentDescription("Open task: Review calendar notes").performTouchInput { longClick() }
        capture("menu")
        compose.onNodeWithText("Cancel task").assertIsDisplayed()
    }
}
