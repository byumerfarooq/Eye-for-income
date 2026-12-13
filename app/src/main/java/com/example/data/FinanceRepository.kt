package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FinanceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) : FinanceDataSource {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun categoriesCol(uid: String) = userDoc(uid).collection("categories")
    private fun budgetsCol(uid: String) = userDoc(uid).collection("budgets")
    private fun transactionsCol(uid: String) = userDoc(uid).collection("transactions")

    override fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else {
                        val raw = snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        raw?.copy(
                            onboardingCompleted = raw.onboardingCompleted || (raw.profileRole.isNotBlank() && raw.profileRole != "Pending")
                        )
                    }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    override fun observeCategories(userId: String): Flow<List<FinanceCategory>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid/categories"
        emitAll(
            categoriesCol(uid).snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FinanceCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    override fun observeBudgetsForMonth(userId: String, yearMonth: String): Flow<List<MonthlyBudget>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid/budgets"
        emitAll(
            budgetsCol(uid)
                .whereEqualTo("yearMonth", yearMonth)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MonthlyBudget::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    private val localAccountsFlow = kotlinx.coroutines.flow.MutableStateFlow(StarterAccounts.defaults)
    private val localGoalsFlow = kotlinx.coroutines.flow.MutableStateFlow(StarterAccounts.defaultGoals)
    private val localKamaitiFlow = kotlinx.coroutines.flow.MutableStateFlow<KamaitiGroup?>(KamaitiGroup())
    private val localBillsFlow = kotlinx.coroutines.flow.MutableStateFlow(StarterAccounts.defaultBills)

    override fun observeTransactionsForYear(userId: String, year: Int): Flow<List<FinanceTransaction>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid/transactions"
        emitAll(
            transactionsCol(uid)
                .whereEqualTo("year", year.toLong())
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FinanceTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<FinanceTransaction> { it.dateMillis }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    override fun observeAllTransactions(userId: String): Flow<List<FinanceTransaction>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid/transactions"
        emitAll(
            transactionsCol(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FinanceTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareByDescending<FinanceTransaction> { it.dateMillis }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    override fun observeFinancialAccounts(userId: String): Flow<List<FinancialAccount>> = localAccountsFlow

    override fun observeSavingsGoals(userId: String): Flow<List<SavingsGoal>> = localGoalsFlow

    override fun observeKamaiti(userId: String): Flow<KamaitiGroup?> = localKamaitiFlow

    override fun observeRecurringBills(userId: String): Flow<List<RecurringBill>> = localBillsFlow

    override suspend fun ensureUserInitialized(userId: String): Result<Unit> {
        var path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed." }
            val profileRef = userDoc(uid)
            path = profileRef.path
            val snapshot = profileRef.get().await()

            val alreadySeeded = snapshot.exists() && (snapshot.getBoolean("seededDefaults") == true)
            if (!snapshot.exists()) {
                val defaultTotal = StarterCategories.defaults
                    .filter { it.type == EntryType.EXPENSE }
                    .sumOf { it.defaultBudget }
                val initialName = auth.currentUser?.displayName?.trim()?.take(50) ?: ""
                profileRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to initialName,
                        "profileRole" to "Pending",
                        "languageCode" to "en",
                        "currencyCode" to "PKR",
                        "monthlyTargetBudget" to defaultTotal,
                        "seededDefaults" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (!alreadySeeded) {
                val existingCats = categoriesCol(uid).limit(1).get().await()
                if (existingCats.isEmpty) {
                    val currentYm = YearMonthKey.current().formatted()
                    val batch = db.batch()
                    StarterCategories.defaults.forEach { tpl ->
                        val catRef = categoriesCol(uid).document(tpl.id)
                        batch.set(
                            catRef,
                            mapOf(
                                "name" to tpl.name,
                                "type" to tpl.type.name,
                                "iconKey" to tpl.iconKey,
                                "colorHex" to tpl.colorHex,
                                "sortOrder" to tpl.sortOrder,
                                "archived" to false,
                                "recurring" to tpl.recurring,
                                "loan" to tpl.loan,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        if (tpl.type == EntryType.EXPENSE && tpl.defaultBudget > 0.0) {
                            val budgetId = "${currentYm}_${tpl.id}"
                            val budgetRef = budgetsCol(uid).document(budgetId)
                            batch.set(
                                budgetRef,
                                mapOf(
                                    "yearMonth" to currentYm,
                                    "categoryId" to tpl.id,
                                    "allocatedAmount" to tpl.defaultBudget,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                    if (snapshot.exists()) {
                        batch.update(
                            profileRef,
                            mapOf(
                                "seededDefaults" to true,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    batch.commit().await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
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
        loadSampleTransactions: Boolean
    ): Result<Unit> {
        updateProfileAndSettings(
            userId = userId,
            displayName = fullName,
            profileRole = occupation,
            languageCode = "en",
            currencyCode = currencyCode,
            monthlyTargetBudget = 99000.0
        )
        localAccountsFlow.value = accounts.ifEmpty { StarterAccounts.defaults }
        localGoalsFlow.value = listOf(primaryGoal) + StarterAccounts.defaultGoals.drop(1)
        localKamaitiFlow.value = KamaitiGroup(active = includeKamaiti)
        if (loadSampleTransactions) {
            loadSampleDataset(userId)
        }
        return Result.success(Unit)
    }

    override suspend fun loadSampleDataset(userId: String): Result<Int> {
        var path = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val sampleTxs = com.example.data.local.SampleSeedBuilder.buildSampleTransactions(uid)
                .filter { it.status == TxStatus.COMPLETED.name }
            sampleTxs.chunked(25).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { tx ->
                    val docRef = transactionsCol(uid).document(tx.id)
                    path = docRef.path
                    batch.set(
                        docRef,
                        mapOf(
                            "amount" to tx.amount.coerceAtLeast(1.0),
                            "type" to tx.type,
                            "categoryId" to tx.categoryId,
                            "dateMillis" to tx.dateMillis,
                            "yearMonth" to tx.yearMonth,
                            "year" to tx.year,
                            "paymentMethod" to tx.paymentMethod,
                            "note" to tx.title.take(160),
                            "recurring" to tx.recurring,
                            "loan" to tx.loan,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            Result.success(sampleTxs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateWealthAndDebt(
        userId: String,
        goldValue: Double,
        loanRemaining: Double
    ): Result<Unit> = Result.success(Unit)

    override suspend fun saveFinancialAccount(
        userId: String,
        account: FinancialAccount
    ): Result<Unit> {
        val current = localAccountsFlow.value.toMutableList()
        val idx = current.indexOfFirst { it.id == account.id }
        if (idx >= 0) current[idx] = account else current.add(account)
        localAccountsFlow.value = current
        return Result.success(Unit)
    }

    override suspend fun saveSavingsGoal(
        userId: String,
        goal: SavingsGoal
    ): Result<Unit> {
        val current = localGoalsFlow.value.toMutableList()
        val idx = current.indexOfFirst { it.id == goal.id }
        if (idx >= 0) current[idx] = goal else current.add(goal)
        localGoalsFlow.value = current
        return Result.success(Unit)
    }

    override suspend fun deleteSavingsGoal(
        userId: String,
        goalId: String
    ): Result<Unit> {
        localGoalsFlow.value = localGoalsFlow.value.filterNot { it.id == goalId }
        return Result.success(Unit)
    }

    override suspend fun saveKamaiti(
        userId: String,
        kamaiti: KamaitiGroup
    ): Result<Unit> {
        localKamaitiFlow.value = kamaiti
        return Result.success(Unit)
    }

    override suspend fun updateCurrencyAndTarget(
        userId: String,
        currencyCode: String,
        monthlyTargetBudget: Double
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeCode = CurrencyOption.fromCode(currencyCode).code
            val safeTarget = monthlyTargetBudget.coerceIn(0.0, 1_000_000_000.0)
            userDoc(uid).update(
                mapOf(
                    "currencyCode" to safeCode,
                    "monthlyTargetBudget" to safeTarget,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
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
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanName = displayName.trim().take(50)
            val cleanRole = profileRole.trim().take(40).ifEmpty { "Personal" }
            val safeLang = if (languageCode in setOf("en", "ur", "ar", "es", "fr", "hi")) languageCode else "en"
            val safeCode = CurrencyOption.fromCode(currencyCode).code
            val safeTarget = monthlyTargetBudget.coerceIn(0.0, 1_000_000_000.0)
            userDoc(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "profileRole" to cleanRole,
                    "languageCode" to safeLang,
                    "currencyCode" to safeCode,
                    "monthlyTargetBudget" to safeTarget,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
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
    ): Result<Unit> {
        var path = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(amount > 0.0 && amount <= 1_000_000_000.0) { "Amount must be greater than 0." }
            require(categoryId.isNotBlank() && categoryId.length <= 128) { "Valid category required." }

            val normalizedMillis = DateUtils.normalizeToLocalNoon(dateMillis)
            val ym = YearMonthKey.fromMillis(normalizedMillis).formatted()
            val yr = DateUtils.yearFromMillis(normalizedMillis).toLong()
            val cleanNote = (title.ifBlank { note }).trim().take(160)

            if (existingId.isNullOrBlank()) {
                val docId = "tx_${UUID.randomUUID().toString().replace("-", "").take(20)}"
                val docRef = transactionsCol(uid).document(docId)
                path = docRef.path
                docRef.set(
                    mapOf(
                        "amount" to amount,
                        "type" to type.name,
                        "categoryId" to categoryId,
                        "dateMillis" to normalizedMillis,
                        "yearMonth" to ym,
                        "year" to yr,
                        "paymentMethod" to paymentMethod.name,
                        "note" to cleanNote,
                        "recurring" to recurring,
                        "loan" to loan,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val docRef = transactionsCol(uid).document(existingId)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "amount" to amount,
                        "type" to type.name,
                        "categoryId" to categoryId,
                        "dateMillis" to normalizedMillis,
                        "yearMonth" to ym,
                        "year" to yr,
                        "paymentMethod" to paymentMethod.name,
                        "note" to cleanNote,
                        "recurring" to recurring,
                        "loan" to loan,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                path
            )
            Result.failure(e)
        }
    }

    override suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit> {
        val path = "users/$userId/transactions/$transactionId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(transactionId.isNotBlank())
            transactionsCol(uid).document(transactionId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun setCategoryBudget(
        userId: String,
        yearMonth: String,
        categoryId: String,
        amount: Double
    ): Result<Unit> {
        val budgetId = "${yearMonth}_${categoryId}"
        val path = "users/$userId/budgets/$budgetId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(yearMonth.matches(Regex("^[0-9]{4}-[0-9]{2}$"))) { "Invalid yearMonth" }
            require(categoryId.isNotBlank())
            val safeAmount = amount.coerceIn(0.0, 1_000_000_000.0)
            val docRef = budgetsCol(uid).document(budgetId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "allocatedAmount" to safeAmount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "yearMonth" to yearMonth,
                        "categoryId" to categoryId,
                        "allocatedAmount" to safeAmount,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun copyPreviousMonthBudgets(
        userId: String,
        fromYearMonth: String,
        toYearMonth: String
    ): Result<Int> {
        val path = "users/$userId/budgets"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val prevSnapshot = budgetsCol(uid).whereEqualTo("yearMonth", fromYearMonth).get().await()
            val prevBudgets = prevSnapshot.toObjects(MonthlyBudget::class.java)
            if (prevBudgets.isEmpty()) {
                return Result.success(0)
            }
            val currentSnapshot = budgetsCol(uid).whereEqualTo("yearMonth", toYearMonth).get().await()
            val existingIds = currentSnapshot.documents.map { it.id }.toSet()

            val batch = db.batch()
            prevBudgets.forEach { prev ->
                val targetId = "${toYearMonth}_${prev.categoryId}"
                val docRef = budgetsCol(uid).document(targetId)
                if (targetId in existingIds) {
                    batch.update(
                        docRef,
                        mapOf(
                            "allocatedAmount" to prev.allocatedAmount,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    batch.set(
                        docRef,
                        mapOf(
                            "yearMonth" to toYearMonth,
                            "categoryId" to prev.categoryId,
                            "allocatedAmount" to prev.allocatedAmount,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(prevBudgets.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun applyRecurringAndLoanEntries(
        userId: String,
        fromYearMonth: String,
        toYearMonth: String
    ): Result<Int> {
        val path = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val targetKey = YearMonthKey.parse(toYearMonth) ?: throw IllegalArgumentException("Invalid yearMonth")

            val categories = categoriesCol(uid).get().await().toObjects(FinanceCategory::class.java)
            val categoriesById = categories.associateBy { it.id }

            val currentTxs = transactionsCol(uid).whereEqualTo("yearMonth", toYearMonth).get().await()
                .toObjects(FinanceTransaction::class.java)
            val existingSignatures = currentTxs.map {
                "${it.categoryId}|${it.type}|${it.note.trim().lowercase()}"
            }.toMutableSet()
            val existingCategoryIds = currentTxs.map { it.categoryId }.toMutableSet()

            val prevTxs = transactionsCol(uid).whereEqualTo("yearMonth", fromYearMonth).get().await()
                .toObjects(FinanceTransaction::class.java)
                .filter { tx ->
                    val cat = categoriesById[tx.categoryId]
                    tx.recurring || tx.loan || (cat != null && (cat.recurring || cat.loan))
                }

            val toCreate = mutableListOf<Map<String, Any>>()
            prevTxs.forEach { prev ->
                val cat = categoriesById[prev.categoryId]
                val isRec = prev.recurring || (cat?.recurring == true)
                val isLn = prev.loan || (cat?.loan == true)
                val sig = "${prev.categoryId}|${prev.type}|${prev.note.trim().lowercase()}"
                if (sig !in existingSignatures) {
                    existingSignatures += sig
                    existingCategoryIds += prev.categoryId
                    val shiftedMillis = DateUtils.shiftDayIntoMonth(prev.dateMillis, targetKey)
                    toCreate += mapOf(
                        "amount" to prev.amount,
                        "type" to prev.type,
                        "categoryId" to prev.categoryId,
                        "dateMillis" to shiftedMillis,
                        "yearMonth" to toYearMonth,
                        "year" to targetKey.year.toLong(),
                        "paymentMethod" to prev.paymentMethod,
                        "note" to prev.note.trim().take(160),
                        "recurring" to isRec,
                        "loan" to isLn,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
            }

            // Also materialize active fixed/loan categories that have an allocated budget this month if not yet deducted
            val targetBudgets = budgetsCol(uid).whereEqualTo("yearMonth", toYearMonth).get().await()
                .toObjects(MonthlyBudget::class.java)
                .associateBy { it.categoryId }

            categories.filter { !it.archived && (it.recurring || it.loan) }.forEach { cat ->
                if (cat.id !in existingCategoryIds) {
                    val budgetAmt = targetBudgets[cat.id]?.allocatedAmount ?: 0.0
                    if (budgetAmt > 0.0) {
                        existingCategoryIds += cat.id
                        val defaultNote = if (cat.loan) "Monthly loan deduction" else "Monthly fixed deduction"
                        toCreate += mapOf(
                            "amount" to budgetAmt,
                            "type" to cat.type,
                            "categoryId" to cat.id,
                            "dateMillis" to DateUtils.firstDayNoonMillis(targetKey),
                            "yearMonth" to toYearMonth,
                            "year" to targetKey.year.toLong(),
                            "paymentMethod" to PaymentMethod.BANK.name,
                            "note" to defaultNote,
                            "recurring" to cat.recurring,
                            "loan" to cat.loan,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    }
                }
            }

            toCreate.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { payload ->
                    val docId = "tx_${UUID.randomUUID().toString().replace("-", "").take(20)}"
                    batch.set(transactionsCol(uid).document(docId), payload)
                }
                batch.commit().await()
            }

            Result.success(toCreate.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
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
    ): Result<Unit> {
        var path = "users/$userId/categories"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val cleanName = name.trim().take(40)
            require(cleanName.isNotEmpty()) { "Category name cannot be empty." }
            val cleanIcon = iconKey.trim().take(32).ifEmpty { "more_horiz" }

            if (existingId.isNullOrBlank()) {
                val docId = "cat_${UUID.randomUUID().toString().replace("-", "").take(16)}"
                val docRef = categoriesCol(uid).document(docId)
                path = docRef.path
                docRef.set(
                    mapOf(
                        "name" to cleanName,
                        "type" to type.name,
                        "iconKey" to cleanIcon,
                        "colorHex" to colorHex,
                        "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                        "archived" to false,
                        "recurring" to recurring,
                        "loan" to loan,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val docRef = categoriesCol(uid).document(existingId)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "type" to type.name,
                        "iconKey" to cleanIcon,
                        "colorHex" to colorHex,
                        "recurring" to recurring,
                        "loan" to loan,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                path
            )
            Result.failure(e)
        }
    }

    override suspend fun setCategoryArchived(userId: String, categoryId: String, archived: Boolean): Result<Unit> {
        val path = "users/$userId/categories/$categoryId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            categoriesCol(uid).document(categoryId).update(
                mapOf(
                    "archived" to archived,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteCategory(userId: String, categoryId: String): Result<Unit> {
        val path = "users/$userId/categories/$categoryId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(categoryId.isNotBlank())
            categoriesCol(uid).document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun resetMonthEntries(
        userId: String,
        yearMonth: String,
        resetBudgets: Boolean
    ): Result<Int> {
        var path = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(yearMonth.matches(Regex("^[0-9]{4}-[0-9]{2}$"))) { "Invalid yearMonth" }

            val txDocs = transactionsCol(uid).whereEqualTo("yearMonth", yearMonth).get().await().documents
            txDocs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }

            if (resetBudgets) {
                path = "users/$userId/budgets"
                val budgetDocs = budgetsCol(uid).whereEqualTo("yearMonth", yearMonth).get().await().documents
                budgetDocs.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
            }

            Result.success(txDocs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun clearAllEntries(
        userId: String,
        clearBudgets: Boolean
    ): Result<Int> {
        var path = "users/$userId/transactions"
        return try {
            val uid = requireUserId()
            check(uid == userId)

            val txDocs = transactionsCol(uid).get().await().documents
            txDocs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { doc -> batch.delete(doc.reference) }
                batch.commit().await()
            }

            if (clearBudgets) {
                path = "users/$userId/budgets"
                val budgetDocs = budgetsCol(uid).get().await().documents
                budgetDocs.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
            }

            Result.success(txDocs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun backupLocalSnapshot(
        snapshot: com.example.data.local.LocalBackupSnapshot
    ): Result<Int> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val profileRef = userDoc(uid)
            path = profileRef.path
            val prof = snapshot.profile
            val existingProfileSnap = profileRef.get().await()
            val profilePayload = mapOf(
                "userId" to uid,
                "displayName" to (prof?.displayName?.trim()?.take(50) ?: auth.currentUser?.displayName?.take(50) ?: ""),
                "profileRole" to (prof?.profileRole?.trim()?.take(40)?.ifEmpty { "Personal" } ?: "Personal"),
                "languageCode" to (prof?.languageCode ?: "en"),
                "currencyCode" to (prof?.currencyCode ?: "USD"),
                "monthlyTargetBudget" to ((prof?.monthlyTargetBudget ?: 2500.0).coerceIn(0.0, 1_000_000_000.0)),
                "seededDefaults" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingProfileSnap.exists()) {
                profileRef.update(profilePayload).await()
            } else {
                profileRef.set(profilePayload + ("createdAt" to FieldValue.serverTimestamp())).await()
            }

            var syncedCount = 0
            val catOps = snapshot.categories.map { cat ->
                val ref = categoriesCol(uid).document(cat.id)
                ref to mapOf(
                    "name" to cat.name.trim().take(40).ifEmpty { "Category" },
                    "type" to cat.type,
                    "iconKey" to cat.iconKey.ifBlank { "more_horiz" },
                    "colorHex" to cat.colorHex,
                    "sortOrder" to cat.sortOrder,
                    "archived" to cat.archived,
                    "recurring" to cat.recurring,
                    "loan" to cat.loan,
                    "createdAt" to (cat.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            catOps.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (ref, data) -> batch.set(ref, data) }
                batch.commit().await()
                syncedCount += chunk.size
            }

            val budgetOps = snapshot.budgets.map { b ->
                val ref = budgetsCol(uid).document(b.id)
                ref to mapOf(
                    "yearMonth" to b.yearMonth,
                    "categoryId" to b.categoryId,
                    "allocatedAmount" to b.allocatedAmount.coerceIn(0.0, 1_000_000_000.0),
                    "createdAt" to (b.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            budgetOps.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (ref, data) -> batch.set(ref, data) }
                batch.commit().await()
                syncedCount += chunk.size
            }

            val txOps = snapshot.transactions.map { tx ->
                val ref = transactionsCol(uid).document(tx.id)
                ref to mapOf(
                    "amount" to tx.amount.coerceIn(0.01, 1_000_000_000.0),
                    "type" to tx.type,
                    "categoryId" to tx.categoryId,
                    "dateMillis" to tx.dateMillis,
                    "yearMonth" to tx.yearMonth,
                    "year" to tx.year,
                    "paymentMethod" to tx.paymentMethod,
                    "note" to tx.note.take(160),
                    "recurring" to tx.recurring,
                    "loan" to tx.loan,
                    "createdAt" to (tx.createdAt ?: FieldValue.serverTimestamp()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            txOps.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (ref, data) -> batch.set(ref, data) }
                batch.commit().await()
                syncedCount += chunk.size
            }

            Result.success(syncedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchCloudSnapshot(): Result<com.example.data.local.LocalBackupSnapshot> {
        var path = "users"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val profSnap = userDoc(uid).get().await()
            val prof = if (profSnap.exists()) {
                profSnap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null

            path = "users/$uid/categories"
            val cats = categoriesCol(uid).get().await()
                .toObjects(FinanceCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            path = "users/$uid/budgets"
            val budgets = budgetsCol(uid).get().await()
                .toObjects(MonthlyBudget::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            path = "users/$uid/transactions"
            val txs = transactionsCol(uid).get().await()
                .toObjects(FinanceTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

            Result.success(
                com.example.data.local.LocalBackupSnapshot(
                    profile = prof,
                    categories = cats,
                    budgets = budgets,
                    transactions = txs
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    private fun handleFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
