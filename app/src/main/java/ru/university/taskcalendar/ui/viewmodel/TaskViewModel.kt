package ru.university.taskcalendar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.university.taskcalendar.data.Task
import ru.university.taskcalendar.data.TaskRepository
import ru.university.taskcalendar.notification.AlarmScheduler
import ru.university.taskcalendar.util.DateUtils
import ru.university.taskcalendar.util.TaskFilterUtils
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(
    private val repository: TaskRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _currentMonth = MutableStateFlow(YearMonth.now())
    val currentMonth: StateFlow<YearMonth> = _currentMonth.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(TaskSortOrder.BY_DATE)
    val sortOrder: StateFlow<TaskSortOrder> = _sortOrder.asStateFlow()

    val tasksForSelectedDate: StateFlow<List<Task>> = _selectedDate
        .flatMapLatest { date ->
            repository.getTasksByDateFlow(DateUtils.toIsoDate(date))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val datesWithTasksInMonth: StateFlow<Set<String>> = _currentMonth
        .flatMapLatest { month ->
            val start = DateUtils.toIsoDate(month.atDay(1))
            val end = DateUtils.toIsoDate(month.atEndOfMonth())
            repository.getDatesWithTasksFlow(start, end).map { it.toSet() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val allTasks: StateFlow<List<Task>> = repository.getAllTasksFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredAllTasks: StateFlow<List<Task>> = combine(
        allTasks,
        _searchQuery,
        _sortOrder
    ) { tasks, query, sort ->
        TaskFilterUtils.filterAndSort(tasks, query, sort)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        val targetMonth = YearMonth.from(date)
        if (_currentMonth.value != targetMonth) {
            _currentMonth.value = targetMonth
        }
    }

    fun selectToday() {
        selectDate(LocalDate.now())
    }

    fun nextMonth() {
        _currentMonth.value = _currentMonth.value.plusMonths(1)
    }

    fun previousMonth() {
        _currentMonth.value = _currentMonth.value.minusMonths(1)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOrder(order: TaskSortOrder) {
        _sortOrder.value = order
    }

    suspend fun getTaskById(taskId: Long): Task? = repository.getTaskById(taskId)

    fun addTask(task: Task, onSaved: ((Task) -> Unit)? = null) {
        viewModelScope.launch {
            val newId = repository.insertTask(task)
            val savedTask = task.copy(id = newId)
            alarmScheduler.schedule(savedTask)
            onSaved?.invoke(savedTask)
        }
    }

    fun updateTask(task: Task, onSaved: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.updateTask(task)
            alarmScheduler.schedule(task)
            onSaved?.invoke()
        }
    }

    fun deleteTask(task: Task, onDeleted: (() -> Unit)? = null) {
        viewModelScope.launch {
            alarmScheduler.cancel(task.id)
            repository.deleteTask(task)
            onDeleted?.invoke()
        }
    }

    fun toggleTaskDone(task: Task, isDone: Boolean) {
        viewModelScope.launch {
            val updated = task.copy(isDone = isDone)
            repository.updateTask(updated)
            alarmScheduler.schedule(updated)
        }
    }
}

class TaskViewModelFactory(
    private val repository: TaskRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            return TaskViewModel(repository, alarmScheduler) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
