package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ui.theme.SplashLogoBackStops
import com.example.ui.theme.SplashLogoFrontStops
import com.example.ui.theme.SplashThemePalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val EaseOutExpoLike = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val EaseOutPopSoft = CubicBezierEasing(0.34f, 1.4f, 0.64f, 1f)
private val EaseOutPopStrong = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
private val EaseInOutSymmetric = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

@Composable
fun SplashWaveBackground(
    palette: SplashThemePalette,
    topWaveHeightFraction: Float,
    bottomWaveHeightFraction: Float,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "splash_waves")
    val driftAX by transition.animateFloat(
        initialValue = -8f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_a_x"
    )
    val driftAY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_a_y"
    )
    val driftBX by transition.animateFloat(
        initialValue = 10f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_b_x"
    )
    val driftBY by transition.animateFloat(
        initialValue = 3f,
        targetValue = -2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_b_y"
    )

    val topWaveAPath = remember {
        Path().apply {
            moveTo(-20f, -10f)
            lineTo(290f, -10f)
            cubicTo(210f, 40f, 145f, 78f, 92f, 125f)
            cubicTo(50f, 162f, 18f, 175f, -20f, 185f)
            close()
        }
    }
    val topWaveBPath = remember {
        Path().apply {
            moveTo(-20f, -10f)
            lineTo(210f, -10f)
            cubicTo(155f, 42f, 110f, 76f, 52f, 108f)
            cubicTo(18f, 126f, 0f, 135f, -20f, 142f)
            close()
        }
    }
    val botWaveCPath = remember {
        Path().apply {
            moveTo(-10f, 158f)
            cubicTo(78f, 118f, 165f, 186f, 260f, 140f)
            cubicTo(325f, 108f, 378f, 82f, 430f, 88f)
            lineTo(430f, 230f)
            lineTo(-10f, 230f)
            close()
        }
    }
    val botWaveAPath = remember {
        Path().apply {
            moveTo(-10f, 138f)
            cubicTo(64f, 114f, 146f, 158f, 224f, 190f)
            cubicTo(295f, 218f, 370f, 198f, 430f, 165f)
            lineTo(430f, 230f)
            lineTo(-10f, 230f)
            close()
        }
    }
    val botWaveBPath = remember {
        Path().apply {
            moveTo(-10f, 175f)
            cubicTo(95f, 145f, 195f, 208f, 310f, 168f)
            cubicTo(365f, 150f, 405f, 145f, 430f, 152f)
            lineTo(430f, 230f)
            lineTo(-10f, 230f)
            close()
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to palette.bgTop,
                    0.57f to palette.bgMid,
                    1.0f to palette.bgBottom
                )
            )
        )

        // Top-left layered waves (viewBox 400 x 220 with slight bleed)
        val topW = size.width * 1.12f
        val topH = size.height * topWaveHeightFraction
        val topSx = topW / 400f
        val topSy = topH / 220f
        val topOffsetX = -size.width * 0.03f
        val topOffsetY = -topH * 0.03f

        withTransform({
            translate(left = topOffsetX, top = topOffsetY)
            scale(scaleX = topSx, scaleY = topSy, pivot = Offset.Zero)
        }) {
            withTransform({ translate(left = driftAX, top = driftAY) }) {
                drawPath(path = topWaveAPath, color = palette.waveTopA.copy(alpha = 0.58f))
            }
            withTransform({ translate(left = driftBX, top = driftBY) }) {
                drawPath(path = topWaveBPath, color = palette.waveTopB.copy(alpha = 0.72f))
            }
        }

        // Bottom layered waves (viewBox 420 x 220 with slight bleed)
        val botW = size.width * 1.16f
        val botH = size.height * bottomWaveHeightFraction
        val botSx = botW / 420f
        val botSy = botH / 220f
        val botOffsetX = -size.width * 0.04f
        val botOffsetY = size.height - botH + botH * 0.04f

        withTransform({
            translate(left = botOffsetX, top = botOffsetY)
            scale(scaleX = botSx, scaleY = botSy, pivot = Offset.Zero)
        }) {
            withTransform({ translate(left = driftBX, top = driftBY) }) {
                drawPath(path = botWaveCPath, color = palette.waveBotC.copy(alpha = 0.78f))
            }
            withTransform({ translate(left = driftAX, top = driftAY) }) {
                drawPath(path = botWaveAPath, color = palette.waveBotA.copy(alpha = 0.66f))
            }
            withTransform({ translate(left = driftBX, top = driftBY) }) {
                drawPath(path = botWaveBPath, color = palette.waveBotB.copy(alpha = 0.52f))
            }
        }
    }
}

@Composable
fun SplashBarChartWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    val bar1 = remember { Animatable(0f) }
    val bar2 = remember { Animatable(0f) }
    val bar3 = remember { Animatable(0f) }
    val bar4 = remember { Animatable(0f) }
    val arrowLine = remember { Animatable(0f) }
    val arrowHead = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            delay(220)
            bar1.animateTo(1f, tween(750, easing = EaseOutExpoLike))
        }
        launch {
            delay(340)
            bar2.animateTo(1f, tween(750, easing = EaseOutExpoLike))
        }
        launch {
            delay(460)
            bar3.animateTo(1f, tween(750, easing = EaseOutExpoLike))
        }
        launch {
            delay(580)
            bar4.animateTo(1f, tween(750, easing = EaseOutExpoLike))
        }
        launch {
            delay(520)
            arrowLine.animateTo(1f, tween(900, easing = EaseOutExpoLike))
        }
        launch {
            delay(1250)
            arrowHead.animateTo(1f, tween(450, easing = EaseOutPopStrong))
        }
    }

    val fullArrowLine = remember {
        Path().apply {
            moveTo(8f, 52f)
            cubicTo(28f, 45f, 48f, 31f, 68f, 15f)
        }
    }
    val arrowMeasure = remember {
        PathMeasure().apply { setPath(fullArrowLine, false) }
    }
    val animatedArrowPath = remember { Path() }
    val arrowHeadPath = remember {
        Path().apply {
            moveTo(58f, 12f)
            lineTo(74f, 8f)
            lineTo(71f, 24f)
            close()
        }
    }

    Canvas(modifier = modifier) {
        val s = minOf(size.width / 88f, size.height / 88f)
        val ox = (size.width - 88f * s) / 2f
        val oy = (size.height - 88f * s) / 2f

        withTransform({
            translate(ox, oy)
            scale(s, s, pivot = Offset.Zero)
        }) {
            val bars = listOf(
                Triple(10f, 64f to 14f, 0.55f to bar1.value),
                Triple(27f, 52f to 26f, 0.65f to bar2.value),
                Triple(44f, 38f to 40f, 0.75f to bar3.value),
                Triple(61f, 24f to 54f, 0.88f to bar4.value)
            )
            bars.forEach { (x, yAndH, alphaAndProg) ->
                val (y, h) = yAndH
                val (baseAlpha, prog) = alphaAndProg
                val scaledH = h * prog.coerceAtLeast(0f)
                if (scaledH > 0.1f) {
                    drawRoundRect(
                        color = color.copy(alpha = baseAlpha * prog.coerceIn(0f, 1f)),
                        topLeft = Offset(x, y + (h - scaledH)),
                        size = Size(11f, scaledH),
                        cornerRadius = CornerRadius(2.5f, 2.5f)
                    )
                }
            }

            if (arrowLine.value > 0.01f) {
                animatedArrowPath.reset()
                arrowMeasure.getSegment(0f, arrowMeasure.length * arrowLine.value, animatedArrowPath, true)
                drawPath(
                    path = animatedArrowPath,
                    color = color,
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                )
            }

            if (arrowHead.value > 0.01f) {
                val headScale = 0.4f + 0.6f * arrowHead.value
                withTransform({
                    scale(headScale, headScale, pivot = Offset(70f, 14f))
                }) {
                    drawPath(
                        path = arrowHeadPath,
                        color = color.copy(alpha = arrowHead.value.coerceIn(0f, 1f))
                    )
                }
            }
        }
    }
}

@Composable
fun SplashWalletWatermark(
    color: Color,
    detailColor: Color,
    modifier: Modifier = Modifier
) {
    val enterAlpha = remember { Animatable(0f) }
    val enterY = remember { Animatable(14f) }

    LaunchedEffect(Unit) {
        delay(400)
        launch { enterAlpha.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
        launch { enterY.animateTo(0f, tween(800, easing = EaseOutExpoLike)) }
    }

    val floatTransition = rememberInfiniteTransition(label = "wallet_float")
    val floatY by floatTransition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wallet_y"
    )
    val floatAngle by floatTransition.animateFloat(
        initialValue = -10f,
        targetValue = -7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wallet_rot"
    )

    val bill1 = remember {
        Path().apply {
            moveTo(16f, 26f)
            lineTo(44f, 10f)
            lineTo(58f, 26f)
            close()
        }
    }
    val bill2 = remember {
        Path().apply {
            moveTo(26f, 26f)
            lineTo(56f, 12f)
            lineTo(68f, 26f)
            close()
        }
    }

    Canvas(modifier = modifier) {
        val s = minOf(size.width / 88f, size.height / 76f)
        val ox = (size.width - 88f * s) / 2f
        val oy = (size.height - 76f * s) / 2f
        val alpha = enterAlpha.value.coerceIn(0f, 1f)

        if (alpha > 0.01f) {
            withTransform({
                translate(ox, oy)
                scale(s, s, pivot = Offset.Zero)
                translate(0f, enterY.value + floatY)
                rotate(degrees = floatAngle, pivot = Offset(44f, 44f))
            }) {
                drawPath(bill1, color = color.copy(alpha = 0.45f * alpha))
                drawPath(bill2, color = color.copy(alpha = 0.65f * alpha))
                drawRoundRect(
                    color = color.copy(alpha = 0.88f * alpha),
                    topLeft = Offset(10f, 24f),
                    size = Size(62f, 44f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(52f, 38f),
                    size = Size(24f, 16f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = detailColor.copy(alpha = alpha),
                    topLeft = Offset(52f, 38f),
                    size = Size(24f, 16f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 2.5f)
                )
                drawCircle(
                    color = detailColor.copy(alpha = alpha),
                    radius = 3f,
                    center = Offset(60f, 46f)
                )
            }
        }
    }
}

@Composable
fun XpendAnimatedVectorLogo(
    cutoutColor: Color,
    contentDescriptionText: String,
    modifier: Modifier = Modifier
) {
    val backRibbonProgress = remember { Animatable(0f) }
    val swooshProgress = remember { Animatable(0f) }
    val arrowheadProgress = remember { Animatable(0f) }
    val sheenProgress = remember { Animatable(-0.5f) }

    LaunchedEffect(Unit) {
        launch {
            delay(120)
            backRibbonProgress.animateTo(1f, tween(800, easing = EaseOutExpoLike))
        }
        launch {
            delay(520)
            swooshProgress.animateTo(1f, tween(650, easing = EaseOutPopSoft))
        }
        launch {
            delay(1000)
            arrowheadProgress.animateTo(1f, tween(500, easing = EaseOutPopStrong))
        }
        launch {
            delay(1400)
            sheenProgress.animateTo(1.5f, tween(800, easing = FastOutSlowInEasing))
        }
    }

    // Exact viewBox 168 x 152 geometry from prototype
    val backRibbonPath = remember {
        Path().apply {
            moveTo(32f, 22f)
            lineTo(62f, 22f)
            cubicTo(66f, 22f, 69f, 24f, 72f, 28f)
            lineTo(138f, 122f)
            cubicTo(140f, 125f, 138f, 128f, 134f, 128f)
            lineTo(106f, 128f)
            cubicTo(102f, 128f, 99f, 126f, 96f, 122f)
            lineTo(30f, 28f)
            cubicTo(28f, 25f, 30f, 22f, 32f, 22f)
            close()
        }
    }
    val cutoutPath = remember {
        Path().apply {
            moveTo(16f, 124f)
            cubicTo(48f, 110f, 88f, 74f, 128f, 34f)
        }
    }
    val frontSwooshPath = remember {
        Path().apply {
            moveTo(29f, 84f)
            cubicTo(9f, 112f, 16f, 137f, 44f, 126f)
            cubicTo(68f, 117f, 99f, 87f, 132f, 48f)
            lineTo(119f, 36f)
            cubicTo(87f, 72f, 57f, 101f, 38f, 108f)
            cubicTo(25f, 113f, 21f, 98f, 31f, 81f)
            close()
        }
    }
    val arrowHeadPath = remember {
        Path().apply {
            moveTo(111f, 26f)
            lineTo(149f, 12f)
            lineTo(139f, 50f)
            lineTo(127f, 36f)
            close()
        }
    }
    val combinedClipPath = remember {
        Path().apply {
            addPath(backRibbonPath)
            addPath(frontSwooshPath)
            addPath(arrowHeadPath)
        }
    }

    val backBrush = remember {
        Brush.linearGradient(
            colorStops = SplashLogoBackStops.toTypedArray(),
            start = Offset(28f, 18f),
            end = Offset(132f, 132f)
        )
    }
    val frontBrush = remember {
        Brush.linearGradient(
            colorStops = SplashLogoFrontStops.toTypedArray(),
            start = Offset(16f, 126f),
            end = Offset(146f, 16f)
        )
    }

    Canvas(
        modifier = modifier.semantics {
            contentDescription = contentDescriptionText
        }
    ) {
        val sx = size.width / 168f
        val sy = size.height / 152f
        val s = minOf(sx, sy)
        val ox = (size.width - 168f * s) / 2f
        val oy = (size.height - 152f * s) / 2f

        withTransform({
            translate(ox, oy)
            scale(s, s, pivot = Offset.Zero)
        }) {
            // (a) Back thick diagonal ribbon
            val bp = backRibbonProgress.value
            if (bp > 0.01f) {
                val tx = -18f * (1f - bp)
                val ty = -18f * (1f - bp)
                val sc = 0.92f + 0.08f * bp
                withTransform({
                    translate(tx, ty)
                    scale(sc, sc, pivot = Offset(84f, 76f))
                }) {
                    drawPath(
                        path = backRibbonPath,
                        brush = backBrush,
                        alpha = bp.coerceIn(0f, 1f)
                    )
                }
            }

            // (b) Cutout gap + front dynamic sweeping swoosh
            val sp = swooshProgress.value
            if (sp > 0.01f) {
                val sc = 0.92f + 0.08f * sp
                withTransform({
                    scale(sc, sc, pivot = Offset(84f, 76f))
                }) {
                    drawPath(
                        path = cutoutPath,
                        color = cutoutColor,
                        alpha = sp.coerceIn(0f, 1f),
                        style = Stroke(width = 20f, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = frontSwooshPath,
                        brush = frontBrush,
                        alpha = sp.coerceIn(0f, 1f)
                    )
                }
            }

            // (c) Sharp triangular arrowhead pointing up-right
            val ap = arrowheadProgress.value
            if (ap > 0.01f) {
                val sc = 0.3f + 0.7f * ap
                val rot = -12f * (1f - ap)
                withTransform({
                    rotate(degrees = rot, pivot = Offset(132f, 26f))
                    scale(sc, sc, pivot = Offset(132f, 26f))
                }) {
                    drawPath(
                        path = arrowHeadPath,
                        brush = frontBrush,
                        alpha = ap.coerceIn(0f, 1f)
                    )
                }
            }

            // (d) Subtle glossy diagonal sheen pass after logo settles
            val sheen = sheenProgress.value
            if (sheen > -0.45f && sheen < 1.45f) {
                val bandX = sheen * 168f
                clipPath(combinedClipPath) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0f),
                                Color.White.copy(alpha = 0.42f),
                                Color.White.copy(alpha = 0f)
                            ),
                            start = Offset(bandX - 38f, 0f),
                            end = Offset(bandX + 38f, 152f)
                        ),
                        topLeft = Offset.Zero,
                        size = Size(168f, 152f)
                    )
                }
            }
        }
    }
}

@Composable
fun XpendVectorLogoMark(
    cutoutColor: Color,
    modifier: Modifier = Modifier,
    contentDescriptionText: String? = null
) {
    val backRibbonPath = remember {
        Path().apply {
            moveTo(32f, 22f)
            lineTo(62f, 22f)
            cubicTo(66f, 22f, 69f, 24f, 72f, 28f)
            lineTo(138f, 122f)
            cubicTo(140f, 125f, 138f, 128f, 134f, 128f)
            lineTo(106f, 128f)
            cubicTo(102f, 128f, 99f, 126f, 96f, 122f)
            lineTo(30f, 28f)
            cubicTo(28f, 25f, 30f, 22f, 32f, 22f)
            close()
        }
    }
    val cutoutPath = remember {
        Path().apply {
            moveTo(16f, 124f)
            cubicTo(48f, 110f, 88f, 74f, 128f, 34f)
        }
    }
    val frontSwooshPath = remember {
        Path().apply {
            moveTo(29f, 84f)
            cubicTo(9f, 112f, 16f, 137f, 44f, 126f)
            cubicTo(68f, 117f, 99f, 87f, 132f, 48f)
            lineTo(119f, 36f)
            cubicTo(87f, 72f, 57f, 101f, 38f, 108f)
            cubicTo(25f, 113f, 21f, 98f, 31f, 81f)
            close()
        }
    }
    val arrowHeadPath = remember {
        Path().apply {
            moveTo(111f, 26f)
            lineTo(149f, 12f)
            lineTo(139f, 50f)
            lineTo(127f, 36f)
            close()
        }
    }
    val backBrush = remember {
        Brush.linearGradient(
            colorStops = SplashLogoBackStops.toTypedArray(),
            start = Offset(28f, 18f),
            end = Offset(132f, 132f)
        )
    }
    val frontBrush = remember {
        Brush.linearGradient(
            colorStops = SplashLogoFrontStops.toTypedArray(),
            start = Offset(16f, 126f),
            end = Offset(146f, 16f)
        )
    }

    val canvasModifier = if (contentDescriptionText != null) {
        modifier.semantics { contentDescription = contentDescriptionText }
    } else {
        modifier
    }

    Canvas(modifier = canvasModifier) {
        val sx = size.width / 168f
        val sy = size.height / 152f
        val s = minOf(sx, sy)
        val ox = (size.width - 168f * s) / 2f
        val oy = (size.height - 152f * s) / 2f

        withTransform({
            translate(ox, oy)
            scale(s, s, pivot = Offset.Zero)
        }) {
            drawPath(path = backRibbonPath, brush = backBrush)
            drawPath(
                path = cutoutPath,
                color = cutoutColor,
                style = Stroke(width = 20f, cap = StrokeCap.Round)
            )
            drawPath(path = frontSwooshPath, brush = frontBrush)
            drawPath(path = arrowHeadPath, brush = frontBrush)
        }
    }
}

@Composable
fun ConvergingDualStrokeLoader(
    palette: SplashThemePalette,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "v1_loader")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 2400
                0f at 0 using EaseInOutSymmetric
                1f at 1200 using EaseInOutSymmetric
                0f at 2040 using EaseInOutSymmetric
                0f at 2400
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "v1_scale"
    )
    val strokeAlpha by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 2400
                0.5f at 0 using EaseInOutSymmetric
                1f at 1200 using EaseInOutSymmetric
                0.25f at 2040 using EaseInOutSymmetric
                0.25f at 2400
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "v1_alpha"
    )

    Canvas(modifier = modifier) {
        val corner = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(
            color = palette.loaderTrack,
            cornerRadius = corner,
            size = size
        )

        val halfW = size.width / 2f
        val barW = (halfW * progress).coerceAtLeast(0f)
        if (barW > 0.5f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(palette.loaderDeep, palette.loaderLight),
                    startX = 0f,
                    endX = halfW
                ),
                topLeft = Offset.Zero,
                size = Size(barW, size.height),
                cornerRadius = corner,
                alpha = strokeAlpha.coerceIn(0f, 1f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(palette.loaderLight, palette.loaderDeep),
                    startX = halfW,
                    endX = size.width
                ),
                topLeft = Offset(size.width - barW, 0f),
                size = Size(barW, size.height),
                cornerRadius = corner,
                alpha = strokeAlpha.coerceIn(0f, 1f)
            )
        }
    }
}
