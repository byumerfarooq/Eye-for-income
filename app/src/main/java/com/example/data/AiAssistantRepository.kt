package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

/**
 * Gemini-powered AI Financial Draft & Insight Assistant backed by Firebase AI Logic.
 * - Uses `gemini-4-hydrogen` (ThinkingLevel.LOW) primary + `gemini-3.5-flash-lite` (ThinkingLevel.MINIMAL) failover.
 * - Supports multi-turn conversation history, active currency conversion, and dynamic user categories/accounts.
 * - Never posts transactions automatically: produces a structured [AiParsedTransactionDraft] for user confirmation.
 */
class AiAssistantRepository {

    private val draftSchema = Schema.obj(
        properties = mapOf(
            "assistantReply" to Schema.string(description = "Brief helpful reply to the user"),
            "hasTransaction" to Schema.boolean(description = "True if the user message describes or refines a financial transaction"),
            "txType" to Schema.enumeration(
                values = listOf("EXPENSE", "INCOME", "TRANSFER", "SAVINGS", "INVESTMENT", "LOAN_REPAYMENT"),
                description = "Transaction type"
            ),
            "amount" to Schema.double(description = "Numeric amount in the user's active display currency (0.0 if missing)"),
            "category" to Schema.string(description = "Best matching xpend category name"),
            "subcategory" to Schema.string(description = "Short subcategory label"),
            "title" to Schema.string(description = "Short human-readable merchant or entry description"),
            "accountHint" to Schema.string(description = "Source account name or keyword mentioned by user"),
            "toAccountHint" to Schema.string(description = "Destination account name for TRANSFER or SAVINGS if mentioned"),
            "paymentMethod" to Schema.string(description = "Payment method label e.g. Cash, Wallet, Bank Transfer, Debit Card"),
            "confidence" to Schema.string(description = "Short confidence badge")
        ),
        optionalProperties = listOf("accountHint", "toAccountHint", "paymentMethod", "confidence")
    )

    private val systemPrompt = content {
        text(
            """
            You are the xpend financial copilot for Pakistan-first & global personal finance.
            Understand natural English, Roman Urdu, or voice-dictated financial statements
            (e.g. "Spent 500 on petrol today from Cash", "Received 45000 freelance payment in SadaPay",
            "Moved 15000 from Meezan to SadaPay", "Meri salary 185000 aayi", or follow-up edits like "make it 2000 from Cash").
            Always interpret amounts in the user's active currency specified in the prompt unless another currency is explicitly stated.
            Match categories against the active categories list provided in the prompt.
            If no amount was mentioned at all, set amount to 0.0 and confidence to "Please Verify Amount" instead of guessing.
            If the user asks a general financial or budget question without logging or editing a transaction, set hasTransaction=false and answer clearly in assistantReply.
            """.trimIndent()
        )
    }

    private fun createStructuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = draftSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryStructuredModel by lazy {
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackStructuredModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryStructuredModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary AI model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackStructuredModel) }
    }

    data class AiParseResponse(
        val replyText: String,
        val draft: AiParsedTransactionDraft?
    )

    suspend fun parsePromptWithGemini(
        userPrompt: String,
        accounts: List<FinancialAccount>,
        categories: List<FinanceCategory>,
        currencyCode: String,
        contextSummary: String,
        recentMessages: List<ChatMessageItem> = emptyList(),
        currentDraft: AiParsedTransactionDraft? = null
    ): Result<AiParseResponse> {
        val cleanInput = userPrompt.trim()
        if (cleanInput.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a prompt or speak a phrase."))
        }

        return try {
            val accountNames = accounts.joinToString(", ") { "${it.id}: ${it.name} (${it.type.name})" }
            val categoryNames = categories.map { it.name }.distinct().ifEmpty {
                listOf(
                    "Housing", "Food & Dining", "Transport", "Travel", "Shopping",
                    "Bills & Utilities", "Health", "Salary", "Freelancing",
                    "Own Transfer", "Emergency Fund", "Gold & Funds", "Personal Loan"
                )
            }.joinToString(", ")

            val draftSummary = currentDraft?.let { d ->
                val displayAmt = AuditEngine.convertFromPkr(d.amount, currencyCode)
                "Pending draft currently open: type=${d.type.name}, amount=$displayAmt $currencyCode, category=${d.category}, title=${d.title}, accountId=${d.accountId}"
            } ?: "No draft currently open."

            val fullPrompt = """
                Active currency: $currencyCode
                Active user accounts: [$accountNames]
                Active categories: [$categoryNames]
                Financial snapshot: $contextSummary
                $draftSummary
                User input: "$cleanInput"
            """.trimIndent()

            val chatHistory: List<Content> = recentMessages
                .filter { !it.isError && it.id != "ai_welcome" }
                .takeLast(6)
                .map { msg ->
                    content(role = if (msg.isUser) "user" else "model") {
                        text(msg.text)
                    }
                }

            val jsonString = runWithFallback { model ->
                val chat = model.startChat(history = chatHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(fullPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Gemini returned an empty response."))
            }

            val obj = JSONObject(jsonString)
            val reply = obj.optString("assistantReply", "Draft prepared for your confirmation.")
            val hasTx = obj.optBoolean("hasTransaction", true)

            if (!hasTx) {
                return Result.success(AiParseResponse(replyText = reply, draft = null))
            }

            val txType = XpendTxType.fromRaw(obj.optString("txType", "EXPENSE"))
            val rawAmountInUserCurrency = obj.optDouble("amount", 0.0).coerceAtLeast(0.0)
            val amountPkr = if (currencyCode == "PKR") {
                rawAmountInUserCurrency
            } else {
                AuditEngine.convertToPkr(rawAmountInUserCurrency, currencyCode)
            }
            val defaultCat = when (txType) {
                XpendTxType.INCOME -> "Salary"
                XpendTxType.TRANSFER -> "Own Transfer"
                XpendTxType.SAVINGS -> "Emergency Fund"
                XpendTxType.INVESTMENT -> "Gold & Funds"
                XpendTxType.LOAN_REPAYMENT -> "Personal Loan"
                XpendTxType.EXPENSE -> "Food & Dining"
            }
            val category = obj.optString("category", defaultCat).ifBlank { defaultCat }
            val subcategory = obj.optString("subcategory", "General").ifBlank { "General" }
            val title = obj.optString("title", cleanInput.take(48)).ifBlank { cleanInput.take(48) }
            val accountHint = obj.optString("accountHint", "").trim().lowercase()
            val toAccountHint = obj.optString("toAccountHint", "").trim().lowercase()
            val methodLabel = obj.optString("paymentMethod", "Wallet").ifBlank { "Wallet" }
            val confidence = obj.optString(
                "confidence",
                if (rawAmountInUserCurrency <= 0.0) "Please Verify Amount" else "Gemini Verified Draft"
            )

            val fallbackAcc = accounts.firstOrNull()?.id ?: "acc-meezan"
            val matchedAccount = findAccountByHint(accounts, accountHint)?.id ?: fallbackAcc

            val toAccount = if (txType == XpendTxType.TRANSFER || txType == XpendTxType.SAVINGS) {
                val hintedDest = findAccountByHint(accounts.filter { it.id != matchedAccount }, toAccountHint)?.id
                hintedDest ?: if (txType == XpendTxType.SAVINGS) {
                    accounts.firstOrNull { it.type == AccountType.SAVINGS && it.id != matchedAccount }?.id
                        ?: accounts.firstOrNull { it.id != matchedAccount }?.id
                } else {
                    accounts.firstOrNull { it.id != matchedAccount }?.id
                }
            } else {
                null
            }

            Result.success(
                AiParseResponse(
                    replyText = reply,
                    draft = AiParsedTransactionDraft(
                        type = txType,
                        amount = amountPkr,
                        category = category,
                        subcategory = subcategory,
                        title = title,
                        accountId = matchedAccount,
                        toAccountId = toAccount,
                        paymentMethodLabel = methodLabel,
                        confidenceLabel = confidence,
                        isOfflineFallback = false
                    )
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI parsing timed out after failover", e)
            Result.failure(Exception("AI request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini AI Log failure", e)
            Result.failure(e)
        }
    }

    private fun findAccountByHint(accounts: List<FinancialAccount>, hint: String): FinancialAccount? {
        if (hint.isBlank()) return null
        val direct = accounts.firstOrNull {
            val n = it.name.lowercase()
            n.contains(hint) || hint.contains(n) || it.id.lowercase().contains(hint)
        }
        if (direct != null) return direct
        val hintTokens = hint.split(Regex("\\s+")).filter { it.length >= 3 }
        if (hintTokens.isEmpty()) return null
        return accounts.firstOrNull { acc ->
            val lowerName = acc.name.lowercase()
            hintTokens.any { lowerName.contains(it) } || acc.type.name.lowercase() in hintTokens
        }
    }

    private companion object {
        const val TAG = "XpendAiRepo"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }
}
