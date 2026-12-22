package ru.university.taskcalendar.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TaskAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        val title = intent.getStringExtra(EXTRA_TASK_TITLE).orEmpty()
        val description = intent.getStringExtra(EXTRA_TASK_DESCRIPTION).orEmpty()

        if (title.isNotBlank()) {
            NotificationHelper.showTaskNotification(
                context = context,
                taskId = taskId,
                title = title,
                description = description
            )
        }
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_alarm_task_id"
        const val EXTRA_TASK_TITLE = "extra_alarm_task_title"
        const val EXTRA_TASK_DESCRIPTION = "extra_alarm_task_description"
    }
}
