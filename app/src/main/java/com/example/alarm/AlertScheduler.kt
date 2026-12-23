package com.example.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import com.example.data.CalendarEventEntity
import com.example.data.TimetableSlotEntity
import com.example.domain.Formatters
import java.util.Calendar

object AlertScheduler {

    const val CHANNEL_ALARMS = "bolt_alarms_channel"
    const val CHANNEL_REMINDERS = "bolt_reminders_channel"

    const val ACTION_TRIGGER = "com.aistudio.bolt.ACTION_TRIGGER_ALERT"
    const val ACTION_SNOOZE = "com.aistudio.bolt.ACTION_SNOOZE_ALERT"
    const val ACTION_DISMISS = "com.aistudio.bolt.ACTION_DISMISS_ALERT"

    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_MODE = "extra_mode"
    const val EXTRA_REQ_CODE = "extra_req_code"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val alarmAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val alarmChannel = NotificationChannel(
                CHANNEL_ALARMS,
                "Bolt Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High-priority timetable and reminder alarms"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 300, 500)
                setSound(alarmSound, alarmAttrs)
            }

            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "Bolt Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Scheduled timetable and calendar notifications"
                enableVibration(true)
            }

            nm.createNotificationChannel(alarmChannel)
            nm.createNotificationChannel(reminderChannel)
        }
    }

    fun canScheduleExact(context: Context): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleSlotAlert(context: Context, slot: TimetableSlotEntity) {
        val reqCode = (10_000 + slot.id).toInt()
        if (!slot.alarmEnabled) {
            cancel(context, reqCode)
            return
        }
        val nextMillis = computeNextWeeklyTrigger(
            dayOfWeek = slot.dayOfWeek,
            minutesOfDay = (slot.startMinutes - slot.reminderMinutesBefore).coerceAtLeast(0)
        )
        val body = "${Formatters.formatMinutes(slot.startMinutes)} - ${Formatters.formatMinutes(slot.endMinutes)}" +
            if (slot.subtitle.isNotBlank()) " • ${slot.subtitle}" else ""
        scheduleAt(
            context = context,
            triggerAtMillis = nextMillis,
            requestCode = reqCode,
            title = slot.title,
            body = body,
            mode = slot.alarmMode
        )
    }

    fun scheduleEventAlert(context: Context, event: CalendarEventEntity) {
        val reqCode = (20_000 + event.id).toInt()
        if (!event.alertEnabled || event.timeMinutes == null) {
            cancel(context, reqCode)
            return
        }
        val cal = Formatters.isoToCalendar(event.dateIso)
        val targetMin = (event.timeMinutes - event.leadMinutes).coerceAtLeast(0)
        cal.set(Calendar.HOUR_OF_DAY, targetMin / 60)
        cal.set(Calendar.MINUTE, targetMin % 60)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        if (cal.timeInMillis <= System.currentTimeMillis()) {
            when (event.repeatRule) {
                "DAILY" -> while (cal.timeInMillis <= System.currentTimeMillis()) cal.add(Calendar.DAY_OF_YEAR, 1)
                "WEEKLY" -> while (cal.timeInMillis <= System.currentTimeMillis()) cal.add(Calendar.WEEK_OF_YEAR, 1)
                "MONTHLY" -> while (cal.timeInMillis <= System.currentTimeMillis()) cal.add(Calendar.MONTH, 1)
                else -> return
            }
        }
        val body = buildString {
            append(event.label)
            if (event.note.isNotBlank()) append(" • ").append(event.note)
        }
        scheduleAt(context, cal.timeInMillis, reqCode, event.title, body, event.alertMode)
    }

    fun scheduleTestNotification(context: Context, mode: String) {
        scheduleAt(
            context = context,
            triggerAtMillis = System.currentTimeMillis() + 2500L,
            requestCode = 99_001,
            title = if (mode == "ALARM") "Bolt Alarm Test" else "Bolt Reminder Test",
            body = "Notifications and alerts are working smoothly.",
            mode = mode
        )
    }

    fun scheduleAt(
        context: Context,
        triggerAtMillis: Long,
        requestCode: Int,
        title: String,
        body: String,
        mode: String
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlertReceiver::class.java).apply {
            action = ACTION_TRIGGER
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_MODE, mode)
            putExtra(EXTRA_REQ_CODE, requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (canScheduleExact(context)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    fun cancel(context: Context, requestCode: Int) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlertReceiver::class.java).apply { action = ACTION_TRIGGER }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) am.cancel(pi)
    }

    private fun computeNextWeeklyTrigger(dayOfWeek: Int, minutesOfDay: Int): Long {
        val targetCalDay = when (dayOfWeek) {
            1 -> Calendar.MONDAY
            2 -> Calendar.TUESDAY
            3 -> Calendar.WEDNESDAY
            4 -> Calendar.THURSDAY
            5 -> Calendar.FRIDAY
            6 -> Calendar.SATURDAY
            else -> Calendar.SUNDAY
        }
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, minutesOfDay / 60)
        cal.set(Calendar.MINUTE, minutesOfDay % 60)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        var guard = 0
        while ((cal.get(Calendar.DAY_OF_WEEK) != targetCalDay || cal.timeInMillis <= System.currentTimeMillis()) && guard < 10) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            guard++
        }
        return cal.timeInMillis
    }
}
