package ru.university.taskcalendar

import android.app.Application
import ru.university.taskcalendar.data.AppDatabase
import ru.university.taskcalendar.data.TaskRepository

class TaskCalendarApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: TaskRepository by lazy { TaskRepository(database.taskDao()) }
}
