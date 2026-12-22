package ru.university.taskcalendar.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ru.university.taskcalendar.data.AppDatabase
import ru.university.taskcalendar.data.TaskRepository
import ru.university.taskcalendar.util.DateUtils
import java.time.LocalDate

/**
 * Восстанавливает запланированные напоминания после перезагрузки устройства,
 * так как Android очищает AlarmManager при выключении телефона.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = AppDatabase.getInstance(context).taskDao()
                val repository = TaskRepository(dao)
                val scheduler = AlarmScheduler(context)
                val todayIso = DateUtils.toIsoDate(LocalDate.now())

                val upcoming = repository.getUpcomingTasksWithTime(todayIso)
                upcoming.forEach { task ->
                    scheduler.schedule(task)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
