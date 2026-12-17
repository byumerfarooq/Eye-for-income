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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditEngine
import com.example.data.AuditPeriodSummary
import com.example.data.BudgetAllocationRow
import com.example.data.CurrencyOption
import com.example.data.FinancialStage
import com.example.data.KamaitiGroup
import com.example.data.SavingsGoal
import com.example.data.UiState
import com.example.data.YearMonthKey
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.sheets.BudgetAmountDialog
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors
import java.util.UUID

@Composable
fun PlanningKamaitiScreen(
    selectedMonth: YearMonthKey,
    auditSummary: AuditPeriodSummary,
    financialStage: FinancialStage,
    kamaitiGroup: KamaitiGroup?,
    savingsGoals: List<SavingsGoal>,
    budgetRowsState: UiState<List<BudgetAllocationRow>>,
    monthlyTargetBudget: Double,
    currency: CurrencyOption,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onUpdateCategoryBudget: (categoryId: String, amountPkr: Double) -> Unit,
    onCopyPreviousMonth: () -> Unit,
    onApplyRecurringAndLoans: () -> Unit,
    onOpenCategoryManager: () -> Unit,
    onSaveSavingsGoal: (SavingsGoal) -> Unit,
    onDeleteSavingsGoal: (String) -> Unit,
    onSaveKamaiti: (KamaitiGroup) -> Unit,
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val strings = LocalAppStrings.current

    var editingBudgetRow by remember { mutableStateOf<BudgetAllocationRow?>(null) }
    var editingGoal by remember { mutableStateOf<SavingsGoal?>(null) }
    var showNewGoalDialog by remember { mutableStateOf(false) }
    var pendingDeleteGoal by remember { mutableStateOf<SavingsGoal?>(null) }
    var showEditKamaiti by remember { mutableStateOf(false) }

    val budgetRows = (budgetRowsState as? UiState.Success)?.data.orEmpty()
    val allocatedTotal = remember(budgetRows) { budgetRows.sumOf { it.allocatedAmount } }
    val safeSurplus = auditSummary.income - auditSummary.expenses - auditSummary.savings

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
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("Goals & Kamaiti", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                    Text("Savings targets, pools & monthly allocations", fontSize = 11.sp, color = xc.textSecondary)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = xc.lime,
                    border = BorderStroke(1.dp, xc.glassBorderStrong),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenCategoryManager)
                        .testTag("planning_manage_categories_button")
                ) {
                    Text(
                        text = strings.manageCategories,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = xc.onLime,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        item {
            HeroBalanceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("AVAILABLE BALANCE", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                    Surface(shape = RoundedCornerShape(999.dp), color = xc.lime.copy(alpha = 0.28f)) {
                        Text(
                            text = financialStage.label,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = AuditEngine.formatMoney(safeSurplus, currency),
                    style = LedgerTypography.heroAmount,
                    color = if (safeSurplus >= 0.0) xc.mint else xc.expenseInk
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = financialStage.guidance,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = xc.textSecondary
                )
            }
        }

        item {
            val kam = kamaitiGroup ?: KamaitiGroup(active = false)
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("KAMAITI / SAVINGS POOL", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = xc.mint)
                        Text(
                            text = if (kam.active) kam.groupName else "No active Kamaiti pool",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = xc.glassSubtle,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showEditKamaiti = true }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Kamaiti", tint = xc.mint, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.mint)
                        }
                    }
                }
                if (kam.active) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val ratio = (kam.monthsPaid.toFloat() / kam.totalMonths.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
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
                                .background(xc.lime)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Paid ${kam.monthsPaid}/${kam.totalMonths} turns", fontSize = 11.sp, color = xc.textSecondary)
                        Text("Receivable: ${AuditEngine.formatMoney(kam.accruedReceivable, currency)}", style = LedgerTypography.rowAmount.copy(fontSize = 12.sp), color = xc.mint)
                    }
                    Text("Payout: ${kam.payoutMonth} • Pool ${AuditEngine.formatMoney(kam.totalPool, currency)}", fontSize = 10.5.sp, color = xc.textSecondary)
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Savings Goals (${savingsGoals.size})", fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = xc.mint.copy(alpha = 0.16f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showNewGoalDialog = true }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = xc.mint, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Goal", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.mint)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (savingsGoals.isEmpty()) {
                    Text("No savings goals yet. Tap + Goal to create one.", fontSize = 11.5.sp, color = xc.textSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        savingsGoals.forEach { goal ->
                            val pct = ((goal.savedAmount / goal.targetAmount.coerceAtLeast(1.0)) * 100.0).toInt().coerceIn(0, 100)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(xc.glassSubtle)
                                    .clickable { editingGoal = goal }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(goal.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                                        Text("${AuditEngine.formatMoney(goal.savedAmount, currency)} / ${AuditEngine.formatMoney(goal.targetAmount, currency)} • ${goal.deadline}", fontSize = 10.5.sp, color = xc.textSecondary)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("$pct%", style = LedgerTypography.axisLabel, fontWeight = FontWeight.Bold, color = xc.mint)
                                        IconButton(onClick = { pendingDeleteGoal = goal }, modifier = Modifier.size(36.dp)) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${goal.name}", tint = xc.rose, modifier = Modifier.size(17.dp))
                                        }
                                    }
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
                                            .fillMaxWidth(pct / 100f)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(xc.lime)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPreviousMonth, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month", tint = xc.textPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${selectedMonth.displayLabel()} Budgets", fontSize = 14.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                        Text(
                            text = "Allocated ${AuditEngine.formatMoney(allocatedTotal, currency)} / Cap ${AuditEngine.formatMoney(monthlyTargetBudget, currency)}",
                            fontSize = 10.5.sp,
                            color = xc.textSecondary
                        )
                    }
                    IconButton(onClick = onNextMonth, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month", tint = xc.textPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = xc.glassSubtle,
                        border = BorderStroke(1.dp, xc.glassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onCopyPreviousMonth)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = xc.mint, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Copy Last Month", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = xc.glassSubtle,
                        border = BorderStroke(1.dp, xc.glassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onApplyRecurringAndLoans)
                            .testTag("apply_recurring_loans_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Repeat, contentDescription = null, tint = xc.mint, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(strings.applyRecurringLoansLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        items(budgetRows, key = { it.category.id }) { row ->
            val cat = row.category
            val catColor = Color(cat.colorHex)
            val ratio = if (row.allocatedAmount > 0.0) (row.spentThisMonth / row.allocatedAmount).toFloat().coerceIn(0f, 1f) else 0f
            val overBudget = row.allocatedAmount > 0.0 && row.spentThisMonth > row.allocatedAmount

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                contentPadding = PaddingValues(12.dp),
                onClick = { editingBudgetRow = row }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(catColor))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = cat.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = xc.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (cat.recurring) {
                                    Text("FIXED", fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.purple, maxLines = 1, softWrap = false)
                                }
                                if (cat.loan) {
                                    Text("LOAN", fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, color = xc.amber, maxLines = 1, softWrap = false)
                                }
                            }
                            Text(
                                text = "Spent ${AuditEngine.formatMoney(row.spentThisMonth, currency)}",
                                fontSize = 10.5.sp,
                                color = if (overBudget) xc.rose else xc.textSecondary
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (row.allocatedAmount > 0.0) AuditEngine.formatMoney(row.allocatedAmount, currency) else strings.tapToAllocate,
                            style = LedgerTypography.rowAmount.copy(fontSize = 12.5.sp),
                            color = if (row.allocatedAmount > 0.0) xc.mint else xc.cyan
                        )
                        if (row.allocatedAmount > 0.0) {
                            val diff = row.allocatedAmount - row.spentThisMonth
                            Text(
                                text = if (diff >= 0) "${AuditEngine.formatMoney(diff, currency)} left" else "${AuditEngine.formatMoney(-diff, currency)} over",
                                fontSize = 10.sp,
                                color = if (diff >= 0) xc.textSecondary else xc.rose
                            )
                        }
                    }
                }
                if (row.allocatedAmount > 0.0) {
                    Spacer(modifier = Modifier.height(7.dp))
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
                                .background(if (overBudget) xc.rose else xc.lime)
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

    if (showNewGoalDialog || editingGoal != null) {
        GoalEditorDialog(
            existing = editingGoal,
            currency = currency,
            onDismiss = {
                showNewGoalDialog = false
                editingGoal = null
            },
            onSave = { goal ->
                onSaveSavingsGoal(goal)
                showNewGoalDialog = false
                editingGoal = null
            }
        )
    }

    pendingDeleteGoal?.let { goal ->
        AlertDialog(
            onDismissRequest = { pendingDeleteGoal = null },
            containerColor = xc.glassElevated,
            title = { Text("${strings.deleteEntryConfirmTitle} (\"${goal.name}\")", color = xc.textPrimary) },
            text = { Text("Remove this savings goal from Planning?", color = xc.textSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSavingsGoal(goal.id)
                        pendingDeleteGoal = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(strings.deleteLabel) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteGoal = null }) { Text(strings.cancel) }
            }
        )
    }

    if (showEditKamaiti) {
        KamaitiEditorDialog(
            existing = kamaitiGroup ?: KamaitiGroup(),
            currency = currency,
            onDismiss = { showEditKamaiti = false },
            onSave = { updated ->
                onSaveKamaiti(updated)
                showEditKamaiti = false
            }
        )
    }
}

@Composable
private fun GoalEditorDialog(
    existing: SavingsGoal?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (SavingsGoal) -> Unit
) {
    val xc = LocalXpendColors.current
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var savedText by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.savedAmount > 0.0) {
                AuditEngine.convertFromPkr(existing.savedAmount, currency.code).toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }
    var targetText by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.targetAmount > 0.0) {
                AuditEngine.convertFromPkr(existing.targetAmount, currency.code).toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }
    var deadline by remember(existing) { mutableStateOf(existing?.deadline ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = { Text(if (existing == null) "New Savings Goal" else "Edit Goal", color = xc.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        validationError = null
                    },
                    label = { Text("Goal Name") },
                    placeholder = { Text("e.g. Emergency Fund", color = xc.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = savedText,
                    onValueChange = { savedText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Saved (${currency.code})") },
                    placeholder = { Text("0", color = xc.textMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetText,
                    onValueChange = {
                        targetText = it.filter { ch -> ch.isDigit() || ch == '.' }
                        validationError = null
                    },
                    label = { Text("Target (${currency.code})") },
                    placeholder = { Text("e.g. 500000", color = xc.textMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text("Target Deadline") },
                    placeholder = { Text("e.g. Dec 2027", color = xc.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                if (validationError != null) {
                    Text(validationError ?: "", fontSize = 11.sp, color = xc.rose)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val parsedTarget = targetText.toDoubleOrNull() ?: 0.0
                    if (trimmedName.isEmpty()) {
                        validationError = "Enter a goal name."
                        return@Button
                    }
                    if (parsedTarget <= 0.0) {
                        validationError = "Enter a positive target amount."
                        return@Button
                    }
                    val savedPkr = AuditEngine.convertToPkr(savedText.toDoubleOrNull() ?: 0.0, currency.code)
                    val targetPkr = AuditEngine.convertToPkr(parsedTarget, currency.code)
                    onSave(
                        SavingsGoal(
                            id = existing?.id ?: "goal-${UUID.randomUUID().toString().take(6)}",
                            name = trimmedName,
                            savedAmount = savedPkr,
                            targetAmount = targetPkr,
                            deadline = deadline.trim().ifBlank { "Flexible" },
                            deadlineNote = existing?.deadlineNote.orEmpty()
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun KamaitiEditorDialog(
    existing: KamaitiGroup,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (KamaitiGroup) -> Unit
) {
    val xc = LocalXpendColors.current
    var active by remember(existing) { mutableStateOf(existing.active) }
    var groupName by remember(existing) { mutableStateOf(if (existing.active) existing.groupName else "") }
    var monthlyContrib by remember(existing) {
        mutableStateOf(
            if (existing.monthlyContribution > 0.0) {
                AuditEngine.convertFromPkr(existing.monthlyContribution, currency.code)
                    .toBigDecimal().stripTrailingZeros().toPlainString()
            } else ""
        )
    }
    var paid by remember(existing) { mutableStateOf(if (existing.monthsPaid > 0) existing.monthsPaid.toString() else "") }
    var total by remember(existing) { mutableStateOf(if (existing.totalMonths > 0) existing.totalMonths.toString() else "") }
    var payoutMonth by remember(existing) { mutableStateOf(if (existing.active) existing.payoutMonth else "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = xc.glassElevated,
        title = { Text("Kamaiti Pool Settings", color = xc.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Pool Active", color = xc.textPrimary, fontWeight = FontWeight.SemiBold)
                    Switch(checked = active, onCheckedChange = { active = it })
                }
                OutlinedTextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Pool Name") },
                    placeholder = { Text("e.g. Family Kamaiti", color = xc.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = monthlyContrib,
                    onValueChange = { monthlyContrib = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Monthly Contribution (${currency.code})") },
                    placeholder = { Text("0", color = xc.textMuted) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = paid,
                        onValueChange = { paid = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Months Paid") },
                        placeholder = { Text("0", color = xc.textMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = total,
                        onValueChange = { total = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Total Months") },
                        placeholder = { Text("10", color = xc.textMuted) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = payoutMonth,
                    onValueChange = { payoutMonth = it },
                    label = { Text("Payout Turn / Month") },
                    placeholder = { Text("e.g. Dec 2027", color = xc.textMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = xc.textPrimary, unfocusedTextColor = xc.textPrimary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mContrib = AuditEngine.convertToPkr(monthlyContrib.toDoubleOrNull() ?: 0.0, currency.code)
                    val mTotal = (total.toIntOrNull() ?: 10).coerceAtLeast(1)
                    val mPaid = (paid.toIntOrNull() ?: 0).coerceIn(0, mTotal)
                    onSave(
                        existing.copy(
                            active = active,
                            groupName = groupName.trim().ifBlank { "Community Pool" },
                            monthlyContribution = mContrib,
                            totalPool = mContrib * mTotal,
                            monthsPaid = mPaid,
                            totalMonths = mTotal,
                            payoutMonth = payoutMonth.trim().ifBlank { "TBD" },
                            accruedReceivable = mContrib * mPaid
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
