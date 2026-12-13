package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class YearMonthKey(val year: Int, val month: Int) : Comparable<YearMonthKey> {
    init {
        require(month in 1..12) { "Month must be 1..12, got $month" }
    }

    fun formatted(): String = String.format(Locale.US, "%04d-%02d", year, month)

    fun displayLabel(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    }

    fun shortMonthLabel(): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMM", Locale.getDefault()).format(cal.time)
    }

    fun shortLabel(): String = "${shortMonthLabel()} $year"

    fun previousMonth(): YearMonthKey =
        if (month == 1) YearMonthKey(year - 1, 12) else YearMonthKey(year, month - 1)

    fun nextMonth(): YearMonthKey =
        if (month == 12) YearMonthKey(year + 1, 1) else YearMonthKey(year, month + 1)

    override fun compareTo(other: YearMonthKey): Int =
        if (year != other.year) year.compareTo(other.year) else month.compareTo(other.month)

    companion object {
        fun current(): YearMonthKey {
            val cal = Calendar.getInstance()
            return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }

        fun fromMillis(millis: Long): YearMonthKey {
            val cal = Calendar.getInstance().apply { timeInMillis = millis }
            return YearMonthKey(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
        }

        fun parse(raw: String): YearMonthKey? {
            val parts = raw.split("-")
            if (parts.size != 2) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            if (m !in 1..12) return null
            return YearMonthKey(y, m)
        }
    }
}

object DateUtils {
    fun normalizeToLocalNoon(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun utcPickerMillisToLocalNoon(utcMillis: Long): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val localCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return localCal.timeInMillis
    }

    fun dayKey(millis: Long): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
    }

    fun formatDayHeader(millis: Long): String {
        val todayKey = dayKey(System.currentTimeMillis())
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayKey = dayKey(yesterdayCal.timeInMillis)
        val targetKey = dayKey(millis)
        val prettyDate = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(millis))
        return when (targetKey) {
            todayKey -> "Today · $prettyDate"
            yesterdayKey -> "Yesterday · $prettyDate"
            else -> prettyDate
        }
    }

    fun formatFullDate(millis: Long): String {
        return SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun yearFromMillis(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.YEAR)
    }

    fun monthFromMillis(millis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.MONTH) + 1
    }

    fun shiftDayIntoMonth(sourceMillis: Long, targetYearMonth: YearMonthKey): Long {
        val srcCal = Calendar.getInstance().apply { timeInMillis = sourceMillis }
        val desiredDay = srcCal.get(Calendar.DAY_OF_MONTH)
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, targetYearMonth.year)
            set(Calendar.MONTH, targetYearMonth.month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, desiredDay.coerceIn(1, maxDay))
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun firstDayNoonMillis(targetYearMonth: YearMonthKey): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, targetYearMonth.year)
            set(Calendar.MONTH, targetYearMonth.month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
