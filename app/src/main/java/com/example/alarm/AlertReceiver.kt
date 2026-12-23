package com.example.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

class AlertReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reqCode = intent.getIntExtra(AlertScheduler.EXTRA_REQ_CODE, 9000)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        when (intent.action) {
            AlertScheduler.ACTION_DISMISS -> {
                nm.cancel(reqCode)
                return
            }
            AlertScheduler.ACTION_SNOOZE -> {
                nm.cancel(reqCode)
                val title = intent.getStringExtra(AlertScheduler.EXTRA_TITLE) ?: "Bolt Alert"
                val body = intent.getStringExtra(AlertScheduler.EXTRA_BODY) ?: ""
                val mode = intent.getStringExtra(AlertScheduler.EXTRA_MODE) ?: "ALARM"
                AlertScheduler.scheduleAt(
                    context = context,
                    triggerAtMillis = System.currentTimeMillis() + 10 * 60 * 1000L,
                    requestCode = reqCode,
                    title = title,
                    body = "$body (Snoozed)",
                    mode = mode
                )
                return
            }
        }

        val title = intent.getStringExtra(AlertScheduler.EXTRA_TITLE) ?: "Bolt Reminder"
        val body = intent.getStringExtra(AlertScheduler.EXTRA_BODY) ?: "Scheduled activity"
        val mode = intent.getStringExtra(AlertScheduler.EXTRA_MODE) ?: "NOTIFICATION"
        val isAlarm = mode == "ALARM"

        AlertScheduler.createChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            context, reqCode, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, AlertReceiver::class.java).apply {
            action = AlertScheduler.ACTION_SNOOZE
            putExtra(AlertScheduler.EXTRA_TITLE, title)
            putExtra(AlertScheduler.EXTRA_BODY, body)
            putExtra(AlertScheduler.EXTRA_MODE, mode)
            putExtra(AlertScheduler.EXTRA_REQ_CODE, reqCode)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context, reqCode + 50000, snoozeIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, AlertReceiver::class.java).apply {
            action = AlertScheduler.ACTION_DISMISS
            putExtra(AlertScheduler.EXTRA_REQ_CODE, reqCode)
        }
        val dismissPi = PendingIntent.getBroadcast(
            context, reqCode + 60000, dismissIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = if (isAlarm) AlertScheduler.CHANNEL_ALARMS else AlertScheduler.CHANNEL_REMINDERS
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_bolt_fg)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openPi)
            .setAutoCancel(!isAlarm)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(if (isAlarm) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .addAction(0, "Snooze 10m", snoozePi)
            .addAction(0, "Dismiss", dismissPi)

        if (isAlarm) {
            val ringtone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            builder.setSound(ringtone)
                .setVibrate(longArrayOf(0, 500, 300, 500))
                .setOngoing(true)
        }

        nm.notify(reqCode, builder.build())
    }
}
