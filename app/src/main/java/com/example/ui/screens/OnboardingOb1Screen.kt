package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalXpendColors
import com.example.ui.theme.OnboardingDarkPalette
import com.example.ui.theme.OnboardingLightPalette
import com.example.ui.theme.OnboardingThemePalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CopyEaseOutExpo = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun OnboardingOb1Screen(
    onSkipToAuth: () -> Unit,
    onContinueToOb2: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalXpendColors.current.isDark
    val palette = if (isDark) OnboardingDarkPalette else OnboardingLightPalette

    val copyAlpha = remember { Animatable(0f) }
    val copyOffsetY = remember { Animatable(12f) }
    val footerAlpha = remember { Animatable(0f) }
    val footerOffsetY = remember { Animatable(10f) }

    LaunchedEffect(Unit) {
        launch {
            delay(480)
            launch { copyAlpha.animateTo(1f, tween(650, easing = CopyEaseOutExpo)) }
            launch { copyOffsetY.animateTo(0f, tween(650, easing = CopyEaseOutExpo)) }
        }
        launch {
            delay(600)
            launch { footerAlpha.animateTo(1f, tween(600, easing = CopyEaseOutExpo)) }
            launch { footerOffsetY.animateTo(0f, tween(600, easing = CopyEaseOutExpo)) }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ob1_screen")
    ) {
        OnboardingAmbientBackground(palette = palette, isDark = isDark)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp, vertical = 12.dp)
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
                    skipTag = "ob1_skip_button"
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
                        EcosystemIllustrationStage(
                            palette = palette,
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
                            Ob1CopyBlock(
                                palette = palette,
                                headingSize = headingSize,
                                descSize = descSize,
                                modifier = Modifier.graphicsLayer {
                                    alpha = copyAlpha.value
                                    translationY = copyOffsetY.value * density
                                }
                            )
                            Spacer(modifier = Modifier.height(26.dp))
                            Ob1FooterBlock(
                                palette = palette,
                                onContinue = onContinueToOb2,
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
                                .height(250.dp)
                                .padding(vertical = 4.dp)
                        } else {
                            Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .heightIn(min = 250.dp, max = 420.dp)
                                .padding(vertical = 6.dp)
                        }

                        EcosystemIllustrationStage(
                            palette = palette,
                            modifier = stageModifier
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 460.dp)
                                .padding(bottom = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Ob1CopyBlock(
                                palette = palette,
                                headingSize = headingSize,
                                descSize = descSize,
                                modifier = Modifier.graphicsLayer {
                                    alpha = copyAlpha.value
                                    translationY = copyOffsetY.value * density
                                }
                            )
                            Spacer(modifier = Modifier.height(if (isTablet) 28.dp else 22.dp))
                            Ob1FooterBlock(
                                palette = palette,
                                onContinue = onContinueToOb2,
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
internal fun OnboardingTopBar(
    palette: OnboardingThemePalette,
    onSkip: () -> Unit,
    skipTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            XpendVectorLogoMark(
                cutoutColor = palette.cutout,
                contentDescriptionText = stringResource(R.string.splash_logo_content_description),
                modifier = Modifier.size(width = 26.dp, height = 24.dp)
            )
            Text(
                text = stringResource(R.string.splash_app_name),
                color = palette.textPrimary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                letterSpacing = (-0.2).sp
            )
        }

        val interaction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .widthIn(min = 48.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(bounded = true, color = palette.accentBlue),
                    role = Role.Button,
                    onClick = onSkip
                )
                .padding(horizontal = 14.dp)
                .testTag(skipTag),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.ob1_skip),
                color = palette.textSecondary,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp
            )
        }
    }
}

@Composable
private fun Ob1CopyBlock(
    palette: OnboardingThemePalette,
    headingSize: androidx.compose.ui.unit.TextUnit,
    descSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.ob1_heading),
            color = palette.textPrimary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = headingSize,
            lineHeight = headingSize * 1.22f,
            letterSpacing = (-0.5).sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.ob1_description),
            color = palette.textSecondary,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = descSize,
            lineHeight = descSize * 1.6f,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp)
        )
    }
}

@Composable
private fun Ob1FooterBlock(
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
            label = stringResource(R.string.ob1_continue),
            palette = palette,
            onClick = onContinue,
            testTag = "ob1_continue_button"
        )
        OnboardingPaginationDots(
            activeIndex = 0,
            totalCount = 2,
            palette = palette,
            contentDescriptionText = stringResource(R.string.ob1_pagination_cd),
            modifier = Modifier.testTag("ob1_pagination")
        )
    }
}

@Composable
fun OnboardingPrimaryCta(
    label: String,
    palette: OnboardingThemePalette,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .height(52.dp)
            .shadow(
                elevation = 14.dp,
                shape = shape,
                ambientColor = palette.ctaShadow,
                spotColor = palette.ctaShadow
            )
            .clip(shape)
            .background(
                Brush.linearGradient(colors = listOf(palette.ctaStart, palette.ctaEnd))
            )
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = Color.White.copy(alpha = 0.25f)),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            letterSpacing = 0.15.sp
        )
    }
}

@Composable
fun OnboardingPaginationDots(
    activeIndex: Int,
    totalCount: Int,
    palette: OnboardingThemePalette,
    contentDescriptionText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics { contentDescription = contentDescriptionText },
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalCount) { index ->
            val isActive = index == activeIndex
            if (isActive) {
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 6.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = CircleShape,
                            ambientColor = palette.dotGlow,
                            spotColor = palette.dotGlow
                        )
                        .clip(CircleShape)
                        .background(palette.accentBlue)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(palette.dotInactive)
                )
            }
        }
    }
}
