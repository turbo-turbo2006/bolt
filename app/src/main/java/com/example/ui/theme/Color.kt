package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Shared semantic finance & Habitica status colors
val IncomeEmerald = Color(0xFF10B981)
val ExpenseCoral = Color(0xFFEF4444)
val WarningAmber = Color(0xFFF59E0B)
val InfoSky = Color(0xFF0EA5E9)
val StreakOrange = Color(0xFFF97316)

// Light/Dark base neutrals modeled after the clean minimalist reference screenshot
val LightBg = Color(0xFFFCFDFF)
val LightSurface = Color(0xFFFFFFFF)
val LightNavyText = Color(0xFF0E1A35)
val LightSlateText = Color(0xFF64708B)
val LightOutline = Color(0xFFE6EAF4)

val DarkBg = Color(0xFF0B1020)
val DarkSurface = Color(0xFF131A2D)
val DarkIceText = Color(0xFFF1F4FA)
val DarkMutedText = Color(0xFF9AA5BE)
val DarkOutline = Color(0xFF232D47)

// Preset Accent Palette (hex strings for pickers)
val BoltColorSwatches = listOf(
    "#4B68FF", // Lavender Blue
    "#00B386", // Emerald
    "#0EA5E9", // Ocean Sky
    "#8B5CF6", // Violet
    "#EC4899", // Rose Pink
    "#F97316", // Sunset Orange
    "#EF4444", // Coral Red
    "#EAB308", // Golden Amber
    "#14B8A6", // Teal
    "#64748B"  // Slate
)

fun parseHexColor(hex: String, fallback: Color = Color(0xFF4B68FF)): Color {
    return try {
        val cleaned = hex.removePrefix("#")
        val value = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000 or value)
            8 -> Color(value)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
