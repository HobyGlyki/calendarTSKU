package ru.university.taskcalendar.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import ru.university.taskcalendar.R
import ru.university.taskcalendar.TaskCalendarApp
import ru.university.taskcalendar.databinding.FragmentTaskListBinding
import ru.university.taskcalendar.ui.AddEditTaskActivity
import ru.university.taskcalendar.ui.SwipeToDeleteHelper
import ru.university.taskcalendar.ui.adapter.TaskAdapter
import ru.university.taskcalendar.ui.viewmodel.TaskSortOrder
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

        setupRecycler()
        setupSearch()
        setupSortChips()
        observeState()
    }

    private fun setupRecycler() {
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
    }

    private fun setupSearch() {
        val currentQuery = viewModel.searchQuery.value
        if (currentQuery.isNotEmpty()) {
            binding.searchViewTasks.setQuery(currentQuery, false)
        }

        binding.searchViewTasks.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setSearchQuery(query.orEmpty())
                binding.searchViewTasks.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setSearchQuery(newText.orEmpty())
                return true
            }
        })
    }

    private fun setupSortChips() {
        when (viewModel.sortOrder.value) {
            TaskSortOrder.BY_DATE -> binding.chipSortDate.isChecked = true
            TaskSortOrder.BY_TITLE -> binding.chipSortTitle.isChecked = true
            TaskSortOrder.INCOMPLETE_FIRST -> binding.chipSortIncomplete.isChecked = true
        }

        binding.chipGroupSort.setOnCheckedStateChangeListener { _, checkedIds ->
            val order = when (checkedIds.firstOrNull()) {
                R.id.chipSortTitle -> TaskSortOrder.BY_TITLE
                R.id.chipSortIncomplete -> TaskSortOrder.INCOMPLETE_FIRST
                else -> TaskSortOrder.BY_DATE
            }
            viewModel.setSortOrder(order)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    viewModel.filteredAllTasks,
                    viewModel.searchQuery
                ) { tasks, query ->
                    tasks to query
                }.collect { (tasks, query) ->
                    taskAdapter.submitList(tasks)
                    if (tasks.isEmpty()) {
                        binding.layoutEmptyAll.visibility = View.VISIBLE
                        binding.textEmptyAll.setText(
                            if (query.isBlank()) R.string.empty_all_tasks else R.string.empty_search_tasks
                        )
                    } else {
                        binding.layoutEmptyAll.visibility = View.GONE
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
