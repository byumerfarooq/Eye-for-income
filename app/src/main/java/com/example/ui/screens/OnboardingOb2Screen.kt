package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalXpendColors
import com.example.ui.theme.Ob2DarkPalette
import com.example.ui.theme.Ob2DarkVisualTokens
import com.example.ui.theme.Ob2LightPalette
import com.example.ui.theme.Ob2LightVisualTokens
import com.example.ui.theme.OnboardingThemePalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Ob2CopyEaseOutExpo = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun OnboardingOb2Screen(
    onBackToOb1: () -> Unit,
    onSkipToAuth: () -> Unit,
    onContinueToAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToOb1() }

    val isDark = LocalXpendColors.current.isDark
    val palette = if (isDark) Ob2DarkPalette else Ob2LightPalette
    val tokens = if (isDark) Ob2DarkVisualTokens else Ob2LightVisualTokens

    val copyAlpha = remember { Animatable(0f) }
    val copyOffsetY = remember { Animatable(12f) }
    val footerAlpha = remember { Animatable(0f) }
    val footerOffsetY = remember { Animatable(10f) }

    LaunchedEffect(Unit) {
        launch {
            delay(560)
            launch { copyAlpha.animateTo(1f, tween(650, easing = Ob2CopyEaseOutExpo)) }
            launch { copyOffsetY.animateTo(0f, tween(650, easing = Ob2CopyEaseOutExpo)) }
        }
        launch {
            delay(680)
            launch { footerAlpha.animateTo(1f, tween(600, easing = Ob2CopyEaseOutExpo)) }
            launch { footerOffsetY.animateTo(0f, tween(600, easing = Ob2CopyEaseOutExpo)) }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ob2_screen")
    ) {
        OnboardingAmbientBackground(palette = palette, isDark = isDark)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            val isLandscapeSplit = maxWidth > maxHeight && maxWidth >= 560.dp
            val isTablet = minOf(maxWidth, maxHeight) >= 600.dp
            val isShortPortrait = !isLandscapeSplit && maxHeight < 580.dp

            val headingSize = if (isTablet) 30.sp else if (maxWidth < 350.dp) 22.sp else 25.sp
            val descSize = if (isTablet) 15.5.sp else 13.5.sp

            Column(modifier = Modifier.fillMaxSize()) {
                OnboardingTopBar(
                    palette = palette,
                    onSkip = onSkipToAuth,
                    skipTag = "ob2_skip_button"
                )

                if (isLandscapeSplit) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(28.dp)
                    ) {
                        Ob2IntelligentPlanningStage(
                            palette = palette,
                            tokens = tokens,
                            modifier = Modifier
                                .weight(1.05f)
                                .fillMaxHeight()
                        )

                        Column(
                            modifier = Modifier
                                .weight(0.95f)
                                .widthIn(max = 420.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Ob2CopyBlock(
                                palette = palette,
                                headingSize = headingSize,
                                descSize = descSize,
                                modifier = Modifier.graphicsLayer {
                                    alpha = copyAlpha.value
                                    translationY = copyOffsetY.value * density
                                }
                            )
                            Spacer(modifier = Modifier.height(26.dp))
                            Ob2FooterBlock(
                                palette = palette,
                                onContinue = onContinueToAuth,
                                modifier = Modifier.graphicsLayer {
                                    alpha = footerAlpha.value
                                    translationY = footerOffsetY.value * density
                                }
                            )
                        }
                    }
                } else {
                    val containerModifier = if (isShortPortrait) {
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    }

                    Column(
                        modifier = containerModifier,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        val stageModifier = if (isShortPortrait) {
                            Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .padding(vertical = 4.dp)
                        } else {
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .heightIn(min = 260.dp, max = 420.dp)
                                .padding(vertical = 6.dp)
                        }

                        Ob2IntelligentPlanningStage(
                            palette = palette,
                            tokens = tokens,
                            modifier = stageModifier
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 460.dp)
                                .padding(bottom = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Ob2CopyBlock(
                                palette = palette,
                                headingSize = headingSize,
                                descSize = descSize,
                                modifier = Modifier.graphicsLayer {
                                    alpha = copyAlpha.value
                                    translationY = copyOffsetY.value * density
                                }
                            )
                            Spacer(modifier = Modifier.height(if (isTablet) 28.dp else 22.dp))
                            Ob2FooterBlock(
                                palette = palette,
                                onContinue = onContinueToAuth,
                                modifier = Modifier.graphicsLayer {
                                    alpha = footerAlpha.value
                                    translationY = footerOffsetY.value * density
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Ob2CopyBlock(
    palette: OnboardingThemePalette,
    headingSize: TextUnit,
    descSize: TextUnit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.ob2_heading),
            color = palette.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = headingSize,
            lineHeight = headingSize * 1.2f,
            letterSpacing = (-0.5).sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.ob2_description),
            color = palette.textSecondary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = descSize,
            lineHeight = descSize * 1.62f,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 380.dp)
        )
    }
}

@Composable
private fun Ob2FooterBlock(
    palette: OnboardingThemePalette,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OnboardingPrimaryCta(
            label = stringResource(R.string.ob2_continue),
            palette = palette,
            onClick = onContinue,
            testTag = "ob2_continue_button"
        )
        OnboardingPaginationDots(
            activeIndex = 1,
            totalCount = 2,
            palette = palette,
            contentDescriptionText = stringResource(R.string.ob2_pagination_cd),
            modifier = Modifier.testTag("ob2_pagination")
        )
    }
}
