package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LoanPaymentEntity
import com.example.data.MoneyInvestmentEntity
import com.example.data.MoneyLoanEntity
import com.example.domain.Formatters
import com.example.domain.InterestCalculator
import com.example.ui.components.BoltCard
import com.example.ui.components.CartoonCategoryBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun MoneyLoansTab(
    currencyCode: String,
    loans: List<MoneyLoanEntity>,
    payments: List<LoanPaymentEntity>,
    onAddLoan: () -> Unit,
    onEditLoan: (MoneyLoanEntity) -> Unit,
    onRecordPayment: (MoneyLoanEntity) -> Unit,
    onToggleSettled: (MoneyLoanEntity, Boolean) -> Unit
) {
    var directionFilter by remember { mutableStateOf("ALL") } // ALL, LENT, BORROWED
    val paymentsByLoan = remember(payments) { payments.groupBy { it.loanId } }

    val totalLent = remember(loans, paymentsByLoan) {
        loans.filter { it.direction == "LENT" && !it.settled }.sumOf { l ->
            val paid = paymentsByLoan[l.id].orEmpty().sumOf { it.amount }
            InterestCalculator.evaluate(l, paid).remainingAtMaturity
        }
    }
    val totalBorrowed = remember(loans, paymentsByLoan) {
        loans.filter { it.direction == "BORROWED" && !it.settled }.sumOf { l ->
            val paid = paymentsByLoan[l.id].orEmpty().sumOf { it.amount }
            InterestCalculator.evaluate(l, paid).remainingAtMaturity
        }
    }

    val filtered = remember(loans, directionFilter) {
        loans.filter { directionFilter == "ALL" || it.direction == directionFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BoltCard(modifier = Modifier.weight(1f), containerColor = IncomeEmerald.copy(alpha = 0.12f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("To Receive (Lent)", style = MaterialTheme.typography.labelSmall, color = IncomeEmerald)
                        Text(Formatters.formatMoney(totalLent, currencyCode, false), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = IncomeEmerald)
                    }
                }
                BoltCard(modifier = Modifier.weight(1f), containerColor = ExpenseCoral.copy(alpha = 0.12f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("To Pay (Borrowed)", style = MaterialTheme.typography.labelSmall, color = ExpenseCoral)
                        Text(Formatters.formatMoney(totalBorrowed, currencyCode, false), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ExpenseCoral)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All", "LENT" to "Lent", "BORROWED" to "Borrowed").forEach { (k, lbl) ->
                    FilterChip(selected = directionFilter == k, onClick = { directionFilter = k }, label = { Text(lbl) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AccountBalance,
                    title = "No loans tracked yet",
                    subtitle = "Track money lent or borrowed with duration, Simple (Principal) or Compound interest rates, and partial repayments.",
                    actionLabel = "Add Loan",
                    onAction = onAddLoan
                )
            }
        } else {
            items(filtered, key = { it.id }) { loan ->
                val paid = paymentsByLoan[loan.id].orEmpty().sumOf { it.amount }
                val calc = InterestCalculator.evaluate(loan, paid)
                val isLent = loan.direction == "LENT"
                val accent = if (isLent) IncomeEmerald else ExpenseCoral

                BoltCard(modifier = Modifier.fillMaxWidth(), onClick = { onEditLoan(loan) }) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CartoonCategoryBadge(
                                iconKey = if (isLent) "coins" else "receipt",
                                colorHex = if (isLent) "#10B981" else "#EF4444",
                                size = 44.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(loan.personName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                val rateDesc = when (loan.interestType) {
                                    "SIMPLE" -> "${loan.interestRatePercent}% p.a. Simple"
                                    "COMPOUND" -> "${loan.interestRatePercent}% p.a. Compound (${loan.compoundingFreq.lowercase()})"
                                    else -> "0% Interest-free"
                                }
                                Text("${if (isLent) "Lent" else "Borrowed"} • $rateDesc", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when {
                                    loan.settled -> IncomeEmerald.copy(0.15f)
                                    calc.isOverdue -> WarningAmber.copy(0.2f)
                                    else -> accent.copy(0.14f)
                                }
                            ) {
                                Text(
                                    text = when {
                                        loan.settled -> "Settled"
                                        calc.isOverdue -> "Overdue"
                                        else -> "${loan.periodValue} ${loan.periodUnit.lowercase()}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (calc.isOverdue) WarningAmber else accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Principal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formatters.formatMoney(loan.principalAmount, currencyCode, false), style = MaterialTheme.typography.titleSmall)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Interest (accrued)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formatters.formatMoney(calc.accruedInterestToDate, currencyCode, false), style = MaterialTheme.typography.titleSmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Maturity total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formatters.formatMoney(calc.totalMaturityAmount, currencyCode, false), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
                            }
                        }

                        Text(
                            text = "Start ${Formatters.isoToDisplay(loan.startDateIso, "dd MMM yy")} → Due ${Formatters.isoToDisplay(loan.dueDateIso, "dd MMM yy")}  •  Paid ${Formatters.formatMoney(paid, currencyCode, false)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (!loan.settled) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onRecordPayment(loan) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Log Payment")
                                }
                                Button(
                                    onClick = { onToggleSettled(loan, true) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Settle")
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(90.dp)) }
    }
}

@Composable
fun MoneyInvestmentsTab(
    currencyCode: String,
    investments: List<MoneyInvestmentEntity>,
    onAddInvestment: () -> Unit,
    onEditInvestment: (MoneyInvestmentEntity) -> Unit
) {
    val totalInvested = remember(investments) { investments.sumOf { it.units * it.buyPrice } }
    val totalCurrent = remember(investments) { investments.sumOf { it.units * it.currentPrice } }
    val totalGain = totalCurrent - totalInvested
    val totalPct = if (totalInvested > 0) (totalGain / totalInvested) * 100.0 else 0.0
    val gainColor = if (totalGain >= 0) IncomeEmerald else ExpenseCoral

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BoltCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Portfolio Value", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Formatters.formatMoney(totalCurrent, currencyCode), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Invested", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.formatMoney(totalInvested, currencyCode, false), style = MaterialTheme.typography.titleMedium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Returns", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "${if (totalGain >= 0) "+" else ""}${Formatters.formatMoney(totalGain, currencyCode, false)} (${String.format("%.1f", totalPct)}%)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = gainColor
                            )
                        }
                    }
                }
            }
        }

        if (investments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.TrendingUp,
                    title = "Track your investments",
                    subtitle = "Add Mutual Funds, Stocks, FD/RD, Gold, PPF/EPF, or Crypto with live P&L tracking.",
                    actionLabel = "Add Investment",
                    onAction = onAddInvestment
                )
            }
        } else {
            items(investments, key = { it.id }) { inv ->
                val invested = inv.units * inv.buyPrice
                val current = inv.units * inv.currentPrice
                val gain = current - invested
                val pct = if (invested > 0) (gain / invested) * 100.0 else 0.0
                val gColor = if (gain >= 0) IncomeEmerald else ExpenseCoral
                val iconPair = when (inv.assetType) {
                    "GOLD" -> "gold" to "#D97706"
                    "FD_RD", "PPF_EPF" -> "piggybank" to "#0EA5E9"
                    "CRYPTO" -> "electricity" to "#8B5CF6"
                    else -> "chart" to "#00B386"
                }
                BoltCard(modifier = Modifier.fillMaxWidth(), onClick = { onEditInvestment(inv) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        CartoonCategoryBadge(iconKey = iconPair.first, colorHex = iconPair.second, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(inv.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${inv.assetType.replace("_", " ")} • ${inv.units} units",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.formatMoney(current, currencyCode, false), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${if (gain >= 0) "+" else ""}${String.format("%.1f", pct)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = gColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(90.dp)) }
    }
}
