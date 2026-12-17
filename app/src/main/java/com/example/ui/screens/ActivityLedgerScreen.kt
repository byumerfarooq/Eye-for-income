package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditEngine
import com.example.data.CurrencyOption
import com.example.data.DailyTransactionGroup
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.FinancialAccount
import com.example.data.TxStatus
import com.example.data.UiState
import com.example.data.XpendTxType
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.XpendTransactionRow
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors

@Composable
fun ActivityLedgerScreen(
    dailyGroupsState: UiState<List<DailyTransactionGroup>>,
    accountsById: Map<String, FinancialAccount>,
    categoriesById: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    searchQuery: String,
    activeTypeFilter: XpendTxType?,
    onSearchQueryChange: (String) -> Unit,
    onSelectTypeFilter: (XpendTxType?) -> Unit,
    onOpenAddModal: () -> Unit,
    onSelectTransaction: (FinanceTransaction) -> Unit,
    topInset: Dp = 0.dp,
    bottomInset: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val strings = LocalAppStrings.current
    var gridView by remember { mutableStateOf(false) }

    val groups = (dailyGroupsState as? UiState.Success)?.data.orEmpty()
    val totalCount = remember(groups) { groups.sumOf { it.entries.size } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp + topInset, bottom = 110.dp + bottomInset),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.tabLedger,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = xc.textPrimary
                    )
                    Text(
                        text = "$totalCount transactions",
                        fontSize = 11.sp,
                        color = xc.textSecondary
                    )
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
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { gridView = !gridView }
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)) {
                            Icon(
                                imageVector = if (gridView) Icons.Rounded.ViewList else Icons.Rounded.GridView,
                                contentDescription = if (gridView) strings.homeListView else strings.homeGridView,
                                tint = xc.mint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = xc.lime,
                        border = BorderStroke(1.dp, xc.glassBorderStrong),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenAddModal)
                            .testTag("activity_add_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = xc.onLime, modifier = Modifier.size(16.dp))
                            Text("Add", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = xc.onLime)
                        }
                    }
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(strings.searchPlaceholder, fontSize = 12.sp, color = xc.textSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = xc.textSecondary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = xc.textSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = xc.inputBg,
                    unfocusedContainerColor = xc.inputBg,
                    focusedBorderColor = xc.purple,
                    unfocusedBorderColor = xc.glassBorder,
                    focusedTextColor = xc.textPrimary,
                    unfocusedTextColor = xc.textPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("activity_search_input")
            )
        }

        // Horizontal type filter chips
        item {
            val filters: List<Pair<XpendTxType?, String>> = listOf(
                null to "All",
                XpendTxType.INCOME to "Income",
                XpendTxType.EXPENSE to "Expense",
                XpendTxType.TRANSFER to "Transfer",
                XpendTxType.SAVINGS to "Savings",
                XpendTxType.INVESTMENT to "Invest",
                XpendTxType.LOAN_REPAYMENT to "Loan"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                filters.forEach { (typeVal, label) ->
                    val selected = activeTypeFilter == typeVal
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) xc.lime else xc.glassBg,
                        border = BorderStroke(1.dp, if (selected) xc.glassBorderStrong else xc.glassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSelectTypeFilter(typeVal) }
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) xc.onLime else xc.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (groups.isEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("📒", fontSize = 30.sp)
                        Text(
                            text = "No entries yet",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.textPrimary
                        )
                        Text(
                            text = "Try another filter or add an entry manually, by chat, or by voice.",
                            fontSize = 11.5.sp,
                            color = xc.textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        CtaGradientButton(
                            text = "+ Add First Entry",
                            onClick = onOpenAddModal,
                            modifier = Modifier.width(190.dp)
                        )
                    }
                }
            }
        } else {
            items(groups, key = { it.dayKey }) { group ->
                GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = group.headerLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.cyan
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (group.incomeSubtotal > 0.0) {
                                Text(
                                    text = "+${AuditEngine.formatMoney(group.incomeSubtotal, currency)}",
                                    style = LedgerTypography.axisLabel,
                                    color = xc.mint
                                )
                            }
                            if (group.expenseSubtotal > 0.0) {
                                Text(
                                    text = "-${AuditEngine.formatMoney(group.expenseSubtotal, currency)}",
                                    style = LedgerTypography.axisLabel,
                                    color = xc.expenseInk
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (gridView) {
                        val chunked = group.entries.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            chunked.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    pair.forEach { tx ->
                                        val xType = tx.resolvedXpendType()
                                        val isInc = xType == XpendTxType.INCOME
                                        val isNeutral = xType == XpendTxType.TRANSFER || xType == XpendTxType.SAVINGS || xType == XpendTxType.INVESTMENT
                                        val color = when {
                                            tx.resolvedStatus() != TxStatus.COMPLETED -> xc.textMuted
                                            isInc -> xc.mint
                                            isNeutral -> xc.cyan
                                            else -> xc.expenseInk
                                        }
                                        val catName = categoriesById[tx.categoryId]?.name ?: tx.categoryName
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(xc.glassSubtle)
                                                .clickable { onSelectTransaction(tx) }
                                                .padding(9.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = tx.displayTitle(catName),
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = xc.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${if (isInc) "+" else if (isNeutral) "⇄ " else "-"}${AuditEngine.formatMoney(tx.amount, currency)}",
                                                style = LedgerTypography.rowAmount.copy(fontSize = 12.sp),
                                                color = color
                                            )
                                        }
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            group.entries.forEach { tx ->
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
}
