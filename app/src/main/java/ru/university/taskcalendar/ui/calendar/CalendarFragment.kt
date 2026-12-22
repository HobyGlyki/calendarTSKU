package ru.university.taskcalendar.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import ru.university.taskcalendar.R
import ru.university.taskcalendar.TaskCalendarApp
import ru.university.taskcalendar.databinding.FragmentCalendarBinding
import ru.university.taskcalendar.ui.AddEditTaskActivity
import ru.university.taskcalendar.ui.SwipeToDeleteHelper
import ru.university.taskcalendar.ui.adapter.TaskAdapter
import ru.university.taskcalendar.ui.viewmodel.TaskViewModel
import ru.university.taskcalendar.ui.viewmodel.TaskViewModelFactory
import ru.university.taskcalendar.util.CalendarUtils
import ru.university.taskcalendar.util.DateUtils

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels {
        val app = requireActivity().application as TaskCalendarApp
        TaskViewModelFactory(app.repository, app.alarmScheduler)
    }

    private lateinit var calendarAdapter: CalendarAdapter
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCalendarGrid()
        setupTasksList()
        setupMonthControls()
        observeState()
    }

    private fun setupCalendarGrid() {
        calendarAdapter = CalendarAdapter { clickedDate ->
            viewModel.selectDate(clickedDate)
        }
        binding.recyclerCalendarDays.apply {
            layoutManager = GridLayoutManager(requireContext(), 7)
            adapter = calendarAdapter
            itemAnimator = null
        }
    }

    private fun setupTasksList() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task ->
                startActivity(AddEditTaskActivity.createIntentForEdit(requireContext(), task.id))
            },
            onTaskCheckedChange = { task, isDone ->
                viewModel.toggleTaskDone(task, isDone)
            }
        )
        binding.recyclerDayTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = taskAdapter
        }

        val swipeHelper = SwipeToDeleteHelper(requireContext(), taskAdapter) { task ->
            viewModel.deleteTask(task) {
                Toast.makeText(requireContext(), R.string.toast_task_deleted, Toast.LENGTH_SHORT).show()
            }
        }
        ItemTouchHelper(swipeHelper).attachToRecyclerView(binding.recyclerDayTasks)
    }

    private fun setupMonthControls() {
        binding.buttonPrevMonth.setOnClickListener { viewModel.previousMonth() }
        binding.buttonNextMonth.setOnClickListener { viewModel.nextMonth() }
        binding.buttonToday.setOnClickListener { viewModel.selectToday() }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    combine(
                        viewModel.currentMonth,
                        viewModel.selectedDate,
                        viewModel.datesWithTasksInMonth
                    ) { month, selected, datesWithTasks ->
                        Triple(month, selected, datesWithTasks)
                    }.collect { (month, selected, datesWithTasks) ->
                        binding.textMonthYear.text = DateUtils.formatMonthYear(month)
                        binding.textSelectedDateHeader.text = getString(
                            R.string.tasks_for_date,
                            DateUtils.formatFullDate(selected)
                        )
                        val days = CalendarUtils.buildMonthDays(
                            yearMonth = month,
                            selectedDate = selected,
                            datesWithTasks = datesWithTasks
                        )
                        calendarAdapter.submitList(days)
                    }
                }

                launch {
                    viewModel.tasksForSelectedDate.collect { tasks ->
                        taskAdapter.submitList(tasks)
                        binding.layoutEmptyDay.visibility =
                            if (tasks.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
