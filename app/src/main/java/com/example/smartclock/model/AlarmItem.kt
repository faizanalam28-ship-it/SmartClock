package com.example.smartclock.model

enum class RepeatMode {
    WEEKLY,
    MONTHLY_DATES
}

data class AlarmItem(
    val id: Int,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val isEnabled: Boolean = true,
    val repeatMode: RepeatMode = RepeatMode.WEEKLY,
    val daysOfWeek: Set<Int> = emptySet(),
    val daysOfMonth: Set<Int> = emptySet(),
    val repeatEveryMonth: Boolean = true,
    val snoozeEnabled: Boolean = true,
    val snoozeIntervalMinutes: Int = 5,
    val snoozeRepeatCount: Int = 3,
    val vibrate: Boolean = true,
    val soundEnabled: Boolean = true
)
