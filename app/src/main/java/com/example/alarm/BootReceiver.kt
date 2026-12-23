package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.BoltDatabase
import com.example.data.BoltRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_LOCKED_BOOT_COMPLETED
        ) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = BoltRepository(BoltDatabase.getInstance(context))
                repo.getAllSlotsOnce().filter { it.alarmEnabled }.forEach {
                    AlertScheduler.scheduleSlotAlert(context, it)
                }
                repo.getAllEventsOnce().filter { it.alertEnabled }.forEach {
                    AlertScheduler.scheduleEventAlert(context, it)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
