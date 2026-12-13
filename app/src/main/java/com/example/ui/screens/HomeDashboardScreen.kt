package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditEngine
import com.example.data.AuditPeriodSummary
import com.example.data.CategoryMonthlySummary
import com.example.data.CurrencyOption
import com.example.data.FinanceTransaction
import com.example.data.FinancialAccount
import com.example.data.FinancialStage
import com.example.data.MonthlyOverviewStats
import com.example.data.SavingsGoal
import com.example.data.TxStatus
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.XpendTxType
import com.example.data.YearMonthKey
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.InteractiveDonutChartCanvas
import com.example.ui.components.Wallet3DCanvas
import com.example.ui.components.XpendTransactionRow
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors

@Composable
fun HomeDashboardScreen(
    selectedMonth: YearMonthKey,
    userProfile: UserProfile?,
    totalLiquidBalance: Double,
    totalSavingsBalance: Double,
    auditSummary: AuditPeriodSummary,
    monthlyOverviewState: UiState<MonthlyOverviewStats>,
    monthTransactionsState: UiState<List<FinanceTransaction>>,
    accountsById: Map<String, FinancialAccount>,
    categoriesById: Map<String, com.example.data.FinanceCategory>,
    primaryGoal: SavingsGoal?,
    currency: CurrencyOption,
    financialStage: FinancialStage,
    isGridView: Boolean,
    isolatedCategoryName: String?,
    alertsCount: Int,
    onToggleGridView: () -> Unit,
    onToggleIsolateCategory: (String) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenAlerts: () -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onOpenAudit: () -> Unit,
    onOpenCategoryAudit: (String) -> Unit,
    onOpenPlanning: () -> Unit,
    onSelectTransaction: (FinanceTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val strings = LocalAppStrings.current

    val overview = (monthlyOverviewState as? UiState.Success)?.data
    val monthTxs = (monthTransactionsState as? UiState.Success)?.data.orEmpty()
    val expenseCategories = overview?.categorySummaries?.filter { it.spent > 0.0 }.orEmpty()
    val monthExpenseTxs = monthTxs.filter {
        it.resolvedStatus() == TxStatus.COMPLETED && it.resolvedXpendType() == XpendTxType.EXPENSE
    }
    val isolatedTxs = if (isolatedCategoryName != null) {
        monthExpenseTxs.filter {
            val catName = categoriesById[it.categoryId]?.name ?: it.categoryName
            catName.equals(isolatedCategoryName, ignoreCase = true)
        }
    } else {
        monthExpenseTxs.take(6)
    }

    val firstName = userProfile?.displayName?.trim()?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() } ?: "Friend"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Your Money 💰",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = xc.textPrimary,
                        maxLines = 1
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Welcome back, $firstName",
                            fontSize = 11.5.sp,
                            color = xc.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = xc.mint.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = financialStage.badgeText,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = xc.mint,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = xc.glassBg,
                        border = BorderStroke(1.dp, xc.glassBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleGridView)
                            .testTag("home_view_toggle_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isGridView) Icons.Rounded.ViewList else Icons.Rounded.GridView,
                                contentDescription = if (isGridView) strings.homeListView else strings.homeGridView,
                                tint = xc.cyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isGridView) strings.homeListView else strings.homeGridView,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = xc.textPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Box {
                        Surface(
                            shape = CircleShape,
                            color = xc.glassBg,
                            border = BorderStroke(1.dp, xc.glassBorder),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenAlerts)
                                .testTag("alerts_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Alerts",
                                    tint = xc.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        if (alertsCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(xc.rose)
                            )
                        }
                    }
                }
            }
        }

        // Month selector strip
        item {
            GlassCard(
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPreviousMonth, modifier = Modifier.size(44.dp).testTag("home_prev_month")) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month", tint = xc.textPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(selectedMonth.displayLabel(), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                        Text("${monthExpenseTxs.size} posted expenses", fontSize = 10.sp, color = xc.textSecondary)
                    }
                    IconButton(onClick = onNextMonth, modifier = Modifier.size(44.dp).testTag("home_next_month")) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month", tint = xc.textPrimary)
                    }
                }
            }
        }

        // Hero Liquid Balance Card with 3D Wallet Canvas
        item {
            HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TOTAL LIQUID BALANCE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = xc.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = AuditEngine.formatMoney(totalLiquidBalance, currency),
                            style = LedgerTypography.heroAmount,
                            color = xc.mint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = (if (auditSummary.netCashMovement >= 0) xc.mint else xc.rose).copy(alpha = 0.16f)
                        ) {
                            val sign = if (auditSummary.netCashMovement >= 0) "↗ +" else "↘ "
                            Text(
                                text = "$sign${AuditEngine.formatMoney(auditSummary.netCashMovement, currency)} net (${selectedMonth.shortLabel()})",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (auditSummary.netCashMovement >= 0) xc.mint else xc.rose,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Wallet3DCanvas()
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = xc.glassSubtle,
                        border = BorderStroke(1.dp, xc.glassBorderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onAddIncome)
                            .testTag("home_add_money_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("↓ Add Money", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = xc.glassSubtle,
                        border = BorderStroke(1.dp, xc.glassBorderStrong),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onAddExpense)
                            .testTag("home_send_money_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("↑ Log Spend", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.rose)
                        }
                    }
                }
            }
        }

        // 3-Column KPI Grid: Income / Expenses / Savings
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeKpiBox(
                    title = "INCOME",
                    amount = AuditEngine.formatMoney(auditSummary.income, currency),
                    accent = xc.mint,
                    modifier = Modifier.weight(1f)
                )
                HomeKpiBox(
                    title = "EXPENSES",
                    amount = AuditEngine.formatMoney(auditSummary.expenses, currency),
                    accent = xc.rose,
                    modifier = Modifier.weight(1f)
                )
                HomeKpiBox(
                    title = "SAVINGS",
                    amount = AuditEngine.formatMoney(totalSavingsBalance, currency),
                    accent = xc.purple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Expenses Breakdown Card (Interactive Donut + List/Grid + Category Drill-Down)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "${strings.monthlyExpensesTitle} • ${selectedMonth.shortLabel()}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tap slice or row to isolate • Audit for ledger",
                            fontSize = 10.5.sp,
                            color = xc.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = xc.purple.copy(alpha = 0.16f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onOpenAudit)
                    ) {
                        Text(
                            text = "Audit →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.purple,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (expenseCategories.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(xc.glassSubtle)
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🧾", fontSize = 26.sp)
                        Text(
                            text = strings.noExpensesThisMonth,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = xc.textPrimary
                        )
                        Text(
                            text = "Log an expense manually, via AI Chat, or via Voice to see category insights.",
                            fontSize = 11.sp,
                            color = xc.textSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        CtaGradientButton(
                            text = "+ Log Expense",
                            onClick = onAddExpense,
                            modifier = Modifier.width(180.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InteractiveDonutChartCanvas(
                            breakdown = expenseCategories,
                            totalExpensesPkr = auditSummary.expenses,
                            currency = currency,
                            isolatedCategoryName = isolatedCategoryName,
                            onToggleCategory = onToggleIsolateCategory
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            expenseCategories.take(5).forEach { catSum ->
                                val isIsolated = isolatedCategoryName == catSum.category.name
                                val catColor = Color(catSum.category.colorHex)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isIsolated) catColor.copy(alpha = 0.16f) else xc.glassSubtle)
                                        .clickable { onToggleIsolateCategory(catSum.category.name) }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(catColor))
                                        Text(
                                            text = catSum.category.name,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = xc.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${catSum.sharePct}%",
                                        style = LedgerTypography.axisLabel,
                                        fontWeight = FontWeight.Bold,
                                        color = catColor
                                    )
                                }
                            }
                        }
                    }

                    if (isolatedCategoryName != null) {
                        val isolatedSummary = expenseCategories.firstOrNull { it.category.name == isolatedCategoryName }
                        if (isolatedSummary != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(xc.glassSubtle)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Focused: ${isolatedSummary.category.name} (${AuditEngine.formatMoney(isolatedSummary.spent, currency)})",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = xc.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                Text(
                                    text = "Drill Audit →",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = xc.cyan,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onOpenCategoryAudit(isolatedSummary.category.name) }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Expenses of the Month (Grid View or List View toggle)
        if (monthExpenseTxs.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isolatedCategoryName != null) "$isolatedCategoryName Entries" else "Month Expenses (${monthExpenseTxs.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary
                        )
                        Text(
                            text = if (isGridView) "Grid View" else "List View",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = xc.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    if (isGridView) {
                        val chunked = isolatedTxs.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            chunked.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { tx ->
                                        val catName = categoriesById[tx.categoryId]?.name ?: tx.categoryName
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(xc.glassSubtle)
                                                .clickable { onSelectTransaction(tx) }
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = tx.displayTitle(catName),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = xc.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = catName,
                                                fontSize = 10.sp,
                                                color = xc.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "-${AuditEngine.formatMoney(tx.amount, currency)}",
                                                style = LedgerTypography.rowAmount,
                                                color = xc.rose
                                            )
                                        }
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            isolatedTxs.forEach { tx ->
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

        // Primary Savings Goal Card
        if (primaryGoal != null) {
            item {
                val pct = ((primaryGoal.savedAmount / primaryGoal.targetAmount.coerceAtLeast(1.0)) * 100.0).toInt().coerceIn(0, 100)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenPlanning
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MONTHLY GOAL TRACKER", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = xc.purple)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(primaryGoal.name, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                            Text("Target ${primaryGoal.deadline}", fontSize = 10.5.sp, color = xc.textSecondary)
                        }
                        Text("$pct%", style = LedgerTypography.cardAmount, color = xc.mint)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(xc.textSecondary.copy(alpha = 0.16f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(pct / 100f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(listOf(xc.purple, xc.mint)))
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(AuditEngine.formatMoney(primaryGoal.savedAmount, currency), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.mint)
                        Text("Goal ${AuditEngine.formatMoney(primaryGoal.targetAmount, currency)}", fontSize = 11.sp, color = xc.textSecondary)
                    }
                }
            }
        }

        // Bottom Insights & Audit CTA
        item {
            CtaGradientButton(
                text = "🚀 View Financial Insights & Audit Reports",
                onClick = onOpenAudit,
                modifier = Modifier.fillMaxWidth().testTag("home_open_audit_cta")
            )
        }
    }
}

@Composable
private fun HomeKpiBox(
    title: String,
    amount: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    GlassCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(10.dp)
    ) {
        Text(
            text = title,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = xc.textSecondary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = amount,
            style = LedgerTypography.rowAmount.copy(fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
