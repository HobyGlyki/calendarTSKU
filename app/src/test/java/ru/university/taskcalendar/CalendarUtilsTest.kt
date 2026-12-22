package ru.university.taskcalendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.university.taskcalendar.util.CalendarUtils
import java.time.LocalDate
import java.time.YearMonth

class CalendarUtilsTest {

    @Test
    fun buildMonthDays_handlesLeadingEmptyCellsAndMultipleOfSeven() {
        // 1 декабря 2026 — вторник (1 пустая ячейка в начале для Пн)
        val december2026 = YearMonth.of(2026, 12)
        val selected = LocalDate.of(2026, 12, 23)
        val today = LocalDate.of(2026, 12, 10)
        val datesWithTasks = setOf("2026-12-23", "2026-12-01")

        val days = CalendarUtils.buildMonthDays(
            yearMonth = december2026,
            selectedDate = selected,
            datesWithTasks = datesWithTasks,
            today = today
        )

        assertEquals(0, days.size % 7)
        assertNull(days[0].date)
        assertEquals(LocalDate.of(2026, 12, 1), days[1].date)
        assertTrue(days[1].hasTasks)

        val selectedCell = days.first { it.date == selected }
        assertTrue(selectedCell.isSelected)
        assertTrue(selectedCell.hasTasks)
        assertFalse(selectedCell.isToday)

        val todayCell = days.first { it.date == today }
        assertTrue(todayCell.isToday)
        assertFalse(todayCell.isSelected)
    }

    @Test
    fun buildMonthDays_handlesLeapYearFebruary() {
        val feb2024 = YearMonth.of(2024, 2)
        val days = CalendarUtils.buildMonthDays(
            yearMonth = feb2024,
            selectedDate = LocalDate.of(2024, 2, 29),
            datesWithTasks = emptySet(),
            today = LocalDate.of(2024, 2, 1)
        )

        val nonNullDays = days.filter { it.date != null }
        assertEquals(29, nonNullDays.size)
        assertEquals(LocalDate.of(2024, 2, 29), nonNullDays.last().date)
    }
}
