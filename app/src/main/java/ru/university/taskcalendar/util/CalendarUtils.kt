package ru.university.taskcalendar.util

import ru.university.taskcalendar.ui.calendar.CalendarDay
import java.time.LocalDate
import java.time.YearMonth

object CalendarUtils {

    /**
     * Формирует список ячеек для сетки месяца (7 столбцов: Пн–Вс).
     * Пустые ячейки до 1-го числа и после последнего числа месяца содержат date = null.
     */
    fun buildMonthDays(
        yearMonth: YearMonth,
        selectedDate: LocalDate,
        datesWithTasks: Set<String>,
        today: LocalDate = LocalDate.now()
    ): List<CalendarDay> {
        val result = mutableListOf<CalendarDay>()
        val firstDayOfMonth = yearMonth.atDay(1)
        // DayOfWeek.MONDAY.value == 1 ... SUNDAY.value == 7
        val leadingEmptyCells = firstDayOfMonth.dayOfWeek.value - 1
        repeat(leadingEmptyCells) {
            result.add(CalendarDay(date = null))
        }

        val daysInMonth = yearMonth.lengthOfMonth()
        for (day in 1..daysInMonth) {
            val date = yearMonth.atDay(day)
            val iso = DateUtils.toIsoDate(date)
            result.add(
                CalendarDay(
                    date = date,
                    isToday = date == today,
                    isSelected = date == selectedDate,
                    hasTasks = iso in datesWithTasks
                )
            )
        }

        // Дополняем последнюю строку до кратности 7
        val remainder = result.size % 7
        if (remainder != 0) {
            repeat(7 - remainder) {
                result.add(CalendarDay(date = null))
            }
        }

        return result
    }
}
