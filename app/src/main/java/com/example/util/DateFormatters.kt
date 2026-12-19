package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

object DateFormatters {
    private val frenchLocale = Locale.FRENCH

    fun formatLongDate(millis: Long): String =
        SimpleDateFormat("d MMMM yyyy", frenchLocale).format(Date(millis))

    fun formatShortDate(millis: Long): String =
        SimpleDateFormat("d MMM yyyy", frenchLocale).format(Date(millis))

    fun formatDayMonth(millis: Long): String =
        SimpleDateFormat("d MMMM", frenchLocale).format(Date(millis))

    fun daysSince(startMillis: Long): Int {
        val start = startOfDay(startMillis)
        val today = startOfDay(System.currentTimeMillis())
        val diff = today - start
        return maxOf(0, TimeUnit.MILLISECONDS.toDays(diff).toInt())
    }

    fun milestoneDayDelta(targetMillis: Long, recurringYearly: Boolean): Int {
        val today = startOfDay(System.currentTimeMillis())
        val effectiveTarget = if (recurringYearly) {
            val todayCal = Calendar.getInstance().apply { timeInMillis = today }
            val targetCal = Calendar.getInstance().apply {
                timeInMillis = startOfDay(targetMillis)
                set(Calendar.YEAR, todayCal.get(Calendar.YEAR))
            }
            if (targetCal.timeInMillis < today) {
                targetCal.add(Calendar.YEAR, 1)
            }
            targetCal.timeInMillis
        } else {
            startOfDay(targetMillis)
        }
        return TimeUnit.MILLISECONDS.toDays(effectiveTarget - today).toInt()
    }

    fun formatAbsoluteDelta(days: Int): Int = abs(days)

    private fun startOfDay(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
