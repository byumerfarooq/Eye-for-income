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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditEngine
import com.example.data.AuditPeriodSummary
import com.example.data.BudgetAllocationRow
import com.example.data.CurrencyOption
import com.example.data.UiState
import com.example.data.YearMonthKey
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.sheets.BudgetAmountDialog
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors

@Composable
fun BudgetsScreen(
    selectedMonth: YearMonthKey,
    budgetRowsState: UiState<List<BudgetAllocationRow>>,
    auditSummary: AuditPeriodSummary,
    monthlyTargetBudget: Double,
    currency: CurrencyOption,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onUpdateCategoryBudget: (categoryId: String, amountPkr: Double) -> Unit,
    onCopyPreviousMonth: () -> Unit,
    onApplyRecurringAndLoans: () -> Unit,
    onOpenCategoryManager: () -> Unit,
    onOpenPlanning: () -> Unit,
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val strings = LocalAppStrings.current

    var editingBudgetRow by remember { mutableStateOf<BudgetAllocationRow?>(null) }

    val budgetRows = (budgetRowsState as? UiState.Success)?.data.orEmpty()
    val allocatedTotal = remember(budgetRows) { budgetRows.sumOf { it.allocatedAmount } }
    val spentInCategories = remember(budgetRows) { budgetRows.sumOf { it.spentThisMonth } }
    val totalSpent = if (auditSummary.expenses > 0.0) auditSummary.expenses else spentInCategories
    val effectiveBudgetTotal = if (allocatedTotal > 0.0) allocatedTotal else monthlyTargetBudget
    val overallDiff = effectiveBudgetTotal - totalSpent
    val overallOver = effectiveBudgetTotal > 0.0 && totalSpent > effectiveBudgetTotal
    val overallRatio = if (effectiveBudgetTotal > 0.0) (totalSpent / effectiveBudgetTotal).toFloat().coerceIn(0f, 1f) else 0f
    val budgetedCount = remember(budgetRows) { budgetRows.count { it.allocatedAmount > 0.0 } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 14.dp,
            end = 14.dp,
            top = 8.dp + topInset,
            bottom = 110.dp + bottomInset
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Screen Header + Manage Categories CTA
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = strings.tabBudgets,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = xc.textPrimary
                    )
                    Text(
                        text = "Category limits and monthly spending",
                        fontSize = 11.sp,
                        color = xc.textSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = xc.lime,
                    border = BorderStroke(1.dp, xc.glassBorderStrong),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenCategoryManager)
                        .testTag("budgets_manage_categories_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = xc.onLime,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.manageCategories,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.onLime
                        )
                    }
                }
            }
        }

        // Month Switcher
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
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier.size(48.dp).testTag("budgets_prev_month")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                            tint = xc.textPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = selectedMonth.displayLabel(),
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary
                        )
                        Text(
                            text = "$budgetedCount of ${budgetRows.size} categories budgeted",
                            fontSize = 10.5.sp,
                            color = xc.textSecondary
                        )
                    }
                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.size(48.dp).testTag("budgets_next_month")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next month",
                            tint = xc.textPrimary
                        )
                    }
                }
            }
        }

        // Summary Banner
        item {
            HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MONTHLY BUDGET",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp,
                        color = xc.textSecondary
                    )
                    if (effectiveBudgetTotal > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (overallOver) xc.rose.copy(alpha = 0.16f) else xc.lime.copy(alpha = 0.28f)
                        ) {
                            Text(
                                text = if (overallOver) {
                                    "${AuditEngine.formatMoney(-overallDiff, currency)} ${strings.overLabel}"
                                } else {
                                    "${AuditEngine.formatMoney(overallDiff, currency)} ${strings.remainingLabel}"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (overallOver) xc.rose else xc.textPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = AuditEngine.formatMoney(totalSpent, currency),
                    style = LedgerTypography.heroAmount,
                    color = if (overallOver) xc.rose else xc.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (allocatedTotal > 0.0) {
                        "spent of ${AuditEngine.formatMoney(allocatedTotal, currency)} category budgets"
                    } else if (monthlyTargetBudget > 0.0) {
                        "spent of ${AuditEngine.formatMoney(monthlyTargetBudget, currency)} monthly limit"
                    } else {
                        "Tap any category below to set a monthly budget"
                    },
                    fontSize = 11.5.sp,
                    color = xc.textSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(xc.textSecondary.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(overallRatio)
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (overallOver) xc.rose else xc.lime)
                    )
                }
                if (monthlyTargetBudget > 0.0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Monthly cap: ${AuditEngine.formatMoney(monthlyTargetBudget, currency)}",
                            fontSize = 10.5.sp,
                            color = xc.textSecondary
                        )
                        if (allocatedTotal > 0.0) {
                            Text(
                                text = "Budgeted: ${AuditEngine.formatMoney(allocatedTotal, currency)}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = xc.mint
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = xc.glassBg,
                    border = BorderStroke(1.dp, xc.glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCopyPreviousMonth)
                        .testTag("budgets_copy_prev_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = xc.mint,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Copy Last Month",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = xc.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = xc.glassBg,
                    border = BorderStroke(1.dp, xc.glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onApplyRecurringAndLoans)
                        .testTag("apply_recurring_loans_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Repeat,
                            contentDescription = null,
                            tint = xc.mint,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.applyRecurringLoansLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = xc.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Category Budgets List
        if (budgetRows.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No expense categories yet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary
                        )
                        Text(
                            text = "Add or restore categories to set monthly budgets and track spending.",
                            fontSize = 11.5.sp,
                            color = xc.textSecondary
                        )
                    }
                }
            }
        } else {
            items(budgetRows, key = { it.category.id }) { row ->
                val cat = row.category
                val catColor = Color(cat.colorHex)
                val ratio = if (row.allocatedAmount > 0.0) {
                    (row.spentThisMonth / row.allocatedAmount).toFloat().coerceIn(0f, 1f)
                } else 0f
                val overBudget = row.allocatedAmount > 0.0 && row.spentThisMonth > row.allocatedAmount

                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_category_card_${cat.id}"),
                    cornerRadius = 16.dp,
                    borderColor = if (overBudget) xc.rose.copy(alpha = 0.65f) else xc.glassBorder,
                    contentPadding = PaddingValues(13.dp),
                    onClick = { editingBudgetRow = row }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp),
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(catColor)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = cat.name,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = xc.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (cat.recurring) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = xc.glassSubtle
                                        ) {
                                            Text(
                                                text = "FIXED",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = xc.mint,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                    if (cat.loan) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = xc.glassSubtle
                                        ) {
                                            Text(
                                                text = "LOAN",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = xc.amber,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${strings.spentLabel}: ${AuditEngine.formatMoney(row.spentThisMonth, currency)}",
                                    fontSize = 11.sp,
                                    color = if (overBudget) xc.rose else xc.textSecondary
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (row.allocatedAmount > 0.0) {
                                    AuditEngine.formatMoney(row.allocatedAmount, currency)
                                } else {
                                    strings.tapToAllocate
                                },
                                style = LedgerTypography.rowAmount.copy(fontSize = 13.sp),
                                color = if (row.allocatedAmount > 0.0) xc.textPrimary else xc.mint
                            )
                            if (row.allocatedAmount > 0.0) {
                                val diff = row.allocatedAmount - row.spentThisMonth
                                Text(
                                    text = if (diff >= 0.0) {
                                        "${AuditEngine.formatMoney(diff, currency)} ${strings.remainingLabel}"
                                    } else {
                                        "${AuditEngine.formatMoney(-diff, currency)} ${strings.overLabel}"
                                    },
                                    fontSize = 10.5.sp,
                                    fontWeight = if (overBudget) FontWeight.Bold else FontWeight.Medium,
                                    color = if (overBudget) xc.rose else xc.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(xc.textSecondary.copy(alpha = 0.16f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (overBudget) xc.rose else xc.lime)
                        )
                    }
                }
            }
        }

        // Shortcut Card to Goals & Kamaiti
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("budgets_open_planning_card"),
                cornerRadius = 18.dp,
                onClick = onOpenPlanning
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = xc.lime,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = xc.onLime,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Goals & Kamaiti",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = xc.textPrimary
                            )
                            Text(
                                text = "Track savings goals and group pools",
                                fontSize = 11.sp,
                                color = xc.textSecondary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = xc.lime
                    ) {
                        Text(
                            text = "Open →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.onLime,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }

    editingBudgetRow?.let { target ->
        val displayInitial = AuditEngine.convertFromPkr(target.allocatedAmount, currency.code)
        BudgetAmountDialog(
            title = "${target.category.name} Budget",
            subtitle = "Set monthly budget for ${selectedMonth.displayLabel()} (${currency.code})",
            initialAmount = displayInitial,
            currency = currency,
            onDismiss = { editingBudgetRow = null },
            onSave = { displayAmt ->
                val pkrAmt = AuditEngine.convertToPkr(displayAmt, currency.code)
                onUpdateCategoryBudget(target.category.id, pkrAmt)
                editingBudgetRow = null
            }
        )
    }
}
