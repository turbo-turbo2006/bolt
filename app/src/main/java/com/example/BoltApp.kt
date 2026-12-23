package com.example

import android.app.Application
import com.example.alarm.AlertScheduler
import com.example.cloud.GoogleDriveSyncManager
import com.example.data.BoltDatabase
import com.example.data.BoltRepository
import com.example.data.PreferencesStore

class BoltApp : Application() {
    lateinit var database: BoltDatabase
        private set
    lateinit var repository: BoltRepository
        private set
    lateinit var preferencesStore: PreferencesStore
        private set
    lateinit var driveSyncManager: GoogleDriveSyncManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = BoltDatabase.getInstance(this)
        repository = BoltRepository(database)
        preferencesStore = PreferencesStore(this)
        driveSyncManager = GoogleDriveSyncManager()
        AlertScheduler.createChannels(this)
    }
}
