package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(tableName = "timetable_slots")
data class TimetableSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String = "",
    val dayOfWeek: Int, // 1 = Monday .. 7 = Sunday
    val startMinutes: Int, // 0..1439
    val endMinutes: Int,   // 1..1440
    val category: String = "Class",
    val colorHex: String = "#4B68FF",
    val alarmEnabled: Boolean = false,
    val alarmMode: String = "NOTIFICATION", // ALARM or NOTIFICATION
    val reminderMinutesBefore: Int = 10
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "slot_completions", primaryKeys = ["slotId", "dateIso"])
data class SlotCompletionEntity(
    val slotId: Long,
    val dateIso: String,
    val completedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "daily_tasks")
data class DailyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val difficulty: String = "MEDIUM", // EASY, MEDIUM, HARD
    val colorHex: String = "#4B68FF",
    val activeDaysCsv: String = "1,2,3,4,5,6,7", // repeating weekdays
    val specificDateIso: String? = null, // null = recurring daily
    val completedDatesCsv: String = "", // comma-separated YYYY-MM-DD
    val streakCount: Int = 0,
    val alarmEnabled: Boolean = false,
    val reminderMinutes: Int = 480, // 08:00 default
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String, // YYYY-MM-DD
    val title: String,
    val note: String = "",
    val label: String = "Reminder",
    val colorHex: String = "#4B68FF",
    val timeMinutes: Int? = null,
    val repeatRule: String = "NONE", // NONE, DAILY, WEEKLY, MONTHLY
    val alertEnabled: Boolean = false,
    val alertMode: String = "NOTIFICATION", // ALARM, NOTIFICATION
    val leadMinutes: Int = 15,
    val isMarkerOnly: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "money_accounts")
data class MoneyAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val accountType: String = "CASH", // CASH, BANK, UPI, CREDIT, SAVINGS
    val initialBalance: Double = 0.0,
    val colorHex: String = "#4B68FF",
    val iconKey: String = "wallet",
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "money_categories")
data class MoneyCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: String = "EXPENSE", // EXPENSE or INCOME
    val iconKey: String = "sparkle",
    val colorHex: String = "#4B68FF",
    val isDefault: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "money_transactions")
data class MoneyTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String = "EXPENSE", // EXPENSE, INCOME, TRANSFER
    val amount: Double,
    val accountId: Long,
    val toAccountId: Long? = null,
    val categoryId: Long? = null,
    val categoryLabel: String = "", // Expense category OR Income source label
    val iconKey: String = "sparkle",
    val colorHex: String = "#4B68FF",
    val dateIso: String, // YYYY-MM-DD
    val timeMinutes: Int = 720,
    val note: String = "",
    val isRecurring: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "money_budgets")
data class MoneyBudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val monthKey: String = "DEFAULT", // YYYY-MM or DEFAULT
    val categoryId: Long = -1L, // -1 = Overall monthly budget
    val categoryName: String = "Overall",
    val limitAmount: Double,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "money_loans")
data class MoneyLoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val direction: String = "LENT", // LENT or BORROWED
    val personName: String,
    val principalAmount: Double,
    val startDateIso: String,
    val periodValue: Int = 12,
    val periodUnit: String = "MONTHS", // DAYS, MONTHS, YEARS
    val dueDateIso: String,
    val interestType: String = "NONE", // NONE, SIMPLE, COMPOUND
    val interestRatePercent: Double = 0.0,
    val compoundingFreq: String = "YEARLY", // MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY
    val settled: Boolean = false,
    val reminderEnabled: Boolean = false,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "loan_payments")
data class LoanPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val loanId: Long,
    val amount: Double,
    val dateIso: String,
    val note: String = ""
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "money_investments")
data class MoneyInvestmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val assetType: String = "MUTUAL_FUND", // MUTUAL_FUND, STOCK, FD_RD, GOLD, PPF_EPF, CRYPTO, OTHER
    val units: Double = 1.0,
    val buyPrice: Double,
    val currentPrice: Double,
    val buyDateIso: String,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "vault_items")
data class VaultItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "General",
    val username: String,
    val encryptedPassword: String,
    val iv: String,
    val url: String = "",
    val encryptedNote: String = "",
    val noteIv: String = "",
    val strengthScore: Int = 2, // 0..4
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BoltBackupSnapshot(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val timetableSlots: List<TimetableSlotEntity> = emptyList(),
    val slotCompletions: List<SlotCompletionEntity> = emptyList(),
    val dailyTasks: List<DailyTaskEntity> = emptyList(),
    val calendarEvents: List<CalendarEventEntity> = emptyList(),
    val accounts: List<MoneyAccountEntity> = emptyList(),
    val categories: List<MoneyCategoryEntity> = emptyList(),
    val transactions: List<MoneyTransactionEntity> = emptyList(),
    val budgets: List<MoneyBudgetEntity> = emptyList(),
    val loans: List<MoneyLoanEntity> = emptyList(),
    val loanPayments: List<LoanPaymentEntity> = emptyList(),
    val investments: List<MoneyInvestmentEntity> = emptyList(),
    val vaultItems: List<VaultItemEntity> = emptyList()
)
