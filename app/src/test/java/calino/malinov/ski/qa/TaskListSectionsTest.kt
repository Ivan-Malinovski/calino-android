package calino.malinov.ski.qa

import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.data.repository.FixtureRepository
import calino.malinov.ski.state.TaskGrouping
import calino.malinov.ski.state.TaskListSections
import calino.malinov.ski.state.TaskSectionKey
import calino.malinov.ski.state.taskCategoryOptions
import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskListSectionsTest {
    private val today = LocalDate.of(2026, 5, 18)
    private fun task(id: String, category: String?, due: LocalDate? = today, parent: String? = null, done: Boolean = false) =
        CalTask(id, id, 0L, due, done, category, parentTaskId = parent)

    private fun project(
        tasks: List<CalTask>, grouping: TaskGrouping = TaskGrouping.Category, filter: String? = null,
        completed: Boolean = false, limit: Int? = null, collapsed: Set<String> = emptySet(),
    ) = TaskListSections(tasks, taskCategoryOptions(tasks, tasks, Locale.ENGLISH), grouping, filter, completed, limit, collapsed) {
        taskBucket(it, today)
    }

    @Test fun categoriesMergeCaseAndWhitespaceAndKeepUncategorizedLast() {
        val tasks = listOf(task("older", " work ", today.minusDays(1)), task("meeting", "Work"), task("home", "Home"), task("blank", " "), task("null", null))
        val options = taskCategoryOptions(tasks, tasks.take(2), Locale.ENGLISH)
        assertEquals(listOf("Home" to 0, "Work" to 2, "" to 0), options.map { it.label to it.count })
        val list = project(tasks)
        assertEquals(listOf("home", "older", "meeting", "blank", "null"), list.rows.map { it.id })
        assertEquals(listOf("blank", "null"), project(tasks, filter = "").rows.map { it.id })
        assertFalse(project(tasks, filter = "not-present").hasMatches)
    }

    @Test fun collapseOnlyHidesContiguousChildrenInTheSameSection() {
        val parent = task("parent", "Home")
        val child = task("child", "Home", parent = parent.id)
        val cross = task("cross", "Errands", parent = parent.id)
        val grandchild = task("grandchild", "Home", parent = cross.id)
        val tasks = listOf(parent, child, cross, grandchild)
        val grouped = project(tasks, collapsed = setOf(parent.id))
        assertEquals(listOf("cross", "grandchild", "parent"), grouped.rows.map { it.id })
        assertTrue(grouped.sharesSection(parent, child))
        assertFalse(grouped.sharesSection(parent, cross))
        assertFalse(grouped.allowPeeks)
        val filtered = project(tasks, grouping = TaskGrouping.DueDate, filter = "errands", collapsed = setOf(parent.id))
        assertEquals(listOf(cross), filtered.rows)
        assertFalse(filtered.allowPeeks)
    }

    @Test fun allHasOneCompletedPreviewButCompletedCanGroupByCategory() {
        val open = task("open", "Home")
        val done = listOf(task("early", "Work", today.minusDays(1), done = true), task("late", "Home", done = true))
        val all = project(listOf(open) + done, limit = 1)
        assertEquals(listOf(open, done[0]), all.rows)
        assertTrue(all.sections.last().isCompletedHistory)
        assertEquals(2, all.sections.last().tasks.size)
        val completed = project(done, completed = true)
        assertEquals(listOf(TaskSectionKey.Category("home"), TaskSectionKey.Category("work")), completed.sections.map { it.key })
        assertEquals(done.reversed(), completed.rows)
    }

    @Test fun previewFixturesExerciseBothKindsOfSubtasksWithoutChangingStableFixtures() {
        val stable = FixtureRepository().snapshot().tasks
        val samples = FixtureRepository(includePreviewSamples = true).snapshot().tasks
        assertFalse(stable.any { it.id.startsWith("task-preview-") })
        val parent = samples.single { it.id == "task-preview-courtyard" }
        val children = samples.filter { it.parentTaskId == parent.id }
        assertEquals(setOf("Home", "Errands"), children.map { it.category }.toSet())
        assertTrue(samples.any { it.id.startsWith("task-preview-") && it.category == null })
        assertTrue(samples.any { it.id.startsWith("task-preview-") && it.done })
    }
}
