package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TimetableDao {
    @Query("SELECT * FROM timetable_slots ORDER BY dayOfWeek ASC, startMinutes ASC")
    fun observeAllSlots(): Flow<List<TimetableSlotEntity>>

    @Query("SELECT * FROM timetable_slots")
    suspend fun getAllSlotsOnce(): List<TimetableSlotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlot(slot: TimetableSlotEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSlots(slots: List<TimetableSlotEntity>)

    @Delete
    suspend fun deleteSlot(slot: TimetableSlotEntity)

    @Query("DELETE FROM timetable_slots WHERE dayOfWeek = :day")
    suspend fun deleteSlotsForDay(day: Int)

    @Query("DELETE FROM timetable_slots")
    suspend fun clearSlots()

    @Query("SELECT * FROM slot_completions")
    fun observeCompletions(): Flow<List<SlotCompletionEntity>>

    @Query("SELECT * FROM slot_completions")
    suspend fun getAllCompletionsOnce(): List<SlotCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markSlotDone(entity: SlotCompletionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCompletions(list: List<SlotCompletionEntity>)

    @Query("DELETE FROM slot_completions WHERE slotId = :slotId AND dateIso = :dateIso")
    suspend fun unmarkSlotDone(slotId: Long, dateIso: String)

    @Query("DELETE FROM slot_completions")
    suspend fun clearCompletions()
}

@Dao
interface DailyTaskDao {
    @Query("SELECT * FROM daily_tasks ORDER BY createdAt DESC")
    fun observeTasks(): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks")
    suspend fun getAllOnce(): List<DailyTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: DailyTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<DailyTaskEntity>)

    @Delete
    suspend fun deleteTask(task: DailyTaskEntity)

    @Query("DELETE FROM daily_tasks")
    suspend fun clearAll()
}

@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendar_events ORDER BY dateIso ASC, COALESCE(timeMinutes, 9999) ASC")
    fun observeEvents(): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events")
    suspend fun getAllOnce(): List<CalendarEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvent(event: CalendarEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<CalendarEventEntity>)

    @Delete
    suspend fun deleteEvent(event: CalendarEventEntity)

    @Query("DELETE FROM calendar_events")
    suspend fun clearAll()
}

@Dao
interface MoneyDao {
    // Accounts
    @Query("SELECT * FROM money_accounts ORDER BY archived ASC, createdAt ASC")
    fun observeAccounts(): Flow<List<MoneyAccountEntity>>

    @Query("SELECT * FROM money_accounts")
    suspend fun getAccountsOnce(): List<MoneyAccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: MoneyAccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAccounts(list: List<MoneyAccountEntity>)

    @Delete
    suspend fun deleteAccount(account: MoneyAccountEntity)

    @Query("DELETE FROM money_accounts")
    suspend fun clearAccounts()

    // Categories & Income Sources
    @Query("SELECT * FROM money_categories ORDER BY kind ASC, name ASC")
    fun observeCategories(): Flow<List<MoneyCategoryEntity>>

    @Query("SELECT * FROM money_categories")
    suspend fun getCategoriesOnce(): List<MoneyCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: MoneyCategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCategories(list: List<MoneyCategoryEntity>)

    @Delete
    suspend fun deleteCategory(category: MoneyCategoryEntity)

    @Query("DELETE FROM money_categories")
    suspend fun clearCategories()

    // Transactions
    @Query("SELECT * FROM money_transactions ORDER BY dateIso DESC, timeMinutes DESC, id DESC")
    fun observeTransactions(): Flow<List<MoneyTransactionEntity>>

    @Query("SELECT * FROM money_transactions")
    suspend fun getTransactionsOnce(): List<MoneyTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(tx: MoneyTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTransactions(list: List<MoneyTransactionEntity>)

    @Delete
    suspend fun deleteTransaction(tx: MoneyTransactionEntity)

    @Query("DELETE FROM money_transactions")
    suspend fun clearTransactions()

    // Budgets
    @Query("SELECT * FROM money_budgets ORDER BY categoryId ASC")
    fun observeBudgets(): Flow<List<MoneyBudgetEntity>>

    @Query("SELECT * FROM money_budgets")
    suspend fun getBudgetsOnce(): List<MoneyBudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: MoneyBudgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBudgets(list: List<MoneyBudgetEntity>)

    @Delete
    suspend fun deleteBudget(budget: MoneyBudgetEntity)

    @Query("DELETE FROM money_budgets")
    suspend fun clearBudgets()

    // Loans & Repayments
    @Query("SELECT * FROM money_loans ORDER BY settled ASC, dueDateIso ASC")
    fun observeLoans(): Flow<List<MoneyLoanEntity>>

    @Query("SELECT * FROM money_loans")
    suspend fun getLoansOnce(): List<MoneyLoanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLoan(loan: MoneyLoanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLoans(list: List<MoneyLoanEntity>)

    @Delete
    suspend fun deleteLoan(loan: MoneyLoanEntity)

    @Query("DELETE FROM money_loans")
    suspend fun clearLoans()

    @Query("SELECT * FROM loan_payments ORDER BY dateIso DESC")
    fun observeLoanPayments(): Flow<List<LoanPaymentEntity>>

    @Query("SELECT * FROM loan_payments")
    suspend fun getLoanPaymentsOnce(): List<LoanPaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLoanPayment(payment: LoanPaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllLoanPayments(list: List<LoanPaymentEntity>)

    @Delete
    suspend fun deleteLoanPayment(payment: LoanPaymentEntity)

    @Query("DELETE FROM loan_payments")
    suspend fun clearLoanPayments()

    // Investments
    @Query("SELECT * FROM money_investments ORDER BY updatedAt DESC")
    fun observeInvestments(): Flow<List<MoneyInvestmentEntity>>

    @Query("SELECT * FROM money_investments")
    suspend fun getInvestmentsOnce(): List<MoneyInvestmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInvestment(investment: MoneyInvestmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllInvestments(list: List<MoneyInvestmentEntity>)

    @Delete
    suspend fun deleteInvestment(investment: MoneyInvestmentEntity)

    @Query("DELETE FROM money_investments")
    suspend fun clearInvestments()
}

@Dao
interface VaultDao {
    @Query("SELECT * FROM vault_items ORDER BY title ASC")
    fun observeItems(): Flow<List<VaultItemEntity>>

    @Query("SELECT * FROM vault_items")
    suspend fun getAllOnce(): List<VaultItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: VaultItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<VaultItemEntity>)

    @Delete
    suspend fun deleteItem(item: VaultItemEntity)

    @Query("DELETE FROM vault_items")
    suspend fun clearAll()
}
