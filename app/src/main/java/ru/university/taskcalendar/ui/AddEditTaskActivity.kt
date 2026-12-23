package ru.university.taskcalendar.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.university.taskcalendar.R
import ru.university.taskcalendar.TaskCalendarApp
import ru.university.taskcalendar.data.Task
import ru.university.taskcalendar.databinding.ActivityAddEditTaskBinding
import ru.university.taskcalendar.ui.viewmodel.TaskViewModel
import ru.university.taskcalendar.ui.viewmodel.TaskViewModelFactory
import ru.university.taskcalendar.util.DateUtils
import java.time.LocalDate
import java.time.LocalTime

class AddEditTaskActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditTaskBinding

    private val viewModel: TaskViewModel by viewModels {
        val app = application as TaskCalendarApp
        TaskViewModelFactory(app.repository, app.alarmScheduler)
    }

    private var editingTask: Task? = null
    private var selectedDate: LocalDate = LocalDate.now()
    private var selectedTime: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        val taskId = intent.getLongExtra(EXTRA_TASK_ID, INVALID_TASK_ID)
        val initialDateIso = intent.getStringExtra(EXTRA_SELECTED_DATE)

        if (taskId != INVALID_TASK_ID) {
            binding.toolbar.title = getString(R.string.title_edit_task)
            loadTaskForEdit(taskId)
        } else {
            binding.toolbar.title = getString(R.string.title_add_task)
            selectedDate = initialDateIso?.let { DateUtils.parseIsoDate(it) } ?: LocalDate.now()
            updateDateField()
            updateTimeField()
        }

        setupListeners()
    }

    private fun loadTaskForEdit(taskId: Long) {
        lifecycleScope.launch {
            val task = viewModel.getTaskById(taskId)
            if (task == null) {
                finish()
                return@launch
            }
            editingTask = task
            binding.editTextTitle.setText(task.title)
            binding.editTextDescription.setText(task.description)
            selectedDate = DateUtils.parseIsoDate(task.date) ?: LocalDate.now()
            selectedTime = task.time
            updateDateField()
            updateTimeField()
            binding.buttonDelete.visibility = View.VISIBLE
        }
    }

    private fun setupListeners() {
        binding.editTextTitle.doAfterTextChanged {
            binding.inputLayoutTitle.error = null
        }

        binding.editTextDate.setOnClickListener { showDatePicker() }
        binding.editTextTime.setOnClickListener { showTimePicker() }

        binding.buttonClearTime.setOnClickListener {
            selectedTime = null
            updateTimeField()
        }

        binding.buttonSave.setOnClickListener { saveTask() }
        binding.buttonDelete.setOnClickListener { confirmDelete() }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                binding.inputLayoutDate.error = null
                updateDateField()
            },
            selectedDate.year,
            selectedDate.monthValue - 1,
            selectedDate.dayOfMonth
        ).show()
    }

    private fun showTimePicker() {
        val current = DateUtils.parseTime(selectedTime) ?: LocalTime.now().plusMinutes(15)
        TimePickerDialog(
            this,
            { _, hourOfDay, minute ->
                selectedTime = DateUtils.formatTime(hourOfDay, minute)
                updateTimeField()
            },
            current.hour,
            current.minute,
            true
        ).show()
    }

    private fun updateDateField() {
        binding.editTextDate.setText(DateUtils.formatFullDate(selectedDate))
    }

    private fun updateTimeField() {
        binding.editTextTime.setText(selectedTime.orEmpty())
        binding.buttonClearTime.visibility = if (selectedTime != null) View.VISIBLE else View.GONE
    }

    private fun saveTask() {
        val title = binding.editTextTitle.text?.toString()?.trim().orEmpty()
        val description = binding.editTextDescription.text?.toString()?.trim().orEmpty()

        if (title.isEmpty()) {
            binding.inputLayoutTitle.error = getString(R.string.error_empty_title)
            binding.editTextTitle.requestFocus()
            return
        }

        val dateIso = DateUtils.toIsoDate(selectedDate)
        val existing = editingTask

        if (existing == null) {
            val newTask = Task(
                title = title,
                description = description,
                date = dateIso,
                time = selectedTime,
                isDone = false
            )
            viewModel.addTask(newTask) {
                Toast.makeText(this, R.string.toast_task_saved, Toast.LENGTH_SHORT).show()
                finish()
            }
        } else {
            val updated = existing.copy(
                title = title,
                description = description,
                date = dateIso,
                time = selectedTime
            )
            viewModel.updateTask(updated) {
                Toast.makeText(this, R.string.toast_task_saved, Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun confirmDelete() {
        val task = editingTask ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(getString(R.string.dialog_delete_message, task.title))
            .setNegativeButton(R.string.btn_cancel, null)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                viewModel.deleteTask(task) {
                    Toast.makeText(this, R.string.toast_task_deleted, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .show()
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_SELECTED_DATE = "extra_selected_date"
        private const val INVALID_TASK_ID = -1L

        fun createIntentForNew(context: Context, selectedDateIso: String? = null): Intent {
            return Intent(context, AddEditTaskActivity::class.java).apply {
                if (selectedDateIso != null) {
                    putExtra(EXTRA_SELECTED_DATE, selectedDateIso)
                }
            }
        }

        fun createIntentForEdit(context: Context, taskId: Long): Intent {
            return Intent(context, AddEditTaskActivity::class.java).apply {
                putExtra(EXTRA_TASK_ID, taskId)
            }
        }
    }
}
