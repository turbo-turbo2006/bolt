package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LoanPaymentEntity
import com.example.data.MoneyAccountEntity
import com.example.data.MoneyBudgetEntity
import com.example.data.MoneyCategoryEntity
import com.example.data.MoneyInvestmentEntity
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyTransactionEntity
import com.example.domain.Formatters
import com.example.ui.components.BoltCard
import com.example.ui.components.BoltWellTextField
import com.example.ui.components.CartoonCategoryBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.ExpenseCoral
import com.example.ui.theme.IncomeEmerald
import com.example.ui.theme.WarningAmber

private enum class MoneySubTab(val label: String) {
    RECORDS("Records"),
    ACCOUNTS("Accounts"),
    BUDGETS("Budgets"),
    LOANS("Loans"),
    INVEST("Invest"),
    ANALYSIS("Analysis")
}

@Composable
fun MoneyScreen(
    currencyCode: String,
    accounts: List<MoneyAccountEntity>,
    categories: List<MoneyCategoryEntity>,
    transactions: List<MoneyTransactionEntity>,
    budgets: List<MoneyBudgetEntity>,
    loans: List<MoneyLoanEntity>,
    loanPayments: List<LoanPaymentEntity>,
    investments: List<MoneyInvestmentEntity>,
    onSaveAccount: (MoneyAccountEntity) -> Unit,
    onDeleteAccount: (MoneyAccountEntity) -> Unit,
    onSaveTransaction: (MoneyTransactionEntity) -> Unit,
    onDeleteTransaction: (MoneyTransactionEntity) -> Unit,
    onSaveBudget: (MoneyBudgetEntity) -> Unit,
    onDeleteBudget: (MoneyBudgetEntity) -> Unit,
    onSaveLoan: (MoneyLoanEntity) -> Unit,
    onDeleteLoan: (MoneyLoanEntity) -> Unit,
    onAddLoanPayment: (Long, Double, String, String) -> Unit,
    onSetLoanSettled: (MoneyLoanEntity, Boolean) -> Unit,
    onSaveInvestment: (MoneyInvestmentEntity) -> Unit,
    onDeleteInvestment: (MoneyInvestmentEntity) -> Unit,
    onExportCsv: () -> Unit,
    onLockNow: () -> Unit
) {
    var activeTab by remember { mutableStateOf(MoneySubTab.RECORDS) }
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("ALL") } // ALL, EXPENSE, INCOME, TRANSFER

    var showTxSheet by remember { mutableStateOf(false) }
    var editingTx by remember { mutableStateOf<MoneyTransactionEntity?>(null) }

    var showAccountSheet by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<MoneyAccountEntity?>(null) }

    var showBudgetSheet by remember { mutableStateOf(false) }
    var showLoanSheet by remember { mutableStateOf(false) }
    var editingLoan by remember { mutableStateOf<MoneyLoanEntity?>(null) }
    var repaymentLoan by remember { mutableStateOf<MoneyLoanEntity?>(null) }

    var showInvestSheet by remember { mutableStateOf(false) }
    var editingInvest by remember { mutableStateOf<MoneyInvestmentEntity?>(null) }

    val accountBalances = remember(accounts, transactions) {
        val map = accounts.associate { it.id to it.initialBalance }.toMutableMap()
        transactions.forEach { tx ->
            when (tx.type) {
                "INCOME" -> map[tx.accountId] = (map[tx.accountId] ?: 0.0) + tx.amount
                "EXPENSE" -> map[tx.accountId] = (map[tx.accountId] ?: 0.0) - tx.amount
                "TRANSFER" -> {
                    map[tx.accountId] = (map[tx.accountId] ?: 0.0) - tx.amount
                    tx.toAccountId?.let { toId ->
                        map[toId] = (map[toId] ?: 0.0) + tx.amount
                    }
                }
            }
        }
        map
    }

    val totalBalance = remember(accountBalances) { accountBalances.values.sum() }
    val allInitialZero = remember(accounts) { accounts.all { it.initialBalance == 0.0 } }
    val monthKey = remember { Formatters.currentMonthKey() }
    val monthTxs = remember(transactions, monthKey) { transactions.filter { Formatters.isoToMonthKey(it.dateIso) == monthKey } }
    val monthIncome = remember(monthTxs) { monthTxs.filter { it.type == "INCOME" }.sumOf { it.amount } }
    val monthExpense = remember(monthTxs) { monthTxs.filter { it.type == "EXPENSE" }.sumOf { it.amount } }

    val accountsMap = remember(accounts) { accounts.associateBy { it.id } }

    val filteredTransactions = remember(transactions, searchQuery, filterType) {
        transactions.filter { tx ->
            val matchType = filterType == "ALL" || tx.type == filterType
            val q = searchQuery.trim().lowercase()
            val matchQ = q.isEmpty() || tx.categoryLabel.lowercase().contains(q) || tx.note.lowercase().contains(q)
            matchType && matchQ
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (activeTab) {
                        MoneySubTab.ACCOUNTS -> { editingAccount = null; showAccountSheet = true }
                        MoneySubTab.BUDGETS -> showBudgetSheet = true
                        MoneySubTab.LOANS -> { editingLoan = null; showLoanSheet = true }
                        MoneySubTab.INVEST -> { editingInvest = null; showInvestSheet = true }
                        else -> { editingTx = null; showTxSheet = true }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("money_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add entry")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("MyMoney", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Personal Finance • $currencyCode", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row {
                    IconButton(onClick = onExportCsv) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = "Export CSV", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onLockNow) {
                        Icon(Icons.Rounded.Lock, contentDescription = "Lock Money", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Groww-style pill sub-tabs
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MoneySubTab.entries) { tab ->
                    val selected = tab == activeTab
                    FilterChip(
                        selected = selected,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            when (activeTab) {
                MoneySubTab.RECORDS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Net balance hero card
                        item {
                            BoltCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Total Balance", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        Formatters.formatMoney(totalBalance, currencyCode),
                                        style = MaterialTheme.typography.displaySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                        ) {
                                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = IncomeEmerald, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Column {
                                                    Text("This month in", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(Formatters.formatCompact(monthIncome, currencyCode), style = MaterialTheme.typography.titleSmall, color = IncomeEmerald, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                        ) {
                                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Rounded.ArrowUpward, contentDescription = null, tint = ExpenseCoral, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Column {
                                                    Text("This month out", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(Formatters.formatCompact(monthExpense, currencyCode), style = MaterialTheme.typography.titleSmall, color = ExpenseCoral, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                    if (allInitialZero) {
                                        Spacer(Modifier.height(10.dp))
                                        Button(
                                            onClick = { activeTab = MoneySubTab.ACCOUNTS },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Set Your Initial Balance")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            BoltWellTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                label = "",
                                placeholder = "Search expense, income source or note...",
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) }
                            )
                        }

                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("ALL" to "All", "EXPENSE" to "Expense", "INCOME" to "Income", "TRANSFER" to "Transfer").forEach { (k, lbl) ->
                                    FilterChip(selected = filterType == k, onClick = { filterType = k }, label = { Text(lbl) })
                                }
                            }
                        }

                        if (filteredTransactions.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.ReceiptLong,
                                    title = "No transactions yet",
                                    subtitle = "Tap + to record an Expense (with category), Income (with source), or Transfer.",
                                    actionLabel = "Add Record",
                                    onAction = { editingTx = null; showTxSheet = true }
                                )
                            }
                        } else {
                            items(filteredTransactions, key = { it.id }) { tx ->
                                val accName = accountsMap[tx.accountId]?.name ?: "Account"
                                val toName = tx.toAccountId?.let { accountsMap[it]?.name }
                                val amtColor = when (tx.type) {
                                    "INCOME" -> IncomeEmerald
                                    "EXPENSE" -> ExpenseCoral
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                val prefix = when (tx.type) {
                                    "INCOME" -> "+"
                                    "EXPENSE" -> "-"
                                    else -> ""
                                }
                                BoltCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { editingTx = tx; showTxSheet = true }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CartoonCategoryBadge(
                                            iconKey = if (tx.type == "TRANSFER") "upi" else tx.iconKey,
                                            colorHex = tx.colorHex,
                                            size = 44.dp
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (tx.type == "TRANSFER") "Transfer" else tx.categoryLabel.ifEmpty { tx.type },
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (tx.type == "TRANSFER" && toName != null) "$accName → $toName" else "$accName • ${Formatters.isoToDisplay(tx.dateIso, "dd MMM")}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (tx.note.isNotBlank()) {
                                                Text(tx.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.8f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "$prefix${Formatters.formatMoney(tx.amount, currencyCode, false)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = amtColor
                                        )
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(90.dp)) }
                    }
                }

                MoneySubTab.ACCOUNTS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            BoltCard(modifier = Modifier.fillMaxWidth(), containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.55f)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Net Worth (Initial + Transactions)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Formatters.formatMoney(totalBalance, currencyCode), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Text("Tap any account below to set the initial amount you had.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        items(accounts, key = { it.id }) { acc ->
                            val live = accountBalances[acc.id] ?: acc.initialBalance
                            BoltCard(modifier = Modifier.fillMaxWidth(), onClick = { editingAccount = acc; showAccountSheet = true }) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    CartoonCategoryBadge(iconKey = acc.iconKey, colorHex = acc.colorHex, size = 48.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(acc.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${acc.accountType} • Initial: ${Formatters.formatMoney(acc.initialBalance, currencyCode, false)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        Formatters.formatMoney(live, currencyCode, false),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (live < 0) ExpenseCoral else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        item { Spacer(Modifier.height(90.dp)) }
                    }
                }

                MoneySubTab.BUDGETS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (budgets.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.PieChart,
                                    title = "No monthly budgets set",
                                    subtitle = "Create overall or category spending limits with overspend alerts.",
                                    actionLabel = "Add Budget",
                                    onAction = { showBudgetSheet = true }
                                )
                            }
                        } else {
                            items(budgets, key = { it.id }) { b ->
                                val spent = if (b.categoryId == -1L) {
                                    monthExpense
                                } else {
                                    monthTxs.filter { it.type == "EXPENSE" && (it.categoryId == b.categoryId || it.categoryLabel == b.categoryName) }.sumOf { it.amount }
                                }
                                val ratio = (spent / b.limitAmount.coerceAtLeast(1.0)).toFloat()
                                val barColor = when {
                                    ratio >= 1f -> ExpenseCoral
                                    ratio >= 0.8f -> WarningAmber
                                    else -> IncomeEmerald
                                }
                                BoltCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(b.categoryName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                "${Formatters.formatMoney(spent, currencyCode, false)} / ${Formatters.formatMoney(b.limitAmount, currencyCode, false)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = barColor
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        LinearProgressIndicator(
                                            progress = { ratio.coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                            color = barColor,
                                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(
                                                if (ratio >= 1f) "Over budget by ${Formatters.formatMoney(spent - b.limitAmount, currencyCode, false)}"
                                                else "${Formatters.formatMoney(b.limitAmount - spent, currencyCode, false)} remaining",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                "Remove",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.clickable { onDeleteBudget(b) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(90.dp)) }
                    }
                }

                MoneySubTab.LOANS -> MoneyLoansTab(
                    currencyCode = currencyCode,
                    loans = loans,
                    payments = loanPayments,
                    onEditLoan = { editingLoan = it; showLoanSheet = true },
                    onAddLoan = { editingLoan = null; showLoanSheet = true },
                    onRecordPayment = { repaymentLoan = it },
                    onToggleSettled = onSetLoanSettled
                )

                MoneySubTab.INVEST -> MoneyInvestmentsTab(
                    currencyCode = currencyCode,
                    investments = investments,
                    onAddInvestment = { editingInvest = null; showInvestSheet = true },
                    onEditInvestment = { editingInvest = it; showInvestSheet = true }
                )

                MoneySubTab.ANALYSIS -> MoneyAnalysisTab(
                    currencyCode = currencyCode,
                    transactions = transactions
                )
            }
        }
    }

    if (showTxSheet) {
        TransactionEditorSheet(
            existing = editingTx,
            currencyCode = currencyCode,
            accounts = accounts,
            categories = categories,
            onDismiss = { showTxSheet = false },
            onSave = { onSaveTransaction(it); showTxSheet = false },
            onDelete = { onDeleteTransaction(it); showTxSheet = false }
        )
    }

    if (showAccountSheet) {
        AccountEditorSheet(
            existing = editingAccount,
            currencyCode = currencyCode,
            onDismiss = { showAccountSheet = false },
            onSave = { onSaveAccount(it); showAccountSheet = false },
            onDelete = { onDeleteAccount(it); showAccountSheet = false }
        )
    }

    if (showBudgetSheet) {
        BudgetEditorSheet(
            categories = categories.filter { it.kind == "EXPENSE" },
            currencyCode = currencyCode,
            onDismiss = { showBudgetSheet = false },
            onSave = { onSaveBudget(it); showBudgetSheet = false }
        )
    }

    if (showLoanSheet) {
        LoanEditorSheet(
            existing = editingLoan,
            currencyCode = currencyCode,
            onDismiss = { showLoanSheet = false },
            onSave = { onSaveLoan(it); showLoanSheet = false },
            onDelete = { onDeleteLoan(it); showLoanSheet = false }
        )
    }

    repaymentLoan?.let { loan ->
        LoanRepaymentSheet(
            loan = loan,
            currencyCode = currencyCode,
            onDismiss = { repaymentLoan = null },
            onSave = { amt, date, note ->
                onAddLoanPayment(loan.id, amt, date, note)
                repaymentLoan = null
            }
        )
    }

    if (showInvestSheet) {
        InvestmentEditorSheet(
            existing = editingInvest,
            currencyCode = currencyCode,
            onDismiss = { showInvestSheet = false },
            onSave = { onSaveInvestment(it); showInvestSheet = false },
            onDelete = { onDeleteInvestment(it); showInvestSheet = false }
        )
    }
}
