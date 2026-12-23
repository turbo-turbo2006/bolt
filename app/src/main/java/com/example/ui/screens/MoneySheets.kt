package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MoneyAccountEntity
import com.example.data.MoneyBudgetEntity
import com.example.data.MoneyCategoryEntity
import com.example.data.MoneyInvestmentEntity
import com.example.data.MoneyLoanEntity
import com.example.data.MoneyTransactionEntity
import com.example.domain.Formatters
import com.example.domain.InterestCalculator
import com.example.ui.components.AllCartoonIcons
import com.example.ui.components.BoltWellTextField
import com.example.ui.components.CartoonCategoryBadge
import com.example.ui.components.ColorSwatchPicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEditorSheet(
    existing: MoneyTransactionEntity?,
    currencyCode: String,
    accounts: List<MoneyAccountEntity>,
    categories: List<MoneyCategoryEntity>,
    onDismiss: () -> Unit,
    onSave: (MoneyTransactionEntity) -> Unit,
    onDelete: (MoneyTransactionEntity) -> Unit
) {
    var txType by remember { mutableStateOf(existing?.type ?: "EXPENSE") }
    var amountStr by remember { mutableStateOf(existing?.amount?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "") }
    var accountId by remember { mutableLongStateOf(existing?.accountId ?: accounts.firstOrNull()?.id ?: 0L) }
    var toAccountId by remember { mutableLongStateOf(existing?.toAccountId ?: accounts.getOrNull(1)?.id ?: accounts.firstOrNull()?.id ?: 0L) }
    val matchingCats = remember(categories, txType) { categories.filter { it.kind == txType } }
    var selectedCatId by remember(txType) { mutableLongStateOf(existing?.takeIf { it.type == txType }?.categoryId ?: matchingCats.firstOrNull()?.id ?: -1L) }
    var note by remember { mutableStateOf(existing?.note ?: "") }
    var dateIso by remember { mutableStateOf(existing?.dateIso ?: Formatters.todayIso()) }
    var isRecurring by remember { mutableStateOf(existing?.isRecurring ?: false) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (existing == null) "Add Record" else "Edit Record", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("EXPENSE" to "Expense", "INCOME" to "Income", "TRANSFER" to "Transfer").forEach { (k, lbl) ->
                    FilterChip(selected = txType == k, onClick = { txType = k }, label = { Text(lbl) })
                }
            }
            BoltWellTextField(
                value = amountStr,
                onValueChange = { amountStr = it },
                label = "Amount (${Formatters.symbolFor(currencyCode)})",
                placeholder = "0.00",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Text(if (txType == "TRANSFER") "From Account" else "Account", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(accounts) { acc ->
                    FilterChip(selected = accountId == acc.id, onClick = { accountId = acc.id }, label = { Text(acc.name) })
                }
            }
            if (txType == "TRANSFER") {
                Text("To Account", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(accounts) { acc ->
                        FilterChip(selected = toAccountId == acc.id, onClick = { toAccountId = acc.id }, label = { Text(acc.name) })
                    }
                }
            } else {
                Text(
                    text = if (txType == "INCOME") "Income Source" else "Expense Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(matchingCats) { cat ->
                        val selected = selectedCatId == cat.id
                        Column(
                            modifier = Modifier
                                .width(66.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.dp else 0.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedCatId = cat.id }
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CartoonCategoryBadge(iconKey = cat.iconKey, colorHex = cat.colorHex, size = 42.dp)
                            Spacer(Modifier.height(4.dp))
                            Text(cat.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            BoltWellTextField(value = dateIso, onValueChange = { dateIso = it }, label = "Date (YYYY-MM-DD)", placeholder = Formatters.todayIso())
            BoltWellTextField(value = note, onValueChange = { note = it }, label = "Note (optional)", placeholder = "Merchant, remark or reference")

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Recurring monthly", style = MaterialTheme.typography.titleSmall)
                Switch(checked = isRecurring, onCheckedChange = { isRecurring = it })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (existing != null) {
                    OutlinedButton(onClick = { onDelete(existing) }, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Button(
                    onClick = {
                        val amt = amountStr.toDoubleOrNull() ?: return@Button
                        if (amt <= 0.0 || accountId == 0L) return@Button
                        val cat = matchingCats.firstOrNull { it.id == selectedCatId }
                        onSave(
                            MoneyTransactionEntity(
                                id = existing?.id ?: 0L,
                                type = txType,
                                amount = amt,
                                accountId = accountId,
                                toAccountId = if (txType == "TRANSFER") toAccountId else null,
                                categoryId = cat?.id,
                                categoryLabel = if (txType == "TRANSFER") "Transfer" else (cat?.name ?: txType),
                                iconKey = if (txType == "TRANSFER") "upi" else (cat?.iconKey ?: "sparkle"),
                                colorHex = if (txType == "TRANSFER") "#4B68FF" else (cat?.colorHex ?: "#4B68FF"),
                                dateIso = dateIso.ifBlank { Formatters.todayIso() },
                                timeMinutes = existing?.timeMinutes ?: Formatters.currentMinutesOfDay(),
                                note = note.trim(),
                                isRecurring = isRecurring
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Record")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountEditorSheet(
    existing: MoneyAccountEntity?,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (MoneyAccountEntity) -> Unit,
    onDelete: (MoneyAccountEntity) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var type by remember { mutableStateOf(existing?.accountType ?: "BANK") }
    var initBalanceStr by remember { mutableStateOf(existing?.initialBalance?.let { if (it == 0.0) "" else it.toString() } ?: "") }
    var colorHex by remember { mutableStateOf(existing?.colorHex ?: "#4B68FF") }
    var iconKey by remember { mutableStateOf(existing?.iconKey ?: "bank") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(if (existing == null) "Add Account" else "Edit Account & Initial Amount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            BoltWellTextField(value = name, onValueChange = { name = it }, label = "Account Name", placeholder = "e.g. HDFC Bank, Cash Wallet")
            BoltWellTextField(
                value = initBalanceStr,
                onValueChange = { initBalanceStr = it },
                label = "Initial Amount I Had (${Formatters.symbolFor(currencyCode)})",
                placeholder = "0.00",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("CASH", "BANK", "UPI", "SAVINGS", "CREDIT").forEach { t ->
                    item { FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t) }) }
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AllCartoonIcons.filter { it.key in listOf("cash", "bank", "upi", "wallet", "piggybank", "gold", "briefcase", "shield") }) { opt ->
                    CartoonCategoryBadge(
                        iconKey = opt.key,
                        colorHex = colorHex,
                        size = 42.dp,
                        modifier = Modifier
                            .border(if (iconKey == opt.key) 2.dp else 0.dp, if (iconKey == opt.key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                            .clickable { iconKey = opt.key }
                    )
                }
            }
            ColorSwatchPicker(selectedHex = colorHex, onSelect = { colorHex = it })
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (existing != null) {
                    OutlinedButton(onClick = { onDelete(existing) }, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Button(
                    onClick = {
                        if (name.isBlank()) return@Button
                        onSave(
                            MoneyAccountEntity(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                accountType = type,
                                initialBalance = initBalanceStr.toDoubleOrNull() ?: 0.0,
                                colorHex = colorHex,
                                iconKey = iconKey
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Account")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetEditorSheet(
    categories: List<MoneyCategoryEntity>,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (MoneyBudgetEntity) -> Unit
) {
    var selectedCatId by remember { mutableLongStateOf(-1L) }
    var selectedCatName by remember { mutableStateOf("Overall Monthly Budget") }
    var limitStr by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Set Monthly Budget", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCatId == -1L,
                        onClick = { selectedCatId = -1L; selectedCatName = "Overall Monthly Budget" },
                        label = { Text("Overall") }
                    )
                }
                items(categories) { c ->
                    FilterChip(
                        selected = selectedCatId == c.id,
                        onClick = { selectedCatId = c.id; selectedCatName = c.name },
                        label = { Text(c.name) }
                    )
                }
            }
            BoltWellTextField(
                value = limitStr,
                onValueChange = { limitStr = it },
                label = "Monthly Limit (${Formatters.symbolFor(currencyCode)})",
                placeholder = "10000",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Button(
                onClick = {
                    val lim = limitStr.toDoubleOrNull() ?: return@Button
                    if (lim > 0) onSave(MoneyBudgetEntity(categoryId = selectedCatId, categoryName = selectedCatName, limitAmount = lim))
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Budget")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanEditorSheet(
    existing: MoneyLoanEntity?,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (MoneyLoanEntity) -> Unit,
    onDelete: (MoneyLoanEntity) -> Unit
) {
    var direction by remember { mutableStateOf(existing?.direction ?: "LENT") }
    var person by remember { mutableStateOf(existing?.personName ?: "") }
    var principalStr by remember { mutableStateOf(existing?.principalAmount?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "") }
    var startDate by remember { mutableStateOf(existing?.startDateIso ?: Formatters.todayIso()) }
    var periodValStr by remember { mutableStateOf((existing?.periodValue ?: 12).toString()) }
    var periodUnit by remember { mutableStateOf(existing?.periodUnit ?: "MONTHS") }
    var interestType by remember { mutableStateOf(existing?.interestType ?: "NONE") }
    var rateStr by remember { mutableStateOf(existing?.interestRatePercent?.let { if (it == 0.0) "" else it.toString() } ?: "") }
    var compFreq by remember { mutableStateOf(existing?.compoundingFreq ?: "YEARLY") }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    val principal = principalStr.toDoubleOrNull() ?: 0.0
    val periodVal = periodValStr.toIntOrNull()?.coerceAtLeast(1) ?: 1
    val rate = rateStr.toDoubleOrNull() ?: 0.0
    val dueDateIso = InterestCalculator.computeDueDateIso(startDate, periodVal, periodUnit)
    val yearsPreview = Formatters.daysBetween(startDate, dueDateIso).coerceAtLeast(1L) / 365.0
    val previewInterest = InterestCalculator.calculateInterest(principal, rate, interestType, compFreq, yearsPreview)

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text(if (existing == null) "Add Lending / Borrowing" else "Edit Loan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = direction == "LENT", onClick = { direction = "LENT" }, label = { Text("Lent (I gave)") })
                FilterChip(selected = direction == "BORROWED", onClick = { direction = "BORROWED" }, label = { Text("Borrowed (I took)") })
            }
            BoltWellTextField(value = person, onValueChange = { person = it }, label = "Person / Bank", placeholder = "e.g. Rahul, SBI Education Loan")
            BoltWellTextField(
                value = principalStr,
                onValueChange = { principalStr = it },
                label = "Principal Amount (${Formatters.symbolFor(currencyCode)})",
                placeholder = "5000",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            BoltWellTextField(value = startDate, onValueChange = { startDate = it }, label = "Start Date (YYYY-MM-DD)", placeholder = Formatters.todayIso())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                BoltWellTextField(
                    value = periodValStr,
                    onValueChange = { periodValStr = it },
                    label = "Period",
                    placeholder = "12",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.width(100.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("DAYS" to "Days", "MONTHS" to "Months", "YEARS" to "Years")) { (k, lbl) ->
                        FilterChip(selected = periodUnit == k, onClick = { periodUnit = k }, label = { Text(lbl) })
                    }
                }
            }
            Text("Interest Type", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = interestType == "NONE", onClick = { interestType = "NONE" }, label = { Text("None") })
                FilterChip(selected = interestType == "SIMPLE", onClick = { interestType = "SIMPLE" }, label = { Text("Simple") })
                FilterChip(selected = interestType == "COMPOUND", onClick = { interestType = "COMPOUND" }, label = { Text("Compound") })
            }
            if (interestType != "NONE") {
                BoltWellTextField(
                    value = rateStr,
                    onValueChange = { rateStr = it },
                    label = "Annual Rate of Interest (% p.a.)",
                    placeholder = "12",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                if (interestType == "COMPOUND") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("MONTHLY", "QUARTERLY", "HALF_YEARLY", "YEARLY")) { freq ->
                            FilterChip(selected = compFreq == freq, onClick = { compFreq = freq }, label = { Text(freq.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }) })
                        }
                    }
                }
            }
            if (principal > 0) {
                Text(
                    "Preview: Due $dueDateIso • Interest ${Formatters.formatMoney(previewInterest, currencyCode, false)} • Total ${Formatters.formatMoney(principal + previewInterest, currencyCode, false)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            BoltWellTextField(value = note, onValueChange = { note = it }, label = "Note (optional)", placeholder = "Terms or agreement")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (existing != null) {
                    OutlinedButton(onClick = { onDelete(existing) }, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Button(
                    onClick = {
                        if (person.isBlank() || principal <= 0.0) return@Button
                        onSave(
                            MoneyLoanEntity(
                                id = existing?.id ?: 0L,
                                direction = direction,
                                personName = person.trim(),
                                principalAmount = principal,
                                startDateIso = startDate.ifBlank { Formatters.todayIso() },
                                periodValue = periodVal,
                                periodUnit = periodUnit,
                                dueDateIso = dueDateIso,
                                interestType = interestType,
                                interestRatePercent = if (interestType == "NONE") 0.0 else rate,
                                compoundingFreq = compFreq,
                                settled = existing?.settled ?: false,
                                note = note.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Loan")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanRepaymentSheet(
    loan: MoneyLoanEntity,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (Double, String, String) -> Unit
) {
    var amtStr by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(Formatters.todayIso()) }
    var note by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Log Repayment • ${loan.personName}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            BoltWellTextField(value = amtStr, onValueChange = { amtStr = it }, label = "Amount (${Formatters.symbolFor(currencyCode)})", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            BoltWellTextField(value = dateIso, onValueChange = { dateIso = it }, label = "Date (YYYY-MM-DD)")
            BoltWellTextField(value = note, onValueChange = { note = it }, label = "Note (optional)", placeholder = "UPI / Cash")
            Button(
                onClick = {
                    val amt = amtStr.toDoubleOrNull() ?: return@Button
                    if (amt > 0.0) onSave(amt, dateIso.ifBlank { Formatters.todayIso() }, note.trim())
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Record Payment")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvestmentEditorSheet(
    existing: MoneyInvestmentEntity?,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (MoneyInvestmentEntity) -> Unit,
    onDelete: (MoneyInvestmentEntity) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var assetType by remember { mutableStateOf(existing?.assetType ?: "MUTUAL_FUND") }
    var unitsStr by remember { mutableStateOf((existing?.units ?: 1.0).toString()) }
    var buyStr by remember { mutableStateOf(existing?.buyPrice?.toString() ?: "") }
    var curStr by remember { mutableStateOf(existing?.currentPrice?.toString() ?: "") }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(if (existing == null) "Add Investment" else "Edit Investment", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            BoltWellTextField(value = name, onValueChange = { name = it }, label = "Investment Name", placeholder = "e.g. Nifty 50 Index, Gold ETF, FD")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("MUTUAL_FUND", "STOCK", "FD_RD", "GOLD", "PPF_EPF", "CRYPTO", "OTHER")) { type ->
                    FilterChip(selected = assetType == type, onClick = { assetType = type }, label = { Text(type.replace("_", " ")) })
                }
            }
            BoltWellTextField(value = unitsStr, onValueChange = { unitsStr = it }, label = "Units / Quantity", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            BoltWellTextField(value = buyStr, onValueChange = { buyStr = it }, label = "Avg Buy Price (${Formatters.symbolFor(currencyCode)})", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            BoltWellTextField(value = curStr, onValueChange = { curStr = it }, label = "Current Price (${Formatters.symbolFor(currencyCode)})", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            BoltWellTextField(value = note, onValueChange = { note = it }, label = "Note (optional)")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (existing != null) {
                    OutlinedButton(onClick = { onDelete(existing) }, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
                Button(
                    onClick = {
                        val u = unitsStr.toDoubleOrNull() ?: return@Button
                        val b = buyStr.toDoubleOrNull() ?: return@Button
                        val c = curStr.toDoubleOrNull() ?: b
                        if (name.isBlank() || u <= 0.0) return@Button
                        onSave(
                            MoneyInvestmentEntity(
                                id = existing?.id ?: 0L,
                                name = name.trim(),
                                assetType = assetType,
                                units = u,
                                buyPrice = b,
                                currentPrice = c,
                                buyDateIso = existing?.buyDateIso ?: Formatters.todayIso(),
                                note = note.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Save Investment")
                }
            }
        }
    }
}
