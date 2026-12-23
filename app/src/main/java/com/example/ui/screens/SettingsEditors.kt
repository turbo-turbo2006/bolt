package com.example.ui.screens

import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.alarm.AlertScheduler
import com.example.data.BoltPreferences
import com.example.data.LockType
import com.example.data.TimetableSlotEntity
import com.example.domain.Formatters
import com.example.security.BiometricHelper
import com.example.ui.components.BoltCard
import com.example.ui.components.BoltWellTextField
import com.example.ui.components.ColorSwatchPicker
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LockGatePanel
import com.example.ui.theme.parseHexColor

@Composable
fun TimetableBuilderSubPage(
    slots: List<TimetableSlotEntity>,
    onBack: () -> Unit,
    onSaveSlot: (TimetableSlotEntity) -> Unit,
    onDeleteSlot: (TimetableSlotEntity) -> Unit,
    onCopyDay: (Int, Int) -> Unit
) {
    var selectedDay by remember { mutableIntStateOf(1) }
    var showEditor by remember { mutableStateOf(false) }
    var editingSlot by remember { mutableStateOf<TimetableSlotEntity?>(null) }
    var showCopySheet by remember { mutableStateOf(false) }

    val daySlots = remember(slots, selectedDay) {
        slots.filter { it.dayOfWeek == selectedDay }.sortedBy { it.startMinutes }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SettingsTopBar("Timetable Builder", onBack, trailing = {
            Row {
                IconButton(onClick = { showCopySheet = true }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy day", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { editingSlot = null; showEditor = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add slot", tint = MaterialTheme.colorScheme.primary)
                }
            }
        })
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items((1..7).toList()) { dow ->
                FilterChip(
                    selected = selectedDay == dow,
                    onClick = { selectedDay = dow },
                    label = { Text(Formatters.dayNameShort(dow)) }
                )
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (daySlots.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Schedule,
                        title = "No slots for ${Formatters.dayNameFull(selectedDay)}",
                        subtitle = "Tap + to add your classes, labs, workouts, or study sessions with alarms.",
                        actionLabel = "Add Slot",
                        onAction = { editingSlot = null; showEditor = true }
                    )
                }
            } else {
                items(daySlots, key = { it.id }) { slot ->
                    BoltCard(modifier = Modifier.fillMaxWidth(), onClick = { editingSlot = slot; showEditor = true }) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${Formatters.formatMinutes(slot.startMinutes)} – ${Formatters.formatMinutes(slot.endMinutes)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = parseHexColor(slot.colorHex),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(slot.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (slot.subtitle.isNotBlank()) {
                                    Text(slot.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (slot.alarmEnabled) {
                                Icon(
                                    if (slot.alarmMode == "ALARM") Icons.Rounded.Alarm else Icons.Rounded.NotificationsActive,
                                    contentDescription = "Alert active",
                                    tint = parseHexColor(slot.colorHex)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        SlotEditorSheet(
            dayOfWeek = selectedDay,
            existing = editingSlot,
            onDismiss = { showEditor = false },
            onSave = { onSaveSlot(it); showEditor = false },
            onDelete = { onDeleteSlot(it); showEditor = false }
        )
    }

    if (showCopySheet) {
        CopyDaySheet(
            sourceDay = selectedDay,
            onDismiss = { showCopySheet = false },
            onCopyTo = { target ->
                onCopyDay(selectedDay, target)
                showCopySheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlotEditorSheet(
    dayOfWeek: Int,
    existing: TimetableSlotEntity?,
    onDismiss: () -> Unit,
    onSave: (TimetableSlotEntity) -> Unit,
    onDelete: (TimetableSlotEntity) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var subtitle by remember { mutableStateOf(existing?.subtitle ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "Class") }
    var startMin by remember { mutableIntStateOf(existing?.startMinutes ?: 540) }
    var endMin by remember { mutableIntStateOf(existing?.endMinutes ?: 600) }
    var colorHex by remember { mutableStateOf(existing?.colorHex ?: "#4B68FF") }
    var alarmEnabled by remember { mutableStateOf(existing?.alarmEnabled ?: false) }
    var alarmMode by remember { mutableStateOf(existing?.alarmMode ?: "NOTIFICATION") }
    var leadMin by remember { mutableIntStateOf(existing?.reminderMinutesBefore ?: 10) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "${if (existing == null) "Add" else "Edit"} ${Formatters.dayNameFull(dayOfWeek)} Slot",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            BoltWellTextField(value = title, onValueChange = { title = it }, label = "Subject / Activity", placeholder = "e.g. Data Structures, Gym, Meeting")
            BoltWellTextField(value = subtitle, onValueChange = { subtitle = it }, label = "Room / Faculty / Details", placeholder = "e.g. Hall 302 • Prof. Rao")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Class", "Lab", "Study", "Work", "Fitness", "Break", "Other")) { c ->
                    FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(context, { _, h, m ->
                            startMin = h * 60 + m
                            if (endMin <= startMin) endMin = (startMin + 60).coerceAtMost(1439)
                        }, startMin / 60, startMin % 60, false).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Start: ${Formatters.formatMinutes(startMin)}")
                }
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(context, { _, h, m ->
                            endMin = (h * 60 + m).coerceAtLeast(startMin + 5)
                        }, endMin / 60, endMin % 60, false).show()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("End: ${Formatters.formatMinutes(endMin)}")
                }
            }
            ColorSwatchPicker(selectedHex = colorHex, onSelect = { colorHex = it })
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Alarm / Reminder", style = MaterialTheme.typography.titleSmall)
                Switch(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
            }
            if (alarmEnabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = alarmMode == "NOTIFICATION", onClick = { alarmMode = "NOTIFICATION" }, label = { Text("Notification") })
                    FilterChip(selected = alarmMode == "ALARM", onClick = { alarmMode = "ALARM" }, label = { Text("Alarm Sound") })
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(0, 5, 10, 15, 30)) { m ->
                        FilterChip(selected = leadMin == m, onClick = { leadMin = m }, label = { Text(if (m == 0) "On time" else "${m}m before") })
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (existing != null) {
                    OutlinedButton(onClick = { onDelete(existing) }, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Button(
                    onClick = {
                        if (title.isBlank()) return@Button
                        onSave(
                            TimetableSlotEntity(
                                id = existing?.id ?: 0L,
                                title = title.trim(),
                                subtitle = subtitle.trim(),
                                dayOfWeek = dayOfWeek,
                                startMinutes = startMin,
                                endMinutes = endMin.coerceAtLeast(startMin + 5),
                                category = category,
                                colorHex = colorHex,
                                alarmEnabled = alarmEnabled,
                                alarmMode = alarmMode,
                                reminderMinutesBefore = leadMin
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Slot")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CopyDaySheet(sourceDay: Int, onDismiss: () -> Unit, onCopyTo: (Int) -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Copy ${Formatters.dayNameFull(sourceDay)} schedule to:", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            (1..7).filter { it != sourceDay }.forEach { target ->
                OutlinedButton(
                    onClick = { onCopyTo(target) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(Formatters.dayNameFull(target))
                }
            }
        }
    }
}

@Composable
fun SecurityLockSubPage(
    prefs: BoltPreferences,
    onBack: () -> Unit,
    onConfigureLock: (LockType, String?, Boolean) -> Unit,
    onUpdateBiometric: (Boolean) -> Unit,
    onUpdateAutoLockSeconds: (Int) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val bioAvailable = remember { BiometricHelper.isBiometricAvailable(context) }
    var setupType by remember { mutableStateOf<LockType?>(null) }

    if (setupType != null) {
        LockGatePanel(
            sectionLabel = "App Lock",
            lockType = setupType!!,
            biometricEnabled = false,
            isSetupMode = true,
            setupTitle = "Set up ${setupType!!.label}",
            onVerify = { false },
            onSetupComplete = { secret ->
                onConfigureLock(setupType!!, secret, bioAvailable && prefs.biometricEnabled)
                setupType = null
            }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SettingsTopBar("Security & App Lock", onBack)
        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BoltCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Lock Scope", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Protects MyMoney and Password Vault sections. Today & Calendar stay fast to glance at.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("Lock Method", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.lockType == LockType.PIN,
                            onClick = { setupType = LockType.PIN },
                            label = { Text(if (prefs.lockType == LockType.PIN) "Change PIN" else "Use PIN") }
                        )
                        FilterChip(
                            selected = prefs.lockType == LockType.PATTERN,
                            onClick = { setupType = LockType.PATTERN },
                            label = { Text(if (prefs.lockType == LockType.PATTERN) "Change Pattern" else "Use Pattern") }
                        )
                    }
                    if (prefs.lockType != LockType.NONE) {
                        OutlinedButton(
                            onClick = { onConfigureLock(LockType.NONE, null, false) },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Disable Lock", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            BoltCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Fingerprint, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Fingerprint / Biometric", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (bioAvailable) "Quickly unlock Money & Vault with your thumb" else "Enroll biometrics in device Settings first",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = prefs.biometricEnabled,
                        enabled = bioAvailable && prefs.lockType != LockType.NONE,
                        onCheckedChange = {
                            onUpdateBiometric(it)
                            onMessage(if (it) "Fingerprint enabled" else "Fingerprint disabled")
                        }
                    )
                }
            }

            BoltCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Auto-lock after leaving app", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Now", 30 to "30s", 60 to "1m", 300 to "5m").forEach { (sec, lbl) ->
                            FilterChip(
                                selected = prefs.autoLockSeconds == sec,
                                onClick = { onUpdateAutoLockSeconds(sec) },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlertsSettingsSubPage(
    prefs: BoltPreferences,
    onBack: () -> Unit,
    onUpdateDefaults: (Int, String, Boolean) -> Unit,
    onMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val exactOk = remember { AlertScheduler.canScheduleExact(context) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SettingsTopBar("Reminders & Alarms", onBack)
        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BoltCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Default Alert Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = prefs.defaultAlertMode == "NOTIFICATION",
                            onClick = { onUpdateDefaults(prefs.defaultLeadMinutes, "NOTIFICATION", prefs.alarmVibrate) },
                            label = { Text("Notification") }
                        )
                        FilterChip(
                            selected = prefs.defaultAlertMode == "ALARM",
                            onClick = { onUpdateDefaults(prefs.defaultLeadMinutes, "ALARM", prefs.alarmVibrate) },
                            label = { Text("Alarm Ring") }
                        )
                    }
                    Text("Default Lead Time", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(0, 5, 10, 15, 30, 60)) { mins ->
                            FilterChip(
                                selected = prefs.defaultLeadMinutes == mins,
                                onClick = { onUpdateDefaults(mins, prefs.defaultAlertMode, prefs.alarmVibrate) },
                                label = { Text(if (mins == 0) "On time" else "${mins}m before") }
                            )
                        }
                    }
                }
            }

            BoltCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (exactOk) "Exact Alarms: Allowed" else "Exact Alarms: Standard Fallback",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Enable exact alarm permission in Android Settings for down-to-the-second timetable rings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Open Alarm Permission Settings")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                AlertScheduler.scheduleTestNotification(context, "NOTIFICATION")
                                onMessage("Test notification firing in 2s")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Test Note") }
                        OutlinedButton(
                            onClick = {
                                AlertScheduler.scheduleTestNotification(context, "ALARM")
                                onMessage("Test alarm firing in 2s")
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Test Alarm") }
                    }
                }
            }
        }
    }
}

@Composable
fun CloudBackupSubPage(
    prefs: BoltPreferences,
    isDriveBusy: Boolean,
    onBack: () -> Unit,
    onConnectDrive: () -> Unit,
    onUploadDrive: () -> Unit,
    onDownloadDrive: () -> Unit,
    onDisconnectDrive: () -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onExportLocalJson: () -> Unit,
    onImportLocalJson: () -> Unit,
    onExportCsv: () -> Unit
) {
    val connected = prefs.driveAccountEmail.isNotBlank()
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SettingsTopBar("Google Drive Backup", onBack)
        Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            BoltCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (connected) "Google Drive Linked" else "Optional Cloud Sync", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (connected) "${prefs.driveAccountEmail}\nLast sync: ${Formatters.formatSyncTime(prefs.lastDriveSyncMillis)}"
                                else "Sign in only if you want Bolt to read & upload its private backup file in your Google Drive app folder.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isDriveBusy) CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                    }

                    if (!connected) {
                        Button(
                            onClick = onConnectDrive,
                            enabled = !isDriveBusy,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Sign in with Google Drive")
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onUploadDrive,
                                enabled = !isDriveBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Upload")
                            }
                            OutlinedButton(
                                onClick = onDownloadDrive,
                                enabled = !isDriveBusy,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore")
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Remind me to sync automatically", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = prefs.driveAutoSync, onCheckedChange = onToggleAutoSync)
                        }
                        OutlinedButton(onClick = onDisconnectDrive, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.CloudOff, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Disconnect Google Drive")
                        }
                    }
                }
            }

            BoltCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Offline File Backups", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onExportLocalJson, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save JSON")
                        }
                        OutlinedButton(onClick = onImportLocalJson, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Load JSON")
                        }
                    }
                    OutlinedButton(onClick = onExportCsv, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Text("Export Finance CSV")
                    }
                }
            }
        }
    }
}
