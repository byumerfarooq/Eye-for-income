package com.example.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AuditExportContext(
    val title: String,
    val filename: String,
    val transactions: List<FinanceTransaction>,
    val periodLabel: String,
    val activeFiltersLabel: String,
    val isYearlyScope: Boolean,
    val year: Int
)

object CsvExportEngine {

    fun escapeCsvCell(value: Any?): String {
        if (value == null) return ""
        val str = value.toString()
        return if (str.any { it == '"' || it == ',' || it == '\r' || it == '\n' }) {
            "\"" + str.replace("\"", "\"\"") + "\""
        } else {
            str
        }
    }

    fun toCsvRow(cells: List<Any?>): String =
        cells.joinToString(",") { escapeCsvCell(it) }

    fun buildAuditCsvPayload(
        context: AuditExportContext,
        includeFullLog: Boolean,
        accountHolderName: String,
        timezone: String,
        accountsById: Map<String, FinancialAccount>,
        categoriesById: Map<String, FinanceCategory>,
        allYearTransactions: List<FinanceTransaction>
    ): String {
        val summary = AuditEngine.summarizeTransactions(context.transactions)
        val lines = mutableListOf<String>()
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

        lines += toCsvRow(listOf("xpend Financial Audit Report", context.title))
        lines += toCsvRow(listOf("Account Holder", accountHolderName.ifBlank { "xpend User" }))
        lines += toCsvRow(listOf("Selected Period", context.periodLabel))
        lines += toCsvRow(listOf("Filter Scope", context.activeFiltersLabel))
        lines += toCsvRow(listOf("Timezone / Base Currency", "$timezone / PKR"))
        lines += ""
        lines += toCsvRow(listOf("PERIOD FINANCIAL SUMMARY", "AMOUNT (PKR)", "ACCOUNTING RULE"))
        lines += toCsvRow(listOf("Total Earned Income", String.format(Locale.US, "%.2f", summary.income), "Excludes transfers, opening balances & loan proceeds"))
        lines += toCsvRow(listOf("Total Consumption Expenses", String.format(Locale.US, "%.2f", summary.expenses), "Excludes transfers, savings & loan principal"))
        lines += toCsvRow(listOf("Financing Interest & Fees", String.format(Locale.US, "%.2f", summary.financingFees), "Separated from loan principal"))
        lines += toCsvRow(listOf("Net Cash Movement", String.format(Locale.US, "%.2f", summary.netCashMovement), "Income minus Consumption & Financing Costs"))
        lines += toCsvRow(listOf("Own-Account Transfers", String.format(Locale.US, "%.2f", summary.transfers), "Neutral cash movement across user accounts"))
        lines += toCsvRow(listOf("Savings Allocations", String.format(Locale.US, "%.2f", summary.savings), "Earmarked reserve movement"))
        lines += toCsvRow(listOf("Investment Purchases", String.format(Locale.US, "%.2f", summary.investments), "Asset acquisition"))
        lines += toCsvRow(listOf("Completed Transaction Count", summary.completedCount, "Cancelled & pending records excluded from totals"))

        if (context.isYearlyScope) {
            lines += ""
            lines += toCsvRow(listOf("MONTHLY BREAKDOWN", "INCOME (PKR)", "EXPENSES (PKR)", "NET CASH MOVEMENT (PKR)", "TRANSACTIONS"))
            val series = AuditEngine.getYearlyMonthlySeries(context.year, allYearTransactions)
            for (m in series) {
                lines += toCsvRow(
                    listOf(
                        m.fullLabel,
                        String.format(Locale.US, "%.2f", m.summary.income),
                        String.format(Locale.US, "%.2f", m.summary.expenses),
                        String.format(Locale.US, "%.2f", m.summary.netCashMovement),
                        m.summary.completedCount
                    )
                )
            }
        }

        if (includeFullLog) {
            lines += ""
            lines += toCsvRow(
                listOf(
                    "Date", "Time", "Status", "Transaction Type", "Category", "Subcategory",
                    "Description", "Amount", "Currency", "Payment Method", "Account", "Recurring Status", "Transaction ID"
                )
            )
            for (tx in context.transactions) {
                val catName = categoriesById[tx.categoryId]?.name ?: tx.categoryName.ifBlank { "General" }
                val accName = accountsById[tx.accountId]?.name ?: "Primary Account"
                lines += toCsvRow(
                    listOf(
                        dateFmt.format(Date(tx.dateMillis)),
                        tx.timeLabel.ifBlank { "12:00" },
                        tx.resolvedStatus().label,
                        tx.resolvedXpendType().name,
                        catName,
                        tx.subcategory.ifBlank { "General" },
                        tx.displayTitle(catName),
                        String.format(Locale.US, "%.2f", tx.amount),
                        "PKR",
                        tx.paymentMethodLabel.ifBlank { tx.method().label },
                        accName,
                        if (tx.recurring) "Recurring" else "One-Time",
                        tx.id
                    )
                )
            }
        }

        // Prepend UTF-8 BOM so Microsoft Excel renders Unicode/currency cleanly
        return "\uFEFF" + lines.joinToString("\r\n")
    }

    fun createShareIntentForCsv(
        context: Context,
        filename: String,
        csvContent: String
    ): Intent {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val targetFile = File(exportDir, filename)
        targetFile.writeText(csvContent, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetFile
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, filename)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
