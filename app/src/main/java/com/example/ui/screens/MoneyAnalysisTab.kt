package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MoneyTransactionEntity
import com.example.domain.Formatters
import com.example.ui.components.BoltCard
import com.example.ui.components.BoltDonutChart
import com.example.ui.components.DonutSlice
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.IncomeExpenseBarChart
import com.example.ui.components.MonthlyBarPoint
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeEmerald
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class AnalysisRange(val label: String, val months: Int) {
    M1("1M", 1),
    M3("3M", 3),
    M6("6M", 6),
    Y1("1Y", 12)
}

@Composable
fun MoneyAnalysisTab(
    currencyCode: String,
    transactions: List<MoneyTransactionEntity>
) {
    var range by remember { mutableStateOf(AnalysisRange.M1) }
    var breakdownKind by remember { mutableStateOf("EXPENSE") } // EXPENSE or INCOME

    val todayIso = remember { Formatters.todayIso() }
    val cutoffIso = remember(range, todayIso) {
        Formatters.offsetMonthsIso(todayIso, -range.months)
    }

    val scopedTxs = remember(transactions, cutoffIso) {
        transactions.filter { it.dateIso >= cutoffIso }
    }

    val totalIncome = remember(scopedTxs) { scopedTxs.filter { it.type == "INCOME" }.sumOf { it.amount } }
    val totalExpense = remember(scopedTxs) { scopedTxs.filter { it.type == "EXPENSE" }.sumOf { it.amount } }
    val net = totalIncome - totalExpense

    val slices = remember(scopedTxs, breakdownKind) {
        scopedTxs
            .filter { it.type == breakdownKind }
            .groupBy { it.categoryLabel.ifBlank { breakdownKind } }
            .map { (label, list) ->
                val sample = list.first()
                DonutSlice(
                    label = label,
                    amount = list.sumOf { it.amount },
                    colorHex = sample.colorHex,
                    iconKey = sample.iconKey
                )
            }
            .sortedByDescending { it.amount }
    }

    val barPoints = remember(transactions, range) {
        val bucketCount = if (range.months == 1) 4 else range.months.coerceAtMost(6)
        val stepMonths = if (range.months == 12) 2 else 1
        val now = Calendar.getInstance()
        val fmt = SimpleDateFormat("MMM", Locale.getDefault())
        if (range == AnalysisRange.M1) {
            // 4 weekly buckets inside past 1 month
            (3 downTo 0).map { w ->
                val end = Formatters.offsetDaysIso(todayIso, -w * 7)
                val start = Formatters.offsetDaysIso(todayIso, -(w + 1) * 7 + 1)
                val bucket = transactions.filter { it.dateIso in start..end }
                MonthlyBarPoint(
                    label = "W${4 - w}",
                    income = bucket.filter { it.type == "INCOME" }.sumOf { it.amount },
                    expense = bucket.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                )
            }
        } else {
            ((bucketCount - 1) downTo 0).map { idx ->
                val c = (now.clone() as Calendar).apply { add(Calendar.MONTH, -(idx * stepMonths)) }
                val targetMonthKeys = (0 until stepMonths).map { sub ->
                    val cc = (c.clone() as Calendar).apply { add(Calendar.MONTH, -sub) }
                    Formatters.isoToMonthKey(Formatters.dateToIso(cc))
                }.toSet()
                val bucket = transactions.filter { Formatters.isoToMonthKey(it.dateIso) in targetMonthKeys }
                MonthlyBarPoint(
                    label = fmt.format(c.time),
                    income = bucket.filter { it.type == "INCOME" }.sumOf { it.amount },
                    expense = bucket.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Explicit 1M, 3M, 6M, 1Y selector requested by user!
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnalysisRange.entries.forEach { r ->
                    FilterChip(
                        selected = range == r,
                        onClick = { range = r },
                        label = { Text(r.label, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        // Summary KPI Trio
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryMiniCard("Income", Formatters.formatCompact(totalIncome, currencyCode), IncomeEmerald, Modifier.weight(1f))
                SummaryMiniCard("Expense", Formatters.formatCompact(totalExpense, currencyCode), ExpenseCoral, Modifier.weight(1f))
                SummaryMiniCard("Net Flow", Formatters.formatCompact(net, currencyCode), if (net >= 0) IncomeEmerald else ExpenseCoral, Modifier.weight(1f))
            }
        }

        // Cashflow Comparison Bar Chart
        item {
            BoltCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Cashflow Trend (${range.label})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    IncomeExpenseBarChart(points = barPoints)
                }
            }
        }

        // Category / Source Breakdown Toggle
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = breakdownKind == "EXPENSE",
                    onClick = { breakdownKind = "EXPENSE" },
                    label = { Text("Expense Categories") }
                )
                FilterChip(
                    selected = breakdownKind == "INCOME",
                    onClick = { breakdownKind = "INCOME" },
                    label = { Text("Income Sources") }
                )
            }
        }

        item {
            if (slices.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.PieChart,
                    title = "No ${breakdownKind.lowercase()} data in ${range.label}",
                    subtitle = "Record transactions to see your category & source breakdown charts here."
                )
            } else {
                BoltCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (breakdownKind == "EXPENSE") "Spending by Category" else "Earnings by Source",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        BoltDonutChart(
                            slices = slices,
                            centerLabel = if (breakdownKind == "EXPENSE") "Total Spent" else "Total Income",
                            centerAmount = Formatters.formatCompact(
                                if (breakdownKind == "EXPENSE") totalExpense else totalIncome,
                                currencyCode
                            ),
                            currencyCode = currencyCode
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(90.dp)) }
    }
}

@Composable
private fun SummaryMiniCard(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    BoltCard(modifier = modifier, containerColor = color.copy(alpha = 0.1f)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        }
    }
}
