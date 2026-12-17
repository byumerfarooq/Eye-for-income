package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AnnualOverviewStats
import com.example.data.AuditEngine
import com.example.data.AuditExportContext
import com.example.data.AuditPeriodSummary
import com.example.data.CsvExportEngine
import com.example.data.CurrencyOption
import com.example.data.DailySpendPoint
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.FinancialAccount
import com.example.data.MonthlyOverviewStats
import com.example.data.TxStatus
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.XpendTxType
import com.example.data.YearMonthKey
import com.example.data.YearlyMonthBucket
import com.example.ui.AuditFilterState
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.DailyTrendSparklineCanvas
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.XpendTransactionRow
import com.example.ui.components.YearlyGroupedBarsCanvas
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors
import kotlin.math.max

@Composable
fun MonthlyAuditScreen(
    selectedMonth: YearMonthKey,
    auditSummary: AuditPeriodSummary,
    dailySeries: List<DailySpendPoint>,
    monthlyOverviewState: UiState<MonthlyOverviewStats>,
    monthTransactionsState: UiState<List<FinanceTransaction>>,
    accountsById: Map<String, FinancialAccount>,
    categoriesById: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectYearAndMonth: (Int, Int) -> Unit,
    onSwitchToYearly: () -> Unit,
    onOpenCategoryAudit: (String) -> Unit,
    onSelectTransaction: (FinanceTransaction) -> Unit,
    onOpenExport: (AuditExportContext) -> Unit,
    onBackToProfile: () -> Unit = {},
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val overview = (monthlyOverviewState as? UiState.Success)?.data
    val txs = (monthTransactionsState as? UiState.Success)?.data.orEmpty()
    val breakdown = overview?.categorySummaries?.filter { it.spent > 0.0 || it.allocated > 0.0 }.orEmpty()

    BackHandler { onBackToProfile() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp + topInset, bottom = 110.dp + bottomInset),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = xc.glassBg,
                border = BorderStroke(1.dp, xc.glassBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBackToProfile)
                    .testTag("reports_back_to_profile")
            ) {
                Text(
                    text = "← Profile",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = xc.textPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        item {
            AuditHeaderBar(
                isYearly = false,
                onSelectMonthly = {},
                onSelectYearly = onSwitchToYearly,
                onExport = {
                    onOpenExport(
                        AuditExportContext(
                            title = "Monthly Report (${selectedMonth.displayLabel()})",
                            filename = "xpend_monthly_report_${selectedMonth.formatted()}.csv",
                            transactions = txs,
                            periodLabel = selectedMonth.displayLabel(),
                            activeFiltersLabel = "Full Monthly Activity",
                            isYearlyScope = false,
                            year = selectedMonth.year
                        )
                    )
                }
            )
        }

        // Month/Year quick switcher
        item {
            GlassCard(cornerRadius = 16.dp, contentPadding = PaddingValues(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPreviousMonth, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous", tint = xc.textPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(selectedMonth.displayLabel(), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                        if (selectedMonth.year >= 2027 && txs.isEmpty()) {
                            Text("Projected / Forecast Horizon", fontSize = 10.sp, color = xc.amber)
                        } else {
                            Text("${auditSummary.completedCount} completed records", fontSize = 10.sp, color = xc.textSecondary)
                        }
                    }
                    IconButton(onClick = onNextMonth, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next", tint = xc.textPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2025, 2026, 2027).forEach { yr ->
                        val active = selectedMonth.year == yr
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) xc.purple.copy(alpha = 0.24f) else xc.glassSubtle,
                            border = BorderStroke(1.dp, if (active) xc.purple else xc.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectYearAndMonth(yr, selectedMonth.month) }
                        ) {
                            Text(
                                text = "$yr",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) xc.textPrimary else xc.textSecondary,
                                modifier = Modifier.padding(vertical = 6.dp).let { Modifier.padding(horizontal = 8.dp, vertical = 6.dp) },
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Monthly Summary Card
        item {
            HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
                Text("MONTHLY REPORT", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Earned Income", fontSize = 10.5.sp, color = xc.textSecondary)
                        Text(AuditEngine.formatMoney(auditSummary.income, currency), style = LedgerTypography.cardAmount, color = xc.mint)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Total Expenses", fontSize = 10.5.sp, color = xc.textSecondary)
                        Text(AuditEngine.formatMoney(auditSummary.expenses, currency), style = LedgerTypography.cardAmount, color = xc.expenseInk)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Net Change", fontSize = 10.5.sp, color = xc.textSecondary)
                        val netColor = if (auditSummary.netCashMovement >= 0) xc.mint else xc.expenseInk
                        Text(AuditEngine.formatMoney(auditSummary.netCashMovement, currency), style = LedgerTypography.rowAmount, color = netColor)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Own Transfers", fontSize = 10.5.sp, color = xc.textSecondary)
                        Text(AuditEngine.formatMoney(auditSummary.transfers, currency), style = LedgerTypography.rowAmount, color = xc.cyan)
                    }
                }
                if (auditSummary.loanPrincipal > 0.0 || auditSummary.financingFees > 0.0 || auditSummary.savings > 0.0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AuditMiniTag("Savings: ${AuditEngine.formatMoney(auditSummary.savings, currency)}", xc.purple, Modifier.weight(1f))
                        AuditMiniTag("Loan Prin: ${AuditEngine.formatMoney(auditSummary.loanPrincipal, currency)}", xc.amber, Modifier.weight(1f))
                        AuditMiniTag("Fees: ${AuditEngine.formatMoney(auditSummary.financingFees, currency)}", xc.expenseInk, Modifier.weight(1f))
                    }
                }
            }
        }

        // Daily Spending Trajectory Sparkline
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Daily Spending Trend", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                DailyTrendSparklineCanvas(
                    dailySeries = dailySeries,
                    currency = currency,
                    strokeColor = xc.purple
                )
            }
        }

        // Category Breakdown List
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Spending by Category", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                if (breakdown.isEmpty()) {
                    Text("No category spend or budgets allocated in ${selectedMonth.displayLabel()}.", fontSize = 11.5.sp, color = xc.textSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        breakdown.forEach { row ->
                            val color = Color(row.category.colorHex)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(xc.glassSubtle)
                                    .clickable { onOpenCategoryAudit(row.category.name) }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
                                        Text(row.category.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                        Text("${row.transactionCount} tx", fontSize = 10.sp, color = xc.textSecondary)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(AuditEngine.formatMoney(row.spent, currency), style = LedgerTypography.rowAmount, color = xc.textPrimary)
                                        Text("→", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.cyan)
                                    }
                                }
                                if (row.allocated > 0.0) {
                                    val ratio = (row.spent / row.allocated).toFloat().coerceIn(0f, 1f)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(xc.textSecondary.copy(alpha = 0.16f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(ratio)
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(if (row.spent > row.allocated) xc.rose else color)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Monthly Full Log
        if (txs.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Period Transaction Log (${txs.size})", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        txs.sortedByDescending { it.dateMillis }.forEach { tx ->
                            XpendTransactionRow(
                                tx = tx,
                                accountsById = accountsById,
                                categoriesById = categoriesById,
                                currency = currency,
                                onClick = { onSelectTransaction(tx) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YearlyAuditScreen(
    selectedYear: Int,
    annualState: UiState<AnnualOverviewStats>,
    monthlySeries: List<YearlyMonthBucket>,
    allYearTransactions: List<FinanceTransaction>,
    currency: CurrencyOption,
    onSelectYear: (Int) -> Unit,
    onSwitchToMonthly: () -> Unit,
    onSelectMonthAndOpenAudit: (Int) -> Unit,
    onOpenCategoryAuditAnnual: (String) -> Unit,
    onOpenExport: (AuditExportContext) -> Unit,
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val stats = (annualState as? UiState.Success)?.data

    BackHandler { onSwitchToMonthly() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp + topInset, bottom = 110.dp + bottomInset),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AuditHeaderBar(
                isYearly = true,
                onSelectMonthly = onSwitchToMonthly,
                onSelectYearly = {},
                onExport = {
                    onOpenExport(
                        AuditExportContext(
                            title = "Yearly Report ($selectedYear)",
                            filename = "xpend_yearly_report_$selectedYear.csv",
                            transactions = allYearTransactions,
                            periodLabel = "Full Year $selectedYear",
                            activeFiltersLabel = "Annual Summary + Activity",
                            isYearlyScope = true,
                            year = selectedYear
                        )
                    )
                }
            )
        }

        item {
            GlassCard(cornerRadius = 16.dp, contentPadding = PaddingValues(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2025, 2026, 2027).forEach { yr ->
                        val active = selectedYear == yr
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) xc.purple.copy(alpha = 0.24f) else xc.glassSubtle,
                            border = BorderStroke(1.dp, if (active) xc.purple else xc.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectYear(yr) }
                        ) {
                            Text(
                                text = "$yr",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (active) xc.textPrimary else xc.textSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        if (stats != null) {
            item {
                HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
                    Text("$selectedYear ANNUAL REPORT", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Annual Income", fontSize = 10.5.sp, color = xc.textSecondary)
                            Text(AuditEngine.formatMoney(stats.totalAnnualIncome, currency), style = LedgerTypography.cardAmount, color = xc.mint)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Annual Expenses", fontSize = 10.5.sp, color = xc.textSecondary)
                            Text(AuditEngine.formatMoney(stats.totalAnnualExpense, currency), style = LedgerTypography.cardAmount, color = xc.expenseInk)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AuditMiniTag("Avg/Mo: ${AuditEngine.formatMoney(stats.averageMonthlyExpense, currency)}", xc.purple, Modifier.weight(1f))
                        AuditMiniTag("Peak: ${stats.peakMonthLabel}", xc.amber, Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("12-Month Income vs Expenses", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                YearlyGroupedBarsCanvas(
                    monthlySeries = monthlySeries,
                    onSelectMonthIndex = { monthIdx ->
                        onSelectMonthAndOpenAudit(monthIdx + 1)
                    }
                )
            }
        }

        if (stats != null && stats.topCategories.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Yearly Spending by Category", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        stats.topCategories.forEach { catTotal ->
                            val color = Color(catTotal.category.colorHex)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(xc.glassSubtle)
                                    .clickable { onOpenCategoryAuditAnnual(catTotal.category.name) }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
                                    Text(catTotal.category.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                }
                                Text(
                                    text = "${AuditEngine.formatMoney(catTotal.totalAmount, currency)} (${(catTotal.shareFraction * 100).toInt()}%) →",
                                    style = LedgerTypography.rowAmount.copy(fontSize = 12.sp),
                                    color = color
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("All 12 Months Breakdown", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    monthlySeries.forEach { bucket ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(xc.glassSubtle)
                                .clickable { onSelectMonthAndOpenAudit(bucket.monthIndex + 1) }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(bucket.fullLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("+${AuditEngine.formatMoney(bucket.summary.income, currency)}", style = LedgerTypography.axisLabel, color = xc.mint)
                                Text("-${AuditEngine.formatMoney(bucket.summary.expenses, currency)}", style = LedgerTypography.axisLabel, color = xc.expenseInk)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryAuditScreen(
    categoryName: String,
    isAnnualScope: Boolean,
    returnToYearly: Boolean,
    selectedMonth: YearMonthKey,
    selectedYear: Int,
    allTransactions: List<FinanceTransaction>,
    accountsById: Map<String, FinancialAccount>,
    categoriesById: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    filters: AuditFilterState,
    onUpdateFilters: ((AuditFilterState) -> AuditFilterState) -> Unit,
    onClearFilters: () -> Unit,
    onBack: () -> Unit,
    onSelectTransaction: (FinanceTransaction) -> Unit,
    onOpenExport: (AuditExportContext) -> Unit,
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current

    BackHandler { onBack() }

    val periodPrefix = if (isAnnualScope) "$selectedYear-" else selectedMonth.formatted()
    val periodLabel = if (isAnnualScope) "Full Year $selectedYear" else selectedMonth.displayLabel()
    val backLabel = if (returnToYearly) "← Yearly ($selectedYear)" else "← ${selectedMonth.shortLabel()}"

    val catScopedTxs = remember(allTransactions, categoryName, periodPrefix, categoriesById) {
        allTransactions.filter { tx ->
            val catLabel = categoriesById[tx.categoryId]?.name ?: tx.categoryName
            val periodMatch = if (isAnnualScope) tx.yearMonth.startsWith(periodPrefix) else tx.yearMonth == periodPrefix
            periodMatch && catLabel.equals(categoryName, ignoreCase = true)
        }
    }

    val subcategories = remember(catScopedTxs) {
        listOf("ALL") + catScopedTxs.map { it.subcategory.ifBlank { "General" } }.distinct().sorted()
    }
    val methods = remember(catScopedTxs) {
        listOf("ALL") + catScopedTxs.map { it.paymentMethodLabel.ifBlank { it.method().label } }.distinct().sorted()
    }

    val filteredTxs = remember(catScopedTxs, filters) {
        val q = filters.search.trim().lowercase()
        catScopedTxs.filter { tx ->
            val sub = tx.subcategory.ifBlank { "General" }
            val pm = tx.paymentMethodLabel.ifBlank { tx.method().label }
            (filters.subcategory == "ALL" || sub == filters.subcategory) &&
                (filters.paymentMethod == "ALL" || pm == filters.paymentMethod) &&
                (filters.accountId == "ALL" || tx.accountId == filters.accountId) &&
                (q.isEmpty() || tx.title.lowercase().contains(q) || tx.note.lowercase().contains(q) || sub.lowercase().contains(q))
        }.sortedByDescending { it.dateMillis }
    }

    val completedFiltered = remember(filteredTxs) {
        filteredTxs.filter { it.resolvedStatus() == TxStatus.COMPLETED }
    }
    val totalFiltered = completedFiltered.sumOf { it.amount }
    val avgTx = if (completedFiltered.isNotEmpty()) totalFiltered / completedFiltered.size else 0.0
    val highestTx = completedFiltered.maxOfOrNull { it.amount } ?: 0.0
    val subBreakdown = remember(completedFiltered) { AuditEngine.getSubcategoryBreakdown(completedFiltered) }
    val dailySeries = remember(completedFiltered) { AuditEngine.getDailySpendingSeries(completedFiltered, 31) }

    var subExpanded by remember { mutableStateOf(false) }
    var pmExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp + topInset, bottom = 110.dp + bottomInset),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = xc.glassBg,
                    border = BorderStroke(1.dp, xc.glassBorder),
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onBack)
                ) {
                    Text(backLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = xc.lime,
                    border = BorderStroke(1.dp, xc.glassBorderStrong),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onOpenExport(
                                AuditExportContext(
                                    title = "$categoryName Report ($periodLabel)",
                                    filename = "xpend_${categoryName.lowercase().replace(" ", "_")}_${periodPrefix}.csv",
                                    transactions = filteredTxs,
                                    periodLabel = periodLabel,
                                    activeFiltersLabel = "Sub=${filters.subcategory}, Method=${filters.paymentMethod}",
                                    isYearlyScope = isAnnualScope,
                                    year = selectedYear
                                )
                            )
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = "Export", tint = xc.onLime, modifier = Modifier.size(16.dp))
                        Text("Export CSV", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = xc.onLime)
                    }
                }
            }
        }

        item {
            HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
                Text("$categoryName • $periodLabel", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = xc.cyan)
                Spacer(modifier = Modifier.height(4.dp))
                Text(AuditEngine.formatMoney(totalFiltered, currency), style = LedgerTypography.heroAmount, color = xc.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuditMiniTag("Count: ${completedFiltered.size}", xc.mint, Modifier.weight(1f))
                    AuditMiniTag("Avg: ${AuditEngine.formatMoney(avgTx, currency)}", xc.purple, Modifier.weight(1f))
                    AuditMiniTag("Max: ${AuditEngine.formatMoney(highestTx, currency)}", xc.expenseInk, Modifier.weight(1f))
                }
            }
        }

        // Multi-dimensional Filter Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filters", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                    Text(
                        text = "Clear Filters",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = xc.cyan,
                        modifier = Modifier.clickable(onClick = onClearFilters)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = subExpanded,
                        onExpandedChange = { subExpanded = !subExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = filters.subcategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Subcategory", fontSize = 10.sp) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = xc.inputBg,
                                unfocusedContainerColor = xc.inputBg,
                                focusedTextColor = xc.textPrimary,
                                unfocusedTextColor = xc.textPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = subExpanded, onDismissRequest = { subExpanded = false }) {
                            subcategories.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s) },
                                    onClick = {
                                        onUpdateFilters { it.copy(subcategory = s) }
                                        subExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = pmExpanded,
                        onExpandedChange = { pmExpanded = !pmExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = filters.paymentMethod,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Method", fontSize = 10.sp) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pmExpanded) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = xc.inputBg,
                                unfocusedContainerColor = xc.inputBg,
                                focusedTextColor = xc.textPrimary,
                                unfocusedTextColor = xc.textPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(expanded = pmExpanded, onDismissRequest = { pmExpanded = false }) {
                            methods.forEach { pm ->
                                DropdownMenuItem(
                                    text = { Text(pm) },
                                    onClick = {
                                        onUpdateFilters { it.copy(paymentMethod = pm) }
                                        pmExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = filters.search,
                    onValueChange = { q -> onUpdateFilters { it.copy(search = q) } },
                    placeholder = { Text("Filter by description keyword...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = xc.inputBg,
                        unfocusedContainerColor = xc.inputBg,
                        focusedTextColor = xc.textPrimary,
                        unfocusedTextColor = xc.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (subBreakdown.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Subcategory Distribution", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        subBreakdown.forEach { sb ->
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(sb.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = xc.textPrimary)
                                    Text("${AuditEngine.formatMoney(sb.amount, currency)} (${sb.pct}%)", style = LedgerTypography.axisLabel, color = xc.cyan)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(xc.textSecondary.copy(alpha = 0.16f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth((sb.pct / 100f).coerceIn(0f, 1f))
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(xc.cyan)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!isAnnualScope) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Daily Spend Distribution", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                    DailyTrendSparklineCanvas(dailySeries = dailySeries, currency = currency, strokeColor = xc.cyan)
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Filtered Records (${filteredTxs.size})", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                if (filteredTxs.isEmpty()) {
                    Text("No entries match active filters.", fontSize = 11.5.sp, color = xc.textSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        filteredTxs.forEach { tx ->
                            XpendTransactionRow(
                                tx = tx,
                                accountsById = accountsById,
                                categoriesById = categoriesById,
                                currency = currency,
                                onClick = { onSelectTransaction(tx) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExportAuditDialog(
    exportContext: AuditExportContext,
    userProfile: UserProfile?,
    accountsById: Map<String, FinancialAccount>,
    categoriesById: Map<String, FinanceCategory>,
    allYearTransactions: List<FinanceTransaction>,
    onDismiss: () -> Unit,
    onExportStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val xc = LocalXpendColors.current
    var includeFullLog by remember { mutableStateOf(true) }

    val csvPayload = remember(exportContext, includeFullLog, userProfile, accountsById, categoriesById, allYearTransactions) {
        CsvExportEngine.buildAuditCsvPayload(
            context = exportContext,
            includeFullLog = includeFullLog,
            accountHolderName = userProfile?.displayName ?: "xpend User",
            timezone = userProfile?.timezone ?: "Asia/Karachi",
            accountsById = accountsById,
            categoriesById = categoriesById,
            allYearTransactions = allYearTransactions
        )
    }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csvPayload.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                onExportStatusMessage("Saved ${exportContext.filename}")
                onDismiss()
            }.onFailure { err ->
                onExportStatusMessage(err.localizedMessage ?: "Failed to save CSV")
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = {
            Text(
                text = "Export CSV Report",
                fontWeight = FontWeight.ExtraBold,
                color = xc.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(exportContext.title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.cyan)
                Text(
                    text = "File: ${exportContext.filename}\nRecords: ${exportContext.transactions.size} • Base Currency: PKR",
                    fontSize = 11.5.sp,
                    color = xc.textSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(xc.glassSubtle)
                        .clickable { includeFullLog = true }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = includeFullLog, onClick = { includeFullLog = true })
                    Text("Full Report + Transactions", fontSize = 12.sp, color = xc.textPrimary)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(xc.glassSubtle)
                        .clickable { includeFullLog = false }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = !includeFullLog, onClick = { includeFullLog = false })
                    Text("Financial Summary Only", fontSize = 12.sp, color = xc.textPrimary)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val intent = CsvExportEngine.createShareIntentForCsv(context, exportContext.filename, csvPayload)
                        context.startActivity(Intent.createChooser(intent, "Share ${exportContext.filename}"))
                        onDismiss()
                    }
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share")
                }
                Button(
                    onClick = { createDocLauncher.launch(exportContext.filename) }
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save .CSV")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = xc.textSecondary)
            }
        }
    )
}

@Composable
private fun AuditHeaderBar(
    isYearly: Boolean,
    onSelectMonthly: () -> Unit,
    onSelectYearly: () -> Unit,
    onExport: () -> Unit
) {
    val xc = LocalXpendColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(xc.glassBg)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(false to "Monthly", true to "Yearly").forEach { (yearlyFlag, label) ->
                val selected = isYearly == yearlyFlag
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) xc.purple else Color.Transparent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { if (yearlyFlag) onSelectYearly() else onSelectMonthly() }
                        .testTag("audit_toggle_${label.lowercase()}")
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (selected) xc.onAccent else xc.textSecondary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = xc.glassBg,
            border = BorderStroke(1.dp, xc.glassBorder),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onExport)
                .testTag("audit_export_csv_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Rounded.Download, contentDescription = "Export CSV", tint = xc.mint, modifier = Modifier.size(16.dp))
                Text("Export CSV", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
            }
        }
    }
}

@Composable
private fun AuditMiniTag(text: String, accent: Color, modifier: Modifier = Modifier) {
    val xc = LocalXpendColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(xc.glassSubtle)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
