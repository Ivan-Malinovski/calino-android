package calino.malinov.ski.state

import calino.malinov.ski.data.model.CalTask
import calino.malinov.ski.qa.TaskBucket
import java.text.Collator
import java.util.Locale

internal enum class TaskGrouping { DueDate, Category }

/** An empty key is No category. A null filter means all categories. */
internal fun CalTask.categoryKey(): String = category.orEmpty().trim().lowercase(Locale.ROOT)

internal data class TaskCategoryOption(val key: String, val label: String, val count: Int)

internal fun taskCategoryOptions(
    tasks: List<CalTask>,
    statusTasks: List<CalTask>,
    locale: Locale,
): List<TaskCategoryOption> {
    val counts = statusTasks.groupingBy { it.categoryKey() }.eachCount()
    val collator = Collator.getInstance(locale)
    return tasks.groupBy { it.categoryKey() }.map { (key, rows) ->
        val spellings = rows.groupingBy { it.category.orEmpty().trim() }.eachCount()
        val label = spellings.keys.minWith(compareByDescending<String> { spellings.getValue(it) }.thenBy { it })
        TaskCategoryOption(key, label, counts[key] ?: 0)
    }.sortedWith { a, b ->
        when {
            a.key.isEmpty() -> if (b.key.isEmpty()) 0 else 1
            b.key.isEmpty() -> -1
            else -> collator.compare(a.label, b.label).takeIf { it != 0 } ?: a.key.compareTo(b.key)
        }
    }
}

internal sealed interface TaskSectionKey {
    val saveableKey: String

    data class Date(val bucket: TaskBucket) : TaskSectionKey {
        override val saveableKey get() = "date:${bucket.name}"
    }

    data class Category(val key: String) : TaskSectionKey {
        override val saveableKey get() = "category:$key"
    }
}

internal data class TaskListSection(
    val key: TaskSectionKey,
    val tasks: List<CalTask>,
    val rowLimit: Int?,
) {
    val rows = if (rowLimit == null) tasks else tasks.take(rowLimit)
    val isCompletedHistory get() = key == TaskSectionKey.Date(TaskBucket.DONE)
}

/** The same sections and primary rows drive rendering, detail selection, and drop targets. */
internal class TaskListSections(
    statusTasks: List<CalTask>,
    categoryOptions: List<TaskCategoryOption>,
    grouping: TaskGrouping,
    categoryFilter: String?,
    groupCompleted: Boolean,
    completedLimit: Int?,
    collapsed: Set<String>,
    displayBucket: (CalTask) -> TaskBucket,
) {
    private val matching = statusTasks.filter { categoryFilter == null || it.categoryKey() == categoryFilter }
    private val bySection = matching.groupBy { task ->
        val date = displayBucket(task)
        if (date != TaskBucket.CANCELLED && grouping == TaskGrouping.Category && (groupCompleted || date != TaskBucket.DONE)) {
            TaskSectionKey.Category(task.categoryKey())
        } else {
            TaskSectionKey.Date(date)
        }
    }
    private val membership = buildMap { bySection.forEach { (key, tasks) -> tasks.forEach { put(it.id, key) } } }
    val hasMatches get() = matching.isNotEmpty()
    val allowPeeks = grouping == TaskGrouping.DueDate && categoryFilter == null
    val sections = buildList {
        val order = when (grouping) {
            TaskGrouping.DueDate -> TaskBucket.entries.map(TaskSectionKey::Date)
            TaskGrouping.Category -> categoryOptions.map { TaskSectionKey.Category(it.key) } + TaskSectionKey.Date(TaskBucket.DONE) + TaskSectionKey.Date(TaskBucket.CANCELLED)
        }
        for (key in order) {
            val tasks = bySection[key].orEmpty()
            if (tasks.isEmpty()) continue
            // Detach the tree at the boundary, even if a more distant ancestor
            // happens to share a section. A collapsed parent only hides rows
            // actually nested beneath it in this view.
            val parents = tasks.associate { it.id to it.parentTaskId }
            val visible = tasks.filter { task ->
                var id = task.parentTaskId
                val seen = mutableSetOf(task.id)
                while (id != null && id in parents && seen.add(id)) {
                    if (id in collapsed) return@filter false
                    id = parents[id]
                }
                true
            }
            if (visible.isNotEmpty()) {
                add(TaskListSection(key, orderTasksByDue(visible), completedLimit.takeIf { key == TaskSectionKey.Date(TaskBucket.DONE) }))
            }
        }
    }
    val rows = sections.flatMap { it.rows }
    val rowsById = rows.associateBy { it.id }

    fun sharesSection(task: CalTask, child: CalTask): Boolean =
        membership[task.id]?.let { it == membership[child.id] } == true
}
