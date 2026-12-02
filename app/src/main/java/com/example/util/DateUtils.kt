package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object DateUtils {
    private val monthNames = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    fun todayCalendar(): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun todayIso(): String {
        val cal = todayCalendar()
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }

    fun parseIsoToCalendar(isoDate: String): Calendar? {
        val parts = isoDate.trim().split("-")
        if (parts.size != 3) return null
        val year = parts[0].toIntOrNull() ?: return null
        val month = parts[1].toIntOrNull() ?: return null
        val day = parts[2].toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            clear()
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun daysUntil(isoDate: String, fromCalendar: Calendar = todayCalendar()): Long {
        val target = parseIsoToCalendar(isoDate) ?: return 999L
        val diffMillis = target.timeInMillis - fromCalendar.timeInMillis
        return TimeUnit.MILLISECONDS.toDays(diffMillis)
    }

    fun isDateOnOrBeforeToday(isoDate: String): Boolean {
        return daysUntil(isoDate) <= 0L
    }

    fun formatShortDate(isoDate: String): String {
        val parts = isoDate.trim().split("-")
        if (parts.size != 3) return isoDate
        val year = parts[0].toIntOrNull() ?: return isoDate
        val monthIdx = (parts[1].toIntOrNull() ?: return isoDate) - 1
        val day = parts[2].toIntOrNull() ?: return isoDate
        val month = monthNames.getOrNull(monthIdx) ?: return isoDate
        return "$month $day, $year"
    }

    fun formatCompactDate(isoDate: String): String {
        val parts = isoDate.trim().split("-")
        if (parts.size != 3) return isoDate
        val monthIdx = (parts[1].toIntOrNull() ?: return isoDate) - 1
        val day = parts[2].toIntOrNull() ?: return isoDate
        val month = monthNames.getOrNull(monthIdx) ?: return isoDate
        return "$month $day"
    }

    fun formatTimestamp(millis: Long): String {
        if (millis <= 0L) return "Not synced yet"
        val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).apply {
            timeZone = TimeZone.getDefault()
        }
        return sdf.format(millis)
    }

    fun addDaysIso(daysFromToday: Int): String {
        val cal = todayCalendar().apply {
            add(Calendar.DAY_OF_YEAR, daysFromToday)
        }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d)
    }
}
