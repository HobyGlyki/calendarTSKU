package ru.university.taskcalendar.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class TaskRepository(private val taskDao: TaskDao) {

    fun getAllTasksFlow(): Flow<List<Task>> = taskDao.getAllTasksFlow()

    fun getTasksByDateFlow(dateIso: String): Flow<List<Task>> =
        taskDao.getTasksByDateFlow(dateIso)

    fun getDatesWithTasksFlow(startDateIso: String, endDateIso: String): Flow<List<String>> =
        taskDao.getDatesWithTasksFlow(startDateIso, endDateIso)

    suspend fun getTaskById(taskId: Long): Task? = withContext(Dispatchers.IO) {
        taskDao.getTaskById(taskId)
    }

    suspend fun getUpcomingTasksWithTime(todayIso: String): List<Task> = withContext(Dispatchers.IO) {
        taskDao.getUpcomingTasksWithTime(todayIso)
    }

    suspend fun insertTask(task: Task): Long = withContext(Dispatchers.IO) {
        taskDao.insertTask(task)
    }

    suspend fun updateTask(task: Task) = withContext(Dispatchers.IO) {
        taskDao.updateTask(task)
    }

    suspend fun deleteTask(task: Task) = withContext(Dispatchers.IO) {
        taskDao.deleteTask(task)
    }
}
