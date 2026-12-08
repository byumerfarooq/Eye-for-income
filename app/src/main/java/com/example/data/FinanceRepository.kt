package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Timestamp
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
) {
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

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "User mismatch" }
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeCategories(userId: String): Flow<List<FinanceCategory>> = flow {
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

    fun observeBudgetsForMonth(userId: String, yearMonth: String): Flow<List<MonthlyBudget>> = flow {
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

    fun observeTransactionsForYear(userId: String, year: Int): Flow<List<FinanceTransaction>> = flow {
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

    suspend fun ensureUserInitialized(userId: String): Result<Unit> {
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
                        "profileRole" to "Personal",
                        "languageCode" to "en",
                        "currencyCode" to "USD",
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

    suspend fun updateCurrencyAndTarget(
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

    suspend fun updateProfileAndSettings(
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

    suspend fun saveTransaction(
        userId: String,
        existingId: String?,
        amount: Double,
        type: EntryType,
        categoryId: String,
        dateMillis: Long,
        paymentMethod: PaymentMethod,
        note: String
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
            val cleanNote = note.trim().take(160)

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

    suspend fun deleteTransaction(userId: String, transactionId: String): Result<Unit> {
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

    suspend fun setCategoryBudget(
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

    suspend fun copyPreviousMonthBudgets(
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

    suspend fun saveCategory(
        userId: String,
        existingId: String?,
        name: String,
        type: EntryType,
        iconKey: String,
        colorHex: Long,
        sortOrder: Long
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

    suspend fun setCategoryArchived(userId: String, categoryId: String, archived: Boolean): Result<Unit> {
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

    suspend fun deleteCategory(userId: String, categoryId: String): Result<Unit> {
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

    suspend fun resetMonthEntries(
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

    suspend fun clearAllEntries(
        userId: String,
        clearBudgets: Boolean = false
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
