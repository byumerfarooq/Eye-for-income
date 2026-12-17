package com.example

import com.example.auth.AuthValidator
import com.example.data.AccountType
import com.example.data.AuditEngine
import com.example.data.AuditExportContext
import com.example.data.CsvExportEngine
import com.example.data.CurrencyOption
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.FinancialAccount
import com.example.data.IncomeStreamEntry
import com.example.data.KamaitiGroup
import com.example.data.TxStatus
import com.example.data.WealthAssetItem
import com.example.data.XpendErrorMapper
import com.example.data.XpendJsonCodec
import com.example.data.XpendTxType
import com.example.data.YearMonthKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class XpendEngineUnitTest {

    @Test
    fun `audit engine excludes transfers and cancelled entries and splits loan fees`() {
        val accounts = listOf(
            FinancialAccount("acc-1", "Meezan", AccountType.BANK, 100000.0, 0xFF10E584L),
            FinancialAccount("acc-2", "SadaPay", AccountType.WALLET, 10000.0, 0xFF38BDF8L)
        )
        val txs = listOf(
            FinanceTransaction(
                id = "t1",
                amount = 185000.0,
                type = EntryType.INCOME.name,
                xpendType = XpendTxType.INCOME.name,
                status = TxStatus.COMPLETED.name,
                accountId = "acc-1",
                yearMonth = "2026-12"
            ),
            FinanceTransaction(
                id = "t2",
                amount = 40000.0,
                type = EntryType.EXPENSE.name,
                xpendType = XpendTxType.EXPENSE.name,
                status = TxStatus.COMPLETED.name,
                accountId = "acc-1",
                yearMonth = "2026-12"
            ),
            FinanceTransaction(
                id = "t3",
                amount = 15000.0,
                type = EntryType.EXPENSE.name,
                xpendType = XpendTxType.TRANSFER.name,
                status = TxStatus.COMPLETED.name,
                accountId = "acc-1",
                toAccountId = "acc-2",
                yearMonth = "2026-12"
            ),
            FinanceTransaction(
                id = "t4",
                amount = 9000.0,
                type = EntryType.EXPENSE.name,
                xpendType = XpendTxType.EXPENSE.name,
                status = TxStatus.CANCELLED.name,
                accountId = "acc-2",
                yearMonth = "2026-12"
            ),
            FinanceTransaction(
                id = "t5",
                amount = 12500.0,
                type = EntryType.EXPENSE.name,
                xpendType = XpendTxType.LOAN_REPAYMENT.name,
                status = TxStatus.COMPLETED.name,
                accountId = "acc-1",
                principalAmount = 11000.0,
                feeAmount = 1500.0,
                yearMonth = "2026-12"
            )
        )

        val summary = AuditEngine.summarizeTransactions(txs)
        assertEquals(185000.0, summary.income, 0.01)
        assertEquals(40000.0, summary.expenses, 0.01)
        assertEquals(1500.0, summary.financingFees, 0.01)
        assertEquals(11000.0, summary.loanPrincipal, 0.01)
        assertEquals(15000.0, summary.transfers, 0.01)
        assertEquals(4, summary.completedCount)
        assertEquals(143500.0, summary.netCashMovement, 0.01)

        assertEquals(217500.0, AuditEngine.computeAccountBalance(accounts[0], txs), 0.01)
        assertEquals(25000.0, AuditEngine.computeAccountBalance(accounts[1], txs), 0.01)

        val legs = AuditEngine.getDoubleEntryLegs(
            txs[2],
            accounts.associateBy { it.id },
            emptyMap<String, FinanceCategory>(),
            CurrencyOption.PKR
        )
        assertTrue(legs.debit.contains("SadaPay"))
        assertTrue(legs.credit.contains("Meezan"))
    }

    @Test
    fun `csv export escapes commas and quotes cleanly with utf8 bom`() {
        assertEquals("\"Fuel, Shell \"\"M2\"\"\"", CsvExportEngine.escapeCsvCell("Fuel, Shell \"M2\""))
        val payload = CsvExportEngine.buildAuditCsvPayload(
            context = AuditExportContext(
                title = "Monthly Financial Audit",
                filename = "audit.csv",
                transactions = emptyList(),
                periodLabel = "December 2026",
                activeFiltersLabel = "Full Ledger",
                isYearlyScope = false,
                year = 2026
            ),
            includeFullLog = true,
            accountHolderName = "Ahsan",
            timezone = "Asia/Karachi",
            accountsById = emptyMap(),
            categoriesById = emptyMap(),
            allYearTransactions = emptyList()
        )
        assertTrue(payload.startsWith("\uFEFF"))
        assertTrue(payload.contains("xpend Financial Audit Report"))
        assertTrue(payload.contains("Total Earned Income"))
    }

    @Test
    fun `auth validator enforces email format and password complexity`() {
        assertNull(AuthValidator.validateEmail("user.name+test@example.com"))
        assertNotNull(AuthValidator.validateEmail("invalid-email"))
        assertNotNull(AuthValidator.validateEmail("a..b@example.com"))

        assertNotNull(AuthValidator.validateNewPassword("short1!"))
        assertNotNull(AuthValidator.validateNewPassword("lowercaseonly1!"))
        assertNotNull(AuthValidator.validateNewPassword("NoSpecialChar1"))
        assertNull(AuthValidator.validateNewPassword("StrongPass#2026"))
        assertFalse(AuthValidator.inspectPassword("weak").isAllSatisfied)
        assertTrue(AuthValidator.inspectPassword("StrongPass#2026").isAllSatisfied)
    }

    @Test
    fun `year month key rolls cleanly across year boundaries`() {
        val dec = YearMonthKey(2026, 12)
        val janNext = dec.nextMonth()
        assertEquals(YearMonthKey(2027, 1), janNext)
        assertEquals(dec, janNext.previousMonth())
    }

    @Test
    fun `firestore transaction without xpendType resolves INCOME and known category names`() {
        val firestoreIncome = FinanceTransaction(
            id = "tx_income_1",
            amount = 185000.0,
            type = EntryType.INCOME.name,
            categoryId = "cat_salary",
            note = "Systems Ltd Salary"
        )
        assertEquals(XpendTxType.INCOME, firestoreIncome.resolvedXpendType())
        assertEquals("Salary", firestoreIncome.resolvedCategoryName(emptyMap()))
        assertEquals(185000.0, AuditEngine.summarizeTransactions(listOf(firestoreIncome)).income, 0.01)
    }

    @Test
    fun `xpend error mapper classifies app check timeout network and validation cleanly`() {
        val appCheckErr = XpendErrorMapper.mapAiError(IllegalStateException("Firebase App Check token is invalid (403)"))
        assertTrue(appCheckErr.isAppCheckIssue)
        assertTrue(appCheckErr.isRetryable)
        assertFalse(appCheckErr.userMessage.contains("403"))

        val timeoutErr = XpendErrorMapper.mapAiError(SocketTimeoutException("Read timed out"))
        assertFalse(timeoutErr.isAppCheckIssue)
        assertTrue(timeoutErr.isRetryable)
        assertTrue(timeoutErr.title.contains("Timed Out"))

        val networkErr = XpendErrorMapper.mapAiError(UnknownHostException("Unable to resolve host"))
        assertTrue(networkErr.isRetryable)
        assertTrue(networkErr.title.contains("Internet"))

        val validationErr = XpendErrorMapper.mapAiError(IllegalArgumentException("Please describe a transaction."))
        assertFalse(validationErr.isRetryable)
        assertEquals("Please describe a transaction.", validationErr.userMessage)
    }

    @Test
    fun `audit engine computes net worth including extra wealth assets`() {
        val assets = listOf(
            WealthAssetItem(id = "a1", name = "PSX Portfolio", category = "Stocks", valuePkr = 250000.0),
            WealthAssetItem(id = "a2", name = "ETH Wallet", category = "Crypto", valuePkr = 75000.0)
        )
        val netWorth = AuditEngine.computeNetWorth(
            accounts = listOf(FinancialAccount("acc-1", "Bank", AccountType.BANK, 100000.0, 0xFF10E584L)),
            allTransactions = emptyList(),
            goldValue = 50000.0,
            kamaiti = KamaitiGroup(active = true, accruedReceivable = 20000.0),
            loanRemaining = 40000.0,
            extraAssetsValue = assets.sumOf { it.valuePkr }
        )
        assertEquals(455000.0, netWorth, 0.01)
    }

    @Test
    fun `offline parser handles shorthand amounts transfers missing numbers and currencies`() {
        val accounts = listOf(
            FinancialAccount("acc-bank", "HBL Current", AccountType.BANK, 50000.0, 0xFF10E584L),
            FinancialAccount("acc-wallet", "NayaPay Wallet", AccountType.WALLET, 10000.0, 0xFF38BDF8L),
            FinancialAccount("acc-cash", "Cash in Hand", AccountType.CASH, 5000.0, 0xFFFBBF24L)
        )
        val categories = listOf(
            FinanceCategory(id = "cat_food", name = "Food & Dining", type = EntryType.EXPENSE.name),
            FinanceCategory(id = "cat_salary", name = "Salary", type = EntryType.INCOME.name)
        )

        val transferDraft = AuditEngine.parseNaturalLanguageOfflineFallback(
            input = "Moved 15k from HBL to NayaPay",
            accounts = accounts,
            categories = categories,
            currencyCode = "PKR"
        )
        assertEquals(XpendTxType.TRANSFER, transferDraft.type)
        assertEquals(15000.0, transferDraft.amount, 0.01)
        assertEquals("acc-bank", transferDraft.accountId)
        assertEquals("acc-wallet", transferDraft.toAccountId)

        val missingAmtDraft = AuditEngine.parseNaturalLanguageOfflineFallback(
            input = "Lunch with friends from Cash",
            accounts = accounts,
            categories = categories,
            currencyCode = "PKR"
        )
        assertEquals(0.0, missingAmtDraft.amount, 0.01)
        assertEquals("acc-cash", missingAmtDraft.accountId)
        assertEquals("Food & Dining", missingAmtDraft.category)
        assertTrue(missingAmtDraft.confidenceLabel.contains("Missing"))
        assertTrue(transferDraft.id != missingAmtDraft.id)

        val usdDraft = AuditEngine.parseNaturalLanguageOfflineFallback(
            input = "Spent $20 on groceries",
            accounts = accounts,
            categories = categories,
            currencyCode = "USD"
        )
        assertEquals(AuditEngine.convertToPkr(20.0, "USD"), usdDraft.amount, 0.01)
        assertEquals("Food & Dining", usdDraft.category)
    }
}
