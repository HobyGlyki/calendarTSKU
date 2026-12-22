package ru.university.taskcalendar.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("SELECT * FROM tasks ORDER BY date ASC, COALESCE(time, '99:99') ASC, id ASC")
    fun getAllTasksFlow(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE date = :selectedDate ORDER BY isDone ASC, COALESCE(time, '99:99') ASC, id ASC")
    fun getTasksByDateFlow(selectedDate: String): Flow<List<Task>>

    @Query("SELECT DISTINCT date FROM tasks WHERE date BETWEEN :startDate AND :endDate")
    fun getDatesWithTasksFlow(startDate: String, endDate: String): Flow<List<String>>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Long): Task?

    @Query("SELECT * FROM tasks WHERE isDone = 0 AND time IS NOT NULL AND date >= :todayIso")
    suspend fun getUpcomingTasksWithTime(todayIso: String): List<Task>
}
