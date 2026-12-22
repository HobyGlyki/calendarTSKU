package ru.university.taskcalendar.ui.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.university.taskcalendar.R
import ru.university.taskcalendar.data.Task
import ru.university.taskcalendar.databinding.ItemTaskBinding
import ru.university.taskcalendar.util.DateUtils

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onTaskCheckedChange: (Task, Boolean) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getTaskAt(position: Int): Task = getItem(position)

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) = with(binding) {
            textTaskTitle.text = task.title

            if (task.description.isBlank()) {
                textTaskDescription.visibility = View.GONE
            } else {
                textTaskDescription.visibility = View.VISIBLE
                textTaskDescription.text = task.description
            }

            textTaskDate.text = DateUtils.formatDisplayDate(task.date)

            if (task.time.isNullOrBlank()) {
                textTaskTime.visibility = View.GONE
            } else {
                textTaskTime.visibility = View.VISIBLE
                textTaskTime.text = task.time
            }

            // Визуальное зачёркивание выполненной задачи
            if (task.isDone) {
                textTaskTitle.paintFlags = textTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                textTaskTitle.setTextColor(
                    ContextCompat.getColor(root.context, R.color.task_done_text)
                )
                root.alpha = 0.72f
            } else {
                textTaskTitle.paintFlags = textTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                textTaskTitle.setTextColor(
                    ContextCompat.getColor(root.context, R.color.on_surface)
                )
                root.alpha = 1.0f
            }

            checkboxDone.setOnCheckedChangeListener(null)
            checkboxDone.isChecked = task.isDone
            checkboxDone.setOnCheckedChangeListener { _, isChecked ->
                onTaskCheckedChange(task, isChecked)
            }

            root.setOnClickListener {
                onTaskClick(task)
            }
        }
    }

    private object TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean =
            oldItem == newItem
    }
}
