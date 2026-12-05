package com.piodev.habityfit.core.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class MonthGroup<T>(
    val monthKey: String,
    val monthLabel: String,
    val items: List<T>
)

fun <T> List<T>.groupByMonth(dateOf: (T) -> Long): List<MonthGroup<T>> {
    if (isEmpty()) return emptyList()

    val locale = Locale.getDefault()
    val keyFormat = SimpleDateFormat("yyyy-MM", Locale.US)
    val labelFormat = SimpleDateFormat("MMMM yyyy", locale)

    return groupBy { keyFormat.format(Date(dateOf(it))) }
        .map { (monthKey, monthItems) ->
            val label = labelFormat.format(Date(dateOf(monthItems.first())))
                .replaceFirstChar { char ->
                    if (char.isLowerCase()) char.titlecase(locale) else char.toString()
                }
            MonthGroup(
                monthKey = monthKey,
                monthLabel = label,
                items = monthItems.sortedByDescending(dateOf)
            )
        }
        .sortedByDescending { it.monthKey }
}

fun startOfWeek(date: Long): Long {
    val cal = Calendar.getInstance().apply {
        timeInMillis = date
        firstDayOfWeek = Calendar.MONDAY
        minimalDaysInFirstWeek = 4
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val offset = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY + 7) % 7
    cal.add(Calendar.DAY_OF_MONTH, -offset)
    return cal.timeInMillis
}
