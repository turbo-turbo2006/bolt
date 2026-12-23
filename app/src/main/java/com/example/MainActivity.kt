package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LockType
import com.example.security.BiometricHelper
import com.example.ui.components.LockGatePanel
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.MoneyScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SettingsSubPage
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.BoltTheme
import com.example.ui.viewmodel.BoltViewModel
import com.example.ui.viewmodel.DrivePendingAction
import kotlinx.coroutines.launch

enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TODAY("Today", Icons.Rounded.Home, Icons.Outlined.Home, "nav_today"),
    CALENDAR("Calendar", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    MONEY("Money", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_money"),
    VAULT("Vault", Icons.Rounded.Lock, Icons.Outlined.Lock, "nav_vault")
}

class MainActivity : FragmentActivity() {

    private val viewModel: BoltViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BoltRoot(activity = this, viewModel = viewModel)
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.onAppBackgrounded()
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppResumed()
    }
}

@Composable
private fun BoltRoot(activity: FragmentActivity, viewModel: BoltViewModel) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val slots by viewModel.timetableSlots.collectAsStateWithLifecycle()
    val slotCompletions by viewModel.slotCompletions.collectAsStateWithLifecycle()
    val dailyTasks by viewModel.dailyTasks.collectAsStateWithLifecycle()
    val calendarEvents by viewModel.calendarEvents.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    val loans by viewModel.loans.collectAsStateWithLifecycle()
    val loanPayments by viewModel.loanPayments.collectAsStateWithLifecycle()
    val investments by viewModel.investments.collectAsStateWithLifecycle()
    val vaultItems by viewModel.vaultItems.collectAsStateWithLifecycle()
    val isUnlocked by viewModel.isSensitiveUnlocked.collectAsStateWithLifecycle()
    val isDriveBusy by viewModel.isDriveBusy.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(MainTab.TODAY) }
    var showProfileSettings by remember { mutableStateOf(false) }
    var settingsStartPage by remember { mutableStateOf(SettingsSubPage.MENU) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Android 13+ notification permission launcher
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!granted) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // Google Drive OAuth resolution launcher
    val driveAuthLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { res ->
        viewModel.handleDriveAuthResult(activity, res.data)
    }

    // Local JSON Backup (SAF)
    val saveJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.buildBackupJson()
                    activity.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                    viewModel.emitMessage("Saved local backup JSON")
                }.onFailure { viewModel.emitMessage("Save failed: ${it.localizedMessage}") }
            }
        }
    }
    val openJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = activity.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                    if (json.isNotBlank()) viewModel.restoreFromJson(json)
                }.onFailure { viewModel.emitMessage("Read failed: ${it.localizedMessage}") }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.driveResolutionIntent.collect { pendingIntent ->
            driveAuthLauncher.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
        }
    }

    BoltTheme(themeKey = prefs.selectedTheme, darkMode = prefs.darkMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail && !showProfileSettings) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.testTag),
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && !showProfileSettings) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (showProfileSettings) {
                            ProfileSettingsScreen(
                                prefs = prefs,
                                slots = slots,
                                categories = categories,
                                isDriveBusy = isDriveBusy,
                                initialSubPage = settingsStartPage,
                                onCloseToHome = {
                                    showProfileSettings = false
                                    settingsStartPage = SettingsSubPage.MENU
                                },
                                onUpdateProfile = viewModel::updateProfile,
                                onUpdateTheme = viewModel::updateTheme,
                                onUpdateDarkMode = viewModel::updateDarkMode,
                                onUpdateCurrency = viewModel::updateCurrency,
                                onSaveSlot = viewModel::saveSlot,
                                onDeleteSlot = viewModel::deleteSlot,
                                onCopyDaySchedule = viewModel::copyDaySchedule,
                                onSaveCategory = viewModel::saveCategory,
                                onDeleteCategory = viewModel::deleteCategory,
                                onConfigureLock = viewModel::configureLock,
                                onUpdateBiometric = viewModel::updateBiometric,
                                onUpdateAutoLockSeconds = viewModel::updateAutoLockSeconds,
                                onUpdateAlertDefaults = viewModel::updateAlertDefaults,
                                onConnectDrive = { viewModel.startDriveAction(activity, DrivePendingAction.CONNECT_ONLY) },
                                onUploadDrive = { viewModel.startDriveAction(activity, DrivePendingAction.UPLOAD) },
                                onDownloadDrive = { viewModel.startDriveAction(activity, DrivePendingAction.DOWNLOAD) },
                                onDisconnectDrive = viewModel::disconnectDrive,
                                onToggleDriveAutoSync = viewModel::toggleDriveAutoSync,
                                onExportLocalJson = { saveJsonLauncher.launch("bolt_backup.json") },
                                onImportLocalJson = { openJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                onExportCsv = viewModel::exportCsv,
                                onMessage = viewModel::emitMessage
                            )
                        } else {
                            when (activeTab) {
                                MainTab.TODAY -> TodayScreen(
                                    displayName = prefs.displayName,
                                    slots = slots,
                                    slotCompletions = slotCompletions,
                                    dailyTasks = dailyTasks,
                                    onToggleSlotDone = viewModel::toggleSlotDone,
                                    onToggleSlotAlarm = { slot ->
                                        viewModel.saveSlot(slot.copy(alarmEnabled = !slot.alarmEnabled))
                                    },
                                    onToggleDailyTask = viewModel::toggleDailyTask,
                                    onSaveDailyTask = viewModel::saveDailyTask,
                                    onDeleteDailyTask = viewModel::deleteDailyTask,
                                    onOpenTimetableBuilder = {
                                        settingsStartPage = SettingsSubPage.TIMETABLE_BUILDER
                                        showProfileSettings = true
                                    },
                                    onOpenProfile = {
                                        settingsStartPage = SettingsSubPage.MENU
                                        showProfileSettings = true
                                    }
                                )

                                MainTab.CALENDAR -> CalendarScreen(
                                    events = calendarEvents,
                                    slots = slots,
                                    onSaveEvent = viewModel::saveEvent,
                                    onDeleteEvent = viewModel::deleteEvent
                                )

                                MainTab.MONEY -> {
                                    val needsLock = prefs.lockType != LockType.NONE && prefs.lockMoneyAndVault && !isUnlocked
                                    if (needsLock) {
                                        LockGatePanel(
                                            sectionLabel = "MyMoney",
                                            lockType = prefs.lockType,
                                            biometricEnabled = prefs.biometricEnabled,
                                            onVerify = viewModel::verifyLockSecret,
                                            onTriggerBiometric = {
                                                BiometricHelper.promptBiometric(
                                                    activity = activity,
                                                    title = "Unlock MyMoney",
                                                    onSuccess = { viewModel.markUnlocked() },
                                                    onError = { viewModel.emitMessage(it) }
                                                )
                                            },
                                            onOpenSettingsToSetup = {
                                                settingsStartPage = SettingsSubPage.SECURITY
                                                showProfileSettings = true
                                            }
                                        )
                                    } else {
                                        MoneyScreen(
                                            currencyCode = prefs.currencyCode,
                                            accounts = accounts,
                                            categories = categories,
                                            transactions = transactions,
                                            budgets = budgets,
                                            loans = loans,
                                            loanPayments = loanPayments,
                                            investments = investments,
                                            onSaveAccount = viewModel::saveAccount,
                                            onDeleteAccount = viewModel::deleteAccount,
                                            onSaveTransaction = viewModel::saveTransaction,
                                            onDeleteTransaction = viewModel::deleteTransaction,
                                            onSaveBudget = viewModel::saveBudget,
                                            onDeleteBudget = viewModel::deleteBudget,
                                            onSaveLoan = viewModel::saveLoan,
                                            onDeleteLoan = viewModel::deleteLoan,
                                            onAddLoanPayment = viewModel::addLoanPayment,
                                            onSetLoanSettled = viewModel::setLoanSettled,
                                            onSaveInvestment = viewModel::saveInvestment,
                                            onDeleteInvestment = viewModel::deleteInvestment,
                                            onExportCsv = viewModel::exportCsv,
                                            onLockNow = {
                                                if (prefs.lockType == LockType.NONE) {
                                                    settingsStartPage = SettingsSubPage.SECURITY
                                                    showProfileSettings = true
                                                } else {
                                                    viewModel.lockNow()
                                                }
                                            }
                                        )
                                    }
                                }

                                MainTab.VAULT -> {
                                    val needsLock = prefs.lockType != LockType.NONE && !isUnlocked
                                    if (needsLock) {
                                        LockGatePanel(
                                            sectionLabel = "Password Vault",
                                            lockType = prefs.lockType,
                                            biometricEnabled = prefs.biometricEnabled,
                                            onVerify = viewModel::verifyLockSecret,
                                            onTriggerBiometric = {
                                                BiometricHelper.promptBiometric(
                                                    activity = activity,
                                                    title = "Unlock Vault",
                                                    onSuccess = { viewModel.markUnlocked() },
                                                    onError = { viewModel.emitMessage(it) }
                                                )
                                            },
                                            onOpenSettingsToSetup = {
                                                settingsStartPage = SettingsSubPage.SECURITY
                                                showProfileSettings = true
                                            }
                                        )
                                    } else {
                                        VaultScreen(
                                            items = vaultItems,
                                            onSaveItem = viewModel::saveVaultItem,
                                            onDeleteItem = viewModel::deleteVaultItem,
                                            onLockNow = {
                                                if (prefs.lockType == LockType.NONE) {
                                                    settingsStartPage = SettingsSubPage.SECURITY
                                                    showProfileSettings = true
                                                } else {
                                                    viewModel.lockNow()
                                                }
                                            },
                                            onMessage = viewModel::emitMessage
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
