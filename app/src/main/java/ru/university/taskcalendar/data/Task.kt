package ru.university.taskcalendar.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val date: String,          // ISO формат yyyy-MM-dd (удобно для SQL-запросов и сортировки)
    val time: String? = null,  // Формат HH:mm (null, если напоминание не задано)
    val isDone: Boolean = false
)
