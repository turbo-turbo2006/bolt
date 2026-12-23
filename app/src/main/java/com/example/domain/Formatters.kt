package com.example.domain

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {

    val CURRENCIES = listOf(
        "INR" to "₹",
        "USD" to "$",
        "EUR" to "€",
        "GBP" to "£",
        "AED" to "د.إ",
        "JPY" to "¥"
    )

    fun symbolFor(code: String): String =
        CURRENCIES.firstOrNull { it.first == code }?.second ?: "₹"

    fun formatMoney(amount: Double, currencyCode: String = "INR", showDecimals: Boolean = true): String {
        val symbol = symbolFor(currencyCode)
        val sign = if (amount < 0) "-" else ""
        val absVal = abs(amount)
        val formatted = if (currencyCode == "INR") {
            formatIndian(absVal, showDecimals)
        } else {
            val pattern = if (showDecimals) "#,##0.00" else "#,##0"
            DecimalFormat(pattern).format(absVal)
        }
        return "$sign$symbol$formatted"
    }

    private fun formatIndian(value: Double, showDecimals: Boolean): String {
        val rounded = if (showDecimals) String.format(Locale.US, "%.2f", value) else String.format(Locale.US, "%.0f", value)
        val parts = rounded.split(".")
        val intPart = parts[0]
        val decPart = if (parts.size > 1 && parts[1] != "00") ".${parts[1]}" else if (showDecimals && parts.size > 1) ".${parts[1]}" else ""
        if (intPart.length <= 3) return intPart + decPart
        val lastThree = intPart.takeLast(3)
        val remaining = intPart.dropLast(3)
        val grouped = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$grouped,$lastThree$decPart"
    }

    fun formatCompact(amount: Double, currencyCode: String = "INR"): String {
        val sym = symbolFor(currencyCode)
        val sign = if (amount < 0) "-" else ""
        val v = abs(amount)
        return when {
            currencyCode == "INR" && v >= 1_00_00_000 -> "$sign$sym${String.format(Locale.US, "%.1f", v / 1_00_00_000)}Cr"
            currencyCode == "INR" && v >= 1_00_000 -> "$sign$sym${String.format(Locale.US, "%.1f", v / 1_00_000)}L"
            v >= 1_000_000 -> "$sign$sym${String.format(Locale.US, "%.1f", v / 1_000_000)}M"
            v >= 1_000 -> "$sign$sym${String.format(Locale.US, "%.1f", v / 1_000)}K"
            else -> "$sign$sym${String.format(Locale.US, "%.0f", v)}"
        }
    }

    fun formatMinutes(minutes: Int): String {
        val clamped = ((minutes % 1440) + 1440) % 1440
        val h24 = clamped / 60
        val m = clamped % 60
        val amPm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
    }

    fun todayIso(): String = dateToIso(Calendar.getInstance())

    fun dateToIso(cal: Calendar): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)

    fun isoToCalendar(iso: String): Calendar {
        val cal = Calendar.getInstance()
        return try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)
            if (parsed != null) cal.time = parsed
            cal
        } catch (_: Exception) {
            cal
        }
    }

    fun isoToDisplay(iso: String, pattern: String = "dd MMM yyyy"): String {
        val cal = isoToCalendar(iso)
        return SimpleDateFormat(pattern, Locale.getDefault()).format(cal.time)
    }

    fun isoToMonthKey(iso: String): String = if (iso.length >= 7) iso.substring(0, 7) else todayIso().substring(0, 7)

    fun currentMonthKey(): String = todayIso().substring(0, 7)

    fun currentMinutesOfDay(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    // 1 = Monday .. 7 = Sunday
    fun dayOfWeekFromCalendar(cal: Calendar): Int = when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 1
        Calendar.TUESDAY -> 2
        Calendar.WEDNESDAY -> 3
        Calendar.THURSDAY -> 4
        Calendar.FRIDAY -> 5
        Calendar.SATURDAY -> 6
        Calendar.SUNDAY -> 7
        else -> 1
    }

    fun dayNameShort(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        6 -> "Sat"
        7 -> "Sun"
        else -> "Mon"
    }

    fun dayNameFull(dayOfWeek: Int): String = when (dayOfWeek) {
        1 -> "Monday"
        2 -> "Tuesday"
        3 -> "Wednesday"
        4 -> "Thursday"
        5 -> "Friday"
        6 -> "Saturday"
        7 -> "Sunday"
        else -> "Monday"
    }

    fun formatSyncTime(millis: Long): String {
        if (millis <= 0L) return "Never synced"
        return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
    }

    fun offsetDaysIso(baseIso: String, days: Int): String {
        val cal = isoToCalendar(baseIso)
        cal.add(Calendar.DAY_OF_YEAR, days)
        return dateToIso(cal)
    }

    fun offsetMonthsIso(baseIso: String, months: Int): String {
        val cal = isoToCalendar(baseIso)
        cal.add(Calendar.MONTH, months)
        return dateToIso(cal)
    }

    fun daysBetween(startIso: String, endIso: String): Long {
        val s = isoToCalendar(startIso)
        s.set(Calendar.HOUR_OF_DAY, 0)
        s.set(Calendar.MINUTE, 0)
        s.set(Calendar.SECOND, 0)
        s.set(Calendar.MILLISECOND, 0)
        val e = isoToCalendar(endIso)
        e.set(Calendar.HOUR_OF_DAY, 0)
        e.set(Calendar.MINUTE, 0)
        e.set(Calendar.SECOND, 0)
        e.set(Calendar.MILLISECOND, 0)
        return (e.timeInMillis - s.timeInMillis) / (1000L * 60L * 60L * 24L)
    }
}
