package com.example.data.local

import com.example.auth.AuthValidator
import com.example.auth.LocalSession
import com.example.data.AccountType
import com.example.data.CurrencyOption
import com.example.data.DateUtils
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinanceDataSource
import com.example.data.FinanceTransaction
import com.example.data.FinancialAccount
import com.example.data.IncomeStreamEntry
import com.example.data.KamaitiGroup
import com.example.data.MonthlyBudget
import com.example.data.PaymentMethod
import com.example.data.RecurringBill
import com.example.data.SavingsGoal
import com.example.data.StarterAccounts
import com.example.data.StarterCategories
import com.example.data.TxStatus
import com.example.data.UserProfile
import com.example.data.WealthAssetItem
import com.example.data.XpendJsonCodec
import com.example.data.XpendTxType
import com.example.data.YearMonthKey
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

    suspend fun resetLocalPassword(email: String, newPassword: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val emailErr = AuthValidator.validateEmail(email)
            if (emailErr != null) return@withContext Result.failure(IllegalArgumentException(emailErr))
            val passErr = AuthValidator.validateNewPassword(newPassword)
            if (passErr != null) return@withContext Result.failure(IllegalArgumentException(passErr))
            val cleanEmail = AuthValidator.normalizeEmail(email)
            val existing = dao.findAccountByEmail(cleanEmail)
                ?: return@withContext Result.failure(IllegalArgumentException("No local account found for $cleanEmail."))
            val hashed = PasswordHasher.hashPassword(newPassword)
            dao.updateAccountPassword(existing.emailNormalized, hashed.saltBase64, hashed.hashBase64)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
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
                        profileRole = prof.profileRole.ifBlank { "Salaried Professional" }.take(40),
                        languageCode = prof.languageCode.ifBlank { "en" },
                        currencyCode = prof.currencyCode.ifBlank { "PKR" },
                        monthlyTargetBudget = prof.monthlyTargetBudget.coerceIn(0.0, 1_000_000_000.0),
                        seededDefaults = true,
                        onboardingCompleted = true,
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
                            xpendType = tx.xpendType.ifBlank { tx.type },
                            status = tx.status.ifBlank { TxStatus.COMPLETED.name },
                            categoryId = tx.categoryId,
                            categoryName = tx.categoryName,
                            subcategory = tx.subcategory.ifBlank { "General" },
                            title = tx.title.ifBlank { tx.note },
                            dateMillis = tx.dateMillis,
                            timeLabel = tx.timeLabel.ifBlank { "12:00" },
                            yearMonth = tx.yearMonth,
                            year = tx.year,
                            accountId = tx.accountId.ifBlank { "acc-meezan" },
                            toAccountId = tx.toAccountId,
                            paymentMethod = tx.paymentMethod,
                            paymentMethodLabel = tx.paymentMethodLabel.ifBlank { tx.paymentMethod },
                            note = tx.note,
                            principalAmount = tx.principalAmount,
                            feeAmount = tx.feeAmount,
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

    override fun observeAllTransactions(userId: String): Flow<List<FinanceTransaction>> =
        dao.observeAllTransactions(userId).map { list -> list.map { it.toModel() } }

    override fun observeFinancialAccounts(userId: String): Flow<List<FinancialAccount>> =
        dao.observeFinancialAccounts(userId).map { list -> list.map { it.toModel() } }

    override fun observeSavingsGoals(userId: String): Flow<List<SavingsGoal>> =
        dao.observeSavingsGoals(userId).map { list -> list.map { it.toModel() } }

    override fun observeKamaiti(userId: String): Flow<KamaitiGroup?> =
        dao.observeKamaiti(userId).map { it?.toModel() }

    override fun observeRecurringBills(userId: String): Flow<List<RecurringBill>> =
        dao.observeRecurringBills(userId).map { list -> list.map { it.toModel() } }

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
                    profileRole = "Salaried Professional",
                    languageCode = "en",
                    currencyCode = "PKR",
                    monthlyTargetBudget = defaultTotal,
                    seededDefaults = true,
                    onboardingCompleted = false,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
        }

        if (dao.getCategoriesOnce(userId).isEmpty()) {
            val currentYm = YearMonthKey.current().formatted()
            val dec26Ym = "2026-12"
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
            val budgetMonths = setOf(currentYm, dec26Ym)
            val budgetEntities = budgetMonths.flatMap { ym ->
                StarterCategories.defaults
                    .filter { it.type == EntryType.EXPENSE && it.defaultBudget > 0.0 }
                    .map { tpl ->
                        LocalBudgetEntity(
                            id = "${ym}_${tpl.id}",
                            userId = userId,
                            yearMonth = ym,
                            categoryId = tpl.id,
                            allocatedAmount = tpl.defaultBudget,
                            createdAtMillis = now,
                            updatedAtMillis = now
                        )
                    }
            }
            dao.upsertCategories(catEntities)
            dao.upsertBudgets(budgetEntities)
            if (existingProfile != null && !existingProfile.seededDefaults) {
                dao.upsertProfile(existingProfile.copy(seededDefaults = true, updatedAtMillis = now))
            }
        }

        if (dao.getFinancialAccountsOnce(userId).isEmpty()) {
            dao.upsertFinancialAccounts(
                StarterAccounts.blankTemplates.map { acc -> acc.toEntity(userId) }
            )
        }
        if (dao.getKamaitiOnce(userId) == null) {
            dao.upsertKamaiti(
                KamaitiGroup(
                    active = false,
                    groupName = "",
                    monthlyContribution = 0.0,
                    totalPool = 0.0,
                    monthsPaid = 0,
                    totalMonths = 10,
                    payoutMonth = "",
                    accruedReceivable = 0.0
                ).toEntity(userId)
            )
        }
    }

    override suspend fun completeOnboarding(
        userId: String,
        fullName: String,
        country: String,
        currencyCode: String,
        timezone: String,
        occupation: String,
        entryModes: List<String>,
        aiConsent: Boolean,
        selectedIncomes: List<String>,
        salaryEmployer: String,
        salaryAmount: Double,
        freelancePlatform: String,
        freelanceAmount: Double,
        accounts: List<FinancialAccount>,
        primaryGoal: SavingsGoal,
        includeKamaiti: Boolean,
        goldValue: Double,
        loanRemaining: Double,
        loadSampleTransactions: Boolean,
        incomeStreams: List<IncomeStreamEntry>,
        wealthAssets: List<WealthAssetItem>,
        monthlyTargetBudget: Double
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            seedInitialDataIfNeeded(userId, fullName)
            val now = System.currentTimeMillis()
            val existing = dao.getProfileOnce(userId)
            val cleanName = fullName.trim().take(50).ifEmpty { existing?.displayName ?: "xpend User" }
            val safeCode = CurrencyOption.fromCode(currencyCode).code

            val effectiveStreams = incomeStreams.ifEmpty {
                buildList {
                    if (selectedIncomes.contains("Salary") || salaryAmount > 0.0) {
                        add(IncomeStreamEntry("Salary", salaryEmployer.trim(), salaryAmount.coerceAtLeast(0.0)))
                    }
                    if (selectedIncomes.contains("Freelancing") || freelanceAmount > 0.0) {
                        add(IncomeStreamEntry("Freelancing", freelancePlatform.trim(), freelanceAmount.coerceAtLeast(0.0)))
                    }
                }
            }
            val totalIncomeEst = effectiveStreams.sumOf { it.monthlyAmount }
            val resolvedBudget = when {
                monthlyTargetBudget > 0.0 -> monthlyTargetBudget
                totalIncomeEst > 0.0 -> (totalIncomeEst * 0.65).coerceAtLeast(1000.0)
                else -> existing?.monthlyTargetBudget?.takeIf { it > 0.0 } ?: 50000.0
            }

            dao.upsertProfile(
                LocalProfileEntity(
                    userId = userId,
                    displayName = cleanName,
                    profileRole = occupation.trim().take(40).ifEmpty { "Salaried Professional" },
                    languageCode = existing?.languageCode ?: "en",
                    currencyCode = safeCode,
                    monthlyTargetBudget = resolvedBudget,
                    seededDefaults = true,
                    country = country.trim().take(40).ifEmpty { "Pakistan" },
                    timezone = timezone.trim().take(40).ifEmpty { "Asia/Karachi" },
                    aiConsent = aiConsent,
                    entryModesCsv = entryModes.joinToString(",").ifEmpty { "Manual" },
                    incomeSourcesCsv = selectedIncomes.joinToString(","),
                    monthlySalaryEstimate = salaryAmount.coerceAtLeast(0.0),
                    monthlyFreelanceEstimate = freelanceAmount.coerceAtLeast(0.0),
                    salaryEmployer = salaryEmployer.trim().take(60),
                    freelancePlatform = freelancePlatform.trim().take(60),
                    goldValue = goldValue.coerceAtLeast(0.0),
                    loanRemaining = loanRemaining.coerceAtLeast(0.0),
                    incomeStreamsJson = XpendJsonCodec.encodeIncomeStreams(effectiveStreams),
                    assetsJson = XpendJsonCodec.encodeWealthAssets(wealthAssets),
                    onboardingCompleted = true,
                    createdAtMillis = existing?.createdAtMillis ?: now,
                    updatedAtMillis = now
                )
            )
            if (accounts.isNotEmpty()) {
                dao.deleteAllFinancialAccounts(userId)
                dao.upsertFinancialAccounts(accounts.map { it.toEntity(userId) })
            }
            dao.deleteAllSavingsGoals(userId)
            if (primaryGoal.name.isNotBlank() || primaryGoal.targetAmount > 0.0) {
                dao.upsertSavingsGoal(primaryGoal.toEntity(userId))
            }

            val existingKamaiti = dao.getKamaitiOnce(userId)?.toModel() ?: KamaitiGroup(active = false)
            dao.upsertKamaiti(existingKamaiti.copy(active = includeKamaiti).toEntity(userId))

            if (loadSampleTransactions) {
                val sample = SampleSeedBuilder.buildSampleTransactions(userId).map { tx ->
                    when {
                        tx.id == "TX-2612-01" && selectedIncomes.contains("Salary") && salaryAmount > 0.0 -> {
                            tx.copy(
                                amount = salaryAmount,
                                title = "${salaryEmployer.ifBlank { "Employer" }} December Salary",
                                note = "${salaryEmployer.ifBlank { "Employer" }} December Salary",
                                accountId = accounts.firstOrNull { it.enabled }?.id ?: tx.accountId
                            )
                        }
                        tx.id == "TX-2612-04" && selectedIncomes.contains("Freelancing") && freelanceAmount > 0.0 -> {
                            tx.copy(
                                amount = freelanceAmount,
                                accountId = accounts.filter { it.enabled }.getOrNull(1)?.id ?: tx.accountId
                            )
                        }
                        else -> tx
                    }
                }
                dao.upsertTransactions(sample)
                if (primaryGoal.name.isBlank() && primaryGoal.targetAmount <= 0.0) {
                    dao.upsertSavingsGoals(StarterAccounts.defaultGoals.map { it.toEntity(userId) })
                }
                dao.upsertRecurringBills(StarterAccounts.defaultBills.map { it.toEntity(userId) })
            } else {
                val currentKey = YearMonthKey.current()
                val currentYm = currentKey.formatted()
                val noonMillis = DateUtils.normalizeToLocalNoon(System.currentTimeMillis())
                val primaryAcc = accounts.firstOrNull { it.enabled }?.id ?: "acc-meezan"
                val incomeTxs = effectiveStreams
                    .filter { it.monthlyAmount > 0.0 }
                    .mapIndexed { idx, stream ->
                        val (catId, catName) = when (stream.type) {
                            "Salary" -> "cat_salary" to "Salary"
                            "Freelancing" -> "cat_freelance" to "Freelancing"
                            "Business" -> "cat_business" to "Business Draw"
                            else -> "cat_other_income" to "Rental & Dividends"
                        }
                        val labelTitle = stream.label.ifBlank { stream.type }
                        LocalTransactionEntity(
                            id = "TX-ONB-INC-${idx + 1}-${UUID.randomUUID().toString().take(6).uppercase()}",
                            userId = userId,
                            amount = stream.monthlyAmount,
                            type = EntryType.INCOME.name,
                            xpendType = XpendTxType.INCOME.name,
                            status = TxStatus.COMPLETED.name,
                            categoryId = catId,
                            categoryName = catName,
                            subcategory = stream.type,
                            title = "$labelTitle (${stream.type})",
                            dateMillis = noonMillis,
                            timeLabel = "09:00",
                            yearMonth = currentYm,
                            year = currentKey.year.toLong(),
                            accountId = primaryAcc,
                            toAccountId = null,
                            paymentMethod = PaymentMethod.BANK.name,
                            paymentMethodLabel = "Bank Transfer",
                            note = "$labelTitle (${stream.type})",
                            principalAmount = 0.0,
                            feeAmount = 0.0,
                            recurring = stream.type == "Salary",
                            loan = false,
                            createdAtMillis = now + idx,
                            updatedAtMillis = now + idx
                        )
                    }
                if (incomeTxs.isNotEmpty()) {
                    dao.upsertTransactions(incomeTxs)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun loadSampleDataset(userId: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            seedInitialDataIfNeeded(userId, "")
            val sample = SampleSeedBuilder.buildSampleTransactions(userId)
            dao.upsertTransactions(sample)
            dao.upsertFinancialAccounts(StarterAccounts.defaults.map { it.toEntity(userId) })
            dao.upsertSavingsGoals(StarterAccounts.defaultGoals.map { it.toEntity(userId) })
            dao.upsertKamaiti(KamaitiGroup(active = true).toEntity(userId))
            val existing = dao.getProfileOnce(userId)
            if (existing != null && !existing.onboardingCompleted) {
                dao.upsertProfile(existing.copy(onboardingCompleted = true, updatedAtMillis = System.currentTimeMillis()))
            }
            Result.success(sample.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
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

    override suspend fun updateWealthAndDebt(
        userId: String,
        goldValue: Double,
        loanRemaining: Double,
        assets: List<WealthAssetItem>?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = dao.getProfileOnce(userId) ?: return@withContext Result.success(Unit)
            dao.upsertProfile(
                existing.copy(
                    goldValue = goldValue.coerceAtLeast(0.0),
                    loanRemaining = loanRemaining.coerceAtLeast(0.0),
                    assetsJson = assets?.let { XpendJsonCodec.encodeWealthAssets(it) } ?: existing.assetsJson,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveFinancialAccount(
        userId: String,
        account: FinancialAccount
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.upsertFinancialAccount(account.toEntity(userId))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteFinancialAccount(
        userId: String,
        accountId: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteFinancialAccount(userId, accountId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveSavingsGoal(
        userId: String,
        goal: SavingsGoal
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.upsertSavingsGoal(goal.toEntity(userId))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteSavingsGoal(userId: String, goalId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.deleteSavingsGoal(userId, goalId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveKamaiti(userId: String, kamaiti: KamaitiGroup): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            dao.upsertKamaiti(kamaiti.toEntity(userId))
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
        xpendType: XpendTxType,
        status: TxStatus,
        categoryId: String,
        categoryName: String,
        subcategory: String,
        title: String,
        dateMillis: Long,
        accountId: String,
        toAccountId: String?,
        paymentMethod: PaymentMethod,
        paymentMethodLabel: String,
        note: String,
        principalAmount: Double,
        feeAmount: Double,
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
            val cleanTitle = title.trim().ifEmpty { cleanNote.ifEmpty { categoryName.ifEmpty { xpendType.label } } }.take(120)
            val now = System.currentTimeMillis()
            val timeStr = SimpleDateFormat("HH:mm", Locale.US).format(Date(now))

            val resolvedCategoryName = categoryName.ifBlank {
                dao.getCategoryById(userId, categoryId)?.name ?: "General"
            }

            val existing = existingId?.let { dao.getTransactionById(userId, it) }
            val docId = existing?.id ?: "TX-${ym.takeLast(2)}${ym.takeLast(2)}-${UUID.randomUUID().toString().take(6).uppercase()}"
            dao.upsertTransaction(
                LocalTransactionEntity(
                    id = docId,
                    userId = userId,
                    amount = amount,
                    type = type.name,
                    xpendType = xpendType.name,
                    status = status.name,
                    categoryId = categoryId,
                    categoryName = resolvedCategoryName,
                    subcategory = subcategory.trim().ifEmpty { "General" }.take(40),
                    title = cleanTitle,
                    dateMillis = normalizedMillis,
                    timeLabel = existing?.timeLabel ?: timeStr,
                    yearMonth = ym,
                    year = yr,
                    accountId = accountId.ifBlank { "acc-meezan" },
                    toAccountId = toAccountId?.takeIf { it.isNotBlank() },
                    paymentMethod = paymentMethod.name,
                    paymentMethodLabel = paymentMethodLabel.ifBlank { paymentMethod.label }.take(32),
                    note = cleanNote.ifEmpty { cleanTitle },
                    principalAmount = principalAmount.coerceAtLeast(0.0),
                    feeAmount = feeAmount.coerceAtLeast(0.0),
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
                    toCreate += prev.copy(
                        id = "tx_${UUID.randomUUID().toString().replace("-", "").take(16)}",
                        dateMillis = DateUtils.shiftDayIntoMonth(prev.dateMillis, targetKey),
                        yearMonth = toYearMonth,
                        year = targetKey.year.toLong(),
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
                            id = "tx_${UUID.randomUUID().toString().replace("-", "").take(16)}",
                            userId = userId,
                            amount = budgetAmt,
                            type = cat.type,
                            xpendType = if (cat.loan) XpendTxType.LOAN_REPAYMENT.name else if (cat.type == EntryType.INCOME.name) XpendTxType.INCOME.name else XpendTxType.EXPENSE.name,
                            status = TxStatus.COMPLETED.name,
                            categoryId = cat.id,
                            categoryName = cat.name,
                            subcategory = if (cat.loan) "Principal" else "Monthly",
                            title = "${cat.name} — $defaultNote",
                            dateMillis = DateUtils.firstDayNoonMillis(targetKey),
                            timeLabel = "09:00",
                            yearMonth = toYearMonth,
                            year = targetKey.year.toLong(),
                            accountId = "acc-meezan",
                            toAccountId = null,
                            paymentMethod = PaymentMethod.BANK.name,
                            paymentMethodLabel = "Bank Transfer",
                            note = defaultNote,
                            principalAmount = if (cat.loan) budgetAmt else 0.0,
                            feeAmount = 0.0,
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
        country = country,
        timezone = timezone,
        aiConsent = aiConsent,
        entryModesCsv = entryModesCsv,
        incomeSourcesCsv = incomeSourcesCsv,
        monthlySalaryEstimate = monthlySalaryEstimate,
        monthlyFreelanceEstimate = monthlyFreelanceEstimate,
        salaryEmployer = salaryEmployer,
        freelancePlatform = freelancePlatform,
        goldValue = goldValue,
        loanRemaining = loanRemaining,
        incomeStreamsJson = incomeStreamsJson,
        assetsJson = assetsJson,
        onboardingCompleted = onboardingCompleted,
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
        xpendType = xpendType,
        status = status,
        categoryId = categoryId,
        categoryName = categoryName,
        subcategory = subcategory,
        title = title,
        dateMillis = dateMillis,
        timeLabel = timeLabel,
        yearMonth = yearMonth,
        year = year,
        accountId = accountId,
        toAccountId = toAccountId,
        paymentMethod = paymentMethod,
        paymentMethodLabel = paymentMethodLabel,
        note = note,
        principalAmount = principalAmount,
        feeAmount = feeAmount,
        recurring = recurring,
        loan = loan,
        createdAt = Timestamp(Date(createdAtMillis)),
        updatedAt = Timestamp(Date(updatedAtMillis))
    )

    private fun LocalFinancialAccountEntity.toModel() = FinancialAccount(
        id = id,
        name = name,
        type = AccountType.fromRaw(type),
        openingBalance = openingBalance,
        colorHex = colorHex,
        enabled = enabled,
        sortOrder = sortOrder
    )

    private fun FinancialAccount.toEntity(userId: String) = LocalFinancialAccountEntity(
        id = id,
        userId = userId,
        name = name,
        type = type.name,
        openingBalance = openingBalance,
        colorHex = colorHex,
        enabled = enabled,
        sortOrder = sortOrder
    )

    private fun LocalSavingsGoalEntity.toModel() = SavingsGoal(
        id = id,
        name = name,
        savedAmount = savedAmount,
        targetAmount = targetAmount,
        deadline = deadline,
        deadlineNote = deadlineNote
    )

    private fun SavingsGoal.toEntity(userId: String) = LocalSavingsGoalEntity(
        id = id,
        userId = userId,
        name = name,
        savedAmount = savedAmount,
        targetAmount = targetAmount,
        deadline = deadline,
        deadlineNote = deadlineNote
    )

    private fun LocalKamaitiEntity.toModel() = KamaitiGroup(
        id = "kamaiti-default",
        active = active,
        groupName = groupName,
        monthlyContribution = monthlyContribution,
        totalPool = totalPool,
        monthsPaid = monthsPaid,
        totalMonths = totalMonths,
        payoutMonth = payoutMonth,
        accruedReceivable = accruedReceivable
    )

    private fun KamaitiGroup.toEntity(userId: String) = LocalKamaitiEntity(
        userId = userId,
        active = active,
        groupName = groupName,
        monthlyContribution = monthlyContribution,
        totalPool = totalPool,
        monthsPaid = monthsPaid,
        totalMonths = totalMonths,
        payoutMonth = payoutMonth,
        accruedReceivable = accruedReceivable
    )

    private fun LocalRecurringBillEntity.toModel() = RecurringBill(
        id = id,
        name = name,
        amount = amount,
        dueLabel = dueLabel,
        accountName = accountName
    )

    private fun RecurringBill.toEntity(userId: String) = LocalRecurringBillEntity(
        id = id,
        userId = userId,
        name = name,
        amount = amount,
        dueLabel = dueLabel,
        accountName = accountName
    )
}
