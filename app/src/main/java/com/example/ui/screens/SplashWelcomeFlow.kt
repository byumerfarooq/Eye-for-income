package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CtaGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.XpendAmbientCanvas
import com.example.ui.components.XpendLogoEmblem
import com.example.ui.theme.BotanicalLime
import com.example.ui.theme.BotanicalMoss
import com.example.ui.theme.BotanicalSage
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalXpendColors
import kotlinx.coroutines.delay

@Composable
fun XpendSplashScreen(
    isReturningSession: Boolean,
    onSplashFinished: () -> Unit
) {
    val xc = LocalXpendColors.current
    var progress by remember { mutableFloatStateOf(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val floatY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val ring1Scale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.68f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring1"
    )
    val ring1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring1_alpha"
    )

    val messages = remember {
        listOf(
            "Setting up your money tracker...",
            "Loading your accounts & budgets...",
            "Preparing your monthly overview...",
            "Ready! Launching xpend..."
        )
    }

    LaunchedEffect(Unit) {
        val totalMs = 2600L
        val stepMs = 50L
        var elapsed = 0L
        while (elapsed < totalMs) {
            delay(stepMs)
            elapsed += stepMs
            progress = (elapsed.toFloat() / totalMs).coerceIn(0f, 1f)
        }
        onSplashFinished()
    }

    val statusMsg = messages[(progress * messages.size).toInt().coerceIn(0, messages.lastIndex)]
    val pctText = "${(progress * 100).toInt()}%"

    XpendAmbientCanvas {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .clickable(onClick = onSplashFinished)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.size(132.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .scale(ring1Scale)
                            .alpha(ring1Alpha)
                            .border(1.5.dp, BotanicalLime, RoundedCornerShape(32.dp))
                    )
                    Box(
                        modifier = Modifier
                            .offset(y = floatY.dp)
                            .size(96.dp)
                            .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = BotanicalSage, spotColor = BotanicalMoss)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Brush.linearGradient(listOf(BotanicalMoss, BotanicalSage)))
                            .border(1.5.dp, BotanicalLime.copy(alpha = 0.55f), RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "x",
                            color = BotanicalLime,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "xpend",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = xc.textPrimary
                    )
                    Text(
                        text = "Money follows my friend.",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = xc.mint
                    )
                    Text(
                        text = "Decide where your money goes — not just where it went.",
                        fontSize = 12.sp,
                        color = xc.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(xc.textSecondary.copy(alpha = 0.16f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Brush.horizontalGradient(listOf(xc.mint, xc.lime)))
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(statusMsg, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, color = xc.textSecondary)
                        Text(pctText, style = LedgerTypography.axisLabel, fontWeight = FontWeight.Bold, color = xc.textPrimary)
                    }
                }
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
