package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CurrencyOption
import com.example.data.DateUtils
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.MonthlyOverviewStats
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

val availableCategoryIcons: List<Pair<String, ImageVector>> = listOf(
    "home" to Icons.Rounded.Home,
    "shopping_cart" to Icons.Rounded.ShoppingCart,
    "bolt" to Icons.Rounded.Bolt,
    "directions_car" to Icons.Rounded.DirectionsCar,
    "restaurant" to Icons.Rounded.Restaurant,
    "medical_services" to Icons.Rounded.MedicalServices,
    "shopping_bag" to Icons.Rounded.ShoppingBag,
    "movie" to Icons.Rounded.Movie,
    "school" to Icons.Rounded.School,
    "savings" to Icons.Rounded.Savings,
    "flight" to Icons.Rounded.Flight,
    "fitness_center" to Icons.Rounded.FitnessCenter,
    "pets" to Icons.Rounded.Pets,
    "card_giftcard" to Icons.Rounded.CardGiftcard,
    "account_balance" to Icons.Rounded.AccountBalance,
    "payments" to Icons.Rounded.Payments,
    "work" to Icons.Rounded.Work,
    "trending_up" to Icons.AutoMirrored.Rounded.TrendingUp,
    "more_horiz" to Icons.Rounded.MoreHoriz
)

fun categoryIconFor(iconKey: String): ImageVector {
    return availableCategoryIcons.firstOrNull { it.first == iconKey }?.second
        ?: Icons.Rounded.MoreHoriz
}

fun formatCurrency(
    amount: Double,
    currency: CurrencyOption,
    includeDecimals: Boolean = currency != CurrencyOption.JPY
): String {
    val sign = if (amount < -0.005) "-" else ""
    val absVal = abs(amount)
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = if (includeDecimals) 2 else 0
        maximumFractionDigits = if (includeDecimals) 2 else 0
    }
    return "$sign${currency.symbol}${nf.format(absVal)}"
}

fun formatCompactCurrency(amount: Double, currency: CurrencyOption): String {
    val absVal = abs(amount)
    val sign = if (amount < 0) "-" else ""
    return when {
        absVal >= 1_000_000.0 -> String.format(Locale.US, "%s%s%.1fM", sign, currency.symbol, absVal / 1_000_000.0)
        absVal >= 1_000.0 -> String.format(Locale.US, "%s%s%.1fk", sign, currency.symbol, absVal / 1_000.0)
        else -> String.format(Locale.US, "%s%s%.0f", sign, currency.symbol, absVal)
    }
}

fun buildMonthlyExportText(
    monthLabel: String,
    currency: CurrencyOption,
    stats: MonthlyOverviewStats,
    transactions: List<FinanceTransaction>,
    categoriesMap: Map<String, FinanceCategory>
): String {
    val sb = StringBuilder()
    sb.appendLine("Eye for Income Summary — $monthLabel")
    sb.appendLine("Total Expenses: ${formatCurrency(stats.totalExpense, currency)}")
    sb.appendLine("Total Income: ${formatCurrency(stats.totalIncome, currency)}")
    sb.appendLine("Allocated Budget: ${formatCurrency(stats.totalAllocatedBudget, currency)}")
    sb.appendLine("Remaining Budget: ${formatCurrency(stats.remainingBudget, currency)}")
    sb.appendLine()
    sb.appendLine("Category Breakdown:")
    stats.categorySummaries.forEach { row ->
        sb.appendLine(
            "• ${row.category.name}: ${formatCurrency(row.spent, currency)} / ${formatCurrency(row.allocated, currency)}"
        )
    }
    if (transactions.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine("Entries (${transactions.size}):")
        transactions.forEach { tx ->
            val cat = categoriesMap[tx.categoryId]?.name ?: "Uncategorized"
            val notePart = if (tx.note.isNotBlank()) " — ${tx.note}" else ""
            sb.appendLine("${DateUtils.formatFullDate(tx.dateMillis)} | $cat | ${tx.type} | ${formatCurrency(tx.amount, currency)}$notePart")
        }
    }
    return sb.toString()
}

@Composable
fun PeriodSwitcherCard(
    label: String,
    subtitle: String? = null,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    prevTag: String,
    nextTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevious,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(prevTag)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Previous period"
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .size(48.dp)
                    .testTag(nextTag)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Next period"
                )
            }
        }
    }
}

@Composable
fun LedgerEmptyState(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Rounded.ReceiptLong,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ErrorBannerCard(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Error",
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}
