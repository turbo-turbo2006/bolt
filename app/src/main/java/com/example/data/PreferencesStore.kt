package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bolt_prefs")

enum class AppThemeKey(val displayName: String, val accentHex: String, val subtitle: String) {
    LAVENDER("Lavender Blue", "#4B68FF", "Minimalist soft periwinkle"),
    EMERALD("Groww Emerald", "#00B386", "Crisp finance green"),
    OCEAN("Ocean Indigo", "#0284C7", "Calm deep sky blue"),
    SUNSET("Sunset Amber", "#EA580C", "Warm energetic coral"),
    ROSE("Rose Quartz", "#E11D48", "Soft modern berry"),
    GRAPHITE("Monochrome", "#334155", "Clean slate minimalism")
}

enum class DarkModeOption(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class LockType(val label: String) {
    NONE("None"),
    PIN("PIN"),
    PATTERN("Pattern")
}

data class BoltPreferences(
    val displayName: String = "Bolt User",
    val jobTitle: String = "Daily Planner",
    val currencyCode: String = "INR",
    val selectedTheme: AppThemeKey = AppThemeKey.LAVENDER,
    val darkMode: DarkModeOption = DarkModeOption.SYSTEM,
    val lockType: LockType = LockType.NONE,
    val biometricEnabled: Boolean = false,
    val lockHash: String = "",
    val lockSalt: String = "",
    val autoLockSeconds: Int = 60,
    val lockMoneyAndVault: Boolean = true,
    val defaultLeadMinutes: Int = 15,
    val defaultAlertMode: String = "NOTIFICATION",
    val alarmVibrate: Boolean = true,
    val driveAccountEmail: String = "",
    val lastDriveSyncMillis: Long = 0L,
    val driveAutoSync: Boolean = false
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val JOB_TITLE = stringPreferencesKey("job_title")
        val CURRENCY = stringPreferencesKey("currency_code")
        val THEME = stringPreferencesKey("selected_theme")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val LOCK_TYPE = stringPreferencesKey("lock_type")
        val BIOMETRIC = booleanPreferencesKey("biometric_enabled")
        val LOCK_HASH = stringPreferencesKey("lock_hash")
        val LOCK_SALT = stringPreferencesKey("lock_salt")
        val AUTO_LOCK_SEC = intPreferencesKey("auto_lock_seconds")
        val LOCK_MONEY_VAULT = booleanPreferencesKey("lock_money_vault")
        val LEAD_MIN = intPreferencesKey("default_lead_minutes")
        val ALERT_MODE = stringPreferencesKey("default_alert_mode")
        val ALARM_VIBRATE = booleanPreferencesKey("alarm_vibrate")
        val DRIVE_EMAIL = stringPreferencesKey("drive_email")
        val LAST_SYNC = longPreferencesKey("last_drive_sync")
        val DRIVE_AUTO = booleanPreferencesKey("drive_auto_sync")
    }

    val prefsFlow: Flow<BoltPreferences> = context.dataStore.data.map { p ->
        BoltPreferences(
            displayName = p[Keys.DISPLAY_NAME] ?: "Bolt User",
            jobTitle = p[Keys.JOB_TITLE] ?: "Student & Planner",
            currencyCode = p[Keys.CURRENCY] ?: "INR",
            selectedTheme = AppThemeKey.entries.firstOrNull { it.name == p[Keys.THEME] } ?: AppThemeKey.LAVENDER,
            darkMode = DarkModeOption.entries.firstOrNull { it.name == p[Keys.DARK_MODE] } ?: DarkModeOption.SYSTEM,
            lockType = LockType.entries.firstOrNull { it.name == p[Keys.LOCK_TYPE] } ?: LockType.NONE,
            biometricEnabled = p[Keys.BIOMETRIC] ?: false,
            lockHash = p[Keys.LOCK_HASH] ?: "",
            lockSalt = p[Keys.LOCK_SALT] ?: "",
            autoLockSeconds = p[Keys.AUTO_LOCK_SEC] ?: 60,
            lockMoneyAndVault = p[Keys.LOCK_MONEY_VAULT] ?: true,
            defaultLeadMinutes = p[Keys.LEAD_MIN] ?: 15,
            defaultAlertMode = p[Keys.ALERT_MODE] ?: "NOTIFICATION",
            alarmVibrate = p[Keys.ALARM_VIBRATE] ?: true,
            driveAccountEmail = p[Keys.DRIVE_EMAIL] ?: "",
            lastDriveSyncMillis = p[Keys.LAST_SYNC] ?: 0L,
            driveAutoSync = p[Keys.DRIVE_AUTO] ?: false
        )
    }

    suspend fun updateProfile(name: String, jobTitle: String) {
        context.dataStore.edit {
            it[Keys.DISPLAY_NAME] = name.trim().ifEmpty { "Bolt User" }
            it[Keys.JOB_TITLE] = jobTitle.trim()
        }
    }

    suspend fun updateCurrency(code: String) {
        context.dataStore.edit { it[Keys.CURRENCY] = code }
    }

    suspend fun updateTheme(theme: AppThemeKey) {
        context.dataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun updateDarkMode(mode: DarkModeOption) {
        context.dataStore.edit { it[Keys.DARK_MODE] = mode.name }
    }

    suspend fun setLock(type: LockType, hash: String, salt: String, biometric: Boolean) {
        context.dataStore.edit {
            it[Keys.LOCK_TYPE] = type.name
            it[Keys.LOCK_HASH] = hash
            it[Keys.LOCK_SALT] = salt
            it[Keys.BIOMETRIC] = biometric
        }
    }

    suspend fun updateBiometric(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BIOMETRIC] = enabled }
    }

    suspend fun updateAutoLockSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.AUTO_LOCK_SEC] = seconds }
    }

    suspend fun updateLockScope(lockMoneyAndVault: Boolean) {
        context.dataStore.edit { it[Keys.LOCK_MONEY_VAULT] = lockMoneyAndVault }
    }

    suspend fun updateAlertDefaults(leadMinutes: Int, mode: String, vibrate: Boolean) {
        context.dataStore.edit {
            it[Keys.LEAD_MIN] = leadMinutes
            it[Keys.ALERT_MODE] = mode
            it[Keys.ALARM_VIBRATE] = vibrate
        }
    }

    suspend fun updateDriveAccount(email: String) {
        context.dataStore.edit { it[Keys.DRIVE_EMAIL] = email }
    }

    suspend fun updateDriveSync(timestampMillis: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC] = timestampMillis }
    }

    suspend fun updateDriveAutoSync(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DRIVE_AUTO] = enabled }
    }
}
