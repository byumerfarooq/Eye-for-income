package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.XpendAmbientCanvas
import com.example.ui.components.XpendLogoEmblem
import com.example.ui.theme.LocalXpendColors
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SplashDarkPalette
import com.example.ui.theme.SplashLightPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun XpendSplashScreen(
    isReturningSession: Boolean,
    onSplashFinished: () -> Unit
) {
    val xc = LocalXpendColors.current
    val palette = if (xc.isDark) SplashDarkPalette else SplashLightPalette
    val riseEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }

    val wordmarkProgress = remember { Animatable(0f) }
    val taglineProgress = remember { Animatable(0f) }
    val loaderAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            delay(720)
            wordmarkProgress.animateTo(1f, tween(durationMillis = 750, easing = riseEase))
        }
        launch {
            delay(920)
            taglineProgress.animateTo(1f, tween(durationMillis = 750, easing = riseEase))
        }
        launch {
            delay(1020)
            loaderAlpha.animateTo(1f, tween(durationMillis = 500, easing = FastOutSlowInEasing))
        }
        delay(2800L)
        onSplashFinished()
    }

    val appName = stringResource(R.string.splash_app_name)
    val tagline = stringResource(R.string.splash_tagline)
    val logoCd = stringResource(R.string.splash_logo_content_description)
    val interactionSource = remember { MutableInteractionSource() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("splash_screen")
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = "Continue to Xpend",
                onClick = onSplashFinished
            )
    ) {
        val isCompactHeight = maxHeight < 520.dp
        val isLandscape = maxWidth > maxHeight
        val minDim = minOf(maxWidth, maxHeight)

        // Responsive proportional scale factors adapted to phones, foldables, landscape, and tablets
        val logoWidth = (minDim * if (isLandscape) 0.34f else 0.45f).coerceIn(112.dp, 232.dp)
        val logoHeight = logoWidth * (152f / 168f)

        val wordmarkSp = (logoWidth.value * 0.29f).coerceIn(34f, 64f).sp
        val taglineSp = (logoWidth.value * 0.084f).coerceIn(12f, 18f).sp
        val loaderWidth = (maxWidth * if (isLandscape) 0.40f else 0.58f).coerceIn(168.dp, 284.dp)
        val loaderHeight = (minDim * 0.0085f).coerceIn(3.dp, 4.5.dp)

        val gapLogoToWordmark = if (isCompactHeight) 6.dp else (minDim * 0.025f).coerceIn(8.dp, 16.dp)
        val gapWordmarkToTagline = if (isCompactHeight) 4.dp else 6.dp
        val gapTaglineToLoader = if (isCompactHeight) 20.dp else (maxHeight * 0.048f).coerceIn(26.dp, 44.dp)

        val topWaveFraction = if (isLandscape) 0.34f else 0.29f
        val botWaveFraction = if (isLandscape) 0.34f else 0.29f
        val chartSize = (minDim * 0.22f).coerceIn(58.dp, 108.dp)
        val walletWidth = (minDim * 0.21f).coerceIn(56.dp, 104.dp)
        val walletHeight = walletWidth * (70f / 78f)
        val centerOffsetY = if (isCompactHeight) 0.dp else (-10).dp

        // Full-bleed edge-to-edge animated ocean/sky background
        SplashWaveBackground(
            palette = palette,
            topWaveHeightFraction = topWaveFraction,
            bottomWaveHeightFraction = botWaveFraction,
            modifier = Modifier.fillMaxSize()
        )

        // Safe-area-aware foreground watermarks & centered brand composition
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top-right rising bar chart watermark
            SplashBarChartWatermark(
                color = palette.watermarkChart,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = if (isCompactHeight) 12.dp else 20.dp, end = 22.dp)
                    .size(chartSize)
            )

            // Bottom-right subtle tilted wallet watermark
            SplashWalletWatermark(
                color = palette.watermarkWallet,
                detailColor = palette.walletDetail,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = if (isCompactHeight) 10.dp else 18.dp, end = 22.dp)
                    .size(width = walletWidth, height = walletHeight)
            )

            // Centered logo, app name, tagline & dual-stroke loader
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .graphicsLayer { translationY = centerOffsetY.toPx() }
            ) {
                XpendAnimatedVectorLogo(
                    cutoutColor = palette.cutout,
                    contentDescriptionText = logoCd,
                    modifier = Modifier
                        .size(width = logoWidth, height = logoHeight)
                        .testTag("splash_logo")
                )

                Spacer(modifier = Modifier.height(gapLogoToWordmark))

                Text(
                    text = appName,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = wordmarkSp,
                    lineHeight = wordmarkSp * 1.05f,
                    letterSpacing = (-0.035f * wordmarkSp.value).sp,
                    color = palette.wordmark,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .testTag("splash_app_name")
                        .graphicsLayer {
                            alpha = wordmarkProgress.value.coerceIn(0f, 1f)
                            translationY = 12.dp.toPx() * (1f - wordmarkProgress.value)
                        }
                )

                Spacer(modifier = Modifier.height(gapWordmarkToTagline))

                Text(
                    text = tagline,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = taglineSp,
                    letterSpacing = (0.03f * taglineSp.value).sp,
                    color = palette.tagline,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .testTag("splash_tagline")
                        .graphicsLayer {
                            alpha = taglineProgress.value.coerceIn(0f, 1f)
                            translationY = 10.dp.toPx() * (1f - taglineProgress.value)
                        }
                )

                Spacer(modifier = Modifier.height(gapTaglineToLoader))

                ConvergingDualStrokeLoader(
                    palette = palette,
                    modifier = Modifier
                        .size(width = loaderWidth, height = loaderHeight)
                        .testTag("splash_loader")
                        .graphicsLayer {
                            alpha = loaderAlpha.value.coerceIn(0f, 1f)
                        }
                )
            }
        }
    }
}


@Composable
fun XpendWelcomeScreen(
    onGetStarted: () -> Unit,
    onExistingSignIn: () -> Unit
) {
    val xc = LocalXpendColors.current
    XpendAmbientCanvas {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    XpendLogoEmblem()
                    Text("xpend", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = xc.textPrimary)
                }
                GlassCard(
                    cornerRadius = 999.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("PKR • Pakistan First", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                }
            }

            HeroBalanceCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = xc.mint.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "Beyond Expense Tracking",
                            fontSize = 10.5.sp,
                            letterSpacing = 0.4.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = xc.mint,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Text(
                        text = "Take complete control of your financial life.",
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = xc.textPrimary
                    )

                    Text(
                        text = "Unify banks, mobile wallets, cash, income, budgets, and reports in one calm place.",
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = xc.textSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            Triple("Clear", "Budgets & Goals", xc.textPrimary),
                            Triple("Chat + Voice", "Quick Entry", xc.textPrimary),
                            Triple("Reports", "CSV & History", xc.textPrimary)
                        ).forEach { (headline, sub, accent) ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(xc.glassSubtle)
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(headline, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = accent)
                                Text(sub, fontSize = 10.sp, color = xc.textSecondary)
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CtaGradientButton(
                    text = "Get Started →",
                    onClick = onGetStarted,
                    modifier = Modifier.fillMaxWidth().testTag("welcome_get_started_button")
                )
                GlassCard(
                    modifier = Modifier.fillMaxWidth().testTag("welcome_login_button"),
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(vertical = 13.dp),
                    onClick = onExistingSignIn
                ) {
                    Text(
                        text = "I Already Have an Account • Log In",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = xc.textPrimary,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

private data class IntroSlide(
    val badge: String,
    val emoji: String,
    val title: String,
    val desc: String,
    val highlight: String
)

@Composable
fun XpendIntroSlidesScreen(
    onBackToWelcome: () -> Unit,
    onContinueToAuth: () -> Unit
) {
    val xc = LocalXpendColors.current
    val slides = remember {
        listOf(
                IntroSlide(
                badge = "01 / 03 • Complete Picture",
                emoji = "🏦",
                title = "Simple Money Tracking",
                desc = "Track your balances across banks, mobile wallets, and cash without mixing transfers with income.",
                highlight = "Moving money between your own accounts never counts as spending."
            ),
            IntroSlide(
                badge = "02 / 03 • Effortless Entry",
                emoji = "🎙️",
                title = "Quick Chat & Voice Entry",
                desc = "Speak or type naturally: “I spent Rs. 500 on petrol today.” Review the details and confirm before saving.",
                highlight = "Always lets you review every detail before saving."
            ),
            IntroSlide(
                badge = "03 / 03 • Clear Planning",
                emoji = "🧭",
                title = "Category Budgets & Goals",
                desc = "Set dedicated monthly budgets per category, follow your spending progress, and build savings goals smoothly.",
                highlight = "Stay on track with clear monthly budgets and reports."
            )
        )
    }
    var idx by remember { mutableIntStateOf(0) }
    val slide = slides[idx]

    BackHandler {
        if (idx > 0) idx-- else onBackToWelcome()
    }

    XpendAmbientCanvas {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(slide.badge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = xc.textSecondary)
                Text(
                    text = "Skip",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = xc.textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onContinueToAuth)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            HeroBalanceCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.linearGradient(listOf(xc.lime.copy(alpha = 0.35f), xc.glassSubtle)))
                            .border(1.dp, xc.glassBorderStrong, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(slide.emoji, fontSize = 36.sp)
                    }
                    Text(
                        text = slide.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = xc.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = slide.desc,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = xc.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(xc.glassSubtle)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "✓ ${slide.highlight}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = xc.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    slides.indices.forEach { i ->
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (i == idx) 28.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (i == idx) xc.lime else xc.textMuted.copy(alpha = 0.4f))
                                .clickable { idx = i }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(vertical = 13.dp),
                        onClick = { if (idx > 0) idx-- else onBackToWelcome() }
                    ) {
                        Text(
                            text = "← Back",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = xc.textPrimary,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                    CtaGradientButton(
                        text = if (idx < 2) "Continue →" else "Create Account →",
                        onClick = { if (idx < 2) idx++ else onContinueToAuth() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
