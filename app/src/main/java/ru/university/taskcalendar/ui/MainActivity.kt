package ru.university.taskcalendar.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import ru.university.taskcalendar.R
import ru.university.taskcalendar.TaskCalendarApp
import ru.university.taskcalendar.databinding.ActivityMainBinding
import ru.university.taskcalendar.ui.calendar.CalendarFragment
import ru.university.taskcalendar.ui.list.TaskListFragment
import ru.university.taskcalendar.ui.viewmodel.TaskViewModel
import ru.university.taskcalendar.ui.viewmodel.TaskViewModelFactory
import ru.university.taskcalendar.util.DateUtils

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: TaskViewModel by viewModels {
        val app = application as TaskCalendarApp
        TaskViewModelFactory(app.repository, app.alarmScheduler)
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Разрешение обработано пользователем */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestNotificationPermissionIfNeeded()
        setupToolbar()
        setupBottomNavigation(savedInstanceState == null)
        setupFab()
    }

    private fun setupToolbar() {
        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_settings) {
                SettingsDialogFragment().show(supportFragmentManager, SettingsDialogFragment.TAG)
                true
            } else {
                false
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun setupBottomNavigation(isInitialCreate: Boolean) {
        if (isInitialCreate) {
            showFragment(CalendarFragment(), TAG_CALENDAR)
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_calendar -> {
                    showFragment(CalendarFragment(), TAG_CALENDAR)
                    true
                }
                R.id.nav_all_tasks -> {
                    showFragment(TaskListFragment(), TAG_ALL_TASKS)
                    true
                }
                else -> false
            }
        }
    }

    private fun showFragment(fragment: Fragment, tag: String) {
        val existing = supportFragmentManager.findFragmentByTag(tag)
        if (existing != null && existing.isVisible) return

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment, tag)
            .commit()
    }

    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            val selectedDateIso = if (binding.bottomNav.selectedItemId == R.id.nav_calendar) {
                DateUtils.toIsoDate(viewModel.selectedDate.value)
            } else {
                null
            }
            startActivity(AddEditTaskActivity.createIntentForNew(this, selectedDateIso))
        }
    }

    companion object {
        private const val TAG_CALENDAR = "tag_calendar"
        private const val TAG_ALL_TASKS = "tag_all_tasks"
    }
}
