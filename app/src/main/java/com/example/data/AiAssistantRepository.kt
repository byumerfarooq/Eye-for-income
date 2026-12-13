package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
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
 * - Never posts transactions automatically: produces a structured [AiParsedTransactionDraft] for user confirmation.
 */
class AiAssistantRepository {

    private val draftSchema = Schema.obj(
        properties = mapOf(
            "assistantReply" to Schema.string(description = "Brief friendly response to the user"),
            "hasTransaction" to Schema.boolean(description = "True if the user message describes a financial transaction"),
            "txType" to Schema.enumeration(
                values = listOf("EXPENSE", "INCOME", "TRANSFER", "SAVINGS", "INVESTMENT", "LOAN_REPAYMENT"),
                description = "Transaction type"
            ),
            "amount" to Schema.double(description = "Positive numeric amount in PKR"),
            "category" to Schema.string(description = "Matching xpend category name"),
            "subcategory" to Schema.string(description = "Short subcategory label"),
            "title" to Schema.string(description = "Short human-readable merchant or entry description"),
            "accountHint" to Schema.string(description = "Mentioned account keyword e.g. Meezan, SadaPay, Cash, Savings"),
            "paymentMethod" to Schema.string(description = "Payment method label e.g. Cash, Wallet, Bank Transfer, Debit Card"),
            "confidence" to Schema.string(description = "Short confidence badge")
        ),
        optionalProperties = listOf("accountHint", "paymentMethod", "confidence")
    )

    private val systemPrompt = content {
        text(
            """
            You are the xpend financial copilot for Pakistan-first & global personal finance.
            Your job is to understand natural English or Roman Urdu financial statements
            (e.g. "I spent Rs 500 on petrol today from Cash", "Received 45000 freelance payment in SadaPay",
            "Moved 15000 from Meezan to SadaPay", "Meri salary 185000 aayi") and prepare a structured JSON draft.
            Match categories from: Housing, Food & Dining, Transport, Travel, Shopping, Bills & Utilities, Health,
            Salary, Freelancing, Business Draw, Rental & Dividends, Own Transfer, Emergency Fund, Gold & Funds, Personal Loan.
            Never fabricate numbers if an amount is missing (use a sensible placeholder and say Please Verify in confidence).
            If the user asks a general budgeting question without logging a transaction, set hasTransaction=false and answer concisely in assistantReply.
            """.trimIndent()
        )
    }

    private fun createStructuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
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
        contextSummary: String
    ): Result<AiParseResponse> {
        val cleanInput = userPrompt.trim()
        if (cleanInput.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a prompt or speak a phrase."))
        }

        return try {
            val accountNames = accounts.joinToString(", ") { "${it.id}: ${it.name} (${it.type.name})" }
            val fullPrompt = """
                Active user accounts: [$accountNames]
                Financial snapshot: $contextSummary
                User input: "$cleanInput"
            """.trimIndent()

            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(fullPrompt).collect { chunk ->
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
            val amount = obj.optDouble("amount", 0.0).coerceAtLeast(1.0)
            val category = obj.optString("category", "Food & Dining").ifBlank { "Food & Dining" }
            val subcategory = obj.optString("subcategory", "General").ifBlank { "General" }
            val title = obj.optString("title", cleanInput.take(48)).ifBlank { cleanInput.take(48) }
            val accountHint = obj.optString("accountHint", "").lowercase()
            val methodLabel = obj.optString("paymentMethod", "Wallet").ifBlank { "Wallet" }
            val confidence = obj.optString("confidence", "Gemini Verified Draft")

            val fallbackAcc = accounts.firstOrNull()?.id ?: "acc-meezan"
            val matchedAccount = accounts.firstOrNull {
                val n = it.name.lowercase()
                accountHint.isNotBlank() && (n.contains(accountHint) || it.id.lowercase().contains(accountHint))
            }?.id ?: fallbackAcc

            val toAccount = if (txType == XpendTxType.TRANSFER || txType == XpendTxType.SAVINGS) {
                if (txType == XpendTxType.SAVINGS) {
                    accounts.firstOrNull { it.type == AccountType.SAVINGS }?.id
                } else {
                    accounts.firstOrNull { it.id != matchedAccount }?.id
                }
            } else null

            Result.success(
                AiParseResponse(
                    replyText = reply,
                    draft = AiParsedTransactionDraft(
                        type = txType,
                        amount = amount,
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
