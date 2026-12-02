package com.anuragkanojiya.myhealthpassport.feature.medication.util

import java.util.Calendar
import java.util.Locale

object MedicationTimeUtils {

    fun getDynamicGreeting(name: String = "Anurag"): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val timeGreeting = when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..22 -> "Good evening"
            else -> "Good night"
        }
        return if (name.isNotBlank()) "$timeGreeting, $name" else timeGreeting
    }

    fun getTimeRemainingString(timeStr: String): String {
        if (timeStr.isBlank()) return "Upcoming"
        val targetMillis = parseTimeStringToMillis(timeStr)
        val currentMillis = System.currentTimeMillis()
        val diffMillis = targetMillis - currentMillis

        if (diffMillis <= 0) {
            return "Due now"
        }

        val totalMinutes = (diffMillis / (1000 * 60)).toInt()
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60

        return when {
            totalMinutes < 1 -> "In <1 min"
            hours == 0 -> "In $minutes min"
            hours < 24 -> if (minutes == 0) "In ${hours}h" else "In ${hours}h ${minutes}m"
            else -> "In ${hours / 24}d"
        }
    }

    fun getCurrentFormattedTime(): String {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR)
        val displayHour = if (hour == 0) 12 else hour
        val minute = calendar.get(Calendar.MINUTE)
        val amPm = if (calendar.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
        return String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, amPm)
    }

    fun getSnoozedTimeString(snoozeMinutes: Int = 10): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MINUTE, snoozeMinutes)
        val hour = calendar.get(Calendar.HOUR)
        val displayHour = if (hour == 0) 12 else hour
        val minute = calendar.get(Calendar.MINUTE)
        val amPm = if (calendar.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
        return String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, minute, amPm)
    }

    fun parseTimeStringToMillis(timeStr: String): Long {
        val calendar = Calendar.getInstance()
        try {
            val parts = timeStr.trim().split(" ")
            if (parts.size == 2) {
                val timeParts = parts[0].split(":")
                var hour = timeParts[0].toInt()
                val minute = timeParts[1].toInt()
                val amPm = parts[1].uppercase(Locale.getDefault())

                if (amPm == "PM" && hour < 12) hour += 12
                if (amPm == "AM" && hour == 12) hour = 0

                calendar.set(Calendar.HOUR_OF_DAY, hour)
                calendar.set(Calendar.MINUTE, minute)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)

                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
        } catch (e: Exception) {
            return System.currentTimeMillis()
        }
        return calendar.timeInMillis
    }
}
