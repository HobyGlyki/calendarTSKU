package ru.university.taskcalendar.ui

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import ru.university.taskcalendar.R
import ru.university.taskcalendar.TaskCalendarApp

class SettingsDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val themePrefs = (requireActivity().application as TaskCalendarApp).themePreferences

        val labels = arrayOf(
            getString(R.string.theme_system),
            getString(R.string.theme_light),
            getString(R.string.theme_dark)
        )
        val modes = intArrayOf(
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
            AppCompatDelegate.MODE_NIGHT_NO,
            AppCompatDelegate.MODE_NIGHT_YES
        )

        val currentMode = themePrefs.getNightMode()
        val checkedIndex = modes.indexOf(currentMode).coerceAtLeast(0)

        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.settings_title)
            .setSingleChoiceItems(labels, checkedIndex) { dialog, which ->
                themePrefs.setNightMode(modes[which])
                dialog.dismiss()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .create()
    }

    companion object {
        const val TAG = "SettingsDialogFragment"
    }
}
