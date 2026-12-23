package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppThemeKey
import com.example.data.BoltPreferences
import com.example.data.DarkModeOption
import com.example.data.LockType
import com.example.data.MoneyCategoryEntity
import com.example.data.TimetableSlotEntity
import com.example.domain.Formatters
import com.example.ui.components.AllCartoonIcons
import com.example.ui.components.BoltCard
import com.example.ui.components.BoltProfileRow
import com.example.ui.components.BoltWellTextField
import com.example.ui.components.CartoonCategoryBadge
import com.example.ui.components.ColorSwatchPicker
import com.example.ui.theme.parseHexColor

enum class SettingsSubPage {
    MENU,
    PERSONAL_DATA,
    TIMETABLE_BUILDER,
    THEMES,
    CATEGORIES,
    SECURITY,
    ALERTS,
    CLOUD_BACKUP,
    CURRENCY
}

@Composable
fun ProfileSettingsScreen(
    prefs: BoltPreferences,
    slots: List<TimetableSlotEntity>,
    categories: List<MoneyCategoryEntity>,
    isDriveBusy: Boolean,
    initialSubPage: SettingsSubPage = SettingsSubPage.MENU,
    onCloseToHome: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onUpdateTheme: (AppThemeKey) -> Unit,
    onUpdateDarkMode: (DarkModeOption) -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onSaveSlot: (TimetableSlotEntity) -> Unit,
    onDeleteSlot: (TimetableSlotEntity) -> Unit,
    onCopyDaySchedule: (Int, Int) -> Unit,
    onSaveCategory: (MoneyCategoryEntity) -> Unit,
    onDeleteCategory: (MoneyCategoryEntity) -> Unit,
    onConfigureLock: (LockType, String?, Boolean) -> Unit,
    onUpdateBiometric: (Boolean) -> Unit,
    onUpdateAutoLockSeconds: (Int) -> Unit,
    onUpdateAlertDefaults: (Int, String, Boolean) -> Unit,
    onConnectDrive: () -> Unit,
    onUploadDrive: () -> Unit,
    onDownloadDrive: () -> Unit,
    onDisconnectDrive: () -> Unit,
    onToggleDriveAutoSync: (Boolean) -> Unit,
    onExportLocalJson: () -> Unit,
    onImportLocalJson: () -> Unit,
    onExportCsv: () -> Unit,
    onMessage: (String) -> Unit
) {
    var page by remember(initialSubPage) { mutableStateOf(initialSubPage) }

    BackHandler {
        if (page == SettingsSubPage.MENU) onCloseToHome() else page = SettingsSubPage.MENU
    }

    when (page) {
        SettingsSubPage.MENU -> {
            // Modeled directly on the attached reference screenshot!
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onCloseToHome) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                        Text("Profile & Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                }

                // Profile header matching screenshot
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { page = SettingsSubPage.PERSONAL_DATA }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_profile_avatar),
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(18.dp))
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prefs.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                if (prefs.driveAccountEmail.isNotBlank()) prefs.driveAccountEmail else prefs.jobTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
                }

                item {
                    BoltProfileRow(Icons.Rounded.Person, "Personal Data", "Name & profile subtitle") { page = SettingsSubPage.PERSONAL_DATA }
                    BoltProfileRow(Icons.Rounded.EditCalendar, "Timetable Builder", "${slots.size} weekly slots configured") { page = SettingsSubPage.TIMETABLE_BUILDER }
                    BoltProfileRow(Icons.Rounded.Palette, "Themes & Dark Mode", "${prefs.selectedTheme.displayName} • ${prefs.darkMode.label}") { page = SettingsSubPage.THEMES }
                    BoltProfileRow(Icons.Rounded.Category, "Categories & Sources", "${categories.size} cartoon icons") { page = SettingsSubPage.CATEGORIES }
                }

                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
                }

                item {
                    BoltProfileRow(
                        Icons.Rounded.Lock,
                        "Security & App Lock",
                        if (prefs.lockType == LockType.NONE) "Money & Vault unlocked" else "${prefs.lockType.label}${if (prefs.biometricEnabled) " + Fingerprint" else ""}"
                    ) { page = SettingsSubPage.SECURITY }
                    BoltProfileRow(Icons.Rounded.NotificationsActive, "Reminders & Alarms", "Channels, lead time & test alert") { page = SettingsSubPage.ALERTS }
                    BoltProfileRow(
                        Icons.Rounded.CloudDone,
                        "Google Drive Backup",
                        if (prefs.driveAccountEmail.isNotBlank()) "Connected • ${Formatters.formatSyncTime(prefs.lastDriveSyncMillis)}" else "Optional cloud storage (Local-only)"
                    ) { page = SettingsSubPage.CLOUD_BACKUP }
                    BoltProfileRow(Icons.Rounded.CurrencyRupee, "Currency & CSV", "Default: ${prefs.currencyCode} (${Formatters.symbolFor(prefs.currencyCode)})") { page = SettingsSubPage.CURRENCY }
                }

                item {
                    Spacer(Modifier.height(14.dp))
                    // Reference screenshot soft lavender help/status banner!
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { page = SettingsSubPage.CLOUD_BACKUP },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Bolt works offline. Back up anytime to Google Drive.",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(36.dp))
                }
            }
        }

        SettingsSubPage.PERSONAL_DATA -> {
            PersonalDataSubPage(
                prefs = prefs,
                onBack = { page = SettingsSubPage.MENU },
                onSave = { name, job ->
                    onUpdateProfile(name, job)
                    page = SettingsSubPage.MENU
                }
            )
        }

        SettingsSubPage.THEMES -> {
            ThemesSubPage(
                selectedTheme = prefs.selectedTheme,
                darkMode = prefs.darkMode,
                onBack = { page = SettingsSubPage.MENU },
                onSelectTheme = onUpdateTheme,
                onSelectDarkMode = onUpdateDarkMode
            )
        }

        SettingsSubPage.CATEGORIES -> {
            CategoriesManagerSubPage(
                categories = categories,
                onBack = { page = SettingsSubPage.MENU },
                onSave = onSaveCategory,
                onDelete = onDeleteCategory
            )
        }

        SettingsSubPage.CURRENCY -> {
            CurrencySubPage(
                selectedCurrency = prefs.currencyCode,
                onBack = { page = SettingsSubPage.MENU },
                onSelectCurrency = onUpdateCurrency,
                onExportCsv = onExportCsv
            )
        }

        SettingsSubPage.TIMETABLE_BUILDER -> {
            TimetableBuilderSubPage(
                slots = slots,
                onBack = { page = SettingsSubPage.MENU },
                onSaveSlot = onSaveSlot,
                onDeleteSlot = onDeleteSlot,
                onCopyDay = onCopyDaySchedule
            )
        }

        SettingsSubPage.SECURITY -> {
            SecurityLockSubPage(
                prefs = prefs,
                onBack = { page = SettingsSubPage.MENU },
                onConfigureLock = onConfigureLock,
                onUpdateBiometric = onUpdateBiometric,
                onUpdateAutoLockSeconds = onUpdateAutoLockSeconds,
                onMessage = onMessage
            )
        }

        SettingsSubPage.ALERTS -> {
            AlertsSettingsSubPage(
                prefs = prefs,
                onBack = { page = SettingsSubPage.MENU },
                onUpdateDefaults = onUpdateAlertDefaults,
                onMessage = onMessage
            )
        }

        SettingsSubPage.CLOUD_BACKUP -> {
            CloudBackupSubPage(
                prefs = prefs,
                isDriveBusy = isDriveBusy,
                onBack = { page = SettingsSubPage.MENU },
                onConnectDrive = onConnectDrive,
                onUploadDrive = onUploadDrive,
                onDownloadDrive = onDownloadDrive,
                onDisconnectDrive = onDisconnectDrive,
                onToggleAutoSync = onToggleDriveAutoSync,
                onExportLocalJson = onExportLocalJson,
                onImportLocalJson = onImportLocalJson,
                onExportCsv = onExportCsv
            )
        }
    }
}

@Composable
internal fun SettingsTopBar(title: String, onBack: () -> Unit, trailing: @Composable (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
private fun PersonalDataSubPage(
    prefs: BoltPreferences,
    onBack: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(prefs.displayName) }
    var job by remember { mutableStateOf(prefs.jobTitle) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SettingsTopBar("Personal Data", onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_profile_avatar),
                contentDescription = "Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(24.dp))
            )
            BoltWellTextField(value = name, onValueChange = { name = it }, label = "Your Name", placeholder = "Enter your name")
            BoltWellTextField(value = job, onValueChange = { job = it }, label = "Role / Bio", placeholder = "e.g. CS Student, Designer")
            Button(
                onClick = { onSave(name, job) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Profile")
            }
        }
    }
}

@Composable
private fun ThemesSubPage(
    selectedTheme: AppThemeKey,
    darkMode: DarkModeOption,
    onBack: () -> Unit,
    onSelectTheme: (AppThemeKey) -> Unit,
    onSelectDarkMode: (DarkModeOption) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item { SettingsTopBar("Themes & Appearance", onBack) }
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Appearance Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                // Clean radio cards modeled on reference screenshot Gender cards
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DarkModeOption.entries.forEach { mode ->
                        val active = darkMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (active) 1.5.dp else 1.dp,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectDarkMode(mode) },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                RadioButton(selected = active, onClick = { onSelectDarkMode(mode) })
                                Text(mode.label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Color Themes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        items(AppThemeKey.entries) { theme ->
            val active = selectedTheme == theme
            val swatch = parseHexColor(theme.accentHex)
            BoltCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 5.dp),
                onClick = { onSelectTheme(theme) },
                containerColor = if (active) swatch.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(swatch),
                        contentAlignment = Alignment.Center
                    ) {
                        if (active) Icon(Icons.Rounded.Check, contentDescription = "Active theme", tint = Color.White)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(theme.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(theme.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    RadioButton(selected = active, onClick = { onSelectTheme(theme) })
                }
            }
        }
    }
}

@Composable
private fun CurrencySubPage(
    selectedCurrency: String,
    onBack: () -> Unit,
    onSelectCurrency: (String) -> Unit,
    onExportCsv: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item { SettingsTopBar("Currency & Export", onBack) }
        items(Formatters.CURRENCIES) { (code, symbol) ->
            val active = selectedCurrency == code
            BoltCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp),
                onClick = { onSelectCurrency(code) }
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(symbol, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(code, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    RadioButton(selected = active, onClick = { onSelectCurrency(code) })
                }
            }
        }
        item {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onExportCsv,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Export Transactions as CSV")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoriesManagerSubPage(
    categories: List<MoneyCategoryEntity>,
    onBack: () -> Unit,
    onSave: (MoneyCategoryEntity) -> Unit,
    onDelete: (MoneyCategoryEntity) -> Unit
) {
    var kind by remember { mutableStateOf("EXPENSE") }
    var showAdd by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SettingsTopBar("Categories & Sources", onBack, trailing = {
            IconButton(onClick = { showAdd = true }) {
                Icon(Icons.Rounded.Add, contentDescription = "Add category", tint = MaterialTheme.colorScheme.primary)
            }
        })
        Row(modifier = Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = kind == "EXPENSE", onClick = { kind = "EXPENSE" }, label = { Text("Expense Categories") })
            FilterChip(selected = kind == "INCOME", onClick = { kind = "INCOME" }, label = { Text("Income Sources") })
        }
        val list = categories.filter { it.kind == kind }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(list, key = { it.id }) { cat ->
                BoltCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        CartoonCategoryBadge(iconKey = cat.iconKey, colorHex = cat.colorHex, size = 42.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(cat.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (!cat.isDefault) {
                            IconButton(onClick = { onDelete(cat) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var iconKey by remember { mutableStateOf("sparkle") }
        var colorHex by remember { mutableStateOf("#4B68FF") }
        ModalBottomSheet(onDismissRequest = { showAdd = false }, containerColor = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(if (kind == "INCOME") "New Income Source" else "New Expense Category", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                BoltWellTextField(value = name, onValueChange = { name = it }, label = "Name", placeholder = if (kind == "INCOME") "e.g. YouTube AdSense" else "e.g. Hostel Mess")
                Text("Cartoon Icon", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AllCartoonIcons) { opt ->
                        val selected = iconKey == opt.key
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(if (selected) 2.dp else 0.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Transparent, RoundedCornerShape(12.dp))
                                .clickable { iconKey = opt.key; colorHex = opt.defaultHex }
                                .padding(4.dp)
                        ) {
                            CartoonCategoryBadge(iconKey = opt.key, colorHex = if (selected) colorHex else opt.defaultHex, size = 42.dp)
                            Text(opt.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                ColorSwatchPicker(selectedHex = colorHex, onSelect = { colorHex = it })
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSave(MoneyCategoryEntity(name = name.trim(), kind = kind, iconKey = iconKey, colorHex = colorHex, isDefault = false))
                            showAdd = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Add")
                }
            }
        }
    }
}
