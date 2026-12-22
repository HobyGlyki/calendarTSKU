package ru.university.taskcalendar.util

import ru.university.taskcalendar.data.Task
import ru.university.taskcalendar.ui.viewmodel.TaskSortOrder

object TaskFilterUtils {

    fun filterAndSort(
        tasks: List<Task>,
        query: String,
        sortOrder: TaskSortOrder
    ): List<Task> {
        val trimmed = query.trim()
        val filtered = if (trimmed.isEmpty()) {
            tasks
        } else {
            tasks.filter { task ->
                task.title.contains(trimmed, ignoreCase = true) ||
                    task.description.contains(trimmed, ignoreCase = true)
            }
        }

        return when (sortOrder) {
            TaskSortOrder.BY_DATE -> filtered.sortedWith(
                compareBy<Task>({ it.date }, { it.time ?: "99:99" }, { it.id })
            )
            TaskSortOrder.BY_TITLE -> filtered.sortedWith(
                compareBy<Task>({ it.title.lowercase() }, { it.date }, { it.id })
            )
            TaskSortOrder.INCOMPLETE_FIRST -> filtered.sortedWith(
                compareBy<Task>({ it.isDone }, { it.date }, { it.time ?: "99:99" }, { it.id })
            )
        }
    }
}
