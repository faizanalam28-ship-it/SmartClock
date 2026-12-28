package com.example.smartclock.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.smartclock.AlarmReceiver
import com.example.smartclock.model.AlarmItem
import com.example.smartclock.model.RepeatMode
import java.util.Calendar

object AlarmScheduler {

    fun calculateNextTriggerTime(alarm: AlarmItem): Calendar? {
        val now = Calendar.getInstance()
        val candidate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        when (alarm.repeatMode) {
            RepeatMode.WEEKLY -> {
                if (alarm.daysOfWeek.isEmpty()) {
                    if (candidate.before(now)) candidate.add(Calendar.DAY_OF_YEAR, 1)
                    return candidate
                }
                for (i in 0..7) {
                    val check = (candidate.clone() as Calendar).apply {
                        add(Calendar.DAY_OF_YEAR, i)
                    }
                    if (alarm.daysOfWeek.contains(check.get(Calendar.DAY_OF_WEEK)) && check.after(now)) {
                        return check
                    }
                }
            }
            RepeatMode.MONTHLY_DATES -> {
                if (alarm.daysOfMonth.isEmpty()) {
                    if (candidate.before(now)) candidate.add(Calendar.DAY_OF_YEAR, 1)
                    return candidate
                }
                for (monthOffset in 0..12) {
                    val monthCal = (candidate.clone() as Calendar).apply {
                        set(Calendar.DAY_OF_MONTH, 1)
                        add(Calendar.MONTH, monthOffset)
                    }
                    val maxDay = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val sortedDates = alarm.daysOfMonth.filter { it in 1..maxDay }.sorted()

                    for (day in sortedDates) {
                        val check = (monthCal.clone() as Calendar).apply {
                            set(Calendar.DAY_OF_MONTH, day)
                            set(Calendar.HOUR_OF_DAY, alarm.hour)
                            set(Calendar.MINUTE, alarm.minute)
                            set(Calendar.SECOND, 0)
                        }
                        if (check.after(now)) {
                            return check
                        }
                    }
                }
            }
        }
        return null
    }

    fun schedule(context: Context, alarm: AlarmItem) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerTime = calculateNextTriggerTime(alarm) ?: return

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("ALARM_ID", alarm.id)
            putExtra("LABEL", alarm.label.ifEmpty { "Alarm" })
            putExtra("SNOOZE_ENABLED", alarm.snoozeEnabled)
            putExtra("SNOOZE_INTERVAL", alarm.snoozeIntervalMinutes)
            putExtra("VIBRATE", alarm.vibrate)
            putExtra("REPEAT_EVERY_MONTH", alarm.repeatEveryMonth)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime.timeInMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime.timeInMillis, pendingIntent)
        }
    }

    fun cancel(context: Context, alarmId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
