package ru.university.taskcalendar.ui.list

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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import ru.university.taskcalendar.R
import ru.university.taskcalendar.TaskCalendarApp
import ru.university.taskcalendar.databinding.FragmentTaskListBinding
import ru.university.taskcalendar.ui.AddEditTaskActivity
import ru.university.taskcalendar.ui.SwipeToDeleteHelper
import ru.university.taskcalendar.ui.adapter.TaskAdapter
import ru.university.taskcalendar.ui.viewmodel.TaskViewModel
import ru.university.taskcalendar.ui.viewmodel.TaskViewModelFactory

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels {
        val app = requireActivity().application as TaskCalendarApp
        TaskViewModelFactory(app.repository, app.alarmScheduler)
    }

    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        taskAdapter = TaskAdapter(
            onTaskClick = { task ->
                startActivity(AddEditTaskActivity.createIntentForEdit(requireContext(), task.id))
            },
            onTaskCheckedChange = { task, isDone ->
                viewModel.toggleTaskDone(task, isDone)
            }
        )

        binding.recyclerAllTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = taskAdapter
        }

        val swipeHelper = SwipeToDeleteHelper(requireContext(), taskAdapter) { task ->
            viewModel.deleteTask(task) {
                Toast.makeText(requireContext(), R.string.toast_task_deleted, Toast.LENGTH_SHORT).show()
            }
        }
        ItemTouchHelper(swipeHelper).attachToRecyclerView(binding.recyclerAllTasks)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.allTasks.collect { tasks ->
                    taskAdapter.submitList(tasks)
                    binding.layoutEmptyAll.visibility =
                        if (tasks.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
