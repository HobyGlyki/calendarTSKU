package ru.university.taskcalendar.ui

import android.content.Context
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import ru.university.taskcalendar.R
import ru.university.taskcalendar.data.Task
import ru.university.taskcalendar.ui.adapter.TaskAdapter

class SwipeToDeleteHelper(
    private val context: Context,
    private val adapter: TaskAdapter,
    private val onConfirmDelete: (Task) -> Unit
) : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean = false

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        val position = viewHolder.bindingAdapterPosition
        if (position == RecyclerView.NO_POSITION) return

        val task = adapter.getTaskAt(position)
        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(context.getString(R.string.dialog_delete_message, task.title))
            .setNegativeButton(R.string.btn_cancel) { _, _ ->
                adapter.notifyItemChanged(position)
            }
            .setOnCancelListener {
                adapter.notifyItemChanged(position)
            }
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                onConfirmDelete(task)
            }
            .show()
    }
}
