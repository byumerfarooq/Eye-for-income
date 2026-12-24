package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.theme.Ob2VisualTokens
import com.example.ui.theme.OnboardingThemePalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Ob2EaseOutExpo = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val Ob2EaseOutBack = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)

@Composable
fun Ob2IntelligentPlanningStage(
    palette: OnboardingThemePalette,
    tokens: Ob2VisualTokens,
    modifier: Modifier = Modifier
) {
    val stageCd = stringResource(R.string.ob2_stage_cd)

    BoxWithConstraints(
        modifier = modifier.semantics { contentDescription = stageCd },
        contentAlignment = Alignment.Center
    ) {
        val rawStage = minOf(maxWidth, maxHeight)
        val stageSize = rawStage.coerceIn(230.dp, 400.dp)
        val s = (stageSize.value / 312f).coerceIn(0.74f, 1.28f)
        val textScale = s.coerceIn(0.86f, 1.14f)

        val infinite = rememberInfiniteTransition(label = "ob2_stage_loops")
        val floatInsight by infinite.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ob2_float_insight"
        )
        val floatVoice by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ob2_float_voice"
        )
        val floatGoal by infinite.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ob2_float_goal"
        )

        Box(modifier = Modifier.size(stageSize)) {
            // 1. Background Lower Accent: Financial Growth Trajectory Card (z=1)
            Ob2GrowthTrajectoryCard(
                palette = palette,
                tokens = tokens,
                s = s,
                textScale = textScale,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = (18 * s).dp)
                    .zIndex(1f)
            )

            // 2. Central Layered Glassmorphism AI Financial Assistant Card (z=5)
            Ob2AiAssistantCard(
                palette = palette,
                tokens = tokens,
                s = s,
                textScale = textScale,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = (18 * s).dp)
                    .zIndex(5f)
            )

            // 3. Top-Left Floating Smart Insight Chip (z=8)
            Ob2SatEnterContainer(
                delayMillis = 420,
                floatYDp = floatInsight,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = (16 * s).dp)
                    .zIndex(8f)
            ) {
                Ob2InsightChip(
                    palette = palette,
                    tokens = tokens,
                    s = s,
                    textScale = textScale
                )
            }

            // 4. Top-Right Floating Animated Voice Waveform Pill (z=8)
            Ob2SatEnterContainer(
                delayMillis = 500,
                floatYDp = floatVoice,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = (10 * s).dp)
                    .zIndex(8f)
            ) {
                Ob2VoiceWaveformPill(
                    palette = palette,
                    tokens = tokens,
                    s = s
                )
            }

            // 5. Bottom-Left Floating Circular Goal Progress Ring (z=8)
            Ob2SatEnterContainer(
                delayMillis = 620,
                floatYDp = floatGoal,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = (6 * s).dp)
                    .zIndex(8f)
            ) {
                Ob2GoalProgressCard(
                    palette = palette,
                    tokens = tokens,
                    s = s,
                    textScale = textScale
                )
            }
        }
    }
}

@Composable
private fun Ob2GlassNode(
    palette: OnboardingThemePalette,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.shadow(
            elevation = 16.dp,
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
private fun Ob2SatEnterContainer(
    delayMillis: Int,
    floatYDp: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(12f) }
    val scale = remember { Animatable(0.90f) }

    LaunchedEffect(Unit) {
        delay(delayMillis.toLong())
        launch { alpha.animateTo(1f, tween(550, easing = Ob2EaseOutExpo)) }
        launch { offsetY.animateTo(0f, tween(560, easing = Ob2EaseOutExpo)) }
        launch { scale.animateTo(1f, tween(560, easing = Ob2EaseOutExpo)) }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            translationY = (offsetY.value + floatYDp) * density
            scaleX = scale.value
            scaleY = scale.value
        }
    ) {
        content()
    }
}

@Composable
private fun Ob2GrowthTrajectoryCard(
    palette: OnboardingThemePalette,
    tokens: Ob2VisualTokens,
    s: Float,
    textScale: Float,
    modifier: Modifier = Modifier
) {
    val cardAlpha = remember { Animatable(0f) }
    val cardOffsetY = remember { Animatable(14f) }
    val cardScale = remember { Animatable(0.95f) }
    val lineProgress = remember { Animatable(0f) }
    val areaAlpha = remember { Animatable(0f) }
    val dotScale = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(120)
        launch { cardAlpha.animateTo(1f, tween(700, easing = Ob2EaseOutExpo)) }
        launch { cardOffsetY.animateTo(0f, tween(700, easing = Ob2EaseOutExpo)) }
        launch { cardScale.animateTo(1f, tween(700, easing = Ob2EaseOutExpo)) }
        launch {
            delay(230)
            lineProgress.animateTo(1f, tween(1250, easing = Ob2EaseOutExpo))
        }
        launch {
            delay(580)
            areaAlpha.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
        }
        launch {
            delay(1180)
            dotScale.animateTo(1f, tween(450, easing = Ob2EaseOutBack))
        }
    }

    val curvePath = remember {
        Path().apply {
            moveTo(4f, 60f)
            cubicTo(46f, 56f, 78f, 44f, 120f, 40f)
            cubicTo(162f, 36f, 196f, 26f, 248f, 18f)
        }
    }
    val areaPath = remember {
        Path().apply {
            moveTo(4f, 60f)
            cubicTo(46f, 56f, 78f, 44f, 120f, 40f)
            cubicTo(162f, 36f, 196f, 26f, 248f, 18f)
            lineTo(248f, 70f)
            lineTo(4f, 70f)
            close()
        }
    }
    val curveMeasure = remember {
        PathMeasure().apply { setPath(curvePath, false) }
    }
    val drawnCurve = remember { Path() }

    Ob2GlassNode(
        palette = palette,
        cornerRadius = (22 * s).dp,
        modifier = modifier
            .width((288 * s).dp)
            .height((118 * s).dp)
            .graphicsLayer {
                alpha = cardAlpha.value
                translationY = cardOffsetY.value * density
                scaleX = cardScale.value
                scaleY = cardScale.value
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = (14 * s).dp, vertical = (11 * s).dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.ob2_growth_title).uppercase(),
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (9f * textScale).sp,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = stringResource(R.string.ob2_growth_tag),
                    color = palette.accentBlue,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (9f * textScale).sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Spacer(modifier = Modifier.height((4 * s).dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val sx = size.width / 260f
                val sy = size.height / 72f
                withTransform({ scale(sx, sy, pivot = Offset.Zero) }) {
                    if (areaAlpha.value > 0.01f) {
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(tokens.chartAreaStart, Color.Transparent),
                                startY = 18f,
                                endY = 70f
                            ),
                            alpha = areaAlpha.value.coerceIn(0f, 1f)
                        )
                    }
                    if (lineProgress.value > 0.01f) {
                        drawnCurve.reset()
                        curveMeasure.getSegment(
                            0f,
                            curveMeasure.length * lineProgress.value.coerceIn(0f, 1f),
                            drawnCurve,
                            true
                        )
                        drawPath(
                            path = drawnCurve,
                            brush = Brush.horizontalGradient(
                                colors = listOf(tokens.chartLineStart, tokens.chartLineEnd),
                                startX = 4f,
                                endX = 248f
                            ),
                            style = Stroke(width = 2.6f, cap = StrokeCap.Round)
                        )
                    }
                    val ds = dotScale.value.coerceAtLeast(0f)
                    if (ds > 0.05f) {
                        drawCircle(
                            color = tokens.chartDotHalo,
                            radius = 8f * ds,
                            center = Offset(248f, 18f)
                        )
                        drawCircle(
                            color = tokens.chartDotCore,
                            radius = 4f * ds,
                            center = Offset(248f, 18f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4f * ds,
                            center = Offset(248f, 18f),
                            style = Stroke(width = 1.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Ob2AiAssistantCard(
    palette: OnboardingThemePalette,
    tokens: Ob2VisualTokens,
    s: Float,
    textScale: Float,
    modifier: Modifier = Modifier
) {
    val cardAlpha = remember { Animatable(0f) }
    val cardOffsetY = remember { Animatable(16f) }
    val cardScale = remember { Animatable(0.94f) }
    val promptAlpha = remember { Animatable(0f) }
    val promptOffsetY = remember { Animatable(8f) }
    val replyAlpha = remember { Animatable(0f) }
    val replyOffsetY = remember { Animatable(8f) }

    LaunchedEffect(Unit) {
        delay(240)
        launch { cardAlpha.animateTo(1f, tween(650, easing = Ob2EaseOutExpo)) }
        launch { cardOffsetY.animateTo(0f, tween(650, easing = Ob2EaseOutExpo)) }
        launch { cardScale.animateTo(1f, tween(650, easing = Ob2EaseOutExpo)) }
        launch {
            delay(310)
            launch { promptAlpha.animateTo(1f, tween(450, easing = Ob2EaseOutExpo)) }
            launch { promptOffsetY.animateTo(0f, tween(450, easing = Ob2EaseOutExpo)) }
        }
        launch {
            delay(610)
            launch { replyAlpha.animateTo(1f, tween(480, easing = Ob2EaseOutExpo)) }
            launch { replyOffsetY.animateTo(0f, tween(480, easing = Ob2EaseOutExpo)) }
        }
    }

    Ob2GlassNode(
        palette = palette,
        cornerRadius = (22 * s).dp,
        modifier = modifier
            .width((244 * s).dp)
            .graphicsLayer {
                alpha = cardAlpha.value
                translationY = cardOffsetY.value * density
                scaleX = cardScale.value
                scaleY = cardScale.value
            }
    ) {
        Column(modifier = Modifier.padding((14 * s).dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((6 * s).dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size((8 * s).dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                ambientColor = tokens.liveDot,
                                spotColor = tokens.liveDot
                            )
                            .clip(CircleShape)
                            .background(tokens.liveDot)
                    )
                    Text(
                        text = stringResource(R.string.ob2_ai_title),
                        color = palette.textPrimary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (11f * textScale).sp,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = stringResource(R.string.ob2_ai_live).uppercase(),
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (9f * textScale).sp,
                    letterSpacing = 0.6.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height((12 * s).dp))

            // User Prompt Bubble
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .graphicsLayer {
                        alpha = promptAlpha.value
                        translationY = promptOffsetY.value * density
                    }
                    .clip(
                        RoundedCornerShape(
                            topStart = (14 * s).dp,
                            topEnd = (14 * s).dp,
                            bottomStart = (14 * s).dp,
                            bottomEnd = (4 * s).dp
                        )
                    )
                    .background(tokens.bubbleUser)
                    .padding(horizontal = (11 * s).dp, vertical = (8 * s).dp)
            ) {
                Text(
                    text = stringResource(R.string.ob2_ai_prompt),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (11f * textScale).sp,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(modifier = Modifier.height((9 * s).dp))

            // AI Confirmation Draft Bubble
            val replyShape = RoundedCornerShape(
                topStart = (14 * s).dp,
                topEnd = (14 * s).dp,
                bottomStart = (4 * s).dp,
                bottomEnd = (14 * s).dp
            )
            Row(
                modifier = Modifier
                    .align(Alignment.Start)
                    .graphicsLayer {
                        alpha = replyAlpha.value
                        translationY = replyOffsetY.value * density
                    }
                    .clip(replyShape)
                    .background(tokens.bubbleAi)
                    .border(1.dp, tokens.bubbleAiBorder, replyShape)
                    .padding(horizontal = (10 * s).dp, vertical = (8 * s).dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((7 * s).dp)
            ) {
                Box(
                    modifier = Modifier
                        .size((16 * s).dp)
                        .clip(CircleShape)
                        .background(tokens.checkBg),
                    contentAlignment = Alignment.Center
                ) {
                    CheckLineIcon(
                        tint = palette.accentBlue,
                        modifier = Modifier.size((10 * s).dp)
                    )
                }
                Text(
                    text = stringResource(R.string.ob2_ai_reply),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (10.5f * textScale).sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun Ob2InsightChip(
    palette: OnboardingThemePalette,
    tokens: Ob2VisualTokens,
    s: Float,
    textScale: Float
) {
    Ob2GlassNode(
        palette = palette,
        cornerRadius = (16 * s).dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = (10 * s).dp, vertical = (7 * s).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((7 * s).dp)
        ) {
            Box(
                modifier = Modifier
                    .size((22 * s).dp)
                    .clip(CircleShape)
                    .background(tokens.insightTintBg),
                contentAlignment = Alignment.Center
            ) {
                SparkleLineIcon(
                    tint = palette.accentBlue,
                    modifier = Modifier.size((12 * s).dp)
                )
            }
            Column {
                Text(
                    text = stringResource(R.string.ob2_insight_label).uppercase(),
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (8.5f * textScale).sp,
                    lineHeight = (10f * textScale).sp,
                    letterSpacing = 0.4.sp,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = stringResource(R.string.ob2_insight_value),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (10f * textScale).sp,
                    lineHeight = (12f * textScale).sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun Ob2VoiceWaveformPill(
    palette: OnboardingThemePalette,
    tokens: Ob2VisualTokens,
    s: Float
) {
    val wave = rememberInfiniteTransition(label = "ob2_voice_wave")
    val bars = listOf(6f to 0, 13f to 140, 16f to 280, 10f to 420, 7f to 560)
    val animatedScales = bars.mapIndexed { idx, (_, delayMs) ->
        wave.animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 575, delayMillis = delayMs, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ob2_wave_bar_$idx"
        )
    }

    Ob2GlassNode(
        palette = palette,
        cornerRadius = 999.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = (12 * s).dp, vertical = (7 * s).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((8 * s).dp)
        ) {
            MicLineIcon(
                tint = palette.accentBlue,
                modifier = Modifier.size((13 * s).dp)
            )
            Row(
                modifier = Modifier.height((16 * s).dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((2.5f * s).dp)
            ) {
                bars.forEachIndexed { idx, (baseH, _) ->
                    val factor = animatedScales[idx].value
                    Box(
                        modifier = Modifier
                            .width((2.6f * s).dp)
                            .height((baseH * s * factor).dp.coerceAtLeast(2.dp))
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(tokens.voiceTop, tokens.voiceBottom)
                                )
                            )
                            .graphicsLayer {
                                alpha = 0.65f + (factor - 0.45f) * (0.35f / 0.55f)
                            }
                    )
                }
            }
        }
    }
}

@Composable
private fun Ob2GoalProgressCard(
    palette: OnboardingThemePalette,
    tokens: Ob2VisualTokens,
    s: Float,
    textScale: Float
) {
    val sweepFraction = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(800)
        sweepFraction.animateTo(0.72f, tween(1100, easing = Ob2EaseOutExpo))
    }

    Ob2GlassNode(
        palette = palette,
        cornerRadius = (20 * s).dp
    ) {
        Row(
            modifier = Modifier.padding(
                start = (12 * s).dp,
                top = (10 * s).dp,
                bottom = (10 * s).dp,
                end = (14 * s).dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((9 * s).dp)
        ) {
            Box(
                modifier = Modifier.size((44 * s).dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 3.6f * (size.width / 44f)
                    val inset = strokeW / 2f + (2f * (size.width / 44f))
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)
                    drawArc(
                        color = tokens.ringTrack,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW)
                    )
                    drawArc(
                        brush = Brush.linearGradient(
                            colors = listOf(tokens.ringStart, tokens.ringEnd)
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f * sweepFraction.value,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = stringResource(R.string.ob2_goal_percent),
                    color = palette.textPrimary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (10f * textScale).sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((4 * s).dp)
                ) {
                    FlagLineIcon(
                        tint = palette.accentBlue,
                        modifier = Modifier.size((10 * s).dp)
                    )
                    Text(
                        text = stringResource(R.string.ob2_goal_title),
                        color = palette.textPrimary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = (10f * textScale).sp,
                        lineHeight = (12f * textScale).sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = stringResource(R.string.ob2_goal_status),
                    color = palette.textSecondary,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = (9f * textScale).sp,
                    lineHeight = (11f * textScale).sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun CheckLineIcon(tint: Color, modifier: Modifier = Modifier) {
    val path = remember {
        Path().apply {
            moveTo(20f, 6f)
            lineTo(9f, 17f)
            lineTo(4f, 12f)
        }
    }
    Canvas(modifier = modifier) {
        val sc = minOf(size.width / 24f, size.height / 24f)
        withTransform({ scale(sc, sc, pivot = Offset.Zero) }) {
            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
private fun MicLineIcon(tint: Color, modifier: Modifier = Modifier) {
    val capsule = remember {
        Path().apply {
            moveTo(12f, 2f)
            cubicTo(10.34f, 2f, 9f, 3.34f, 9f, 5f)
            lineTo(9f, 12f)
            cubicTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
            cubicTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
            lineTo(15f, 5f)
            cubicTo(15f, 3.34f, 13.66f, 2f, 12f, 2f)
            close()
        }
    }
    val cradle = remember {
        Path().apply {
            moveTo(19f, 10f)
            lineTo(19f, 12f)
            cubicTo(19f, 15.87f, 15.87f, 19f, 12f, 19f)
            cubicTo(8.13f, 19f, 5f, 15.87f, 5f, 12f)
            lineTo(5f, 10f)
        }
    }
    Canvas(modifier = modifier) {
        val sc = minOf(size.width / 24f, size.height / 24f)
        val stroke = Stroke(width = 2.3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        withTransform({ scale(sc, sc, pivot = Offset.Zero) }) {
            drawPath(path = capsule, color = tint, style = stroke)
            drawPath(path = cradle, color = tint, style = stroke)
            drawLine(
                color = tint,
                start = Offset(12f, 19f),
                end = Offset(12f, 22f),
                strokeWidth = 2.3f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun FlagLineIcon(tint: Color, modifier: Modifier = Modifier) {
    val flag = remember {
        Path().apply {
            moveTo(4f, 15f)
            cubicTo(5f, 14f, 8f, 14f, 9f, 15f)
            cubicTo(10f, 16f, 13f, 16f, 14f, 15f)
            cubicTo(15f, 14f, 18f, 14f, 19f, 15f)
            lineTo(19f, 3f)
            cubicTo(18f, 4f, 15f, 4f, 14f, 3f)
            cubicTo(13f, 2f, 10f, 2f, 9f, 3f)
            cubicTo(8f, 4f, 5f, 4f, 4f, 3f)
            close()
        }
    }
    Canvas(modifier = modifier) {
        val sc = minOf(size.width / 24f, size.height / 24f)
        val stroke = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        withTransform({ scale(sc, sc, pivot = Offset.Zero) }) {
            drawPath(path = flag, color = tint, style = stroke)
            drawLine(
                color = tint,
                start = Offset(4f, 22f),
                end = Offset(4f, 15f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun SparkleLineIcon(tint: Color, modifier: Modifier = Modifier) {
    val sparkle = remember {
        Path().apply {
            moveTo(12f, 2.5f)
            lineTo(14.3f, 9.7f)
            lineTo(21.5f, 12f)
            lineTo(14.3f, 14.3f)
            lineTo(12f, 21.5f)
            lineTo(9.7f, 14.3f)
            lineTo(2.5f, 12f)
            lineTo(9.7f, 9.7f)
            close()
        }
    }
    Canvas(modifier = modifier) {
        val sc = minOf(size.width / 24f, size.height / 24f)
        withTransform({ scale(sc, sc, pivot = Offset.Zero) }) {
            drawPath(path = sparkle, color = tint)
        }
    }
}
