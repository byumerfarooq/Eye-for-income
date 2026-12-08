package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CategoryMonthlySummary
import com.example.data.CurrencyOption
import com.example.data.MonthBarPoint
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalFinControlColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryDonutChart(
    summaries: List<CategoryMonthlySummary>,
    totalExpense: Double,
    currency: CurrencyOption,
    selectedCategoryId: String?,
    onSelectCategory: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val nonZero = summaries.filter { it.spent > 0.0 }
    val sweepAnim = remember { Animatable(0f) }

    LaunchedEffect(nonZero, totalExpense) {
        sweepAnim.snapTo(0f)
        sweepAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        )
    }

    val selectedSummary = nonZero.firstOrNull { it.category.id == selectedCategoryId }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(nonZero, totalExpense) {
                            detectTapGestures { offset ->
                                if (totalExpense <= 0.0 || nonZero.isEmpty()) return@detectTapGestures
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = offset.x - cx
                                val dy = offset.y - cy
                                val dist = hypot(dx, dy)
                                val outerR = minOf(size.width, size.height) / 2f
                                val innerR = outerR * 0.45f
                                if (dist < innerR || dist > outerR) {
                                    onSelectCategory(null)
                                    return@detectTapGestures
                                }
                                var angle = (atan2(dy, dx) * 180.0 / PI).toFloat() + 90f
                                if (angle < 0f) angle += 360f
                                var acc = 0f
                                for (item in nonZero) {
                                    val sweep = ((item.spent / totalExpense) * 360.0).toFloat()
                                    if (angle >= acc && angle <= acc + sweep) {
                                        onSelectCategory(
                                            if (selectedCategoryId == item.category.id) null else item.category.id
                                        )
                                        return@detectTapGestures
                                    }
                                    acc += sweep
                                }
                            }
                        }
                ) {
                    val strokeWidth = size.minDimension * 0.16f
                    val inset = strokeWidth / 2f + 6.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)

                    if (nonZero.isEmpty() || totalExpense <= 0.0) {
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    } else {
                        var startAngle = -90f
                        val progress = sweepAnim.value
                        val gapAngle = if (nonZero.size > 1) 2.5f else 0f
                        nonZero.forEach { item ->
                            val rawSweep = ((item.spent / totalExpense) * 360.0).toFloat()
                            val sweep = max(0f, (rawSweep - gapAngle) * progress)
                            val isSelected = selectedCategoryId == null || selectedCategoryId == item.category.id
                            val sliceColor = Color(item.category.colorHex).copy(
                                alpha = if (isSelected) 1f else 0.25f
                            )
                            val activeStroke = if (selectedCategoryId == item.category.id) {
                                strokeWidth * 1.15f
                            } else {
                                strokeWidth
                            }
                            drawArc(
                                color = sliceColor,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = activeStroke, cap = StrokeCap.Butt)
                            )
                            startAngle += rawSweep
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = selectedSummary?.category?.name ?: "Total Spent",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatCurrency(
                            selectedSummary?.spent ?: totalExpense,
                            currency
                        ),
                        style = LedgerTypography.cardAmount,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (selectedSummary != null && totalExpense > 0.0) {
                        val pct = ((selectedSummary.spent / totalExpense) * 100).toInt()
                        Text(
                            text = "$pct% of spend",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (nonZero.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    nonZero.take(8).forEach { item ->
                        val selected = selectedCategoryId == item.category.id
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    onSelectCategory(if (selected) null else item.category.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(item.category.colorHex))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.category.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnnualBarChart(
    points: List<MonthBarPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinControlColors.current
    val initialMonth = points.maxByOrNull { it.expense }?.month ?: 1
    var selectedMonth by remember(points) { mutableIntStateOf(initialMonth) }
    val heightAnim = remember { Animatable(0f) }

    LaunchedEffect(points) {
        heightAnim.snapTo(0f)
        heightAnim.animateTo(1f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
    }

    val maxExpense = points.maxOfOrNull { max(it.expense, it.budgetTarget) }?.coerceAtLeast(100.0) ?: 100.0
    val selectedPoint = points.firstOrNull { it.month == selectedMonth } ?: points.firstOrNull()

    val primaryColor = MaterialTheme.colorScheme.primary
    val overBudgetColor = finColors.danger
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val targetLineColor = finColors.warning
    val trackBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("annual_bar_chart_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Monthly Spend vs. Target",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tap any month bar to inspect details",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (selectedPoint != null && selectedPoint.budgetTarget > 0.0) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = "Target ${formatCompactCurrency(selectedPoint.budgetTarget, currency)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (selectedPoint != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = selectedPoint.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Spent: ${formatCurrency(selectedPoint.expense, currency)}",
                                style = LedgerTypography.rowAmount,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Income: ${formatCurrency(selectedPoint.income, currency)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = finColors.income
                            )
                            if (selectedPoint.budgetTarget > 0.0) {
                                val diff = selectedPoint.budgetTarget - selectedPoint.expense
                                val status = if (diff >= 0) {
                                    "${formatCurrency(diff, currency)} under cap"
                                } else {
                                    "${formatCurrency(-diff, currency)} over cap"
                                }
                                Text(
                                    text = status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (diff >= 0) finColors.healthy else finColors.danger
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            if (points.isEmpty()) return@detectTapGestures
                            val slotWidth = size.width / points.size.toFloat()
                            val idx = (offset.x / slotWidth).toInt().coerceIn(0, points.lastIndex)
                            selectedMonth = points[idx].month
                        }
                    }
            ) {
                if (points.isEmpty()) return@Canvas
                val chartHeight = size.height
                val slotWidth = size.width / points.size.toFloat()
                val barWidth = (slotWidth * 0.56f).coerceAtMost(24.dp.toPx())

                // Horizontal reference gridlines
                for (step in 1..3) {
                    val y = chartHeight * (1f - step / 4f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Draw bars
                points.forEachIndexed { idx, pt ->
                    val centerX = slotWidth * idx + slotWidth / 2f
                    val left = centerX - barWidth / 2f
                    drawRoundRect(
                        color = trackBg,
                        topLeft = Offset(left, 0f),
                        size = Size(barWidth, chartHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    val ratio = ((pt.expense / maxExpense) * heightAnim.value).toFloat().coerceIn(0f, 1f)
                    val barHeight = ratio * chartHeight
                    if (barHeight > 0f) {
                        val isOver = pt.budgetTarget > 0.0 && pt.expense > pt.budgetTarget
                        val baseColor = if (isOver) overBudgetColor else primaryColor
                        val barColor = if (pt.month == selectedMonth) baseColor else baseColor.copy(alpha = 0.65f)
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(left, chartHeight - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }

                // Draw budget target dashed line
                val target = points.firstOrNull()?.budgetTarget ?: 0.0
                if (target > 0.0) {
                    val targetY = chartHeight * (1f - (target / maxExpense).toFloat().coerceIn(0f, 1f))
                    drawLine(
                        color = targetLineColor,
                        start = Offset(0f, targetY),
                        end = Offset(size.width, targetY),
                        strokeWidth = 1.75.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { pt ->
                    Text(
                        text = pt.shortLabel.take(1),
                        style = LedgerTypography.axisLabel,
                        fontWeight = if (pt.month == selectedMonth) FontWeight.Bold else FontWeight.Normal,
                        color = if (pt.month == selectedMonth) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AnnualTrendLineChart(
    points: List<MonthBarPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.secondary
    val fillStart = lineColor.copy(alpha = 0.28f)
    val fillEnd = lineColor.copy(alpha = 0.0f)
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    val maxExpense = points.maxOfOrNull { it.expense }?.coerceAtLeast(100.0) ?: 100.0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("annual_trend_chart_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Spending Pace Across Year",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Peak ${formatCompactCurrency(maxExpense, currency)}",
                    style = LedgerTypography.axisLabel,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                if (points.size < 2) return@Canvas
                val w = size.width
                val h = size.height
                val stepX = w / (points.size - 1).toFloat()

                for (i in 1..2) {
                    val y = h * (i / 3f)
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val coords = points.mapIndexed { idx, pt ->
                    val x = idx * stepX
                    val y = h - ((pt.expense / maxExpense).toFloat().coerceIn(0f, 1f) * (h - 12.dp.toPx())) - 6.dp.toPx()
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }

                val areaPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, h)
                    lineTo(coords.first().x, h)
                    close()
                }

                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(listOf(fillStart, fillEnd))
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
                coords.forEach { pt ->
                    drawCircle(
                        color = lineColor,
                        radius = 3.5.dp.toPx(),
                        center = pt
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Jan", style = LedgerTypography.axisLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Jun", style = LedgerTypography.axisLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Dec", style = LedgerTypography.axisLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
