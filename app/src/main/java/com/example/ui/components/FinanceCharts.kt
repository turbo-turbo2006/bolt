package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.Formatters
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.parseHexColor

data class DonutSlice(val label: String, val amount: Double, val colorHex: String, val iconKey: String)

data class MonthlyBarPoint(val label: String, val income: Double, val expense: Double)

@Composable
fun BoltDonutChart(
    slices: List<DonutSlice>,
    centerLabel: String,
    centerAmount: String,
    currencyCode: String,
    modifier: Modifier = Modifier
) {
    val total = slices.sumOf { it.amount }.coerceAtLeast(0.01)
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(188.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(178.dp)) {
                val strokeWidth = 26.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                if (slices.isEmpty()) {
                    drawArc(
                        color = Color(0xFFDDE3F2),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(strokeWidth, cap = StrokeCap.Round)
                    )
                } else {
                    var start = -90f
                    slices.forEach { s ->
                        val sweep = ((s.amount / total) * 360.0).toFloat().coerceAtLeast(2f)
                        drawArc(
                            color = parseHexColor(s.colorHex),
                            startAngle = start,
                            sweepAngle = (sweep - 2.5f).coerceAtLeast(1.5f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(strokeWidth, cap = StrokeCap.Round)
                        )
                        start += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    centerLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    centerAmount,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        slices.take(6).forEach { s ->
            val pct = ((s.amount / total) * 100.0).toInt()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CartoonCategoryBadge(iconKey = s.iconKey, colorHex = s.colorHex, size = 34.dp, cornerRadius = 10.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.label, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${Formatters.formatMoney(s.amount, currencyCode, false)}  •  $pct%",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((s.amount / total).toFloat().coerceIn(0.03f, 1f))
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(s.colorHex))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IncomeExpenseBarChart(
    points: List<MonthlyBarPoint>,
    modifier: Modifier = Modifier
) {
    val maxVal = points.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(100.0) ?: 100.0
    Column(modifier = modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            LegendDot("Income", IncomeEmerald)
            LegendDot("Expense", ExpenseCoral)
        }
        Spacer(Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            if (points.isEmpty()) return@Canvas
            val groupW = size.width / points.size
            val barW = (groupW * 0.28f).coerceIn(8.dp.toPx(), 20.dp.toPx())
            val gap = 4.dp.toPx()
            val maxH = size.height - 8.dp.toPx()
            points.forEachIndexed { idx, pt ->
                val centerX = groupW * idx + groupW / 2f
                val incH = ((pt.income / maxVal) * maxH).toFloat().coerceAtLeast(if (pt.income > 0) 6.dp.toPx() else 2.dp.toPx())
                val expH = ((pt.expense / maxVal) * maxH).toFloat().coerceAtLeast(if (pt.expense > 0) 6.dp.toPx() else 2.dp.toPx())
                drawRoundRect(
                    color = IncomeEmerald,
                    topLeft = Offset(centerX - barW - gap / 2f, size.height - incH),
                    size = Size(barW, incH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawRoundRect(
                    color = ExpenseCoral,
                    topLeft = Offset(centerX + gap / 2f, size.height - expH),
                    size = Size(barW, expH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            points.forEach { pt ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(pt.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
