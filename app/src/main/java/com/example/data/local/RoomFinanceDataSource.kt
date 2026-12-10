package com.example.data.local

import com.example.auth.AuthValidator
import com.example.auth.LocalSession
import com.example.data.CurrencyOption
import com.example.data.DateUtils
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinanceDataSource
import com.example.data.FinanceTransaction
import com.example.data.MonthlyBudget
import com.example.data.PaymentMethod
import com.example.data.StarterCategories
import com.example.data.UserProfile
import com.example.data.YearMonthKey
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.UUID

data class LocalBackupSnapshot(
    val profile: UserProfile?,
    val categories: List<FinanceCategory>,
    val budgets: List<MonthlyBudget>,
    val transactions: List<FinanceTransaction>
)

class RoomFinanceDataSource(
    private val dao: LocalFinanceDao
) : FinanceDataSource {

    suspend fun isEmailRegistered(email: String): Boolean = withContext(Dispatchers.IO) {
        val cleanEmail = AuthValidator.normalizeEmail(email)
        if (cleanEmail.isEmpty()) false else dao.findAccountByEmail(cleanEmail) != null
    }

    suspend fun exportLocalSnapshot(userId: String): Result<LocalBackupSnapshot> = withContext(Dispatchers.IO) {
        try {
            val profile = dao.getProfileOnce(userId)?.toModel()
            val categories = dao.getCategoriesOnce(userId).map { it.toModel() }
            val budgets = dao.getAllBudgetsOnce(userId).map { it.toModel() }
            val transactions = dao.getAllTransactionsOnce(userId).map { it.toModel() }
            Result.success(
                LocalBackupSnapshot(
                    profile = profile,
                    categories = categories,
                    budgets = budgets,
                    transactions = transactions
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importBackupToLocal(
        userId: String,
        snapshot: LocalBackupSnapshot
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val now = System.currentTimeMillis()
            snapshot.profile?.let { prof ->
                dao.upsertProfile(
                    LocalProfileEntity(
                        userId = userId,
                        displayName = prof.displayName.take(50),
                        profileRole = prof.profileRole.ifBlank { "Personal" }.take(40),
                        languageCode = prof.languageCode.ifBlank { "en" },
                        currencyCode = prof.currencyCode.ifBlank { "USD" },
                        monthlyTargetBudget = prof.monthlyTargetBudget.coerceIn(0.0, 1_000_000_000.0),
                        seededDefaults = true,
                        createdAtMillis = prof.createdAt?.toDate()?.time ?: now,
                        updatedAtMillis = now
                    )
                )
            }
            if (snapshot.categories.isNotEmpty()) {
                dao.upsertCategories(
                    snapshot.categories.map { cat ->
                        LocalCategoryEntity(
                            id = cat.id,
                            userId = userId,
                            name = cat.name,
                            type = cat.type,
                            iconKey = cat.iconKey,
                            colorHex = cat.colorHex,
                            sortOrder = cat.sortOrder,
                            archived = cat.archived,
                            recurring = cat.recurring,
                            loan = cat.loan,
                            createdAtMillis = cat.createdAt?.toDate()?.time ?: now,
                            updatedAtMillis = now
                        )
                    }
                )
            }
            if (snapshot.budgets.isNotEmpty()) {
                dao.upsertBudgets(
                    snapshot.budgets.map { b ->
                        LocalBudgetEntity(
                            id = b.id,
                            userId = userId,
                            yearMonth = b.yearMonth,
                            categoryId = b.categoryId,
                            allocatedAmount = b.allocatedAmount,
                            createdAtMillis = b.createdAt?.toDate()?.time ?: now,
                            updatedAtMillis = now
                        )
                    }
                )
            }
            if (snapshot.transactions.isNotEmpty()) {
                dao.upsertTransactions(
                    snapshot.transactions.map { tx ->
                        LocalTransactionEntity(
                            id = tx.id,
                            userId = userId,
                            amount = tx.amount,
                            type = tx.type,
                            categoryId = tx.categoryId,
                            dateMillis = tx.dateMillis,
                            yearMonth = tx.yearMonth,
                            year = tx.year,
                            paymentMethod = tx.paymentMethod,
                            note = tx.note,
                            recurring = tx.recurring,
                            loan = tx.loan,
                            createdAtMillis = tx.createdAt?.toDate()?.time ?: now,
                            updatedAtMillis = now
                        )
                    }
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerLocalAccount(
        email: String,
        password: String,
        displayName: String
    ): Result<LocalSession> = withContext(Dispatchers.IO) {
        try {
            val nameErr = AuthValidator.validateDisplayName(displayName)
            if (nameErr != null) {
                return@withContext Result.failure(IllegalArgumentException(nameErr))
            }
            val emailErr = AuthValidator.validateEmail(email)
            if (emailErr != null) {
                return@withContext Result.failure(IllegalArgumentException(emailErr))
            }
            val passwordErr = AuthValidator.validateNewPassword(password)
            if (passwordErr != null) {
                return@withContext Result.failure(IllegalArgumentException(passwordErr))
            }

            val cleanEmail = AuthValidator.normalizeEmail(email)
            val cleanName = displayName.trim().take(50)

            val existing = dao.findAccountByEmail(cleanEmail)
            if (existing != null) {
                return@withContext Result.failure(
                    IllegalStateException("An account with this email already exists. Please sign in instead.")
                )
            }

            val uid = "local_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            val now = System.currentTimeMillis()
            val hashed = PasswordHasher.hashPassword(password)

            dao.insertAccount(
                LocalAccountEntity(
                    userId = uid,
                    emailNormalized = cleanEmail,
                    displayName = cleanName,
                    passwordSalt = hashed.saltBase64,
                    passwordHash = hashed.hashBase64,
                    createdAtMillis = now
                )
            )
            seedInitialDataIfNeeded(uid, cleanName)
            Result.success(LocalSession(userId = uid, email = cleanEmail, displayName = cleanName))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInLocalAccount(
        email: String,
        password: String
    ): Result<LocalSession> = withContext(Dispatchers.IO) {
        try {
            val emailErr = AuthValidator.validateEmail(email)
            if (emailErr != null) {
                return@withContext Result.failure(IllegalArgumentException(emailErr))
            }
            if (password.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Please enter your password."))
            }

            val cleanEmail = AuthValidator.normalizeEmail(email)
            val account = dao.findAccountByEmail(cleanEmail)
                ?: return@withContext Result.failure(IllegalArgumentException("No account found for this email."))

            if (!PasswordHasher.verifyPassword(password, account.passwordSalt, account.passwordHash)) {
                return@withContext Result.failure(IllegalArgumentException("Incorrect email or password."))
            }

            seedInitialDataIfNeeded(account.userId, account.displayName)
            Result.success(
                LocalSession(
                    userId = account.userId,
                    email = account.emailNormalized,
                    displayName = account.displayName
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeUserProfile(userId: String): Flow<UserProfile?> =
        dao.observeProfile(userId).map { it?.toModel() }

    override fun observeCategories(userId: String): Flow<List<FinanceCategory>> =
        dao.observeCategories(userId).map { list -> list.map { it.toModel() } }

    override fun observeBudgetsForMonth(userId: String, yearMonth: String): Flow<List<MonthlyBudget>> =
        dao.observeBudgetsForMonth(userId, yearMonth).map { list -> list.map { it.toModel() } }

    override fun observeTransactionsForYear(userId: String, year: Int): Flow<List<FinanceTransaction>> =
        dao.observeTransactionsForYear(userId, year.toLong()).map { list -> list.map { it.toModel() } }

    override suspend fun ensureUserInitialized(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            seedInitialDataIfNeeded(userId, "")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun seedInitialDataIfNeeded(userId: String, initialDisplayName: String) {
        val now = System.currentTimeMillis()
        val existingProfile = dao.getProfileOnce(userId)
        val defaultTotal = StarterCategories.defaults
            .filter { it.type == EntryType.EXPENSE }
            .sumOf { it.defaultBudget }

        if (existingProfile == null) {
            dao.upsertProfile(
                LocalProfileEntity(
                    userId = userId,
                    displayName = initialDisplayName.take(50),
                    profileRole = "Personal",
                    languageCode = "en",
                    currencyCode = "USD",
                    monthlyTargetBudget = defaultTotal,
                    seededDefaults = true,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        }

        if (existingProfile?.seededDefaults != true && dao.getCategoriesOnce(userId).isEmpty()) {
            val currentYm = YearMonthKey.current().formatted()
            val catEntities = StarterCategories.defaults.map { tpl ->
                LocalCategoryEntity(
                    id = tpl.id,
                    userId = userId,
                    name = tpl.name,
                    type = tpl.type.name,
                    iconKey = tpl.iconKey,
                    colorHex = tpl.colorHex,
                    sortOrder = tpl.sortOrder,
                    archived = false,
                    recurring = tpl.recurring,
                    loan = tpl.loan,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            }
            val budgetEntities = StarterCategories.defaults
                .filter { it.type == EntryType.EXPENSE && it.defaultBudget > 0.0 }
                .map { tpl ->
                    LocalBudgetEntity(
                        id = "${currentYm}_${tpl.id}",
                        userId = userId,
                        yearMonth = currentYm,
                        categoryId = tpl.id,
                        allocatedAmount = tpl.defaultBudget,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                }
            dao.upsertCategories(catEntities)
            dao.upsertBudgets(budgetEntities)
            if (existingProfile != null) {
                dao.upsertProfile(existingProfile.copy(seededDefaults = true, updatedAtMillis = now))
            }
        }
    }

    override suspend fun updateCurrencyAndTarget(
        userId: String,
        currencyCode: String,
        monthlyTargetBudget: Double
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val safeCode = CurrencyOption.fromCode(currencyCode).code
            val safeTarget = monthlyTargetBudget.coerceIn(0.0, 1_000_000_000.0)
            dao.updateCurrencyAndTarget(userId, safeCode, safeTarget, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfileAndSettings(
        userId: String,
        displayName: String,
        profileRole: String,
        languageCode: String,
        currencyCode: String,
        monthlyTargetBudget: Double
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanName = displayName.trim().take(50)
            val cleanRole = profileRole.trim().take(40).ifEmpty { "Personal" }
            val safeLang = if (languageCode in setOf("en", "ur", "ar", "es", "fr", "hi")) languageCode else "en"
            val safeCode = CurrencyOption.fromCode(currencyCode).code
            val safeTarget = monthlyTargetBudget.coerceIn(0.0, 1_000_000_000.0)
            dao.updateProfileAndSettings(
                userId = userId,
                displayName = cleanName,
                profileRole = cleanRole,
                languageCode = safeLang,
                currencyCode = safeCode,
                monthlyTargetBudget = safeTarget,
                updatedAtMillis = System.currentTimeMillis()
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveTransaction(
        userId: String,
        existingId: String?,
        amount: Double,
        type: EntryType,
        categoryId: String,
        dateMillis: Long,
        paymentMethod: PaymentMethod,
        note: String,
        recurring: Boolean,
        loan: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(amount > 0.0 && amount <= 1_000_000_000.0) { "Amount must be greater than 0." }
            require(categoryId.isNotBlank() && categoryId.length <= 128) { "Valid category required." }

            val normalizedMillis = DateUtils.normalizeToLocalNoon(dateMillis)
            val ym = YearMonthKey.fromMillis(normalizedMillis).formatted()
            val yr = DateUtils.yearFromMillis(normalizedMillis).toLong()
            val cleanNote = note.trim().take(160)
            val now = System.currentTimeMillis()

            val existing = existingId?.let { dao.getTransactionById(userId, it) }
            val docId = existing?.id ?: "tx_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            dao.upsertTransaction(
                LocalTransactionEntity(
                    id = docId,
                    userId = userId,
                    amount = amount,
                    type = type.name,
                    categoryId = categoryId,
                    dateMillis = normalizedMillis,
                    yearMonth = ym,
                    year = yr,
                    paymentMethod = paymentMethod.name,
                    note = cleanNote,
                    recurring = recurring,
                    loan = loan,
                    createdAtMillis = existing?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(transactionId.isNotBlank())
            dao.deleteTransaction(userId, transactionId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun setCategoryBudget(
        userId: String,
        yearMonth: String,
        categoryId: String,
        amount: Double
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(yearMonth.matches(Regex("^[0-9]{4}-[0-9]{2}$"))) { "Invalid yearMonth" }
            require(categoryId.isNotBlank())
            val budgetId = "${yearMonth}_${categoryId}"
            val safeAmount = amount.coerceIn(0.0, 1_000_000_000.0)
            val now = System.currentTimeMillis()
            val existing = dao.getBudgetById(userId, budgetId)
            dao.upsertBudget(
                LocalBudgetEntity(
                    id = budgetId,
                    userId = userId,
                    yearMonth = yearMonth,
                    categoryId = categoryId,
                    allocatedAmount = safeAmount,
                    createdAtMillis = existing?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun copyPreviousMonthBudgets(
        userId: String,
        fromYearMonth: String,
        toYearMonth: String
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val prevBudgets = dao.getBudgetsForMonthOnce(userId, fromYearMonth)
            if (prevBudgets.isEmpty()) return@withContext Result.success(0)
            val existingMap = dao.getBudgetsForMonthOnce(userId, toYearMonth).associateBy { it.id }
            val now = System.currentTimeMillis()
            val updated = prevBudgets.map { prev ->
                val targetId = "${toYearMonth}_${prev.categoryId}"
                LocalBudgetEntity(
                    id = targetId,
                    userId = userId,
                    yearMonth = toYearMonth,
                    categoryId = prev.categoryId,
                    allocatedAmount = prev.allocatedAmount,
                    createdAtMillis = existingMap[targetId]?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
            }
            dao.upsertBudgets(updated)
            Result.success(updated.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun applyRecurringAndLoanEntries(
        userId: String,
        fromYearMonth: String,
        toYearMonth: String
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val targetKey = YearMonthKey.parse(toYearMonth) ?: throw IllegalArgumentException("Invalid yearMonth")
            val categories = dao.getCategoriesOnce(userId)
            val categoriesById = categories.associateBy { it.id }
            val now = System.currentTimeMillis()

            val currentTxs = dao.getTransactionsForMonthOnce(userId, toYearMonth)
            val existingSignatures = currentTxs.map {
                "${it.categoryId}|${it.type}|${it.note.trim().lowercase()}"
            }.toMutableSet()
            val existingCategoryIds = currentTxs.map { it.categoryId }.toMutableSet()

            val prevTxs = dao.getTransactionsForMonthOnce(userId, fromYearMonth).filter { tx ->
                val cat = categoriesById[tx.categoryId]
                tx.recurring || tx.loan || (cat != null && (cat.recurring || cat.loan))
            }

            val toCreate = mutableListOf<LocalTransactionEntity>()
            prevTxs.forEach { prev ->
                val cat = categoriesById[prev.categoryId]
                val isRec = prev.recurring || (cat?.recurring == true)
                val isLn = prev.loan || (cat?.loan == true)
                val sig = "${prev.categoryId}|${prev.type}|${prev.note.trim().lowercase()}"
                if (sig !in existingSignatures) {
                    existingSignatures += sig
                    existingCategoryIds += prev.categoryId
                    toCreate += LocalTransactionEntity(
                        id = "tx_${UUID.randomUUID().toString().replace("-", "").take(20)}",
                        userId = userId,
                        amount = prev.amount,
                        type = prev.type,
                        categoryId = prev.categoryId,
                        dateMillis = DateUtils.shiftDayIntoMonth(prev.dateMillis, targetKey),
                        yearMonth = toYearMonth,
                        year = targetKey.year.toLong(),
                        paymentMethod = prev.paymentMethod,
                        note = prev.note.trim().take(160),
                        recurring = isRec,
                        loan = isLn,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                }
            }

            val targetBudgets = dao.getBudgetsForMonthOnce(userId, toYearMonth).associateBy { it.categoryId }
            categories.filter { !it.archived && (it.recurring || it.loan) }.forEach { cat ->
                if (cat.id !in existingCategoryIds) {
                    val budgetAmt = targetBudgets[cat.id]?.allocatedAmount ?: 0.0
                    if (budgetAmt > 0.0) {
                        existingCategoryIds += cat.id
                        val defaultNote = if (cat.loan) "Monthly loan deduction" else "Monthly fixed deduction"
                        toCreate += LocalTransactionEntity(
                            id = "tx_${UUID.randomUUID().toString().replace("-", "").take(20)}",
                            userId = userId,
                            amount = budgetAmt,
                            type = cat.type,
                            categoryId = cat.id,
                            dateMillis = DateUtils.firstDayNoonMillis(targetKey),
                            yearMonth = toYearMonth,
                            year = targetKey.year.toLong(),
                            paymentMethod = PaymentMethod.BANK.name,
                            note = defaultNote,
                            recurring = cat.recurring,
                            loan = cat.loan,
                            createdAtMillis = now,
                            updatedAtMillis = now
                        )
                    }
                }
            }

            if (toCreate.isNotEmpty()) {
                dao.upsertTransactions(toCreate)
            }
            Result.success(toCreate.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveCategory(
        userId: String,
        existingId: String?,
        name: String,
        type: EntryType,
        iconKey: String,
        colorHex: Long,
        sortOrder: Long,
        recurring: Boolean,
        loan: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanName = name.trim().take(40)
            require(cleanName.isNotEmpty()) { "Category name cannot be empty." }
            val cleanIcon = iconKey.trim().take(32).ifEmpty { "more_horiz" }
            val now = System.currentTimeMillis()
            val existing = existingId?.let { dao.getCategoryById(userId, it) }
            val docId = existing?.id ?: "cat_${UUID.randomUUID().toString().replace("-", "").take(16)}"

            dao.upsertCategory(
                LocalCategoryEntity(
                    id = docId,
                    userId = userId,
                    name = cleanName,
                    type = type.name,
                    iconKey = cleanIcon,
                    colorHex = colorHex,
                    sortOrder = existing?.sortOrder ?: sortOrder.coerceIn(0L, 10000L),
                    archived = existing?.archived ?: false,
                    recurring = recurring,
                    loan = loan,
                    createdAtMillis = existing?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun setCategoryArchived(userId: String, categoryId: String, archived: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.setCategoryArchived(userId, categoryId, archived, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteCategory(userId: String, categoryId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            require(categoryId.isNotBlank())
            dao.deleteCategory(userId, categoryId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetMonthEntries(
        userId: String,
        yearMonth: String,
        resetBudgets: Boolean
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val deleted = dao.deleteTransactionsForMonth(userId, yearMonth)
            if (resetBudgets) {
                dao.deleteBudgetsForMonth(userId, yearMonth)
            }
            Result.success(deleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearAllEntries(
        userId: String,
        clearBudgets: Boolean
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val deleted = dao.deleteAllTransactions(userId)
            if (clearBudgets) {
                dao.deleteAllBudgets(userId)
            }
            Result.success(deleted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun LocalProfileEntity.toModel() = UserProfile(
        id = userId,
        userId = userId,
        displayName = displayName,
        profileRole = profileRole,
        languageCode = languageCode,
        currencyCode = currencyCode,
        monthlyTargetBudget = monthlyTargetBudget,
        seededDefaults = seededDefaults,
        createdAt = Timestamp(Date(createdAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    private fun LocalCategoryEntity.toModel() = FinanceCategory(
        id = id,
        name = name,
        type = type,
        iconKey = iconKey,
        colorHex = colorHex,
        sortOrder = sortOrder,
        archived = archived,
        recurring = recurring,
        loan = loan,
        createdAt = Timestamp(Date(createdAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    private fun LocalBudgetEntity.toModel() = MonthlyBudget(
        id = id,
        yearMonth = yearMonth,
        categoryId = categoryId,
        allocatedAmount = allocatedAmount,
        createdAt = Timestamp(Date(createdAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    private fun LocalTransactionEntity.toModel() = FinanceTransaction(
        id = id,
        amount = amount,
        type = type,
        categoryId = categoryId,
        dateMillis = dateMillis,
        yearMonth = yearMonth,
        year = year,
        paymentMethod = paymentMethod,
        note = note,
        recurring = recurring,
        loan = loan,
        createdAt = Timestamp(Date(createdAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )
}
