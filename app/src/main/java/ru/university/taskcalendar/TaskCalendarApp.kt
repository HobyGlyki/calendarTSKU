package ru.university.taskcalendar

import android.app.Application
import ru.university.taskcalendar.data.AppDatabase
import ru.university.taskcalendar.data.TaskRepository
import ru.university.taskcalendar.data.ThemePreferences
import ru.university.taskcalendar.notification.AlarmScheduler
import ru.university.taskcalendar.notification.NotificationHelper

class TaskCalendarApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: TaskRepository by lazy { TaskRepository(database.taskDao()) }
    val alarmScheduler: AlarmScheduler by lazy { AlarmScheduler(this) }
    val themePreferences: ThemePreferences by lazy { ThemePreferences(this) }

    override fun onCreate() {
        super.onCreate()
        themePreferences.applySavedTheme()
        NotificationHelper.createNotificationChannel(this)
    }
}
