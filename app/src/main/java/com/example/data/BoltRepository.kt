package com.example.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.domain.Formatters
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class BoltRepository(private val db: BoltDatabase) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val snapshotAdapter = moshi.adapter(BoltBackupSnapshot::class.java)

    // Timetable
    val timetableSlots: Flow<List<TimetableSlotEntity>> = db.timetableDao().observeAllSlots()
    val slotCompletions: Flow<List<SlotCompletionEntity>> = db.timetableDao().observeCompletions()

    suspend fun upsertSlot(slot: TimetableSlotEntity): Long = db.timetableDao().upsertSlot(slot)
    suspend fun deleteSlot(slot: TimetableSlotEntity) = db.timetableDao().deleteSlot(slot)

    suspend fun copyDaySchedule(sourceDay: Int, targetDay: Int) = withContext(Dispatchers.IO) {
        if (sourceDay == targetDay) return@withContext
        val all = db.timetableDao().getAllSlotsOnce()
        val sourceSlots = all.filter { it.dayOfWeek == sourceDay }
        db.timetableDao().deleteSlotsForDay(targetDay)
        sourceSlots.forEach { slot ->
            db.timetableDao().upsertSlot(slot.copy(id = 0, dayOfWeek = targetDay))
        }
    }

    suspend fun toggleSlotCompletion(slotId: Long, dateIso: String, done: Boolean) {
        if (done) {
            db.timetableDao().markSlotDone(SlotCompletionEntity(slotId, dateIso))
        } else {
            db.timetableDao().unmarkSlotDone(slotId, dateIso)
        }
    }

    // Habitica-style Daily Tasks
    val dailyTasks: Flow<List<DailyTaskEntity>> = db.dailyTaskDao().observeTasks()
    suspend fun upsertTask(task: DailyTaskEntity): Long = db.dailyTaskDao().upsertTask(task)
    suspend fun deleteTask(task: DailyTaskEntity) = db.dailyTaskDao().deleteTask(task)

    suspend fun toggleDailyTaskForDate(task: DailyTaskEntity, dateIso: String) {
        val currentSet = task.completedDatesCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()
        val wasDone = currentSet.contains(dateIso)
        if (wasDone) {
            currentSet.remove(dateIso)
        } else {
            currentSet.add(dateIso)
        }
        // Recalculate streak counting backwards from dateIso (or yesterday if not done today)
        var streak = 0
        var cursor = if (currentSet.contains(dateIso)) dateIso else Formatters.offsetDaysIso(dateIso, -1)
        var guard = 0
        while (currentSet.contains(cursor) && guard < 365) {
            streak++
            cursor = Formatters.offsetDaysIso(cursor, -1)
            guard++
        }
        db.dailyTaskDao().upsertTask(
            task.copy(
                completedDatesCsv = currentSet.sorted().joinToString(","),
                streakCount = streak
            )
        )
    }

    // Calendar
    val calendarEvents: Flow<List<CalendarEventEntity>> = db.calendarDao().observeEvents()
    suspend fun upsertEvent(event: CalendarEventEntity): Long = db.calendarDao().upsertEvent(event)
    suspend fun deleteEvent(event: CalendarEventEntity) = db.calendarDao().deleteEvent(event)

    // Money
    val accounts: Flow<List<MoneyAccountEntity>> = db.moneyDao().observeAccounts()
    val categories: Flow<List<MoneyCategoryEntity>> = db.moneyDao().observeCategories()
    val transactions: Flow<List<MoneyTransactionEntity>> = db.moneyDao().observeTransactions()
    val budgets: Flow<List<MoneyBudgetEntity>> = db.moneyDao().observeBudgets()
    val loans: Flow<List<MoneyLoanEntity>> = db.moneyDao().observeLoans()
    val loanPayments: Flow<List<LoanPaymentEntity>> = db.moneyDao().observeLoanPayments()
    val investments: Flow<List<MoneyInvestmentEntity>> = db.moneyDao().observeInvestments()

    suspend fun upsertAccount(account: MoneyAccountEntity): Long = db.moneyDao().upsertAccount(account)
    suspend fun deleteAccount(account: MoneyAccountEntity) = db.moneyDao().deleteAccount(account)

    suspend fun upsertCategory(category: MoneyCategoryEntity): Long = db.moneyDao().upsertCategory(category)
    suspend fun deleteCategory(category: MoneyCategoryEntity) = db.moneyDao().deleteCategory(category)

    suspend fun upsertTransaction(tx: MoneyTransactionEntity): Long = db.moneyDao().upsertTransaction(tx)
    suspend fun deleteTransaction(tx: MoneyTransactionEntity) = db.moneyDao().deleteTransaction(tx)

    suspend fun upsertBudget(budget: MoneyBudgetEntity): Long = db.moneyDao().upsertBudget(budget)
    suspend fun deleteBudget(budget: MoneyBudgetEntity) = db.moneyDao().deleteBudget(budget)

    suspend fun upsertLoan(loan: MoneyLoanEntity): Long = db.moneyDao().upsertLoan(loan)
    suspend fun deleteLoan(loan: MoneyLoanEntity) = db.moneyDao().deleteLoan(loan)

    suspend fun insertLoanPayment(payment: LoanPaymentEntity): Long = db.moneyDao().insertLoanPayment(payment)
    suspend fun deleteLoanPayment(payment: LoanPaymentEntity) = db.moneyDao().deleteLoanPayment(payment)

    suspend fun upsertInvestment(investment: MoneyInvestmentEntity): Long = db.moneyDao().upsertInvestment(investment)
    suspend fun deleteInvestment(investment: MoneyInvestmentEntity) = db.moneyDao().deleteInvestment(investment)

    // Vault
    val vaultItems: Flow<List<VaultItemEntity>> = db.vaultDao().observeItems()
    suspend fun upsertVaultItem(item: VaultItemEntity): Long = db.vaultDao().upsertItem(item)
    suspend fun deleteVaultItem(item: VaultItemEntity) = db.vaultDao().deleteItem(item)

    // One-shot reads for Alarm BootRescheduler
    suspend fun getAllSlotsOnce(): List<TimetableSlotEntity> = db.timetableDao().getAllSlotsOnce()
    suspend fun getAllEventsOnce(): List<CalendarEventEntity> = db.calendarDao().getAllOnce()
    suspend fun getAllTasksOnce(): List<DailyTaskEntity> = db.dailyTaskDao().getAllOnce()

    // Full JSON Snapshot Export / Import (for Google Drive & local SAF backup)
    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val snapshot = BoltBackupSnapshot(
            version = 1,
            exportedAt = System.currentTimeMillis(),
            timetableSlots = db.timetableDao().getAllSlotsOnce(),
            slotCompletions = db.timetableDao().getAllCompletionsOnce(),
            dailyTasks = db.dailyTaskDao().getAllOnce(),
            calendarEvents = db.calendarDao().getAllOnce(),
            accounts = db.moneyDao().getAccountsOnce(),
            categories = db.moneyDao().getCategoriesOnce(),
            transactions = db.moneyDao().getTransactionsOnce(),
            budgets = db.moneyDao().getBudgetsOnce(),
            loans = db.moneyDao().getLoansOnce(),
            loanPayments = db.moneyDao().getLoanPaymentsOnce(),
            investments = db.moneyDao().getInvestmentsOnce(),
            vaultItems = db.vaultDao().getAllOnce()
        )
        snapshotAdapter.toJson(snapshot)
    }

    suspend fun importBackupJson(json: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val snapshot = snapshotAdapter.fromJson(json)
                ?: throw IllegalArgumentException("Invalid backup format")

            db.timetableDao().clearSlots()
            db.timetableDao().clearCompletions()
            db.dailyTaskDao().clearAll()
            db.calendarDao().clearAll()
            db.moneyDao().clearTransactions()
            db.moneyDao().clearBudgets()
            db.moneyDao().clearLoanPayments()
            db.moneyDao().clearLoans()
            db.moneyDao().clearInvestments()
            db.moneyDao().clearCategories()
            db.moneyDao().clearAccounts()
            db.vaultDao().clearAll()

            if (snapshot.timetableSlots.isNotEmpty()) db.timetableDao().insertAllSlots(snapshot.timetableSlots)
            if (snapshot.slotCompletions.isNotEmpty()) db.timetableDao().insertAllCompletions(snapshot.slotCompletions)
            if (snapshot.dailyTasks.isNotEmpty()) db.dailyTaskDao().insertAll(snapshot.dailyTasks)
            if (snapshot.calendarEvents.isNotEmpty()) db.calendarDao().insertAll(snapshot.calendarEvents)
            if (snapshot.accounts.isNotEmpty()) {
                db.moneyDao().insertAllAccounts(snapshot.accounts)
            } else {
                db.moneyDao().insertAllAccounts(defaultAccounts())
            }
            if (snapshot.categories.isNotEmpty()) {
                db.moneyDao().insertAllCategories(snapshot.categories)
            } else {
                db.moneyDao().insertAllCategories(defaultCategories())
            }
            if (snapshot.transactions.isNotEmpty()) db.moneyDao().insertAllTransactions(snapshot.transactions)
            if (snapshot.budgets.isNotEmpty()) db.moneyDao().insertAllBudgets(snapshot.budgets)
            if (snapshot.loans.isNotEmpty()) db.moneyDao().insertAllLoans(snapshot.loans)
            if (snapshot.loanPayments.isNotEmpty()) db.moneyDao().insertAllLoanPayments(snapshot.loanPayments)
            if (snapshot.investments.isNotEmpty()) db.moneyDao().insertAllInvestments(snapshot.investments)
            if (snapshot.vaultItems.isNotEmpty()) db.vaultDao().insertAll(snapshot.vaultItems)

            snapshot.timetableSlots.size + snapshot.dailyTasks.size +
                snapshot.calendarEvents.size + snapshot.transactions.size +
                snapshot.loans.size + snapshot.investments.size + snapshot.vaultItems.size
        }
    }

    suspend fun shareTransactionsCsv(context: Context, currencyCode: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val txs = db.moneyDao().getTransactionsOnce()
            val accountsMap = db.moneyDao().getAccountsOnce().associateBy { it.id }
            val sb = StringBuilder()
            sb.appendLine("Date,Time,Type,Category/Source,Amount ($currencyCode),Account,To Account,Note")
            txs.forEach { tx ->
                val accName = accountsMap[tx.accountId]?.name.orEmpty().replace(",", " ")
                val toName = tx.toAccountId?.let { accountsMap[it]?.name.orEmpty().replace(",", " ") }.orEmpty()
                val noteSafe = tx.note.replace(",", " ").replace("\n", " ")
                val catSafe = tx.categoryLabel.replace(",", " ")
                sb.appendLine("${tx.dateIso},${Formatters.formatMinutes(tx.timeMinutes)},${tx.type},$catSafe,${tx.amount},$accName,$toName,$noteSafe")
            }
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val csvFile = File(exportsDir, "bolt_money_${Formatters.todayIso()}.csv")
            csvFile.writeText(sb.toString())
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", csvFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Bolt Money Export")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export CSV").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }
}
