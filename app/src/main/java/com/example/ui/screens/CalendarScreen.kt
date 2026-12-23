package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CalendarEventEntity
import com.example.data.TimetableSlotEntity
import com.example.domain.Formatters
import com.example.ui.components.BoltCard
import com.example.ui.components.BoltWellTextField
import com.example.ui.components.ColorSwatchPicker
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.parseHexColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val PresetLabels = listOf("Reminder", "Exam", "Deadline", "EMI Due", "Birthday", "Meeting", "Personal", "Holiday")

@Composable
fun CalendarScreen(
    events: List<CalendarEventEntity>,
    slots: List<TimetableSlotEntity>,
    onSaveEvent: (CalendarEventEntity) -> Unit,
    onDeleteEvent: (CalendarEventEntity) -> Unit
) {
    val todayIso = remember { Formatters.todayIso() }
    var selectedDateIso by remember { mutableStateOf(todayIso) }
    var displayedYear by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.MONTH)) } // 0..11

    var showEditor by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEventEntity?>(null) }

    val monthTitle = remember(displayedYear, displayedMonth) {
        val c = Calendar.getInstance().apply { set(displayedYear, displayedMonth, 1) }
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(c.time)
    }

    val calendarCells = remember(displayedYear, displayedMonth) {
        val first = Calendar.getInstance().apply { set(displayedYear, displayedMonth, 1) }
        val offset = Formatters.dayOfWeekFromCalendar(first) - 1 // 0..6 (Mon start)
        val daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH)
        val list = mutableListOf<String?>()
        repeat(offset) { list.add(null) }
        for (d in 1..daysInMonth) {
            val c = Calendar.getInstance().apply { set(displayedYear, displayedMonth, d) }
            list.add(Formatters.dateToIso(c))
        }
        while (list.size % 7 != 0) list.add(null)
        list
    }

    val eventsByDate = remember(events) { events.groupBy { it.dateIso } }
    val selectedDayEvents = remember(events, selectedDateIso) { events.filter { it.dateIso == selectedDateIso } }
    val selectedDow = remember(selectedDateIso) { Formatters.dayOfWeekFromCalendar(Formatters.isoToCalendar(selectedDateIso)) }
    val selectedDaySlots = remember(slots, selectedDow) { slots.filter { it.dayOfWeek == selectedDow }.sortedBy { it.startMinutes } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Calendar", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Button(
                    onClick = { editingEvent = null; showEditor = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Mark / Remind")
                }
            }
        }

        // Monthly Grid Card
        item {
            BoltCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (displayedMonth == 0) {
                                displayedMonth = 11; displayedYear--
                            } else displayedMonth--
                        }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month")
                        }
                        Text(monthTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        IconButton(onClick = {
                            if (displayedMonth == 11) {
                                displayedMonth = 0; displayedYear++
                            } else displayedMonth++
                        }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                            Text(
                                text = d,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val weeks = calendarCells.chunked(7)
                    weeks.forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { iso ->
                                if (iso == null) {
                                    Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val dayNum = iso.takeLast(2).toIntOrNull() ?: 1
                                    val dayEvts = eventsByDate[iso].orEmpty()
                                    val markerColor = dayEvts.firstOrNull()?.let { parseHexColor(it.colorHex) }
                                    val isSelected = iso == selectedDateIso
                                    val isToday = iso == todayIso
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(3.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    markerColor != null -> markerColor.copy(alpha = 0.16f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = if (isToday && !isSelected) 1.5.dp else 0.dp,
                                                color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedDateIso = iso },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium
                                            )
                                            if (dayEvts.isNotEmpty()) {
                                                Spacer(Modifier.height(2.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    dayEvts.take(3).forEach { e ->
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else parseHexColor(e.colorHex))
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
            }
        }

        // Selected Day Agenda
        item {
            Text(
                text = Formatters.isoToDisplay(selectedDateIso, "EEEE, dd MMM"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (selectedDayEvents.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Event,
                    title = "No reminders or markers",
                    subtitle = "Color-mark this date with a custom label or set an alarm/notification reminder.",
                    actionLabel = "Add Reminder",
                    onAction = { editingEvent = null; showEditor = true }
                )
            }
        } else {
            items(selectedDayEvents, key = { "evt_${it.id}" }) { evt ->
                val color = parseHexColor(evt.colorHex)
                BoltCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { editingEvent = evt; showEditor = true }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(46.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(6.dp), color = color.copy(alpha = 0.16f)) {
                                    Text(
                                        evt.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = color,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                if (evt.timeMinutes != null) {
                                    Text(
                                        Formatters.formatMinutes(evt.timeMinutes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(evt.title, style = MaterialTheme.typography.titleMedium)
                            if (evt.note.isNotBlank()) {
                                Text(evt.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (evt.alertEnabled) {
                            Icon(
                                imageVector = if (evt.alertMode == "ALARM") Icons.Rounded.Alarm else Icons.Rounded.NotificationsActive,
                                contentDescription = "Alert active",
                                tint = color,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        if (selectedDaySlots.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Recurring Timetable (${Formatters.dayNameFull(selectedDow)})",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(selectedDaySlots, key = { "cal_slot_${it.id}" }) { slot ->
                BoltCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(parseHexColor(slot.colorHex)))
                        Spacer(Modifier.width(10.dp))
                        Text(slot.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text(
                            "${Formatters.formatMinutes(slot.startMinutes)} – ${Formatters.formatMinutes(slot.endMinutes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }

    if (showEditor) {
        CalendarEventEditorSheet(
            dateIso = selectedDateIso,
            existing = editingEvent,
            onDismiss = { showEditor = false },
            onSave = { evt ->
                onSaveEvent(evt)
                showEditor = false
            },
            onDelete = { evt ->
                onDeleteEvent(evt)
                showEditor = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarEventEditorSheet(
    dateIso: String,
    existing: CalendarEventEntity?,
    onDismiss: () -> Unit,
    onSave: (CalendarEventEntity) -> Unit,
    onDelete: (CalendarEventEntity) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var label by remember { mutableStateOf(existing?.label ?: "Reminder") }
    var customLabel by remember { mutableStateOf(if (existing != null && existing.label !in PresetLabels) existing.label else "") }
    var colorHex by remember { mutableStateOf(existing?.colorHex ?: "#4B68FF") }
    var timeMinutes by remember { mutableIntStateOf(existing?.timeMinutes ?: 540) }
    var alertEnabled by remember { mutableStateOf(existing?.alertEnabled ?: true) }
    var alertMode by remember { mutableStateOf(existing?.alertMode ?: "NOTIFICATION") }
    var leadMinutes by remember { mutableIntStateOf(existing?.leadMinutes ?: 15) }
    var repeatRule by remember { mutableStateOf(existing?.repeatRule ?: "NONE") }
    var markerOnly by remember { mutableStateOf(existing?.isMarkerOnly ?: false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text(
                if (existing == null) "Mark Date / Add Reminder" else "Edit Event",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(Formatters.isoToDisplay(dateIso, "EEEE, dd MMM yyyy"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

            BoltWellTextField(value = title, onValueChange = { title = it }, label = "Title", placeholder = "e.g. Math Exam, Rent Due, Mom's Birthday")
            BoltWellTextField(value = note, onValueChange = { note = it }, label = "Note (optional)", placeholder = "Room, checklist or details")

            Text("Label", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PresetLabels) { item ->
                    FilterChip(selected = label == item && customLabel.isBlank(), onClick = { label = item; customLabel = "" }, label = { Text(item) })
                }
            }
            BoltWellTextField(value = customLabel, onValueChange = { customLabel = it }, label = "Or Custom Label", placeholder = "e.g. Fest, Viva, Trip")

            Text("Color Marker", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ColorSwatchPicker(selectedHex = colorHex, onSelect = { colorHex = it })

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Color-mark only (no alert time)", style = MaterialTheme.typography.titleSmall)
                Switch(checked = markerOnly, onCheckedChange = { markerOnly = it; if (it) alertEnabled = false })
            }

            if (!markerOnly) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = {
                            TimePickerDialog(context, { _, h, m -> timeMinutes = h * 60 + m }, timeMinutes / 60, timeMinutes % 60, false).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(Formatters.formatMinutes(timeMinutes))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Alert", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.width(6.dp))
                        Switch(checked = alertEnabled, onCheckedChange = { alertEnabled = it })
                    }
                }
                if (alertEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = alertMode == "NOTIFICATION", onClick = { alertMode = "NOTIFICATION" }, label = { Text("Notification") })
                        FilterChip(selected = alertMode == "ALARM", onClick = { alertMode = "ALARM" }, label = { Text("Alarm") })
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(0, 5, 15, 30, 60)) { mins ->
                            FilterChip(
                                selected = leadMinutes == mins,
                                onClick = { leadMinutes = mins },
                                label = { Text(if (mins == 0) "At time" else "${mins}m before") }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("NONE" to "Once", "DAILY" to "Daily", "WEEKLY" to "Weekly", "MONTHLY" to "Monthly")) { (k, lbl) ->
                            FilterChip(selected = repeatRule == k, onClick = { repeatRule = k }, label = { Text(lbl) })
                        }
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
                        val finalLabel = customLabel.trim().ifEmpty { label }
                        val finalTitle = title.trim().ifEmpty { finalLabel }
                        onSave(
                            CalendarEventEntity(
                                id = existing?.id ?: 0L,
                                dateIso = dateIso,
                                title = finalTitle,
                                note = note.trim(),
                                label = finalLabel,
                                colorHex = colorHex,
                                timeMinutes = if (markerOnly) null else timeMinutes,
                                repeatRule = if (markerOnly) "NONE" else repeatRule,
                                alertEnabled = !markerOnly && alertEnabled,
                                alertMode = alertMode,
                                leadMinutes = leadMinutes,
                                isMarkerOnly = markerOnly
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save")
                }
            }
        }
    }
}
