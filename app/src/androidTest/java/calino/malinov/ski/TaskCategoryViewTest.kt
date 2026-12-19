package calino.malinov.ski

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskCategoryViewTest : CalinoUiTest() {
    @Test fun categoryGroupingIsRememberedAndFilteringKeepsParentReference() {
        compose.openRoute("Tasks")
        compose.onNodeWithText("OVERDUE ·", substring = true).assertIsDisplayed()
        openViewOptions()
        compose.onNodeWithText("Category").performClick()
        openViewOptions()
        compose.onNodeWithText("Filter by category").performClick()
        compose.onNodeWithText("Travel ·", substring = true).performClick()
        compose.onNodeWithText("TRAVEL ·", substring = true).assertIsDisplayed()
        val ferry = "Complete Book the ferry"
        compose.onNodeWithTag("task-list").performScrollToNode(hasContentDescription(ferry))
        compose.onNodeWithText("Plan weekend trip").assertIsDisplayed()

        compose.activityRule.scenario.recreate()
        if (!compose.hasDescribedNode("Task view options")) compose.openRoute("Tasks")
        compose.onNodeWithContentDescription("Task view options").assert(
            SemanticsMatcher("Category grouping remains selected") {
                it.config[SemanticsProperties.StateDescription].startsWith("Group: Category,")
            },
        )
        openViewOptions()
        compose.onNodeWithText("Due date").performClick()
        compose.onNodeWithText("OVERDUE ·", substring = true).assertIsDisplayed()
    }

    @Test fun categoryWithoutCompletedMatchesCanBeCleared() {
        compose.openRoute("Tasks")
        openViewOptions()
        compose.onNodeWithText("Filter by category").performClick()
        compose.onNodeWithText("Admin ·", substring = true).performClick()
        compose.onNodeWithContentDescription("Admin, Clear category").assertIsDisplayed()
        compose.onNodeWithContentDescription("Task filter: Completed").performClick()
        compose.onNodeWithText("No completed tasks in Admin").assertIsDisplayed()
        compose.onNodeWithContentDescription("Admin, Clear category").performClick()
        compose.onNodeWithText("COMPLETED ·", substring = true).assertIsDisplayed()
    }

    private fun openViewOptions() = compose.onNodeWithContentDescription("Task view options").performClick()
}
