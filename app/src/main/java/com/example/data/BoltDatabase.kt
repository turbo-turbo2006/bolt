package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TimetableSlotEntity::class,
        SlotCompletionEntity::class,
        DailyTaskEntity::class,
        CalendarEventEntity::class,
        MoneyAccountEntity::class,
        MoneyCategoryEntity::class,
        MoneyTransactionEntity::class,
        MoneyBudgetEntity::class,
        MoneyLoanEntity::class,
        LoanPaymentEntity::class,
        MoneyInvestmentEntity::class,
        VaultItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BoltDatabase : RoomDatabase() {
    abstract fun timetableDao(): TimetableDao
    abstract fun dailyTaskDao(): DailyTaskDao
    abstract fun calendarDao(): CalendarDao
    abstract fun moneyDao(): MoneyDao
    abstract fun vaultDao(): VaultDao

    companion object {
        @Volatile
        private var INSTANCE: BoltDatabase? = null

        fun getInstance(context: Context): BoltDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BoltDatabase::class.java,
                    "bolt_local.db"
                )
                    .addCallback(SeedCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedCallback(private val context: Context) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val dao = getInstance(context).moneyDao()
                if (dao.getAccountsOnce().isEmpty()) {
                    dao.insertAllAccounts(defaultAccounts())
                }
                if (dao.getCategoriesOnce().isEmpty()) {
                    dao.insertAllCategories(defaultCategories())
                }
            }
        }
    }
}

fun defaultAccounts(): List<MoneyAccountEntity> = listOf(
    MoneyAccountEntity(name = "Cash", accountType = "CASH", initialBalance = 0.0, colorHex = "#10B981", iconKey = "cash"),
    MoneyAccountEntity(name = "Bank Account", accountType = "BANK", initialBalance = 0.0, colorHex = "#4B68FF", iconKey = "bank"),
    MoneyAccountEntity(name = "UPI / Wallet", accountType = "UPI", initialBalance = 0.0, colorHex = "#8B5CF6", iconKey = "upi"),
    MoneyAccountEntity(name = "Savings", accountType = "SAVINGS", initialBalance = 0.0, colorHex = "#F59E0B", iconKey = "piggybank")
)

fun defaultCategories(): List<MoneyCategoryEntity> = listOf(
    // Expense categories (cartoon logos!)
    MoneyCategoryEntity(name = "Food & Dining", kind = "EXPENSE", iconKey = "burger", colorHex = "#F97316", isDefault = true),
    MoneyCategoryEntity(name = "Coffee & Snacks", kind = "EXPENSE", iconKey = "coffee", colorHex = "#A16207", isDefault = true),
    MoneyCategoryEntity(name = "Groceries", kind = "EXPENSE", iconKey = "groceries", colorHex = "#22C55E", isDefault = true),
    MoneyCategoryEntity(name = "Pizza & Treats", kind = "EXPENSE", iconKey = "pizza", colorHex = "#EF4444", isDefault = true),
    MoneyCategoryEntity(name = "Transport", kind = "EXPENSE", iconKey = "bus", colorHex = "#0EA5E9", isDefault = true),
    MoneyCategoryEntity(name = "Cab & Auto", kind = "EXPENSE", iconKey = "car", colorHex = "#EAB308", isDefault = true),
    MoneyCategoryEntity(name = "Fuel", kind = "EXPENSE", iconKey = "fuel", colorHex = "#EA580C", isDefault = true),
    MoneyCategoryEntity(name = "Travel", kind = "EXPENSE", iconKey = "flight", colorHex = "#3B82F6", isDefault = true),
    MoneyCategoryEntity(name = "Rent & Home", kind = "EXPENSE", iconKey = "home", colorHex = "#6366F1", isDefault = true),
    MoneyCategoryEntity(name = "Electricity", kind = "EXPENSE", iconKey = "electricity", colorHex = "#F59E0B", isDefault = true),
    MoneyCategoryEntity(name = "Water Bill", kind = "EXPENSE", iconKey = "water", colorHex = "#06B6D4", isDefault = true),
    MoneyCategoryEntity(name = "Phone & WiFi", kind = "EXPENSE", iconKey = "wifi", colorHex = "#2563EB", isDefault = true),
    MoneyCategoryEntity(name = "Shopping", kind = "EXPENSE", iconKey = "shopping", colorHex = "#EC4899", isDefault = true),
    MoneyCategoryEntity(name = "Clothing", kind = "EXPENSE", iconKey = "shirt", colorHex = "#A855F7", isDefault = true),
    MoneyCategoryEntity(name = "Health", kind = "EXPENSE", iconKey = "heart", colorHex = "#EF4444", isDefault = true),
    MoneyCategoryEntity(name = "Medicine", kind = "EXPENSE", iconKey = "pill", colorHex = "#14B8A6", isDefault = true),
    MoneyCategoryEntity(name = "Education", kind = "EXPENSE", iconKey = "book", colorHex = "#4B68FF", isDefault = true),
    MoneyCategoryEntity(name = "Entertainment", kind = "EXPENSE", iconKey = "movie", colorHex = "#D946EF", isDefault = true),
    MoneyCategoryEntity(name = "Gaming", kind = "EXPENSE", iconKey = "gamepad", colorHex = "#7C3AED", isDefault = true),
    MoneyCategoryEntity(name = "Music", kind = "EXPENSE", iconKey = "music", colorHex = "#10B981", isDefault = true),
    MoneyCategoryEntity(name = "Fitness", kind = "EXPENSE", iconKey = "dumbbell", colorHex = "#0F766E", isDefault = true),
    MoneyCategoryEntity(name = "Personal Care", kind = "EXPENSE", iconKey = "care", colorHex = "#F43F5E", isDefault = true),
    MoneyCategoryEntity(name = "Gifts", kind = "EXPENSE", iconKey = "gift", colorHex = "#EC4899", isDefault = true),
    MoneyCategoryEntity(name = "Pets", kind = "EXPENSE", iconKey = "pet", colorHex = "#D97706", isDefault = true),
    MoneyCategoryEntity(name = "Repairs", kind = "EXPENSE", iconKey = "wrench", colorHex = "#64748B", isDefault = true),
    MoneyCategoryEntity(name = "EMI & Loans", kind = "EXPENSE", iconKey = "receipt", colorHex = "#DC2626", isDefault = true),
    MoneyCategoryEntity(name = "Insurance", kind = "EXPENSE", iconKey = "shield", colorHex = "#0284C7", isDefault = true),
    MoneyCategoryEntity(name = "Tax", kind = "EXPENSE", iconKey = "tax", colorHex = "#475569", isDefault = true),
    MoneyCategoryEntity(name = "Other Expense", kind = "EXPENSE", iconKey = "sparkle", colorHex = "#6366F1", isDefault = true),

    // Income sources (cartoon logos!)
    MoneyCategoryEntity(name = "Salary", kind = "INCOME", iconKey = "briefcase", colorHex = "#10B981", isDefault = true),
    MoneyCategoryEntity(name = "Freelance", kind = "INCOME", iconKey = "laptop", colorHex = "#4B68FF", isDefault = true),
    MoneyCategoryEntity(name = "Pocket Money", kind = "INCOME", iconKey = "wallet", colorHex = "#F59E0B", isDefault = true),
    MoneyCategoryEntity(name = "Business", kind = "INCOME", iconKey = "shop", colorHex = "#0EA5E9", isDefault = true),
    MoneyCategoryEntity(name = "Investments", kind = "INCOME", iconKey = "chart", colorHex = "#00B386", isDefault = true),
    MoneyCategoryEntity(name = "Dividends", kind = "INCOME", iconKey = "coins", colorHex = "#22C55E", isDefault = true),
    MoneyCategoryEntity(name = "Rental Income", kind = "INCOME", iconKey = "key", colorHex = "#8B5CF6", isDefault = true),
    MoneyCategoryEntity(name = "Bonus & Award", kind = "INCOME", iconKey = "trophy", colorHex = "#EAB308", isDefault = true),
    MoneyCategoryEntity(name = "Interest", kind = "INCOME", iconKey = "percent", colorHex = "#14B8A6", isDefault = true),
    MoneyCategoryEntity(name = "Gift Received", kind = "INCOME", iconKey = "gift", colorHex = "#EC4899", isDefault = true),
    MoneyCategoryEntity(name = "Refund & Cashback", kind = "INCOME", iconKey = "refund", colorHex = "#06B6D4", isDefault = true),
    MoneyCategoryEntity(name = "Scholarship", kind = "INCOME", iconKey = "graduation", colorHex = "#3B82F6", isDefault = true),
    MoneyCategoryEntity(name = "Other Income", kind = "INCOME", iconKey = "gold", colorHex = "#D97706", isDefault = true)
)
