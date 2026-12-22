package ru.university.taskcalendar.ui.calendar

import java.time.LocalDate

data class CalendarDay(
    val date: LocalDate?,      // null для пустых ячеек в начале/конце сетки месяца
    val isToday: Boolean = false,
    val isSelected: Boolean = false,
    val hasTasks: Boolean = false
)
