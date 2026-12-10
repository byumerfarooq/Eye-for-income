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
    val categoryId: String,
    val dateMillis: Long,
    val yearMonth: String,
    val year: Long,
    val paymentMethod: String,
    val note: String,
    val recurring: Boolean,
    val loan: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Dao
interface LocalFinanceDao {
    @Query("SELECT * FROM local_accounts WHERE emailNormalized = :emailNormalized LIMIT 1")
    suspend fun findAccountByEmail(emailNormalized: String): LocalAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccount(account: LocalAccountEntity)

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
}

@Database(
    entities = [
        LocalAccountEntity::class,
        LocalProfileEntity::class,
        LocalCategoryEntity::class,
        LocalBudgetEntity::class,
        LocalTransactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LocalFinanceDatabase : RoomDatabase() {
    abstract fun financeDao(): LocalFinanceDao

    companion object {
        @Volatile
        private var INSTANCE: LocalFinanceDatabase? = null

        fun getInstance(context: Context): LocalFinanceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalFinanceDatabase::class.java,
                    "eye_for_income_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
