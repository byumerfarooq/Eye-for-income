package com.example.data

import android.util.Log
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.TimeoutCancellationException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class UiErrorInfo(
    val title: String,
    val userMessage: String,
    val recoveryHint: String? = null,
    val isAppCheckIssue: Boolean = false,
    val isRetryable: Boolean = true
)

object XpendErrorMapper {
    private const val TAG = "XpendErrorMapper"

    fun mapAiError(error: Throwable): UiErrorInfo {
        runCatching { Log.w(TAG, "Mapping AI error: ${error.javaClass.simpleName}: ${error.message}", error) }
        val root = unwrapRoot(error)
        val raw = buildChainMessage(error).lowercase()

        return when {
            "app check" in raw || "attestation" in raw || "firebaseappcheck" in raw ||
                ("403" in raw && ("token" in raw || "permission" in raw || "forbidden" in raw)) -> {
                UiErrorInfo(
                    title = "Cloud AI Verification Unavailable",
                    userMessage = "Cloud AI attestation isn't active on this build right now. Your ledger is safe — use Parse Offline to draft this entry immediately.",
                    recoveryHint = "Tap \"Parse Offline\" below to extract amount & category locally, or retry once connected.",
                    isAppCheckIssue = true,
                    isRetryable = true
                )
            }
            root is QuotaExceededException || "quota" in raw || "rate limit" in raw ||
                "resource_exhausted" in raw || "429" in raw || "too many requests" in raw -> {
                UiErrorInfo(
                    title = "Cloud AI Busy",
                    userMessage = "Cloud AI hit a temporary capacity limit. Retry in a few seconds or draft it offline right away.",
                    recoveryHint = "Use \"Parse Offline\" for instant local drafting.",
                    isRetryable = true
                )
            }
            root is RequestTimeoutException || root is TimeoutCancellationException ||
                root is SocketTimeoutException || "timed out" in raw || "timeout" in raw ||
                "deadline exceeded" in raw -> {
                UiErrorInfo(
                    title = "Request Timed Out",
                    userMessage = "Cloud AI took too long to respond. Check your internet connection or parse the entry offline.",
                    recoveryHint = "Tap \"Retry Cloud\" or \"Parse Offline\".",
                    isRetryable = true
                )
            }
            root is UnknownHostException || root is ConnectException ||
                "unable to resolve host" in raw || "failed to connect" in raw ||
                "network" in raw && "unavailable" in raw -> {
                UiErrorInfo(
                    title = "No Internet Connection",
                    userMessage = "You appear to be offline. Connect to Wi-Fi or mobile data for Cloud AI, or parse locally right now.",
                    recoveryHint = "Offline Quick Parse works without internet.",
                    isRetryable = true
                )
            }
            root is ServerException || "503" in raw || "504" in raw || "overloaded" in raw || "unavailable" in raw -> {
                UiErrorInfo(
                    title = "Cloud Service Temporarily Unavailable",
                    userMessage = "The AI service is experiencing brief downtime. Retry shortly or draft this entry offline.",
                    recoveryHint = "Your prompt was kept so you can retry or parse offline in one tap.",
                    isRetryable = true
                )
            }
            root is IllegalArgumentException -> {
                UiErrorInfo(
                    title = "Invalid Prompt",
                    userMessage = root.message?.takeIf { it.isNotBlank() }
                        ?: "Please type or speak a clear expense, income, or transfer phrase.",
                    isRetryable = false
                )
            }
            else -> {
                UiErrorInfo(
                    title = "Could Not Reach Cloud AI",
                    userMessage = "Something interrupted the cloud assistant. You can retry or parse this phrase offline.",
                    recoveryHint = "Tap \"Parse Offline\" to continue without waiting.",
                    isRetryable = true
                )
            }
        }
    }

    fun mapDataError(error: Throwable, contextLabel: String): UiErrorInfo {
        runCatching { Log.w(TAG, "Mapping data error ($contextLabel): ${error.javaClass.simpleName}: ${error.message}", error) }
        val root = unwrapRoot(error)
        val raw = buildChainMessage(error).lowercase()

        if (root is FirebaseFirestoreException) {
            return when (root.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> UiErrorInfo(
                    title = "Cloud Access Denied",
                    userMessage = "Your cloud session needs verification to $contextLabel. Please sign in with Google again.",
                    isRetryable = false
                )
                FirebaseFirestoreException.Code.UNAUTHENTICATED -> UiErrorInfo(
                    title = "Session Expired",
                    userMessage = "Please sign in again to $contextLabel.",
                    isRetryable = false
                )
                FirebaseFirestoreException.Code.UNAVAILABLE,
                FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> UiErrorInfo(
                    title = "Cloud Sync Delayed",
                    userMessage = "Unable to reach cloud storage while trying to $contextLabel. Check your connection and try again.",
                    isRetryable = true
                )
                FirebaseFirestoreException.Code.INVALID_ARGUMENT -> UiErrorInfo(
                    title = "Check Entry Details",
                    userMessage = "Some values couldn't be saved. Verify amounts are positive and notes are concise.",
                    isRetryable = false
                )
                else -> UiErrorInfo(
                    title = "Sync Error",
                    userMessage = "Could not $contextLabel right now. Please try again.",
                    isRetryable = true
                )
            }
        }

        if (root is IllegalArgumentException) {
            return UiErrorInfo(
                title = "Invalid Input",
                userMessage = root.message?.takeIf { it.isNotBlank() } ?: "Please check the entered values.",
                isRetryable = false
            )
        }

        if (root is UnknownHostException || root is ConnectException || root is SocketTimeoutException ||
            "unable to resolve host" in raw || "timed out" in raw
        ) {
            return UiErrorInfo(
                title = "Connection Issue",
                userMessage = "Network connection failed while trying to $contextLabel. Please retry.",
                isRetryable = true
            )
        }

        return UiErrorInfo(
            title = "Action Failed",
            userMessage = "Could not $contextLabel. Please try again.",
            isRetryable = true
        )
    }

    fun formatUserMessage(error: Throwable, contextLabel: String): String =
        mapDataError(error, contextLabel).userMessage

    private fun unwrapRoot(error: Throwable): Throwable {
        val chain = generateSequence(error) { it.cause }.toList()
        return chain.firstOrNull {
            it is FirebaseFirestoreException ||
                it is QuotaExceededException ||
                it is RequestTimeoutException ||
                it is ServerException ||
                it is UnknownHostException ||
                it is ConnectException ||
                it is SocketTimeoutException ||
                it is IllegalArgumentException
        } ?: chain.lastOrNull() ?: error
    }

    private fun buildChainMessage(error: Throwable): String =
        generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" | ")
}
