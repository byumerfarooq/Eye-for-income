package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "local_accounts",
    indices = [Index(value = ["emailNormalized"], unique = true)]
)
data class LocalAccountEntity(
    @PrimaryKey val userId: String,
    val emailNormalized: String,
    val displayName: String,
    val passwordSalt: String,
    val passwordHash: String,
    val createdAtMillis: Long
)

@Entity(tableName = "local_profiles")
data class LocalProfileEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val profileRole: String,
    val languageCode: String,
    val currencyCode: String,
    val monthlyTargetBudget: Double,
    val seededDefaults: Boolean,
    val country: String = "Pakistan",
    val timezone: String = "Asia/Karachi",
    val aiConsent: Boolean = true,
    val entryModesCsv: String = "Manual,Xpend Chat,Xpend Voice",
    val incomeSourcesCsv: String = "",
    val monthlySalaryEstimate: Double = 0.0,
    val monthlyFreelanceEstimate: Double = 0.0,
    val salaryEmployer: String = "",
    val freelancePlatform: String = "",
    val goldValue: Double = 0.0,
    val loanRemaining: Double = 0.0,
    val incomeStreamsJson: String = "[]",
    val assetsJson: String = "[]",
    val onboardingCompleted: Boolean = false,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "local_categories",
    primaryKeys = ["userId", "id"]
)
data class LocalCategoryEntity(
    val id: String,
    val userId: String,
    val name: String,
    val type: String,
    val iconKey: String,
    val colorHex: Long,
    val sortOrder: Long,
    val archived: Boolean,
    val recurring: Boolean,
    val loan: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "local_budgets",
    primaryKeys = ["userId", "id"]
)
data class LocalBudgetEntity(
    val id: String,
    val userId: String,
    val yearMonth: String,
    val categoryId: String,
    val allocatedAmount: Double,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "local_transactions",
    primaryKeys = ["userId", "id"],
    indices = [Index(value = ["userId", "year"]), Index(value = ["userId", "yearMonth"])]
)
data class LocalTransactionEntity(
    val id: String,
    val userId: String,
    val amount: Double,
    val type: String,
    val xpendType: String = "EXPENSE",
    val status: String = "COMPLETED",
    val categoryId: String,
    val categoryName: String = "",
    val subcategory: String = "General",
    val title: String = "",
    val dateMillis: Long,
    val timeLabel: String = "12:00",
    val yearMonth: String,
    val year: Long,
    val accountId: String = "acc-meezan",
    val toAccountId: String? = null,
    val paymentMethod: String,
    val paymentMethodLabel: String = "Wallet",
    val note: String,
    val principalAmount: Double = 0.0,
    val feeAmount: Double = 0.0,
    val recurring: Boolean,
    val loan: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "local_financial_accounts",
    primaryKeys = ["userId", "id"]
)
data class LocalFinancialAccountEntity(
    val id: String,
    val userId: String,
    val name: String,
    val type: String,
    val openingBalance: Double,
    val colorHex: Long,
    val enabled: Boolean,
    val sortOrder: Long
)

@Entity(
    tableName = "local_savings_goals",
    primaryKeys = ["userId", "id"]
)
data class LocalSavingsGoalEntity(
    val id: String,
    val userId: String,
    val name: String,
    val savedAmount: Double,
    val targetAmount: Double,
    val deadline: String,
    val deadlineNote: String = ""
)

@Entity(tableName = "local_kamaiti")
data class LocalKamaitiEntity(
    @PrimaryKey val userId: String,
    val active: Boolean,
    val groupName: String,
    val monthlyContribution: Double,
    val totalPool: Double,
    val monthsPaid: Int,
    val totalMonths: Int,
    val payoutMonth: String,
    val accruedReceivable: Double
)

@Entity(
    tableName = "local_recurring_bills",
    primaryKeys = ["userId", "id"]
)
data class LocalRecurringBillEntity(
    val id: String,
    val userId: String,
    val name: String,
    val amount: Double,
    val dueLabel: String,
    val accountName: String
)

@Dao
interface LocalFinanceDao {
    @Query("SELECT * FROM local_accounts WHERE emailNormalized = :emailNormalized LIMIT 1")
    suspend fun findAccountByEmail(emailNormalized: String): LocalAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: LocalAccountEntity)

    @Query("UPDATE local_accounts SET passwordSalt = :salt, passwordHash = :hash WHERE emailNormalized = :emailNormalized")
    suspend fun updateAccountPassword(emailNormalized: String, salt: String, hash: String): Int

    @Query("SELECT * FROM local_profiles WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<LocalProfileEntity?>

    @Query("SELECT * FROM local_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfileOnce(userId: String): LocalProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: LocalProfileEntity)

    @Query(
        "UPDATE local_profiles SET currencyCode = :currencyCode, monthlyTargetBudget = :monthlyTargetBudget, updatedAtMillis = :updatedAtMillis WHERE userId = :userId"
    )
    suspend fun updateCurrencyAndTarget(
        userId: String,
        currencyCode: String,
        monthlyTargetBudget: Double,
        updatedAtMillis: Long
    )

    @Query(
        "UPDATE local_profiles SET displayName = :displayName, profileRole = :profileRole, languageCode = :languageCode, currencyCode = :currencyCode, monthlyTargetBudget = :monthlyTargetBudget, updatedAtMillis = :updatedAtMillis WHERE userId = :userId"
    )
    suspend fun updateProfileAndSettings(
        userId: String,
        displayName: String,
        profileRole: String,
        languageCode: String,
        currencyCode: String,
        monthlyTargetBudget: Double,
        updatedAtMillis: Long
    )

    @Query("SELECT * FROM local_categories WHERE userId = :userId ORDER BY sortOrder ASC")
    fun observeCategories(userId: String): Flow<List<LocalCategoryEntity>>

    @Query("SELECT * FROM local_categories WHERE userId = :userId")
    suspend fun getCategoriesOnce(userId: String): List<LocalCategoryEntity>

    @Query("SELECT * FROM local_categories WHERE userId = :userId AND id = :categoryId LIMIT 1")
    suspend fun getCategoryById(userId: String, categoryId: String): LocalCategoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(category: LocalCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<LocalCategoryEntity>)

    @Query("UPDATE local_categories SET archived = :archived, updatedAtMillis = :updatedAtMillis WHERE userId = :userId AND id = :categoryId")
    suspend fun setCategoryArchived(userId: String, categoryId: String, archived: Boolean, updatedAtMillis: Long)

    @Query("DELETE FROM local_categories WHERE userId = :userId AND id = :categoryId")
    suspend fun deleteCategory(userId: String, categoryId: String)

    @Query("SELECT * FROM local_budgets WHERE userId = :userId AND yearMonth = :yearMonth")
    fun observeBudgetsForMonth(userId: String, yearMonth: String): Flow<List<LocalBudgetEntity>>

    @Query("SELECT * FROM local_budgets WHERE userId = :userId AND yearMonth = :yearMonth")
    suspend fun getBudgetsForMonthOnce(userId: String, yearMonth: String): List<LocalBudgetEntity>

    @Query("SELECT * FROM local_budgets WHERE userId = :userId")
    suspend fun getAllBudgetsOnce(userId: String): List<LocalBudgetEntity>

    @Query("SELECT * FROM local_budgets WHERE userId = :userId AND id = :budgetId LIMIT 1")
    suspend fun getBudgetById(userId: String, budgetId: String): LocalBudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: LocalBudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudgets(budgets: List<LocalBudgetEntity>)

    @Query("DELETE FROM local_budgets WHERE userId = :userId AND yearMonth = :yearMonth")
    suspend fun deleteBudgetsForMonth(userId: String, yearMonth: String)

    @Query("DELETE FROM local_budgets WHERE userId = :userId")
    suspend fun deleteAllBudgets(userId: String)

    @Query("SELECT * FROM local_transactions WHERE userId = :userId AND year = :year ORDER BY dateMillis DESC, createdAtMillis DESC")
    fun observeTransactionsForYear(userId: String, year: Long): Flow<List<LocalTransactionEntity>>

    @Query("SELECT * FROM local_transactions WHERE userId = :userId ORDER BY dateMillis DESC, createdAtMillis DESC")
    fun observeAllTransactions(userId: String): Flow<List<LocalTransactionEntity>>

    @Query("SELECT * FROM local_transactions WHERE userId = :userId AND yearMonth = :yearMonth")
    suspend fun getTransactionsForMonthOnce(userId: String, yearMonth: String): List<LocalTransactionEntity>

    @Query("SELECT * FROM local_transactions WHERE userId = :userId")
    suspend fun getAllTransactionsOnce(userId: String): List<LocalTransactionEntity>

    @Query("SELECT * FROM local_transactions WHERE userId = :userId AND id = :txId LIMIT 1")
    suspend fun getTransactionById(userId: String, txId: String): LocalTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(tx: LocalTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransactions(txs: List<LocalTransactionEntity>)

    @Query("DELETE FROM local_transactions WHERE userId = :userId AND id = :txId")
    suspend fun deleteTransaction(userId: String, txId: String)

    @Query("DELETE FROM local_transactions WHERE userId = :userId AND yearMonth = :yearMonth")
    suspend fun deleteTransactionsForMonth(userId: String, yearMonth: String): Int

    @Query("DELETE FROM local_transactions WHERE userId = :userId")
    suspend fun deleteAllTransactions(userId: String): Int

    // Financial Accounts
    @Query("SELECT * FROM local_financial_accounts WHERE userId = :userId ORDER BY sortOrder ASC")
    fun observeFinancialAccounts(userId: String): Flow<List<LocalFinancialAccountEntity>>

    @Query("SELECT * FROM local_financial_accounts WHERE userId = :userId ORDER BY sortOrder ASC")
    suspend fun getFinancialAccountsOnce(userId: String): List<LocalFinancialAccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFinancialAccount(account: LocalFinancialAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFinancialAccounts(accounts: List<LocalFinancialAccountEntity>)

    @Query("DELETE FROM local_financial_accounts WHERE userId = :userId")
    suspend fun deleteAllFinancialAccounts(userId: String)

    @Query("DELETE FROM local_financial_accounts WHERE userId = :userId AND id = :accountId")
    suspend fun deleteFinancialAccount(userId: String, accountId: String)

    // Savings Goals
    @Query("SELECT * FROM local_savings_goals WHERE userId = :userId")
    fun observeSavingsGoals(userId: String): Flow<List<LocalSavingsGoalEntity>>

    @Query("SELECT * FROM local_savings_goals WHERE userId = :userId")
    suspend fun getSavingsGoalsOnce(userId: String): List<LocalSavingsGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavingsGoal(goal: LocalSavingsGoalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavingsGoals(goals: List<LocalSavingsGoalEntity>)

    @Query("DELETE FROM local_savings_goals WHERE userId = :userId AND id = :goalId")
    suspend fun deleteSavingsGoal(userId: String, goalId: String)

    @Query("DELETE FROM local_savings_goals WHERE userId = :userId")
    suspend fun deleteAllSavingsGoals(userId: String)

    // Kamaiti
    @Query("SELECT * FROM local_kamaiti WHERE userId = :userId LIMIT 1")
    fun observeKamaiti(userId: String): Flow<LocalKamaitiEntity?>

    @Query("SELECT * FROM local_kamaiti WHERE userId = :userId LIMIT 1")
    suspend fun getKamaitiOnce(userId: String): LocalKamaitiEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKamaiti(kamaiti: LocalKamaitiEntity)

    // Recurring Bills
    @Query("SELECT * FROM local_recurring_bills WHERE userId = :userId")
    fun observeRecurringBills(userId: String): Flow<List<LocalRecurringBillEntity>>

    @Query("SELECT * FROM local_recurring_bills WHERE userId = :userId")
    suspend fun getRecurringBillsOnce(userId: String): List<LocalRecurringBillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecurringBills(bills: List<LocalRecurringBillEntity>)
}

@Database(
    entities = [
        LocalAccountEntity::class,
        LocalProfileEntity::class,
        LocalCategoryEntity::class,
        LocalBudgetEntity::class,
        LocalTransactionEntity::class,
        LocalFinancialAccountEntity::class,
        LocalSavingsGoalEntity::class,
        LocalKamaitiEntity::class,
        LocalRecurringBillEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class LocalFinanceDatabase : RoomDatabase() {
    abstract fun financeDao(): LocalFinanceDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN country TEXT NOT NULL DEFAULT 'Pakistan'")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN timezone TEXT NOT NULL DEFAULT 'Asia/Karachi'")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN aiConsent INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN entryModesCsv TEXT NOT NULL DEFAULT 'Manual,AI Chat,AI Voice'")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN incomeSourcesCsv TEXT NOT NULL DEFAULT 'Salary,Freelancing'")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN monthlySalaryEstimate REAL NOT NULL DEFAULT 185000.0")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN monthlyFreelanceEstimate REAL NOT NULL DEFAULT 65000.0")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN salaryEmployer TEXT NOT NULL DEFAULT 'Systems Limited'")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN freelancePlatform TEXT NOT NULL DEFAULT 'Global Client Retainer'")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN goldValue REAL NOT NULL DEFAULT 195000.0")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN loanRemaining REAL NOT NULL DEFAULT 75000.0")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN onboardingCompleted INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE local_transactions ADD COLUMN xpendType TEXT NOT NULL DEFAULT 'EXPENSE'")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN status TEXT NOT NULL DEFAULT 'COMPLETED'")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN categoryName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN subcategory TEXT NOT NULL DEFAULT 'General'")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN title TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN timeLabel TEXT NOT NULL DEFAULT '12:00'")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN accountId TEXT NOT NULL DEFAULT 'acc-meezan'")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN toAccountId TEXT")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN paymentMethodLabel TEXT NOT NULL DEFAULT 'Wallet'")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN principalAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE local_transactions ADD COLUMN feeAmount REAL NOT NULL DEFAULT 0.0")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `local_financial_accounts` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `openingBalance` REAL NOT NULL,
                        `colorHex` INTEGER NOT NULL,
                        `enabled` INTEGER NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        PRIMARY KEY(`userId`, `id`)
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `local_savings_goals` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `savedAmount` REAL NOT NULL,
                        `targetAmount` REAL NOT NULL,
                        `deadline` TEXT NOT NULL,
                        PRIMARY KEY(`userId`, `id`)
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `local_kamaiti` (
                        `userId` TEXT NOT NULL,
                        `active` INTEGER NOT NULL,
                        `groupName` TEXT NOT NULL,
                        `monthlyContribution` REAL NOT NULL,
                        `totalPool` REAL NOT NULL,
                        `monthsPaid` INTEGER NOT NULL,
                        `totalMonths` INTEGER NOT NULL,
                        `payoutMonth` TEXT NOT NULL,
                        `accruedReceivable` REAL NOT NULL,
                        PRIMARY KEY(`userId`)
                    )"""
                )
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `local_recurring_bills` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `dueLabel` TEXT NOT NULL,
                        `accountName` TEXT NOT NULL,
                        PRIMARY KEY(`userId`, `id`)
                    )"""
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN incomeStreamsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE local_profiles ADD COLUMN assetsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE local_savings_goals ADD COLUMN deadlineNote TEXT NOT NULL DEFAULT ''")
            }
        }

        @Volatile
        private var INSTANCE: LocalFinanceDatabase? = null

        fun getInstance(context: Context): LocalFinanceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalFinanceDatabase::class.java,
                    "eye_for_income_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
