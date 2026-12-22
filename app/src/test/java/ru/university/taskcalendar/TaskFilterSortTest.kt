package ru.university.taskcalendar

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.university.taskcalendar.data.Task
import ru.university.taskcalendar.ui.viewmodel.TaskSortOrder
import ru.university.taskcalendar.util.TaskFilterUtils

class TaskFilterSortTest {

    private val sampleTasks = listOf(
        Task(id = 1, title = "Купить продукты", description = "Молоко и хлеб", date = "2026-12-25", time = "18:00", isDone = false),
        Task(id = 2, title = "Анализ требований", description = "Семестровый проект", date = "2026-12-23", time = "10:00", isDone = true),
        Task(id = 3, title = "Защита приложения", description = "Подготовить слайды", date = "2026-12-24", time = null, isDone = false)
    )

    @Test
    fun filterByQuery_matchesTitleAndDescriptionCaseInsensitive() {
        val byTitle = TaskFilterUtils.filterAndSort(sampleTasks, "защита", TaskSortOrder.BY_DATE)
        assertEquals(listOf(3L), byTitle.map { it.id })

        val byDescription = TaskFilterUtils.filterAndSort(sampleTasks, "МОЛОКО", TaskSortOrder.BY_DATE)
        assertEquals(listOf(1L), byDescription.map { it.id })
    }

    @Test
    fun sortByDate_ordersChronologically() {
        val sorted = TaskFilterUtils.filterAndSort(sampleTasks, "", TaskSortOrder.BY_DATE)
        assertEquals(listOf(2L, 3L, 1L), sorted.map { it.id })
    }

    @Test
    fun sortByTitle_ordersAlphabetically() {
        val sorted = TaskFilterUtils.filterAndSort(sampleTasks, "", TaskSortOrder.BY_TITLE)
        assertEquals(listOf(2L, 3L, 1L), sorted.map { it.id })
    }

    @Test
    fun sortIncompleteFirst_placesDoneTasksAtBottom() {
        val sorted = TaskFilterUtils.filterAndSort(sampleTasks, "", TaskSortOrder.INCOMPLETE_FIRST)
        assertEquals(listOf(3L, 1L, 2L), sorted.map { it.id })
    }
}
