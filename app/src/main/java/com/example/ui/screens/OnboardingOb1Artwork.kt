package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.EcosystemBankEnd
import com.example.ui.theme.EcosystemBankStart
import com.example.ui.theme.EcosystemExpenseRose
import com.example.ui.theme.EcosystemIncomeGreen
import com.example.ui.theme.EcosystemWalletTintBg
import com.example.ui.theme.OnboardingThemePalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val ObEaseOutExpo = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val ObEaseOutBack = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

@Composable
fun OnboardingAmbientBackground(
    palette: OnboardingThemePalette,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to palette.bgTop,
                    (if (isDark) 0.55f else 0.62f) to palette.bgMid,
                    1.0f to palette.bgBottom
                )
            )
        )

        val maxDim = maxOf(size.width, size.height)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.glowPrimary, Color.Transparent),
                center = Offset(size.width * 0.50f, size.height * 0.34f),
                radius = maxDim * 0.56f
            ),
            radius = maxDim * 0.56f,
            center = Offset(size.width * 0.50f, size.height * 0.34f)
        )

        val secondCenter = Offset(
            x = size.width * (if (isDark) 0.80f else 0.82f),
            y = size.height * (if (isDark) 0.10f else 0.08f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.glowSecondary, Color.Transparent),
                center = secondCenter,
                radius = maxDim * 0.40f
            ),
            radius = maxDim * 0.40f,
            center = secondCenter
        )
    }
}

@Composable
fun EcosystemIllustrationStage(
    palette: OnboardingThemePalette,
    modifier: Modifier = Modifier
) {
    val ecosystemCd = stringResource(R.string.ob1_ecosystem_cd)

    BoxWithConstraints(
        modifier = modifier.semantics { contentDescription = ecosystemCd },
        contentAlignment = Alignment.Center
    ) {
        val rawStage = minOf(maxWidth, maxHeight)
        val stageSize = rawStage.coerceIn(220.dp, 400.dp)
        val s = (stageSize.value / 310f).coerceIn(0.72f, 1.29f)
        val textScale = s.coerceIn(0.86f, 1.15f)

        val infinite = rememberInfiniteTransition(label = "eco_stage_loops")
        val dashShift by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 100f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 9000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "eco_dash_flow"
        )
        val floatBank by infinite.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eco_float_bank"
        )
        val floatIncome by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2450, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eco_float_income"
        )
        val floatWallet by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eco_float_wallet"
        )
        val floatExpense by infinite.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2550, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eco_float_expense"
        )
        val floatChart by infinite.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eco_float_chart"
        )
        val hubPulse by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eco_hub_pulse"
        )

        Box(modifier = Modifier.size(stageSize)) {
            // Connecting orbits and animated dashed flow spokes (viewBox 310 x 310)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pxScale = size.width / 310f
                val center = Offset(155f * pxScale, 155f * pxScale)

                drawCircle(
                    color = palette.connectorStroke,
                    radius = 96f * pxScale,
                    center = center,
                    style = Stroke(
                        width = 1f * pxScale,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(4f * pxScale, 6f * pxScale),
                            0f
                        )
                    )
                )
                drawCircle(
                    color = palette.connectorStroke.copy(alpha = palette.connectorStroke.alpha * 0.5f),
                    radius = 134f * pxScale,
                    center = center,
                    style = Stroke(width = 0.8f * pxScale)
                )

                val spokeEffect = PathEffect.dashPathEffect(
                    floatArrayOf(5f * pxScale, 5f * pxScale),
                    phase = -dashShift * pxScale
                )
                val spokeStroke = Stroke(
                    width = 1.4f * pxScale,
                    cap = StrokeCap.Round,
                    pathEffect = spokeEffect
                )
                val targets = listOf(
                    Offset(78f, 72f),
                    Offset(238f, 66f),
                    Offset(64f, 216f),
                    Offset(236f, 226f),
                    Offset(248f, 148f)
                )
                targets.forEach { target ->
                    drawLine(
                        color = palette.connectorStroke,
                        start = center,
                        end = Offset(target.x * pxScale, target.y * pxScale),
                        strokeWidth = spokeStroke.width,
                        cap = spokeStroke.cap,
                        pathEffect = spokeStroke.pathEffect
                    )
                }
            }

            // Central Unified Xpend Hub
            CentralXpendHub(
                palette = palette,
                scale = s,
                pulse = hubPulse,
                modifier = Modifier.align(Alignment.Center)
            )

            // Bank / Account Card (Top-Left)
            EcosystemEnterCard(
                delayMillis = 220,
                floatYDp = floatBank,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = (6 * s).dp, top = (22 * s).dp)
            ) {
                BankNodeCard(palette = palette, s = s, textScale = textScale)
            }

            // Income Inflow Badge (Top-Right)
            EcosystemEnterCard(
                delayMillis = 300,
                floatYDp = floatIncome,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = (4 * s).dp, top = (30 * s).dp)
            ) {
                FlowBadgeNodeCard(
                    palette = palette,
                    s = s,
                    textScale = textScale,
                    arrowGlyph = "↗",
                    accentColor = EcosystemIncomeGreen,
                    label = stringResource(R.string.ob1_node_income),
                    value = stringResource(R.string.ob1_node_inflow)
                )
            }

            // Savings & Wallet Card (Right-Middle)
            EcosystemEnterCard(
                delayMillis = 340,
                floatYDp = floatWallet,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = (128 * s).dp)
            ) {
                SavingsWalletNodeCard(palette = palette, s = s, textScale = textScale)
            }

            // Expense Outflow Badge (Bottom-Left)
            EcosystemEnterCard(
                delayMillis = 500,
                floatYDp = floatExpense,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = (4 * s).dp, bottom = (38 * s).dp)
            ) {
                FlowBadgeNodeCard(
                    palette = palette,
                    s = s,
                    textScale = textScale,
                    arrowGlyph = "↘",
                    accentColor = EcosystemExpenseRose,
                    label = stringResource(R.string.ob1_node_expense),
                    value = stringResource(R.string.ob1_node_outflow)
                )
            }

            // Spending Analytics Mini Bar Chart Card (Bottom-Right)
            EcosystemEnterCard(
                delayMillis = 440,
                floatYDp = floatChart,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = (8 * s).dp, bottom = (20 * s).dp)
            ) {
                AnalyticsNodeCard(palette = palette, s = s, textScale = textScale)
            }
        }
    }
}

@Composable
private fun CentralXpendHub(
    palette: OnboardingThemePalette,
    scale: Float,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    val enterScale = remember { Animatable(0.75f) }
    val enterAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(120)
        launch { enterAlpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
        launch { enterScale.animateTo(1f, tween(650, easing = ObEaseOutBack)) }
    }

    val hubSize = (72 * scale).dp
    val ringExpand = (8f + 6f * pulse) * scale
    val ringColor = lerp(palette.hubRingRest, palette.hubRingPulse, pulse)
    val cornerRadius = (24 * scale).dp

    Box(
        modifier = modifier.graphicsLayer {
            alpha = enterAlpha.value
            scaleX = enterScale.value
            scaleY = enterScale.value
        },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(hubSize + (ringExpand * 2).dp)
                .clip(RoundedCornerShape(cornerRadius + ringExpand.dp))
                .background(ringColor)
        )
        Surface(
            modifier = Modifier
                .size(hubSize)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(cornerRadius),
                    ambientColor = palette.surfaceShadow,
                    spotColor = palette.surfaceShadow
                ),
            shape = RoundedCornerShape(cornerRadius),
            color = palette.surfaceGlass,
            border = BorderStroke(1.dp, palette.surfaceBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                XpendVectorLogoMark(
                    cutoutColor = palette.cutout,
                    modifier = Modifier.size(width = (40 * scale).dp, height = (36 * scale).dp)
                )
            }
        }
    }
}

@Composable
private fun EcosystemEnterCard(
    delayMillis: Int,
    floatYDp: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val enterOffset = remember { Animatable(14f) }
    val enterScale = remember { Animatable(0.92f) }

    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        launch { alpha.animateTo(1f, tween(560, easing = ObEaseOutExpo)) }
        launch { enterOffset.animateTo(0f, tween(580, easing = ObEaseOutExpo)) }
        launch { enterScale.animateTo(1f, tween(580, easing = ObEaseOutExpo)) }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = (enterOffset.value + floatYDp) * density
            scaleX = enterScale.value
            scaleY = enterScale.value
        }
    ) {
        content()
    }
}

@Composable
private fun GlassEcosystemSurface(
    palette: OnboardingThemePalette,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.shadow(
            elevation = 14.dp,
            shape = RoundedCornerShape(cornerRadius),
            ambientColor = palette.surfaceShadow,
            spotColor = palette.surfaceShadow
        ),
        shape = RoundedCornerShape(cornerRadius),
        color = palette.surfaceGlass,
        border = BorderStroke(1.dp, palette.surfaceBorder)
    ) {
        content()
    }
}

@Composable
private fun BankNodeCard(
    palette: OnboardingThemePalette,
    s: Float,
    textScale: Float
) {
    GlassEcosystemSurface(
        palette = palette,
        cornerRadius = (18 * s).dp,
        modifier = Modifier.width((114 * s).dp)
    ) {
        Column(modifier = Modifier.padding((10 * s).dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = (20 * s).dp, height = (14 * s).dp)
                        .clip(RoundedCornerShape((4 * s).dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(EcosystemBankStart, EcosystemBankEnd)
                            )
                        )
                )
                Text(
                    text = stringResource(R.string.ob1_node_bank).uppercase(),
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (9f * textScale).sp,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Spacer(modifier = Modifier.height((8 * s).dp))
            Box(
                modifier = Modifier
                    .width((64 * s).dp)
                    .height((6 * s).dp)
                    .clip(CircleShape)
                    .background(palette.textPrimary.copy(alpha = 0.78f))
            )
            Spacer(modifier = Modifier.height((6 * s).dp))
            Box(
                modifier = Modifier
                    .width((40 * s).dp)
                    .height((4 * s).dp)
                    .clip(CircleShape)
                    .background(palette.textSecondary.copy(alpha = 0.45f))
            )
        }
    }
}

@Composable
private fun FlowBadgeNodeCard(
    palette: OnboardingThemePalette,
    s: Float,
    textScale: Float,
    arrowGlyph: String,
    accentColor: Color,
    label: String,
    value: String
) {
    GlassEcosystemSurface(
        palette = palette,
        cornerRadius = (18 * s).dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = (11 * s).dp, vertical = (8 * s).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((8 * s).dp)
        ) {
            Box(
                modifier = Modifier
                    .size((24 * s).dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = arrowGlyph,
                    color = accentColor,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (12f * textScale).sp,
                    lineHeight = (12f * textScale).sp,
                    maxLines = 1
                )
            }
            Column {
                Text(
                    text = label.uppercase(),
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (9f * textScale).sp,
                    lineHeight = (11f * textScale).sp,
                    letterSpacing = 0.4.sp,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = value,
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (11f * textScale).sp,
                    lineHeight = (13f * textScale).sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun SavingsWalletNodeCard(
    palette: OnboardingThemePalette,
    s: Float,
    textScale: Float
) {
    GlassEcosystemSurface(
        palette = palette,
        cornerRadius = (18 * s).dp
    ) {
        Row(
            modifier = Modifier.padding(
                start = (10 * s).dp,
                top = (9 * s).dp,
                bottom = (9 * s).dp,
                end = (13 * s).dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((8 * s).dp)
        ) {
            Box(
                modifier = Modifier
                    .size((28 * s).dp)
                    .clip(RoundedCornerShape((10 * s).dp))
                    .background(EcosystemWalletTintBg.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                WalletLineIcon(
                    tint = palette.accentBlue,
                    modifier = Modifier.size((15 * s).dp)
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.ob1_node_savings),
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (9f * textScale).sp,
                    lineHeight = (11f * textScale).sp,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = stringResource(R.string.ob1_node_wallet),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (10.5f * textScale).sp,
                    lineHeight = (13f * textScale).sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun WalletLineIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    val bodyPath = remember {
        Path().apply {
            moveTo(19f, 7f)
            lineTo(19f, 4f)
            cubicTo(19f, 3.45f, 18.55f, 3f, 18f, 3f)
            lineTo(5f, 3f)
            cubicTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
            cubicTo(3f, 6.1f, 3.9f, 7f, 5f, 7f)
            lineTo(20f, 7f)
            cubicTo(20.55f, 7f, 21f, 7.45f, 21f, 8f)
            lineTo(21f, 12f)
            lineTo(18f, 12f)
            cubicTo(16.9f, 12f, 16f, 12.9f, 16f, 14f)
            cubicTo(16f, 15.1f, 16.9f, 16f, 18f, 16f)
            lineTo(21f, 16f)
            cubicTo(21f, 15.45f, 20.55f, 15f, 20f, 15f)
        }
    }
    val outerPath = remember {
        Path().apply {
            moveTo(3f, 5f)
            lineTo(3f, 19f)
            cubicTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
            lineTo(20f, 21f)
            cubicTo(20.55f, 21f, 21f, 20.55f, 21f, 20f)
            lineTo(21f, 16f)
        }
    }

    Canvas(modifier = modifier) {
        val sc = minOf(size.width / 24f, size.height / 24f)
        val stroke = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        withTransform({ scale(sc, sc, pivot = Offset.Zero) }) {
            drawPath(path = bodyPath, color = tint, style = stroke)
            drawPath(path = outerPath, color = tint, style = stroke)
        }
    }
}

@Composable
private fun AnalyticsNodeCard(
    palette: OnboardingThemePalette,
    s: Float,
    textScale: Float
) {
    val barGrow = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(550)
        barGrow.animateTo(1f, tween(800, easing = ObEaseOutExpo))
    }

    GlassEcosystemSurface(
        palette = palette,
        cornerRadius = (18 * s).dp,
        modifier = Modifier.width((118 * s).dp)
    ) {
        Column(modifier = Modifier.padding((10 * s).dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.ob1_node_analytics).uppercase(),
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (9f * textScale).sp,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    softWrap = false
                )
                Box(
                    modifier = Modifier
                        .size((6 * s).dp)
                        .clip(CircleShape)
                        .background(palette.accentBlue)
                )
            }
            Spacer(modifier = Modifier.height((6 * s).dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((40 * s).dp),
                horizontalArrangement = Arrangement.spacedBy((6 * s).dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val barShape = RoundedCornerShape(topStart = (3 * s).dp, topEnd = (3 * s).dp)
                val grow = barGrow.value.coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight((0.45f * grow).coerceAtLeast(0.01f))
                        .clip(barShape)
                        .background(EcosystemBankStart.copy(alpha = 0.45f))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight((0.75f * grow).coerceAtLeast(0.01f))
                        .clip(barShape)
                        .background(EcosystemBankEnd.copy(alpha = 0.72f))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight((0.55f * grow).coerceAtLeast(0.01f))
                        .clip(barShape)
                        .background(EcosystemBankStart.copy(alpha = 0.55f))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight((1.0f * grow).coerceAtLeast(0.01f))
                        .clip(barShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(EcosystemBankStart, EcosystemBankEnd)
                            )
                        )
                )
            }
        }
    }
}
