package calino.malinov.ski

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.data.model.EditorDraft
import calino.malinov.ski.data.model.NewTask
import calino.malinov.ski.data.model.blankEditorDraft
import calino.malinov.ski.data.model.editorDraftFor
import calino.malinov.ski.data.parser.PocQuickAddKind
import calino.malinov.ski.design.CalinoTheme
import calino.malinov.ski.ui.surfaces.EditorSurface
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDueTimeTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val today = LocalDate.of(2026, 5, 18)
    private val saved = AtomicReference<NewTask?>()

    private fun clearTime(draft: EditorDraft) {
        compose.setContent {
            CalinoTheme {
                EditorSurface(initial = draft, baseDate = today, onSave = { saved.set(it.toNewTask()); true })
            }
        }
        compose.onNodeWithContentDescription("Show date options").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Due time, Remove due time").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Due time, Remove due time").assertDoesNotExist()
        compose.onNodeWithContentDescription("Due time: Add time").assertIsEnabled()
    }

    private fun save(): NewTask {
        compose.onNodeWithContentDescription("Save editor").assertIsEnabled().performClick()
        compose.waitUntil(5_000) { saved.get() != null }
        return checkNotNull(saved.get())
    }

    @Test fun clearingParsedTimeKeepsDayThroughTitleEdits() {
        clearTime(blankEditorDraft(PocQuickAddKind.Task, today, "Call Alex tomorrow at 17:00"))
        compose.onNodeWithContentDescription("Title, task").performTextReplacement("Call Sam at 17:00")
        val task = save()
        assertEquals(today.plusDays(1), task.due)
        assertNull(task.dueTime)
    }

    @Test fun clearingTimeOnSavedTaskKeepsBothDates() {
        val due = today.plusDays(4)
        val task = CalTask("pack", "Pack", 1L, due, dueTime = LocalTime.NOON, startDate = today)
        clearTime(editorDraftFor(task, today))
        val edited = save()
        assertEquals(today, edited.startDate)
        assertEquals(due, edited.due)
        assertNull(edited.dueTime)
    }
}
