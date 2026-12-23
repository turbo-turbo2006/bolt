package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.LockType
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun LockGatePanel(
    sectionLabel: String,
    lockType: LockType,
    biometricEnabled: Boolean,
    isSetupMode: Boolean = false,
    setupTitle: String = "Set up Lock",
    onVerify: (String) -> Boolean,
    onSetupComplete: ((String) -> Unit)? = null,
    onTriggerBiometric: (() -> Unit)? = null,
    onOpenSettingsToSetup: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val shakeOffset = remember { Animatable(0f) }

    var pin by remember { mutableStateOf("") }
    var firstSetupSecret by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf("") }

    fun triggerError(msg: String) {
        errorMsg = msg
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    LaunchedEffect(biometricEnabled, lockType) {
        if (!isSetupMode && biometricEnabled && lockType != LockType.NONE && onTriggerBiometric != null) {
            onTriggerBiometric()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = when {
                isSetupMode && firstSetupSecret != null -> "Confirm your ${lockType.label}"
                isSetupMode -> setupTitle
                else -> "$sectionLabel is Locked"
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = when {
                lockType == LockType.NONE -> "Protect your finances and passwords with Fingerprint, PIN, or Pattern."
                isSetupMode && firstSetupSecret == null -> if (lockType == LockType.PIN) "Enter a 4-digit PIN" else "Connect at least 4 dots"
                isSetupMode -> "Enter it once more to confirm"
                else -> "Verify with ${if (biometricEnabled) "Fingerprint or " else ""}${lockType.label}"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (lockType == LockType.NONE) {
            Spacer(Modifier.height(24.dp))
            Button(onClick = { onOpenSettingsToSetup?.invoke() }, shape = RoundedCornerShape(14.dp)) {
                Text("Set Up App Lock")
            }
            return@Column
        }

        if (errorMsg.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(errorMsg, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(24.dp))

        if (lockType == LockType.PIN) {
            Row(
                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                repeat(4) { idx ->
                    val filled = idx < pin.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh)
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
            val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("BIO", "0", "DEL"))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        row.forEach { key ->
                            when (key) {
                                "BIO" -> {
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .clickable(enabled = !isSetupMode && biometricEnabled && onTriggerBiometric != null) {
                                                onTriggerBiometric?.invoke()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!isSetupMode && biometricEnabled) {
                                            Icon(Icons.Rounded.Fingerprint, contentDescription = "Use biometric", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                                        }
                                    }
                                }
                                "DEL" -> {
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete digit", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                else -> {
                                    Surface(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (pin.length < 4) {
                                                    pin += key
                                                    errorMsg = ""
                                                    if (pin.length == 4) {
                                                        val candidate = pin
                                                        if (isSetupMode) {
                                                            if (firstSetupSecret == null) {
                                                                firstSetupSecret = candidate
                                                                pin = ""
                                                            } else if (firstSetupSecret == candidate) {
                                                                onSetupComplete?.invoke(candidate)
                                                                pin = ""
                                                            } else {
                                                                firstSetupSecret = null
                                                                pin = ""
                                                                triggerError("PINs didn't match. Start again.")
                                                            }
                                                        } else {
                                                            if (!onVerify(candidate)) {
                                                                pin = ""
                                                                triggerError("Incorrect PIN. Try again.")
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainer
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(key, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // 3x3 Interactive Pattern Lock Canvas
            PatternLockCanvas(
                modifier = Modifier
                    .size(256.dp)
                    .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                onPatternComplete = { pattern ->
                    if (pattern.length < 4) {
                        triggerError("Connect at least 4 dots.")
                        return@PatternLockCanvas
                    }
                    if (isSetupMode) {
                        if (firstSetupSecret == null) {
                            firstSetupSecret = pattern
                            errorMsg = ""
                        } else if (firstSetupSecret == pattern) {
                            onSetupComplete?.invoke(pattern)
                        } else {
                            firstSetupSecret = null
                            triggerError("Patterns didn't match. Draw again.")
                        }
                    } else {
                        if (!onVerify(pattern)) {
                            triggerError("Incorrect pattern. Try again.")
                        }
                    }
                }
            )
            if (!isSetupMode && biometricEnabled && onTriggerBiometric != null) {
                Spacer(Modifier.height(16.dp))
                OutlinedButton(onClick = onTriggerBiometric, shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Rounded.Fingerprint, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Use Fingerprint")
                }
            }
        }
    }
}

@Composable
private fun PatternLockCanvas(
    modifier: Modifier = Modifier,
    onPatternComplete: (String) -> Unit
) {
    val selected = remember { mutableStateListOf<Int>() }
    var dragPos by remember { mutableStateOf<Offset?>(null) }
    val primary = MaterialTheme.colorScheme.primary
    val idleDot = MaterialTheme.colorScheme.surfaceContainerHighest

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { start ->
                        selected.clear()
                        dragPos = start
                        val hit = hitTestDot(start, size.width.toFloat(), size.height.toFloat())
                        if (hit != null) selected.add(hit)
                    },
                    onDrag = { change, _ ->
                        val pos = change.position
                        dragPos = pos
                        val hit = hitTestDot(pos, size.width.toFloat(), size.height.toFloat())
                        if (hit != null && hit !in selected) {
                            selected.add(hit)
                        }
                    },
                    onDragEnd = {
                        val code = selected.joinToString("-")
                        dragPos = null
                        selected.clear()
                        if (code.isNotEmpty()) onPatternComplete(code)
                    },
                    onDragCancel = {
                        dragPos = null
                        selected.clear()
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            val centers = dotCenters(size.width, size.height)
            if (selected.size > 1) {
                for (i in 0 until selected.size - 1) {
                    drawLine(primary, centers[selected[i]], centers[selected[i + 1]], strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
                }
            }
            if (selected.isNotEmpty() && dragPos != null) {
                val adj = Offset(dragPos!!.x - 16.dp.toPx(), dragPos!!.y - 16.dp.toPx())
                drawLine(primary.copy(alpha = 0.55f), centers[selected.last()], adj, strokeWidth = 8.dp.toPx(), cap = StrokeCap.Round)
            }
            centers.forEachIndexed { idx, c ->
                val active = idx in selected
                if (active) {
                    drawCircle(primary.copy(alpha = 0.2f), radius = 22.dp.toPx(), center = c)
                }
                drawCircle(if (active) primary else idleDot, radius = if (active) 10.dp.toPx() else 8.dp.toPx(), center = c)
            }
        }
    }
}

private fun dotCenters(w: Float, h: Float): List<Offset> {
    val xs = listOf(w * 0.16f, w * 0.5f, w * 0.84f)
    val ys = listOf(h * 0.16f, h * 0.5f, h * 0.84f)
    return buildList {
        for (y in ys) for (x in xs) add(Offset(x, y))
    }
}

private fun hitTestDot(pos: Offset, w: Float, h: Float): Int? {
    val innerW = w - 32f
    val innerH = h - 32f
    val local = Offset(pos.x - 16f, pos.y - 16f)
    val threshold = minOf(innerW, innerH) * 0.17f
    dotCenters(innerW, innerH).forEachIndexed { idx, c ->
        if (hypot(local.x - c.x, local.y - c.y) <= threshold) return idx
    }
    return null
}
