package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.parseHexColor

/**
 * Rich MyMoney-inspired cartoon-style category & account badges.
 * Thick rounded friendly outlines, playful two-tone fills, and glossy highlight dots.
 */
data class CartoonIconOption(val key: String, val label: String, val defaultHex: String)

val AllCartoonIcons: List<CartoonIconOption> = listOf(
    CartoonIconOption("burger", "Burger", "#F97316"),
    CartoonIconOption("coffee", "Coffee", "#A16207"),
    CartoonIconOption("pizza", "Pizza", "#EF4444"),
    CartoonIconOption("groceries", "Groceries", "#22C55E"),
    CartoonIconOption("bus", "Bus", "#0EA5E9"),
    CartoonIconOption("car", "Car", "#EAB308"),
    CartoonIconOption("fuel", "Fuel", "#EA580C"),
    CartoonIconOption("flight", "Travel", "#3B82F6"),
    CartoonIconOption("home", "Home", "#6366F1"),
    CartoonIconOption("electricity", "Power", "#F59E0B"),
    CartoonIconOption("water", "Water", "#06B6D4"),
    CartoonIconOption("wifi", "WiFi", "#2563EB"),
    CartoonIconOption("shopping", "Shop", "#EC4899"),
    CartoonIconOption("shirt", "Clothes", "#A855F7"),
    CartoonIconOption("heart", "Health", "#EF4444"),
    CartoonIconOption("pill", "Meds", "#14B8A6"),
    CartoonIconOption("book", "Study", "#4B68FF"),
    CartoonIconOption("graduation", "Degree", "#3B82F6"),
    CartoonIconOption("movie", "Movie", "#D946EF"),
    CartoonIconOption("gamepad", "Game", "#7C3AED"),
    CartoonIconOption("music", "Music", "#10B981"),
    CartoonIconOption("dumbbell", "Gym", "#0F766E"),
    CartoonIconOption("care", "Care", "#F43F5E"),
    CartoonIconOption("gift", "Gift", "#EC4899"),
    CartoonIconOption("pet", "Pets", "#D97706"),
    CartoonIconOption("wrench", "Repair", "#64748B"),
    CartoonIconOption("receipt", "EMI", "#DC2626"),
    CartoonIconOption("shield", "Insure", "#0284C7"),
    CartoonIconOption("tax", "Tax", "#475569"),
    CartoonIconOption("briefcase", "Salary", "#10B981"),
    CartoonIconOption("laptop", "Freelance", "#4B68FF"),
    CartoonIconOption("wallet", "Wallet", "#F59E0B"),
    CartoonIconOption("shop", "Business", "#0EA5E9"),
    CartoonIconOption("chart", "Invest", "#00B386"),
    CartoonIconOption("coins", "Coins", "#22C55E"),
    CartoonIconOption("key", "Rental", "#8B5CF6"),
    CartoonIconOption("trophy", "Bonus", "#EAB308"),
    CartoonIconOption("percent", "Interest", "#14B8A6"),
    CartoonIconOption("refund", "Refund", "#06B6D4"),
    CartoonIconOption("gold", "Gold", "#D97706"),
    CartoonIconOption("cash", "Cash", "#10B981"),
    CartoonIconOption("bank", "Bank", "#4B68FF"),
    CartoonIconOption("upi", "UPI", "#8B5CF6"),
    CartoonIconOption("piggybank", "Savings", "#F59E0B"),
    CartoonIconOption("sparkle", "Other", "#6366F1")
)

@Composable
fun CartoonCategoryBadge(
    iconKey: String,
    colorHex: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp
) {
    val accent = parseHexColor(colorHex)
    val bgTint = accent.copy(alpha = 0.16f)
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(bgTint),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.64f)) {
            drawCartoonGlyph(iconKey.lowercase(), accent)
        }
    }
}

private fun DrawScope.drawCartoonGlyph(key: String, accent: Color) {
    val w = size.width
    val h = size.height
    val ink = Color(0xFF1A2238)
    val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val gloss = Color.White.copy(alpha = 0.72f)

    when (key) {
        "burger" -> {
            // Top bun
            drawRoundRect(Color(0xFFF5A623), Offset(w * 0.12f, h * 0.22f), Size(w * 0.76f, h * 0.26f), CornerRadius(w * 0.2f))
            drawRoundRect(ink, Offset(w * 0.12f, h * 0.22f), Size(w * 0.76f, h * 0.26f), CornerRadius(w * 0.2f), style = stroke)
            // Lettuce + patty
            drawRoundRect(Color(0xFF34D399), Offset(w * 0.1f, h * 0.48f), Size(w * 0.8f, h * 0.12f), CornerRadius(w * 0.06f))
            drawRoundRect(Color(0xFF92400E), Offset(w * 0.12f, h * 0.58f), Size(w * 0.76f, h * 0.15f), CornerRadius(w * 0.08f))
            drawRoundRect(Color(0xFFF5A623), Offset(w * 0.14f, h * 0.72f), Size(w * 0.72f, h * 0.16f), CornerRadius(w * 0.08f))
            drawRoundRect(ink, Offset(w * 0.14f, h * 0.72f), Size(w * 0.72f, h * 0.16f), CornerRadius(w * 0.08f), style = stroke)
            drawCircle(gloss, w * 0.05f, Offset(w * 0.34f, h * 0.31f))
            drawCircle(gloss, w * 0.04f, Offset(w * 0.52f, h * 0.29f))
        }
        "coffee" -> {
            // Handle
            drawCircle(ink, w * 0.15f, Offset(w * 0.76f, h * 0.56f), style = stroke)
            // Cup
            val cup = Path().apply {
                moveTo(w * 0.18f, h * 0.34f)
                lineTo(w * 0.72f, h * 0.34f)
                lineTo(w * 0.65f, h * 0.84f)
                lineTo(w * 0.25f, h * 0.84f)
                close()
            }
            drawPath(cup, Color(0xFFD9A066))
            drawPath(cup, ink, style = stroke)
            // Lid
            drawRoundRect(accent, Offset(w * 0.14f, h * 0.24f), Size(w * 0.62f, h * 0.12f), CornerRadius(w * 0.06f))
            drawRoundRect(ink, Offset(w * 0.14f, h * 0.24f), Size(w * 0.62f, h * 0.12f), CornerRadius(w * 0.06f), style = stroke)
            // Steam
            drawLine(accent, Offset(w * 0.36f, h * 0.16f), Offset(w * 0.38f, h * 0.06f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
            drawLine(accent, Offset(w * 0.54f, h * 0.16f), Offset(w * 0.56f, h * 0.06f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
            drawCircle(Color.White.copy(0.6f), w * 0.08f, Offset(w * 0.45f, h * 0.58f))
        }
        "pizza" -> {
            val slice = Path().apply {
                moveTo(w * 0.5f, h * 0.12f)
                lineTo(w * 0.88f, h * 0.82f)
                quadraticTo(w * 0.5f, h * 0.94f, w * 0.12f, h * 0.82f)
                close()
            }
            drawPath(slice, Color(0xFFFBBF24))
            drawPath(slice, ink, style = stroke)
            drawCircle(Color(0xFFEF4444), w * 0.09f, Offset(w * 0.5f, h * 0.45f))
            drawCircle(Color(0xFFEF4444), w * 0.08f, Offset(w * 0.38f, h * 0.68f))
            drawCircle(Color(0xFFEF4444), w * 0.08f, Offset(w * 0.64f, h * 0.68f))
        }
        "groceries" -> {
            // Handle
            drawArc(ink, 180f, 180f, false, Offset(w * 0.28f, h * 0.14f), Size(w * 0.44f, h * 0.4f), style = stroke)
            // Bag
            drawRoundRect(Color(0xFF4ADE80), Offset(w * 0.16f, h * 0.34f), Size(w * 0.68f, h * 0.54f), CornerRadius(w * 0.1f))
            drawRoundRect(ink, Offset(w * 0.16f, h * 0.34f), Size(w * 0.68f, h * 0.54f), CornerRadius(w * 0.1f), style = stroke)
            // Carrot leaf peek
            drawCircle(Color(0xFFF97316), w * 0.09f, Offset(w * 0.42f, h * 0.32f))
            drawCircle(Color(0xFFEF4444), w * 0.09f, Offset(w * 0.6f, h * 0.33f))
            drawLine(gloss, Offset(w * 0.3f, h * 0.48f), Offset(w * 0.3f, h * 0.72f), w * 0.07f, StrokeCap.Round)
        }
        "bus" -> {
            drawRoundRect(accent, Offset(w * 0.15f, h * 0.14f), Size(w * 0.7f, h * 0.64f), CornerRadius(w * 0.14f))
            drawRoundRect(ink, Offset(w * 0.15f, h * 0.14f), Size(w * 0.7f, h * 0.64f), CornerRadius(w * 0.14f), style = stroke)
            drawRoundRect(Color(0xFFE0F2FE), Offset(w * 0.24f, h * 0.26f), Size(w * 0.52f, h * 0.26f), CornerRadius(w * 0.06f))
            drawCircle(Color(0xFFFDE047), w * 0.06f, Offset(w * 0.3f, h * 0.64f))
            drawCircle(Color(0xFFFDE047), w * 0.06f, Offset(w * 0.7f, h * 0.64f))
            drawCircle(ink, w * 0.09f, Offset(w * 0.3f, h * 0.82f))
            drawCircle(ink, w * 0.09f, Offset(w * 0.7f, h * 0.82f))
        }
        "car" -> {
            val body = Path().apply {
                moveTo(w * 0.12f, h * 0.56f)
                lineTo(w * 0.24f, h * 0.3f)
                lineTo(w * 0.76f, h * 0.3f)
                lineTo(w * 0.88f, h * 0.56f)
                lineTo(w * 0.88f, h * 0.74f)
                lineTo(w * 0.12f, h * 0.74f)
                close()
            }
            drawPath(body, accent)
            drawPath(body, ink, style = stroke)
            drawRoundRect(Color(0xFFE0F2FE), Offset(w * 0.28f, h * 0.36f), Size(w * 0.44f, h * 0.18f), CornerRadius(w * 0.05f))
            drawCircle(ink, w * 0.11f, Offset(w * 0.28f, h * 0.76f))
            drawCircle(Color.White, w * 0.045f, Offset(w * 0.28f, h * 0.76f))
            drawCircle(ink, w * 0.11f, Offset(w * 0.72f, h * 0.76f))
            drawCircle(Color.White, w * 0.045f, Offset(w * 0.72f, h * 0.76f))
        }
        "fuel" -> {
            drawRoundRect(accent, Offset(w * 0.2f, h * 0.16f), Size(w * 0.46f, h * 0.7f), CornerRadius(w * 0.1f))
            drawRoundRect(ink, Offset(w * 0.2f, h * 0.16f), Size(w * 0.46f, h * 0.7f), CornerRadius(w * 0.1f), style = stroke)
            drawRoundRect(Color.White, Offset(w * 0.28f, h * 0.28f), Size(w * 0.3f, h * 0.2f), CornerRadius(w * 0.04f))
            val hose = Path().apply {
                moveTo(w * 0.66f, h * 0.4f)
                lineTo(w * 0.82f, h * 0.48f)
                lineTo(w * 0.82f, h * 0.74f)
                lineTo(w * 0.72f, h * 0.74f)
            }
            drawPath(hose, ink, style = stroke)
        }
        "flight" -> {
            val plane = Path().apply {
                moveTo(w * 0.14f, h * 0.56f)
                lineTo(w * 0.86f, h * 0.22f)
                lineTo(w * 0.62f, h * 0.84f)
                lineTo(w * 0.48f, h * 0.58f)
                close()
            }
            drawPath(plane, accent)
            drawPath(plane, ink, style = stroke)
            drawLine(gloss, Offset(w * 0.44f, h * 0.46f), Offset(w * 0.68f, h * 0.34f), w * 0.06f, StrokeCap.Round)
        }
        "home" -> {
            drawRoundRect(Color(0xFFFDE68A), Offset(w * 0.22f, h * 0.48f), Size(w * 0.56f, h * 0.4f), CornerRadius(w * 0.06f))
            drawRoundRect(ink, Offset(w * 0.22f, h * 0.48f), Size(w * 0.56f, h * 0.4f), CornerRadius(w * 0.06f), style = stroke)
            val roof = Path().apply {
                moveTo(w * 0.1f, h * 0.5f)
                lineTo(w * 0.5f, h * 0.14f)
                lineTo(w * 0.9f, h * 0.5f)
                close()
            }
            drawPath(roof, accent)
            drawPath(roof, ink, style = stroke)
            drawRoundRect(accent, Offset(w * 0.42f, h * 0.64f), Size(w * 0.16f, h * 0.24f), CornerRadius(w * 0.04f))
        }
        "electricity" -> {
            val bolt = Path().apply {
                moveTo(w * 0.58f, h * 0.1f)
                lineTo(w * 0.2f, h * 0.54f)
                lineTo(w * 0.48f, h * 0.54f)
                lineTo(w * 0.4f, h * 0.9f)
                lineTo(w * 0.8f, h * 0.44f)
                lineTo(w * 0.52f, h * 0.44f)
                close()
            }
            drawPath(bolt, Color(0xFFFBBF24))
            drawPath(bolt, ink, style = stroke)
            drawCircle(gloss, w * 0.06f, Offset(w * 0.46f, h * 0.36f))
        }
        "water" -> {
            val drop = Path().apply {
                moveTo(w * 0.5f, h * 0.12f)
                cubicTo(w * 0.86f, h * 0.52f, w * 0.82f, h * 0.88f, w * 0.5f, h * 0.88f)
                cubicTo(w * 0.18f, h * 0.88f, w * 0.14f, h * 0.52f, w * 0.5f, h * 0.12f)
                close()
            }
            drawPath(drop, accent)
            drawPath(drop, ink, style = stroke)
            drawCircle(gloss, w * 0.08f, Offset(w * 0.38f, h * 0.6f))
        }
        "wifi" -> {
            drawArc(accent, 215f, 110f, false, Offset(w * 0.1f, h * 0.2f), Size(w * 0.8f, h * 0.8f), style = Stroke(w * 0.1f, cap = StrokeCap.Round))
            drawArc(accent, 215f, 110f, false, Offset(w * 0.26f, h * 0.38f), Size(w * 0.48f, h * 0.48f), style = Stroke(w * 0.1f, cap = StrokeCap.Round))
            drawCircle(ink, w * 0.1f, Offset(w * 0.5f, h * 0.78f))
            drawCircle(gloss, w * 0.04f, Offset(w * 0.47f, h * 0.75f))
        }
        "shopping" -> {
            drawArc(ink, 180f, 180f, false, Offset(w * 0.32f, h * 0.14f), Size(w * 0.36f, h * 0.34f), style = stroke)
            drawRoundRect(accent, Offset(w * 0.18f, h * 0.32f), Size(w * 0.64f, h * 0.56f), CornerRadius(w * 0.1f))
            drawRoundRect(ink, Offset(w * 0.18f, h * 0.32f), Size(w * 0.64f, h * 0.56f), CornerRadius(w * 0.1f), style = stroke)
            drawCircle(gloss, w * 0.07f, Offset(w * 0.34f, h * 0.48f))
        }
        "shirt" -> {
            val shirt = Path().apply {
                moveTo(w * 0.34f, h * 0.18f)
                lineTo(w * 0.66f, h * 0.18f)
                lineTo(w * 0.9f, h * 0.34f)
                lineTo(w * 0.78f, h * 0.52f)
                lineTo(w * 0.68f, h * 0.44f)
                lineTo(w * 0.68f, h * 0.86f)
                lineTo(w * 0.32f, h * 0.86f)
                lineTo(w * 0.32f, h * 0.44f)
                lineTo(w * 0.22f, h * 0.52f)
                lineTo(w * 0.1f, h * 0.34f)
                close()
            }
            drawPath(shirt, accent)
            drawPath(shirt, ink, style = stroke)
            drawCircle(gloss, w * 0.06f, Offset(w * 0.46f, h * 0.38f))
        }
        "heart" -> {
            val heart = Path().apply {
                moveTo(w * 0.5f, h * 0.84f)
                cubicTo(w * 0.1f, h * 0.6f, w * 0.12f, h * 0.2f, w * 0.36f, h * 0.2f)
                cubicTo(w * 0.44f, h * 0.2f, w * 0.5f, h * 0.28f, w * 0.5f, h * 0.34f)
                cubicTo(w * 0.5f, h * 0.28f, w * 0.56f, h * 0.2f, w * 0.64f, h * 0.2f)
                cubicTo(w * 0.88f, h * 0.2f, w * 0.9f, h * 0.6f, w * 0.5f, h * 0.84f)
                close()
            }
            drawPath(heart, Color(0xFFFB7185))
            drawPath(heart, ink, style = stroke)
            drawCircle(gloss, w * 0.07f, Offset(w * 0.33f, h * 0.38f))
        }
        "pill" -> {
            drawRoundRect(Color.White, Offset(w * 0.16f, h * 0.32f), Size(w * 0.68f, h * 0.36f), CornerRadius(w * 0.18f))
            drawRoundRect(accent, Offset(w * 0.16f, h * 0.32f), Size(w * 0.34f, h * 0.36f), CornerRadius(w * 0.18f))
            drawRoundRect(ink, Offset(w * 0.16f, h * 0.32f), Size(w * 0.68f, h * 0.36f), CornerRadius(w * 0.18f), style = stroke)
            drawLine(ink, Offset(w * 0.5f, h * 0.32f), Offset(w * 0.5f, h * 0.68f), w * 0.075f)
            drawCircle(gloss, w * 0.055f, Offset(w * 0.3f, h * 0.44f))
        }
        "book" -> {
            drawRoundRect(accent, Offset(w * 0.18f, h * 0.14f), Size(w * 0.64f, h * 0.72f), CornerRadius(w * 0.1f))
            drawRoundRect(ink, Offset(w * 0.18f, h * 0.14f), Size(w * 0.64f, h * 0.72f), CornerRadius(w * 0.1f), style = stroke)
            drawLine(Color.White, Offset(w * 0.32f, h * 0.16f), Offset(w * 0.32f, h * 0.84f), w * 0.08f)
            drawRoundRect(Color.White, Offset(w * 0.42f, h * 0.3f), Size(w * 0.28f, h * 0.16f), CornerRadius(w * 0.03f))
        }
        "graduation" -> {
            val cap = Path().apply {
                moveTo(w * 0.5f, h * 0.2f)
                lineTo(w * 0.92f, h * 0.42f)
                lineTo(w * 0.5f, h * 0.64f)
                lineTo(w * 0.08f, h * 0.42f)
                close()
            }
            drawPath(cap, accent)
            drawPath(cap, ink, style = stroke)
            drawRoundRect(Color(0xFF334155), Offset(w * 0.3f, h * 0.56f), Size(w * 0.4f, h * 0.2f), CornerRadius(w * 0.06f))
            drawLine(Color(0xFFFBBF24), Offset(w * 0.84f, h * 0.46f), Offset(w * 0.84f, h * 0.74f), w * 0.07f, StrokeCap.Round)
        }
        "movie" -> {
            drawRoundRect(accent, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.54f), CornerRadius(w * 0.1f))
            drawRoundRect(ink, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.54f), CornerRadius(w * 0.1f), style = stroke)
            val play = Path().apply {
                moveTo(w * 0.42f, h * 0.38f)
                lineTo(w * 0.66f, h * 0.51f)
                lineTo(w * 0.42f, h * 0.64f)
                close()
            }
            drawPath(play, Color.White)
        }
        "gamepad" -> {
            drawRoundRect(accent, Offset(w * 0.1f, h * 0.28f), Size(w * 0.8f, h * 0.46f), CornerRadius(w * 0.23f))
            drawRoundRect(ink, Offset(w * 0.1f, h * 0.28f), Size(w * 0.8f, h * 0.46f), CornerRadius(w * 0.23f), style = stroke)
            drawLine(Color.White, Offset(w * 0.26f, h * 0.51f), Offset(w * 0.42f, h * 0.51f), w * 0.08f, StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.34f, h * 0.43f), Offset(w * 0.34f, h * 0.59f), w * 0.08f, StrokeCap.Round)
            drawCircle(Color(0xFFFDE047), w * 0.065f, Offset(w * 0.68f, h * 0.45f))
            drawCircle(Color(0xFF4ADE80), w * 0.065f, Offset(w * 0.62f, h * 0.57f))
        }
        "music" -> {
            drawCircle(accent, w * 0.15f, Offset(w * 0.3f, h * 0.72f))
            drawCircle(ink, w * 0.15f, Offset(w * 0.3f, h * 0.72f), style = stroke)
            drawCircle(accent, w * 0.14f, Offset(w * 0.72f, h * 0.64f))
            drawCircle(ink, w * 0.14f, Offset(w * 0.72f, h * 0.64f), style = stroke)
            drawLine(ink, Offset(w * 0.43f, h * 0.7f), Offset(w * 0.43f, h * 0.22f), w * 0.08f, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.84f, h * 0.62f), Offset(w * 0.84f, h * 0.16f), w * 0.08f, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.43f, h * 0.22f), Offset(w * 0.84f, h * 0.16f), w * 0.1f, StrokeCap.Round)
        }
        "dumbbell" -> {
            drawLine(ink, Offset(w * 0.24f, h * 0.5f), Offset(w * 0.76f, h * 0.5f), w * 0.11f, StrokeCap.Round)
            drawRoundRect(accent, Offset(w * 0.1f, h * 0.28f), Size(w * 0.18f, h * 0.44f), CornerRadius(w * 0.06f))
            drawRoundRect(ink, Offset(w * 0.1f, h * 0.28f), Size(w * 0.18f, h * 0.44f), CornerRadius(w * 0.06f), style = stroke)
            drawRoundRect(accent, Offset(w * 0.72f, h * 0.28f), Size(w * 0.18f, h * 0.44f), CornerRadius(w * 0.06f))
            drawRoundRect(ink, Offset(w * 0.72f, h * 0.28f), Size(w * 0.18f, h * 0.44f), CornerRadius(w * 0.06f), style = stroke)
        }
        "gift" -> {
            drawRoundRect(accent, Offset(w * 0.16f, h * 0.42f), Size(w * 0.68f, h * 0.44f), CornerRadius(w * 0.08f))
            drawRoundRect(ink, Offset(w * 0.16f, h * 0.42f), Size(w * 0.68f, h * 0.44f), CornerRadius(w * 0.08f), style = stroke)
            drawRoundRect(Color(0xFFFDE047), Offset(w * 0.12f, h * 0.28f), Size(w * 0.76f, h * 0.18f), CornerRadius(w * 0.07f))
            drawRoundRect(ink, Offset(w * 0.12f, h * 0.28f), Size(w * 0.76f, h * 0.18f), CornerRadius(w * 0.07f), style = stroke)
            drawLine(Color(0xFFFDE047), Offset(w * 0.5f, h * 0.28f), Offset(w * 0.5f, h * 0.86f), w * 0.1f)
            drawCircle(accent, w * 0.1f, Offset(w * 0.39f, h * 0.2f), style = stroke)
            drawCircle(accent, w * 0.1f, Offset(w * 0.61f, h * 0.2f), style = stroke)
        }
        "pet" -> {
            drawCircle(accent, w * 0.2f, Offset(w * 0.5f, h * 0.66f))
            drawCircle(ink, w * 0.2f, Offset(w * 0.5f, h * 0.66f), style = stroke)
            drawCircle(accent, w * 0.095f, Offset(w * 0.24f, h * 0.44f))
            drawCircle(accent, w * 0.095f, Offset(w * 0.42f, h * 0.28f))
            drawCircle(accent, w * 0.095f, Offset(w * 0.58f, h * 0.28f))
            drawCircle(accent, w * 0.095f, Offset(w * 0.76f, h * 0.44f))
        }
        "briefcase", "shop" -> {
            drawArc(ink, 180f, 180f, false, Offset(w * 0.35f, h * 0.14f), Size(w * 0.3f, h * 0.28f), style = stroke)
            drawRoundRect(accent, Offset(w * 0.12f, h * 0.3f), Size(w * 0.76f, h * 0.54f), CornerRadius(w * 0.12f))
            drawRoundRect(ink, Offset(w * 0.12f, h * 0.3f), Size(w * 0.76f, h * 0.54f), CornerRadius(w * 0.12f), style = stroke)
            drawRoundRect(Color(0xFFFDE047), Offset(w * 0.42f, h * 0.5f), Size(w * 0.16f, h * 0.14f), CornerRadius(w * 0.04f))
        }
        "laptop" -> {
            drawRoundRect(accent, Offset(w * 0.18f, h * 0.2f), Size(w * 0.64f, h * 0.46f), CornerRadius(w * 0.08f))
            drawRoundRect(ink, Offset(w * 0.18f, h * 0.2f), Size(w * 0.64f, h * 0.46f), CornerRadius(w * 0.08f), style = stroke)
            drawRoundRect(Color(0xFFE0F2FE), Offset(w * 0.26f, h * 0.28f), Size(w * 0.48f, h * 0.3f), CornerRadius(w * 0.04f))
            drawRoundRect(Color(0xFF94A3B8), Offset(w * 0.08f, h * 0.68f), Size(w * 0.84f, h * 0.14f), CornerRadius(w * 0.07f))
            drawRoundRect(ink, Offset(w * 0.08f, h * 0.68f), Size(w * 0.84f, h * 0.14f), CornerRadius(w * 0.07f), style = stroke)
        }
        "wallet", "cash", "upi" -> {
            drawRoundRect(accent, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.56f), CornerRadius(w * 0.14f))
            drawRoundRect(ink, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.56f), CornerRadius(w * 0.14f), style = stroke)
            drawRoundRect(Color(0xFFFDE047), Offset(w * 0.6f, h * 0.44f), Size(w * 0.3f, h * 0.18f), CornerRadius(w * 0.08f))
            drawRoundRect(ink, Offset(w * 0.6f, h * 0.44f), Size(w * 0.3f, h * 0.18f), CornerRadius(w * 0.08f), style = stroke)
            drawCircle(gloss, w * 0.06f, Offset(w * 0.28f, h * 0.4f))
        }
        "bank" -> {
            val roof = Path().apply {
                moveTo(w * 0.1f, h * 0.36f)
                lineTo(w * 0.5f, h * 0.14f)
                lineTo(w * 0.9f, h * 0.36f)
                close()
            }
            drawPath(roof, accent)
            drawPath(roof, ink, style = stroke)
            drawLine(ink, Offset(w * 0.26f, h * 0.42f), Offset(w * 0.26f, h * 0.72f), w * 0.09f, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.5f, h * 0.42f), Offset(w * 0.5f, h * 0.72f), w * 0.09f, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.74f, h * 0.42f), Offset(w * 0.74f, h * 0.72f), w * 0.09f, StrokeCap.Round)
            drawRoundRect(accent, Offset(w * 0.12f, h * 0.72f), Size(w * 0.76f, h * 0.14f), CornerRadius(w * 0.06f))
            drawRoundRect(ink, Offset(w * 0.12f, h * 0.72f), Size(w * 0.76f, h * 0.14f), CornerRadius(w * 0.06f), style = stroke)
        }
        "piggybank" -> {
            drawOval(Color(0xFFF472B6), Offset(w * 0.14f, h * 0.3f), Size(w * 0.7f, h * 0.48f))
            drawOval(ink, Offset(w * 0.14f, h * 0.3f), Size(w * 0.7f, h * 0.48f), style = stroke)
            drawCircle(Color(0xFFFBBF24), w * 0.1f, Offset(w * 0.49f, h * 0.22f))
            drawCircle(ink, w * 0.04f, Offset(w * 0.34f, h * 0.48f))
            drawCircle(gloss, w * 0.06f, Offset(w * 0.62f, h * 0.44f))
        }
        "coins", "gold" -> {
            drawCircle(Color(0xFFFBBF24), w * 0.28f, Offset(w * 0.4f, h * 0.58f))
            drawCircle(ink, w * 0.28f, Offset(w * 0.4f, h * 0.58f), style = stroke)
            drawCircle(Color(0xFFFDE047), w * 0.24f, Offset(w * 0.64f, h * 0.38f))
            drawCircle(ink, w * 0.24f, Offset(w * 0.64f, h * 0.38f), style = stroke)
            drawCircle(gloss, w * 0.06f, Offset(w * 0.56f, h * 0.28f))
        }
        "chart" -> {
            drawRoundRect(accent.copy(0.35f), Offset(w * 0.16f, h * 0.56f), Size(w * 0.16f, h * 0.3f), CornerRadius(w * 0.04f))
            drawRoundRect(accent.copy(0.65f), Offset(w * 0.42f, h * 0.38f), Size(w * 0.16f, h * 0.48f), CornerRadius(w * 0.04f))
            drawRoundRect(accent, Offset(w * 0.68f, h * 0.2f), Size(w * 0.16f, h * 0.66f), CornerRadius(w * 0.04f))
            val trend = Path().apply {
                moveTo(w * 0.14f, h * 0.46f)
                lineTo(w * 0.46f, h * 0.3f)
                lineTo(w * 0.82f, h * 0.12f)
            }
            drawPath(trend, ink, style = stroke)
        }
        "trophy" -> {
            drawRoundRect(Color(0xFFFBBF24), Offset(w * 0.26f, h * 0.16f), Size(w * 0.48f, h * 0.42f), CornerRadius(w * 0.18f))
            drawRoundRect(ink, Offset(w * 0.26f, h * 0.16f), Size(w * 0.48f, h * 0.42f), CornerRadius(w * 0.18f), style = stroke)
            drawLine(ink, Offset(w * 0.5f, h * 0.58f), Offset(w * 0.5f, h * 0.78f), w * 0.1f)
            drawRoundRect(Color(0xFFF59E0B), Offset(w * 0.3f, h * 0.76f), Size(w * 0.4f, h * 0.12f), CornerRadius(w * 0.05f))
            drawCircle(gloss, w * 0.06f, Offset(w * 0.4f, h * 0.3f))
        }
        "shield" -> {
            val shield = Path().apply {
                moveTo(w * 0.5f, h * 0.12f)
                lineTo(w * 0.84f, h * 0.26f)
                lineTo(w * 0.8f, h * 0.58f)
                quadraticTo(w * 0.5f, h * 0.9f, w * 0.2f, h * 0.58f)
                lineTo(w * 0.16f, h * 0.26f)
                close()
            }
            drawPath(shield, accent)
            drawPath(shield, ink, style = stroke)
            drawLine(Color.White, Offset(w * 0.36f, h * 0.5f), Offset(w * 0.46f, h * 0.6f), w * 0.08f, StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.46f, h * 0.6f), Offset(w * 0.66f, h * 0.38f), w * 0.08f, StrokeCap.Round)
        }
        "receipt", "tax" -> {
            drawRoundRect(Color.White, Offset(w * 0.2f, h * 0.14f), Size(w * 0.6f, h * 0.72f), CornerRadius(w * 0.08f))
            drawRoundRect(ink, Offset(w * 0.2f, h * 0.14f), Size(w * 0.6f, h * 0.72f), CornerRadius(w * 0.08f), style = stroke)
            drawLine(accent, Offset(w * 0.32f, h * 0.36f), Offset(w * 0.68f, h * 0.36f), w * 0.08f, StrokeCap.Round)
            drawLine(accent.copy(0.6f), Offset(w * 0.32f, h * 0.54f), Offset(w * 0.6f, h * 0.54f), w * 0.08f, StrokeCap.Round)
            drawLine(accent.copy(0.4f), Offset(w * 0.32f, h * 0.7f), Offset(w * 0.52f, h * 0.7f), w * 0.08f, StrokeCap.Round)
        }
        "key" -> {
            drawCircle(Color(0xFFFBBF24), w * 0.2f, Offset(w * 0.32f, h * 0.5f))
            drawCircle(ink, w * 0.2f, Offset(w * 0.32f, h * 0.5f), style = stroke)
            drawLine(ink, Offset(w * 0.52f, h * 0.5f), Offset(w * 0.88f, h * 0.5f), w * 0.1f, StrokeCap.Round)
            drawLine(ink, Offset(w * 0.78f, h * 0.5f), Offset(w * 0.78f, h * 0.68f), w * 0.09f, StrokeCap.Round)
        }
        "percent", "refund" -> {
            drawCircle(accent, w * 0.34f, Offset(w * 0.5f, h * 0.5f))
            drawCircle(ink, w * 0.34f, Offset(w * 0.5f, h * 0.5f), style = stroke)
            drawLine(Color.White, Offset(w * 0.34f, h * 0.66f), Offset(w * 0.66f, h * 0.34f), w * 0.085f, StrokeCap.Round)
            drawCircle(Color.White, w * 0.07f, Offset(w * 0.36f, h * 0.36f))
            drawCircle(Color.White, w * 0.07f, Offset(w * 0.64f, h * 0.64f))
        }
        "wrench" -> {
            drawLine(accent, Offset(w * 0.22f, h * 0.78f), Offset(w * 0.68f, h * 0.32f), w * 0.16f, StrokeCap.Round)
            drawCircle(Color.White, w * 0.18f, Offset(w * 0.7f, h * 0.3f))
            drawCircle(ink, w * 0.18f, Offset(w * 0.7f, h * 0.3f), style = stroke)
        }
        "care" -> {
            drawCircle(accent, w * 0.28f, Offset(w * 0.5f, h * 0.54f))
            drawCircle(ink, w * 0.28f, Offset(w * 0.5f, h * 0.54f), style = stroke)
            drawCircle(gloss, w * 0.08f, Offset(w * 0.4f, h * 0.44f))
            drawCircle(Color(0xFFFDE047), w * 0.08f, Offset(w * 0.76f, h * 0.22f))
        }
        else -> { // sparkle
            val star = Path().apply {
                moveTo(w * 0.5f, h * 0.12f)
                quadraticTo(w * 0.54f, h * 0.46f, w * 0.88f, h * 0.5f)
                quadraticTo(w * 0.54f, h * 0.54f, w * 0.5f, h * 0.88f)
                quadraticTo(w * 0.46f, h * 0.54f, w * 0.12f, h * 0.5f)
                quadraticTo(w * 0.46f, h * 0.46f, w * 0.5f, h * 0.12f)
                close()
            }
            drawPath(star, accent)
            drawPath(star, ink, style = stroke)
            drawCircle(gloss, w * 0.07f, Offset(w * 0.46f, h * 0.42f))
        }
    }
}
