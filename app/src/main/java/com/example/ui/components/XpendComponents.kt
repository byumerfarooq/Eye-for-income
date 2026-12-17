package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AuditEngine
import com.example.data.CategoryMonthlySummary
import com.example.data.CurrencyOption
import com.example.data.DailySpendPoint
import com.example.data.FinanceTransaction
import com.example.data.TxStatus
import com.example.data.XpendTxType
import com.example.data.YearlyMonthBucket
import com.example.ui.theme.BotanicalAlabaster
import com.example.ui.theme.BotanicalCream
import com.example.ui.theme.BotanicalLime
import com.example.ui.theme.BotanicalMoss
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max

@Composable
fun XpendAmbientCanvas(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val xc = LocalXpendColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BotanicalAlabaster.takeIf { !xc.isDark } ?: BotanicalMoss)
            .background(Brush.verticalGradient(listOf(xc.canvasTop, xc.canvasBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topRightColor = if (xc.isDark) BotanicalSage else BotanicalLime
            val topRightAlpha = if (xc.isDark) 0.40f else 0.30f
            val bottomLeftColor = if (xc.isDark) BotanicalLime else BotanicalCream
            val bottomLeftAlpha = if (xc.isDark) 0.10f else 0.70f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(topRightColor.copy(alpha = topRightAlpha), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.10f),
                    radius = size.maxDimension * 0.48f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.10f),
                radius = size.maxDimension * 0.48f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(bottomLeftColor.copy(alpha = bottomLeftAlpha), Color.Transparent),
                    center = Offset(size.width * 0.14f, size.height * 0.78f),
                    radius = size.maxDimension * 0.45f
                ),
                center = Offset(size.width * 0.14f, size.height * 0.78f),
                radius = size.maxDimension * 0.45f
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    elevated: Boolean = false,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val xc = LocalXpendColors.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = if (elevated) xc.glassElevated else xc.glassBg
    val stroke = borderColor ?: xc.glassBorder

    Surface(
        modifier = modifier
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = bgColor,
        border = BorderStroke(1.dp, stroke),
        shadowElevation = if (xc.isDark) 8.dp else 4.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun HeroBalanceCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val xc = LocalXpendColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(10.dp, shape, ambientColor = BotanicalSage.copy(alpha = 0.25f), spotColor = BotanicalMoss.copy(alpha = 0.25f))
            .clip(shape)
            .background(Brush.linearGradient(listOf(xc.heroStart, xc.heroMid, xc.heroEnd)))
            .border(1.dp, xc.glassBorderStrong, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding)
    ) {
        Column(content = content)
    }
}

@Composable
fun CtaGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fontSize: TextUnit = 13.sp,
    height: Dp = 48.dp
) {
    val xc = LocalXpendColors.current
    val shape = RoundedCornerShape(16.dp)
    val contentColor = if (enabled) xc.onLime else xc.textMuted
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = contentColor,
            disabledContentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier.height(height)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (enabled) Brush.linearGradient(listOf(xc.lime, xc.lime))
                    else Brush.linearGradient(listOf(xc.glassSubtle, xc.glassSubtle)),
                    shape
                )
                .border(
                    width = 1.dp,
                    color = if (enabled) BotanicalMoss.copy(alpha = 0.16f) else xc.glassBorder,
                    shape = shape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }
    }
}

@Composable
fun XpendLogoEmblem(
    size: Dp = 32.dp,
    fontSize: TextUnit = 17.sp,
    cornerRadius: Dp = 10.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .shadow(4.dp, shape, ambientColor = BotanicalMoss.copy(alpha = 0.25f), spotColor = BotanicalMoss.copy(alpha = 0.25f))
            .clip(shape)
            .background(Brush.linearGradient(listOf(BotanicalMoss, BotanicalSage)))
            .border(1.dp, BotanicalLime.copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "x",
            color = BotanicalLime,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize
        )
    }
}

@Composable
fun Wallet3DCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 106.dp, height = 88.dp)) {
        val sx = size.width / 120f
        val sy = size.height / 100f

        rotate(degrees = 14f, pivot = Offset(44f * sx, 10f * sy)) {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(BotanicalLime, BotanicalCream)),
                topLeft = Offset(44f * sx, 10f * sy),
                size = Size(56f * sx, 38f * sy),
                cornerRadius = CornerRadius(8f * sx, 8f * sy),
                alpha = 0.94f
            )
        }

        rotate(degrees = -8f, pivot = Offset(24f * sx, 8f * sy)) {
            drawRoundRect(
                brush = Brush.linearGradient(listOf(BotanicalSage, BotanicalMoss)),
                topLeft = Offset(24f * sx, 8f * sy),
                size = Size(62f * sx, 42f * sy),
                cornerRadius = CornerRadius(9f * sx, 9f * sy)
            )
            drawRoundRect(
                color = BotanicalLime,
                topLeft = Offset(31f * sx, 20f * sy),
                size = Size(11f * sx, 8f * sy),
                cornerRadius = CornerRadius(2f * sx, 2f * sy)
            )
        }

        drawRoundRect(
            brush = Brush.linearGradient(listOf(BotanicalSage, BotanicalMoss)),
            topLeft = Offset(14f * sx, 34f * sy),
            size = Size(90f * sx, 56f * sy),
            cornerRadius = CornerRadius(14f * sx, 14f * sy)
        )
        drawRoundRect(
            color = BotanicalLime.copy(alpha = 0.55f),
            topLeft = Offset(14f * sx, 34f * sy),
            size = Size(90f * sx, 56f * sy),
            cornerRadius = CornerRadius(14f * sx, 14f * sy),
            style = Stroke(width = 1.5.dp.toPx())
        )
        drawRoundRect(
            color = BotanicalMoss,
            topLeft = Offset(78f * sx, 52f * sy),
            size = Size(30f * sx, 20f * sy),
            cornerRadius = CornerRadius(10f * sx, 10f * sy)
        )
        drawCircle(
            color = BotanicalLime,
            radius = 4f * sx,
            center = Offset(88f * sx, 62f * sy)
        )
    }
}

@Composable
fun InteractiveDonutChartCanvas(
    breakdown: List<CategoryMonthlySummary>,
    totalExpensesPkr: Double,
    currency: CurrencyOption,
    isolatedCategoryName: String?,
    onToggleCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val nonZero = breakdown.filter { it.spent > 0.0 }
    val sweepAnim = remember { Animatable(0f) }

    LaunchedEffect(nonZero, totalExpensesPkr) {
        sweepAnim.snapTo(0f)
        sweepAnim.animateTo(1f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
    }

    val focused = isolatedCategoryName?.let { name ->
        nonZero.firstOrNull { it.category.name == name }
    }

    Box(
        modifier = modifier.size(144.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(nonZero, totalExpensesPkr) {
                    detectTapGestures { offset ->
                        if (totalExpensesPkr <= 0.0 || nonZero.isEmpty()) return@detectTapGestures
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = offset.x - cx
                        val dy = offset.y - cy
                        val dist = hypot(dx, dy)
                        val outerR = minOf(size.width, size.height) / 2f
                        val innerR = outerR * 0.42f
                        if (dist < innerR || dist > outerR) {
                            focused?.let { onToggleCategory(it.category.name) }
                            return@detectTapGestures
                        }
                        var angle = (atan2(dy, dx) * 180.0 / PI).toFloat() + 90f
                        if (angle < 0f) angle += 360f
                        var acc = 0f
                        for (item in nonZero) {
                            val sweep = ((item.spent / totalExpensesPkr) * 360.0).toFloat()
                            if (angle in acc..(acc + sweep)) {
                                onToggleCategory(item.category.name)
                                return@detectTapGestures
                            }
                            acc += sweep
                        }
                    }
                }
        ) {
            val strokePx = 21.dp.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = xc.textSecondary.copy(alpha = 0.14f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx)
            )

            if (nonZero.isNotEmpty() && totalExpensesPkr > 0.0) {
                var startAngle = -90f
                val progress = sweepAnim.value
                val gap = if (nonZero.size > 1) 2.2f else 0f
                nonZero.forEach { item ->
                    val rawSweep = ((item.spent / totalExpensesPkr) * 360.0).toFloat()
                    val sweep = max(0f, (rawSweep - gap) * progress)
                    val isDimmed = isolatedCategoryName != null && isolatedCategoryName != item.category.name
                    val isFocused = isolatedCategoryName == item.category.name
                    val baseColor = Color(item.category.colorHex).copy(alpha = if (isDimmed) 0.26f else 1f)
                    drawArc(
                        color = baseColor,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = if (isFocused) strokePx + 3.dp.toPx() else strokePx)
                    )
                    startAngle += rawSweep
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Text(
                text = AuditEngine.formatMoney(focused?.spent ?: totalExpensesPkr, currency),
                style = LedgerTypography.rowAmount.copy(fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold),
                color = xc.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = focused?.category?.name ?: "Total",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = xc.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DailyTrendSparklineCanvas(
    dailySeries: List<DailySpendPoint>,
    currency: CurrencyOption,
    strokeColor: Color,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val activeDays = dailySeries.filter { it.amount > 0.0 }
    if (activeDays.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No spending activity in this period yet.",
                fontSize = 11.sp,
                color = xc.textSecondary
            )
        }
        return
    }

    val maxVal = dailySeries.maxOf { it.amount }.coerceAtLeast(1.0)
    val peak = dailySeries.maxBy { it.amount }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
        ) {
            val pad = 8.dp.toPx()
            val usableW = (size.width - pad * 2f).coerceAtLeast(1f)
            val usableH = (size.height - pad * 2f).coerceAtLeast(1f)
            val stepX = usableW / max(1, dailySeries.size - 1).toFloat()

            val pts = dailySeries.mapIndexed { idx, pt ->
                val x = pad + idx * stepX
                val y = size.height - pad - ((pt.amount / maxVal).toFloat() * usableH)
                Offset(x, y)
            }

            val linePath = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 1 until pts.size) {
                    lineTo(pts[i].x, pts[i].y)
                }
            }
            val areaPath = Path().apply {
                addPath(linePath)
                lineTo(pts.last().x, size.height - pad)
                lineTo(pts.first().x, size.height - pad)
                close()
            }

            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    listOf(strokeColor.copy(alpha = 0.36f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = strokeColor,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Day 1", style = LedgerTypography.axisLabel, color = xc.textSecondary)
            Text(
                "Peak: Day ${peak.day} (${AuditEngine.formatMoney(peak.amount, currency)})",
                style = LedgerTypography.axisLabel,
                color = xc.textSecondary
            )
            Text("Day ${dailySeries.size}", style = LedgerTypography.axisLabel, color = xc.textSecondary)
        }
    }
}

@Composable
fun YearlyGroupedBarsCanvas(
    monthlySeries: List<YearlyMonthBucket>,
    onSelectMonthIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val maxVal = monthlySeries.maxOfOrNull { max(it.summary.income, it.summary.expenses) }?.coerceAtLeast(1.0) ?: 1.0

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            monthlySeries.forEach { bucket ->
                val incRatio = (bucket.summary.income / maxVal).toFloat().coerceIn(0f, 1f)
                val expRatio = (bucket.summary.expenses / maxVal).toFloat().coerceIn(0f, 1f)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectMonthIndex(bucket.monthIndex) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Row(
                        modifier = Modifier.height(82.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(max(4f, incRatio * 80f).dp)
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(xc.mint)
                        )
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(max(4f, expRatio * 80f).dp)
                                .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                .background(xc.expenseInk)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bucket.shortLabel.take(1),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = xc.textSecondary
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(xc.mint))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Income", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = xc.textSecondary)
            Spacer(modifier = Modifier.width(14.dp))
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(xc.expenseInk))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Expenses", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = xc.textSecondary)
            Spacer(modifier = Modifier.width(10.dp))
            Text("(Tap any bar to open month)", fontSize = 9.5.sp, color = xc.textMuted)
        }
    }
}

@Composable
fun XpendTransactionRow(
    tx: FinanceTransaction,
    accountsById: Map<String, com.example.data.FinancialAccount>,
    categoriesById: Map<String, com.example.data.FinanceCategory>,
    currency: CurrencyOption,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val xc = LocalXpendColors.current
    val xType = tx.resolvedXpendType()
    val status = tx.resolvedStatus()
    val isCancelled = status != TxStatus.COMPLETED
    val isInc = xType == XpendTxType.INCOME
    val isNeutral = xType == XpendTxType.TRANSFER || xType == XpendTxType.SAVINGS || xType == XpendTxType.INVESTMENT
    val amountColor = when {
        isCancelled -> xc.textMuted
        isInc -> xc.mint
        isNeutral -> xc.cyan
        else -> xc.expenseInk
    }
    val prefix = when {
        isInc -> "+"
        isNeutral -> "⇄ "
        else -> "-"
    }
    val catName = tx.resolvedCategoryName(categoriesById)
    val subLabel = tx.subcategory.takeIf { it.isNotBlank() && !it.equals("General", ignoreCase = true) } ?: catName
    val accShort = (accountsById[tx.accountId]?.name ?: "Primary").split(" ").firstOrNull() ?: "Primary"
    val dateLabel = com.example.data.DateUtils.formatFullDate(tx.dateMillis)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(xc.glassSubtle)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tx.displayTitle(catName),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCancelled) xc.textMuted else xc.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isCancelled) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = xc.rose.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = status.label,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.rose,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                } else if (tx.recurring || tx.loan) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = xc.purple.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = if (tx.loan) "LOAN" else "FIXED",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = xc.purple,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$dateLabel • $subLabel • ${tx.paymentMethodLabel.ifBlank { tx.method().label }}",
                fontSize = 10.sp,
                color = xc.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "$prefix${AuditEngine.formatMoney(tx.amount, currency)}",
                style = LedgerTypography.rowAmount.copy(fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold),
                color = amountColor,
                maxLines = 1
            )
            Text(
                text = accShort,
                fontSize = 9.5.sp,
                color = xc.textSecondary
            )
        }
    }
}
