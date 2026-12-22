package ru.university.taskcalendar.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val ruLocale = Locale.forLanguageTag("ru")
    val isoDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMM yyyy", ruLocale)
    private val fullDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("d MMMM yyyy", ruLocale)
    private val monthYearFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("LLLL yyyy", ruLocale)
    private val timeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", ruLocale)

    fun toIsoDate(date: LocalDate): String = date.format(isoDateFormatter)

    fun parseIsoDate(iso: String): LocalDate? = runCatching {
        LocalDate.parse(iso, isoDateFormatter)
    }.getOrNull()

    fun formatDisplayDate(iso: String): String {
        val date = parseIsoDate(iso) ?: return iso
        return date.format(displayDateFormatter)
    }

    fun formatFullDate(date: LocalDate): String = date.format(fullDateFormatter)

    fun formatMonthYear(yearMonth: YearMonth): String {
        val raw = yearMonth.format(monthYearFormatter)
        return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(ruLocale) else it.toString() }
    }

    fun formatTime(hour: Int, minute: Int): String =
        LocalTime.of(hour, minute).format(timeFormatter)

    fun parseTime(time: String?): LocalTime? = time?.let {
        runCatching { LocalTime.parse(it, timeFormatter) }.getOrNull()
    }

    fun toEpochMillis(dateIso: String, timeStr: String?): Long? {
        val date = parseIsoDate(dateIso) ?: return null
        val time = parseTime(timeStr) ?: return null
        return LocalDateTime.of(date, time)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
}
