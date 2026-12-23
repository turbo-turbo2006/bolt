package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DailyTaskEntity
import com.example.data.SlotCompletionEntity
import com.example.data.TimetableSlotEntity
import com.example.domain.Formatters
import com.example.ui.components.BoltCard
import com.example.ui.components.BoltWellTextField
import com.example.ui.components.ColorSwatchPicker
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HabiticaCheckBlock
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.parseHexColor
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    displayName: String,
    slots: List<TimetableSlotEntity>,
    slotCompletions: List<SlotCompletionEntity>,
    dailyTasks: List<DailyTaskEntity>,
    onToggleSlotDone: (Long, String, Boolean) -> Unit,
    onToggleSlotAlarm: (TimetableSlotEntity) -> Unit,
    onToggleDailyTask: (DailyTaskEntity, String) -> Unit,
    onSaveDailyTask: (DailyTaskEntity) -> Unit,
    onDeleteDailyTask: (DailyTaskEntity) -> Unit,
    onOpenTimetableBuilder: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val weekDates = remember {
        val today = Calendar.getInstance()
        val monday = (today.clone() as Calendar).apply {
            val dow = Formatters.dayOfWeekFromCalendar(this)
            add(Calendar.DAY_OF_YEAR, -(dow - 1))
        }
        (0..6).map { offset ->
            val c = (monday.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
            Triple(offset + 1, Formatters.dateToIso(c), c.get(Calendar.DAY_OF_MONTH))
        }
    }

    val todayIso = remember { Formatters.todayIso() }
    val todayDow = remember { Formatters.dayOfWeekFromCalendar(Calendar.getInstance()) }
    var selectedDow by remember { mutableIntStateOf(todayDow) }
    val selectedDateIso = remember(selectedDow) { weekDates.firstOrNull { it.first == selectedDow }?.second ?: todayIso }

    var showTaskSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<DailyTaskEntity?>(null) }

    val daySlots = remember(slots, selectedDow) {
        slots.filter { it.dayOfWeek == selectedDow }.sortedBy { it.startMinutes }
    }
    val completedSlotIds = remember(slotCompletions, selectedDateIso) {
        slotCompletions.filter { it.dateIso == selectedDateIso }.map { it.slotId }.toSet()
    }
    val dayTasks = remember(dailyTasks, selectedDow, selectedDateIso) {
        dailyTasks.filter { t ->
            if (t.specificDateIso != null) {
                t.specificDateIso == selectedDateIso
            } else {
                t.activeDaysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.contains(selectedDow)
            }
        }
    }

    val nowMin = remember { Formatters.currentMinutesOfDay() }
    val currentOrNext = remember(daySlots, nowMin, selectedDow) {
        if (selectedDow == todayDow) {
            daySlots.firstOrNull { nowMin in it.startMinutes until it.endMinutes }
                ?: daySlots.firstOrNull { it.startMinutes > nowMin }
        } else {
            daySlots.firstOrNull()
        }
    }

    val totalItems = daySlots.size + dayTasks.size
    val doneTasksCount = dayTasks.count { selectedDateIso in it.completedDatesCsv.split(",") }
    val doneSlotsCount = daySlots.count { it.id in completedSlotIds }
    val doneItems = doneTasksCount + doneSlotsCount
    val progress = if (totalItems == 0) 0f else (doneItems.toFloat() / totalItems.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with Bolt greeting & Profile avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hello, ${displayName.substringBefore(" ")}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = Formatters.isoToDisplay(selectedDateIso, "EEEE, dd MMM yyyy"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenProfile)
                        .testTag("profile_avatar_button")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_profile_avatar),
                        contentDescription = "Open Profile & Settings",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // CampX-style Mon-Sun day selector strip
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(weekDates) { (dow, iso, dayNum) ->
                    val isSelected = dow == selectedDow
                    val isToday = iso == todayIso
                    Surface(
                        modifier = Modifier
                            .width(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedDow = dow },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        tonalElevation = 0.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = Formatters.dayNameShort(dow),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = dayNum.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            if (isToday) {
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Current / Next Spotlight Card (CampX vibe)
        item {
            BoltCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (currentOrNext != null && selectedDow == todayDow && nowMin in currentOrNext.startMinutes until currentOrNext.endMinutes) "Happening Now" else "Up Next",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (totalItems > 0) {
                            Text(
                                text = "$doneItems / $totalItems done",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (currentOrNext != null) {
                        Text(currentOrNext.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${Formatters.formatMinutes(currentOrNext.startMinutes)} – ${Formatters.formatMinutes(currentOrNext.endMinutes)}" +
                                if (currentOrNext.subtitle.isNotBlank()) "  •  ${currentOrNext.subtitle}" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = if (daySlots.isEmpty()) "No classes or blocks scheduled yet" else "All scheduled sessions done for today",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Section: Timetable Schedule
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Timetable", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onOpenTimetableBuilder, modifier = Modifier.testTag("edit_timetable_btn")) {
                    Icon(Icons.Rounded.EditCalendar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit Schedule")
                }
            }
        }

        if (daySlots.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Schedule,
                    title = "Your ${Formatters.dayNameFull(selectedDow)} is clear",
                    subtitle = "Set up your custom classes, work blocks, and alarms in Settings.",
                    actionLabel = "Build Timetable",
                    onAction = onOpenTimetableBuilder
                )
            }
        } else {
            items(daySlots, key = { "slot_${it.id}" }) { slot ->
                val isDone = slot.id in completedSlotIds
                BoltCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Habitica-style left colored check block!
                        HabiticaCheckBlock(
                            checked = isDone,
                            colorHex = slot.colorHex,
                            onToggle = { onToggleSlotDone(slot.id, selectedDateIso, isDone) },
                            modifier = Modifier.fillMaxHeight()
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "${Formatters.formatMinutes(slot.startMinutes)} – ${Formatters.formatMinutes(slot.endMinutes)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = parseHexColor(slot.colorHex),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer
                                ) {
                                    Text(
                                        slot.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = slot.title,
                                style = MaterialTheme.typography.titleMedium,
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )
                            if (slot.subtitle.isNotBlank()) {
                                Text(
                                    text = slot.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onToggleSlotAlarm(slot) }) {
                            Icon(
                                imageVector = if (slot.alarmEnabled) {
                                    if (slot.alarmMode == "ALARM") Icons.Rounded.Alarm else Icons.Rounded.NotificationsActive
                                } else Icons.Rounded.NotificationsOff,
                                contentDescription = "Toggle alert",
                                tint = if (slot.alarmEnabled) parseHexColor(slot.colorHex) else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.45f)
                            )
                        }
                    }
                }
            }
        }

        // Section: Habitica-Style Daily Tasks
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily Tasks", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (doneTasksCount > 0) {
                        Spacer(Modifier.width(8.dp))
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(
                                "$doneTasksCount/${dayTasks.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                TextButton(
                    onClick = { editingTask = null; showTaskSheet = true },
                    modifier = Modifier.testTag("add_daily_task_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Task")
                }
            }
        }

        if (dayTasks.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.TaskAlt,
                    title = "Add Habitica-style daily tasks",
                    subtitle = "Color-coded checkboxes, streaks, and difficulty levels keep your habits on track.",
                    actionLabel = "Add Daily Task",
                    onAction = { editingTask = null; showTaskSheet = true }
                )
            }
        } else {
            items(dayTasks, key = { "task_${it.id}" }) { task ->
                val isDone = selectedDateIso in task.completedDatesCsv.split(",")
                BoltCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { editingTask = task; showTaskSheet = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HabiticaCheckBlock(
                            checked = isDone,
                            colorHex = task.colorHex,
                            onToggle = { onToggleDailyTask(task, selectedDateIso) },
                            modifier = Modifier.fillMaxHeight()
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium,
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )
                            if (task.note.isNotBlank()) {
                                Text(task.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = parseHexColor(task.colorHex).copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        task.difficulty.lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = parseHexColor(task.colorHex),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (task.streakCount > 0) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = StreakOrange, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(2.dp))
                                        Text(
                                            "${task.streakCount} day${if (task.streakCount > 1) "s" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StreakOrange,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        if (isDone) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Done",
                                tint = parseHexColor(task.colorHex),
                                modifier = Modifier.padding(end = 14.dp).size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }

    if (showTaskSheet) {
        DailyTaskEditorSheet(
            existing = editingTask,
            defaultDateIso = selectedDateIso,
            onDismiss = { showTaskSheet = false },
            onSave = { task ->
                onSaveDailyTask(task)
                showTaskSheet = false
            },
            onDelete = { task ->
                onDeleteDailyTask(task)
                showTaskSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyTaskEditorSheet(
    existing: DailyTaskEntity?,
    defaultDateIso: String,
    onDismiss: () -> Unit,
    onSave: (DailyTaskEntity) -> Unit,
    onDelete: (DailyTaskEntity) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var difficulty by remember { mutableStateOf(existing?.difficulty ?: "MEDIUM") }
    var colorHex by remember { mutableStateOf(existing?.colorHex ?: "#4B68FF") }
    var repeatDaily by remember { mutableStateOf(existing?.specificDateIso == null) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (existing == null) "New Daily Task" else "Edit Daily Task",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            BoltWellTextField(value = title, onValueChange = { title = it }, label = "Task Name", placeholder = "e.g. Revise Algorithms, Workout 30m")
            BoltWellTextField(value = note, onValueChange = { note = it }, label = "Notes (optional)", placeholder = "Checklist hint or goal")

            Text("Difficulty", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("EASY" to "#10B981", "MEDIUM" to "#F59E0B", "HARD" to "#EF4444").forEach { (level, suggestedHex) ->
                    FilterChip(
                        selected = difficulty == level,
                        onClick = {
                            difficulty = level
                            if (existing == null) colorHex = suggestedHex
                        },
                        label = { Text(level.lowercase().replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            Text("Color Tag", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ColorSwatchPicker(selectedHex = colorHex, onSelect = { colorHex = it })

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Repeat every day", style = MaterialTheme.typography.titleSmall)
                    Text(if (repeatDaily) "Shows daily with streak tracking" else "One-time task on $defaultDateIso", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = repeatDaily, onCheckedChange = { repeatDaily = it })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (existing != null) {
                    OutlinedButton(onClick = { onDelete(existing) }, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onSave(
                                DailyTaskEntity(
                                    id = existing?.id ?: 0L,
                                    title = title.trim(),
                                    note = note.trim(),
                                    difficulty = difficulty,
                                    colorHex = colorHex,
                                    activeDaysCsv = existing?.activeDaysCsv ?: "1,2,3,4,5,6,7",
                                    specificDateIso = if (repeatDaily) null else defaultDateIso,
                                    completedDatesCsv = existing?.completedDatesCsv ?: "",
                                    streakCount = existing?.streakCount ?: 0
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Task")
                }
            }
        }
    }
}
