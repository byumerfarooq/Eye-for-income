package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnnualOverviewStats
import com.example.data.CurrencyOption
import com.example.data.UiState
import com.example.ui.components.AnnualBarChart
import com.example.ui.components.AnnualTrendLineChart
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LedgerEmptyState
import com.example.ui.components.PeriodSwitcherCard
import com.example.ui.components.categoryIconFor
import com.example.ui.components.formatCurrency
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalFinControlColors

@Composable
fun AnnualTab(
    selectedYear: Int,
    annualState: UiState<AnnualOverviewStats>,
    currency: CurrencyOption,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PeriodSwitcherCard(
                label = selectedYear.toString(),
                subtitle = strings.tabAnnual,
                onPrevious = onPreviousYear,
                onNext = onNextYear,
                prevTag = "annual_prev_year_button",
                nextTag = "annual_next_year_button"
            )
        }

        when (annualState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is UiState.Error -> {
                item { ErrorBannerCard(annualState.message) }
            }

            is UiState.Success -> {
                val stats = annualState.data

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnnualKpiTile(
                                title = "Total Annual Spend",
                                value = formatCurrency(stats.totalAnnualExpense, currency),
                                subtitle = if (stats.totalAnnualIncome > 0.0) {
                                    "Income ${formatCurrency(stats.totalAnnualIncome, currency)}"
                                } else {
                                    "${stats.activeMonthsCount} active months"
                                },
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            AnnualKpiTile(
                                title = "Monthly Average",
                                value = formatCurrency(stats.averageMonthlyExpense, currency),
                                subtitle = "Across active months",
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AnnualKpiTile(
                                title = "Peak Month",
                                value = stats.peakMonthLabel,
                                subtitle = if (stats.peakMonthAmount > 0.0) {
                                    formatCurrency(stats.peakMonthAmount, currency)
                                } else {
                                    "No entries"
                                },
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                            AnnualKpiTile(
                                title = "Under Target",
                                value = "${stats.monthsUnderTarget}/${stats.activeMonthsCount}",
                                subtitle = "Months within cap",
                                accentColor = finColors.healthy,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (stats.totalAnnualExpense <= 0.0 && stats.totalAnnualIncome <= 0.0) {
                    item {
                        LedgerEmptyState(
                            title = "No entries recorded in $selectedYear",
                            subtitle = "Your 12-month comparison bars, spending pace curve, and category rankings will appear here once you log entries.",
                            icon = Icons.Rounded.BarChart
                        )
                    }
                } else {
                    item {
                        AnnualBarChart(
                            points = stats.monthlyPoints,
                            currency = currency
                        )
                    }

                    item {
                        AnnualTrendLineChart(
                            points = stats.monthlyPoints,
                            currency = currency
                        )
                    }

                    if (stats.topCategories.isNotEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Annual Category Ranking",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    stats.topCategories.forEach { catTotal ->
                                        val catColor = Color(catTotal.category.colorHex)
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = categoryIconFor(catTotal.category.iconKey),
                                                    contentDescription = catTotal.category.name,
                                                    tint = catColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = catTotal.category.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "${(catTotal.shareFraction * 100).toInt()}%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = formatCurrency(catTotal.totalAmount, currency),
                                                    style = LedgerTypography.rowAmount,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            LinearProgressIndicator(
                                                progress = { catTotal.shareFraction.coerceIn(0f, 1f) },
                                                color = catColor,
                                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                                strokeCap = StrokeCap.Round,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(999.dp))
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnnualKpiTile(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = LedgerTypography.cardAmount,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
