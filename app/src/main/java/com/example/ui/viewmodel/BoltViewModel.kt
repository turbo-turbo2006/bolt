package com.example.ui.viewmodel

import android.app.Activity
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BoltApp
import com.example.alarm.AlertScheduler
import com.example.cloud.DriveAuthOutcome
import com.example.data.AppThemeKey
import com.example.data.BoltPreferences
import com.example.data.CalendarEventEntity
import com.example.data.DailyTaskEntity
import com.example.data.DarkModeOption
import com.example.data.LoanPaymentEntity
import com.example.data.LockType
import com.example.data.MoneyAccountEntity
import com.example.data.MoneyBudgetEntity
import com.example.data.MoneyCategoryEntity
import com.example.data.MoneyInvestmentEntity
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyTransactionEntity
import com.example.data.SlotCompletionEntity
import com.example.data.TimetableSlotEntity
import com.example.data.VaultItemEntity
import com.example.security.CryptoManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DrivePendingAction { CONNECT_ONLY, UPLOAD, DOWNLOAD }

class BoltViewModel(application: android.app.Application) : AndroidViewModel(application) {

    private val app = application as BoltApp
    private val repo = app.repository
    private val prefsStore = app.preferencesStore
    private val drive = app.driveSyncManager

    val prefs: StateFlow<BoltPreferences> = prefsStore.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BoltPreferences())

    val timetableSlots: StateFlow<List<TimetableSlotEntity>> = repo.timetableSlots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val slotCompletions: StateFlow<List<SlotCompletionEntity>> = repo.slotCompletions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyTasks: StateFlow<List<DailyTaskEntity>> = repo.dailyTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarEvents: StateFlow<List<CalendarEventEntity>> = repo.calendarEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accounts: StateFlow<List<MoneyAccountEntity>> = repo.accounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<MoneyCategoryEntity>> = repo.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<MoneyTransactionEntity>> = repo.transactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<MoneyBudgetEntity>> = repo.budgets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loans: StateFlow<List<MoneyLoanEntity>> = repo.loans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val loanPayments: StateFlow<List<LoanPaymentEntity>> = repo.loanPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val investments: StateFlow<List<MoneyInvestmentEntity>> = repo.investments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultItems: StateFlow<List<VaultItemEntity>> = repo.vaultItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isSensitiveUnlocked = MutableStateFlow(false)
    val isSensitiveUnlocked: StateFlow<Boolean> = _isSensitiveUnlocked.asStateFlow()

    private var lastBackgroundMillis: Long = 0L

    private val _isDriveBusy = MutableStateFlow(false)
    val isDriveBusy: StateFlow<Boolean> = _isDriveBusy.asStateFlow()

    private val _pendingDriveAction = MutableStateFlow<DrivePendingAction?>(null)
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _driveResolutionIntent = MutableSharedFlow<android.app.PendingIntent>(extraBufferCapacity = 2)
    val driveResolutionIntent: SharedFlow<android.app.PendingIntent> = _driveResolutionIntent.asSharedFlow()

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    // --- Lock Gate ---
    fun markUnlocked() {
        _isSensitiveUnlocked.value = true
    }

    fun lockNow() {
        _isSensitiveUnlocked.value = false
    }

    fun verifyLockSecret(input: String): Boolean {
        val p = prefs.value
        val ok = CryptoManager.verifySecret(input, p.lockSalt, p.lockHash)
        if (ok) _isSensitiveUnlocked.value = true
        return ok
    }

    fun configureLock(type: LockType, secret: String?, biometric: Boolean) {
        viewModelScope.launch {
            if (type == LockType.NONE || secret.isNullOrBlank()) {
                prefsStore.setLock(LockType.NONE, "", "", false)
                _isSensitiveUnlocked.value = true
                emitMessage("App lock disabled")
            } else {
                val salt = CryptoManager.generateSaltB64()
                val hash = CryptoManager.hashSecret(secret, salt)
                prefsStore.setLock(type, hash, salt, biometric)
                _isSensitiveUnlocked.value = true
                emitMessage("${type.label} lock saved")
            }
        }
    }

    fun onAppBackgrounded() {
        lastBackgroundMillis = System.currentTimeMillis()
    }

    fun onAppResumed() {
        val p = prefs.value
        if (p.lockType != LockType.NONE && lastBackgroundMillis > 0L) {
            val elapsedSec = (System.currentTimeMillis() - lastBackgroundMillis) / 1000L
            if (elapsedSec >= p.autoLockSeconds) {
                _isSensitiveUnlocked.value = false
            }
        }
        lastBackgroundMillis = 0L
    }

    // --- Timetable ---
    fun saveSlot(slot: TimetableSlotEntity) {
        viewModelScope.launch {
            val id = repo.upsertSlot(slot)
            val saved = slot.copy(id = if (slot.id == 0L) id else slot.id)
            AlertScheduler.scheduleSlotAlert(app, saved)
            emitMessage(if (slot.id == 0L) "Added to timetable" else "Updated slot")
        }
    }

    fun deleteSlot(slot: TimetableSlotEntity) {
        viewModelScope.launch {
            AlertScheduler.cancel(app, (10_000 + slot.id).toInt())
            repo.deleteSlot(slot)
            emitMessage("Removed slot")
        }
    }

    fun copyDaySchedule(sourceDay: Int, targetDay: Int) {
        viewModelScope.launch {
            repo.copyDaySchedule(sourceDay, targetDay)
            emitMessage("Copied day schedule")
        }
    }

    fun toggleSlotDone(slotId: Long, dateIso: String, currentlyDone: Boolean) {
        viewModelScope.launch {
            repo.toggleSlotCompletion(slotId, dateIso, !currentlyDone)
        }
    }

    // --- Habitica Daily Tasks ---
    fun saveDailyTask(task: DailyTaskEntity) {
        viewModelScope.launch {
            repo.upsertTask(task)
            emitMessage(if (task.id == 0L) "Task added" else "Task updated")
        }
    }

    fun deleteDailyTask(task: DailyTaskEntity) {
        viewModelScope.launch {
            repo.deleteTask(task)
            emitMessage("Task deleted")
        }
    }

    fun toggleDailyTask(task: DailyTaskEntity, dateIso: String) {
        viewModelScope.launch {
            repo.toggleDailyTaskForDate(task, dateIso)
        }
    }

    // --- Calendar ---
    fun saveEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            val id = repo.upsertEvent(event)
            val saved = event.copy(id = if (event.id == 0L) id else event.id)
            AlertScheduler.scheduleEventAlert(app, saved)
            emitMessage(if (event.isMarkerOnly) "Date marked" else "Reminder saved")
        }
    }

    fun deleteEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            AlertScheduler.cancel(app, (20_000 + event.id).toInt())
            repo.deleteEvent(event)
            emitMessage("Event removed")
        }
    }

    // --- Money ---
    fun saveAccount(account: MoneyAccountEntity) {
        viewModelScope.launch {
            repo.upsertAccount(account)
            emitMessage("Account saved")
        }
    }

    fun deleteAccount(account: MoneyAccountEntity) {
        viewModelScope.launch {
            repo.deleteAccount(account)
            emitMessage("Account deleted")
        }
    }

    fun saveCategory(cat: MoneyCategoryEntity) {
        viewModelScope.launch {
            repo.upsertCategory(cat)
            emitMessage(if (cat.kind == "INCOME") "Income source saved" else "Category saved")
        }
    }

    fun deleteCategory(cat: MoneyCategoryEntity) {
        viewModelScope.launch {
            repo.deleteCategory(cat)
            emitMessage("Removed")
        }
    }

    fun saveTransaction(tx: MoneyTransactionEntity) {
        viewModelScope.launch {
            repo.upsertTransaction(tx)
            emitMessage("Transaction recorded")
        }
    }

    fun deleteTransaction(tx: MoneyTransactionEntity) {
        viewModelScope.launch {
            repo.deleteTransaction(tx)
            emitMessage("Transaction deleted")
        }
    }

    fun saveBudget(budget: MoneyBudgetEntity) {
        viewModelScope.launch {
            repo.upsertBudget(budget)
            emitMessage("Budget updated")
        }
    }

    fun deleteBudget(budget: MoneyBudgetEntity) {
        viewModelScope.launch {
            repo.deleteBudget(budget)
            emitMessage("Budget removed")
        }
    }

    fun saveLoan(loan: MoneyLoanEntity) {
        viewModelScope.launch {
            repo.upsertLoan(loan)
            emitMessage("Loan saved")
        }
    }

    fun deleteLoan(loan: MoneyLoanEntity) {
        viewModelScope.launch {
            repo.deleteLoan(loan)
            emitMessage("Loan deleted")
        }
    }

    fun addLoanPayment(loanId: Long, amount: Double, dateIso: String, note: String) {
        viewModelScope.launch {
            repo.insertLoanPayment(LoanPaymentEntity(loanId = loanId, amount = amount, dateIso = dateIso, note = note))
            emitMessage("Repayment logged")
        }
    }

    fun setLoanSettled(loan: MoneyLoanEntity, settled: Boolean) {
        viewModelScope.launch {
            repo.upsertLoan(loan.copy(settled = settled))
            emitMessage(if (settled) "Marked settled" else "Reopened loan")
        }
    }

    fun saveInvestment(inv: MoneyInvestmentEntity) {
        viewModelScope.launch {
            repo.upsertInvestment(inv.copy(updatedAt = System.currentTimeMillis()))
            emitMessage("Investment saved")
        }
    }

    fun deleteInvestment(inv: MoneyInvestmentEntity) {
        viewModelScope.launch {
            repo.deleteInvestment(inv)
            emitMessage("Investment removed")
        }
    }

    fun exportCsv() {
        viewModelScope.launch {
            repo.shareTransactionsCsv(app, prefs.value.currencyCode)
                .onFailure { emitMessage("Export failed: ${it.localizedMessage}") }
        }
    }

    // --- Vault ---
    fun saveVaultItem(
        existingId: Long,
        title: String,
        category: String,
        username: String,
        plainPassword: String,
        url: String,
        plainNote: String
    ) {
        viewModelScope.launch {
            val encPwd = CryptoManager.encrypt(plainPassword)
            val encNote = if (plainNote.isNotEmpty()) CryptoManager.encrypt(plainNote) else null
            val item = VaultItemEntity(
                id = existingId,
                title = title.trim(),
                category = category,
                username = username.trim(),
                encryptedPassword = encPwd.ciphertextB64,
                iv = encPwd.ivB64,
                url = url.trim(),
                encryptedNote = encNote?.ciphertextB64 ?: "",
                noteIv = encNote?.ivB64 ?: "",
                strengthScore = CryptoManager.evaluateStrength(plainPassword),
                updatedAt = System.currentTimeMillis()
            )
            repo.upsertVaultItem(item)
            emitMessage("Credential saved securely")
        }
    }

    fun deleteVaultItem(item: VaultItemEntity) {
        viewModelScope.launch {
            repo.deleteVaultItem(item)
            emitMessage("Credential deleted")
        }
    }

    // --- Preferences ---
    fun updateProfile(name: String, jobTitle: String) = viewModelScope.launch {
        prefsStore.updateProfile(name, jobTitle)
        emitMessage("Profile saved")
    }

    fun updateCurrency(code: String) = viewModelScope.launch {
        prefsStore.updateCurrency(code)
    }

    fun updateTheme(theme: AppThemeKey) = viewModelScope.launch {
        prefsStore.updateTheme(theme)
    }

    fun updateDarkMode(mode: DarkModeOption) = viewModelScope.launch {
        prefsStore.updateDarkMode(mode)
    }

    fun updateBiometric(enabled: Boolean) = viewModelScope.launch {
        prefsStore.updateBiometric(enabled)
    }

    fun updateAutoLockSeconds(seconds: Int) = viewModelScope.launch {
        prefsStore.updateAutoLockSeconds(seconds)
    }

    fun updateLockScope(lockMoneyAndVault: Boolean) = viewModelScope.launch {
        prefsStore.updateLockScope(lockMoneyAndVault)
    }

    fun updateAlertDefaults(leadMinutes: Int, mode: String, vibrate: Boolean) = viewModelScope.launch {
        prefsStore.updateAlertDefaults(leadMinutes, mode, vibrate)
        emitMessage("Alert preferences updated")
    }

    // --- Local Backup JSON (SAF) ---
    suspend fun buildBackupJson(): String = repo.exportBackupJson()

    fun restoreFromJson(json: String) {
        viewModelScope.launch {
            repo.importBackupJson(json)
                .onSuccess { count -> emitMessage("Restored $count items successfully") }
                .onFailure { emitMessage("Restore failed: ${it.localizedMessage}") }
        }
    }

    // --- Optional Google Drive Sync ---
    fun startDriveAction(activity: Activity, action: DrivePendingAction) {
        viewModelScope.launch {
            _isDriveBusy.value = true
            _pendingDriveAction.value = action
            when (val outcome = drive.authorizeDrive(activity)) {
                is DriveAuthOutcome.Authorized -> {
                    prefsStore.updateDriveAccount(outcome.accountEmail)
                    executeDriveAction(outcome.accessToken, action)
                }
                is DriveAuthOutcome.NeedsResolution -> {
                    _isDriveBusy.value = false
                    _driveResolutionIntent.tryEmit(outcome.pendingIntent)
                }
                is DriveAuthOutcome.Error -> {
                    _isDriveBusy.value = false
                    _pendingDriveAction.value = null
                    emitMessage(outcome.message)
                }
            }
        }
    }

    fun handleDriveAuthResult(activity: Activity, data: Intent?) {
        val action = _pendingDriveAction.value ?: DrivePendingAction.CONNECT_ONLY
        viewModelScope.launch {
            _isDriveBusy.value = true
            when (val outcome = drive.extractResultFromIntent(activity, data)) {
                is DriveAuthOutcome.Authorized -> {
                    prefsStore.updateDriveAccount(outcome.accountEmail)
                    executeDriveAction(outcome.accessToken, action)
                }
                is DriveAuthOutcome.Error -> {
                    _isDriveBusy.value = false
                    _pendingDriveAction.value = null
                    emitMessage(outcome.message)
                }
                is DriveAuthOutcome.NeedsResolution -> {
                    _isDriveBusy.value = false
                }
            }
        }
    }

    private suspend fun executeDriveAction(token: String, action: DrivePendingAction) {
        try {
            when (action) {
                DrivePendingAction.CONNECT_ONLY -> emitMessage("Google Drive connected")
                DrivePendingAction.UPLOAD -> {
                    val json = repo.exportBackupJson()
                    drive.uploadBackup(token, json)
                        .onSuccess {
                            prefsStore.updateDriveSync(System.currentTimeMillis())
                            emitMessage("Backed up Bolt data to Google Drive")
                        }
                        .onFailure { emitMessage(it.localizedMessage ?: "Drive upload failed") }
                }
                DrivePendingAction.DOWNLOAD -> {
                    drive.downloadBackup(token)
                        .onSuccess { json ->
                            repo.importBackupJson(json)
                                .onSuccess { count ->
                                    prefsStore.updateDriveSync(System.currentTimeMillis())
                                    emitMessage("Restored $count items from Google Drive")
                                }
                                .onFailure { emitMessage("Invalid backup file: ${it.localizedMessage}") }
                        }
                        .onFailure { emitMessage(it.localizedMessage ?: "Drive restore failed") }
                }
            }
        } finally {
            _isDriveBusy.value = false
            _pendingDriveAction.value = null
        }
    }

    fun disconnectDrive() {
        viewModelScope.launch {
            prefsStore.updateDriveAccount("")
            prefsStore.updateDriveAutoSync(false)
            emitMessage("Disconnected Google Drive")
        }
    }

    fun toggleDriveAutoSync(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.updateDriveAutoSync(enabled)
        }
    }
}
