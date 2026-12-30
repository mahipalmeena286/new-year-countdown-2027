package com.grandcelebration.newyear2027.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grandcelebration.newyear2027.model.AppSettings
import com.grandcelebration.newyear2027.model.CountdownSnapshot
import com.grandcelebration.newyear2027.time.CountdownCalculator
import com.grandcelebration.newyear2027.ui.components.CitySkylineOverlay
import com.grandcelebration.newyear2027.ui.components.CrimsonWelcomeRibbon
import com.grandcelebration.newyear2027.ui.components.GlowingGoldText
import com.grandcelebration.newyear2027.ui.components.GoldCircleActionButton
import com.grandcelebration.newyear2027.ui.components.OrnateGoldPlaque
import com.grandcelebration.newyear2027.ui.components.RoyalGold
import com.grandcelebration.newyear2027.ui.components.RoyalGoldLight
import com.grandcelebration.newyear2027.ui.theme.RoyalDisplayFontFamily
import com.grandcelebration.newyear2027.ui.theme.ScriptFontFamily

@Composable
fun CelebrationScreen(
    snapshot: CountdownSnapshot,
    settings: AppSettings,
    isPaused: Boolean,
    isImmersive: Boolean,
    onTogglePause: () -> Unit,
    onReplay: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleImmersive: () -> Unit,
    onBack: () -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "celebrationPulse")
    val yearScale by pulse.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "yearScale"
    )
    val tapInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isImmersive) {
                    Modifier.clickable(
                        interactionSource = tapInteraction,
                        indication = null,
                        onClick = onToggleImmersive
                    )
                } else Modifier
            )
    ) {
        // City skyline + cheering festival crowd silhouettes matching RIGHT side of reference image
        if (settings.showSkyline) {
            CitySkylineOverlay(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .height(255.dp),
                withCrowd = true
            )
        }

        AnimatedVisibility(
            visible = !isImmersive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Subtle top row: back arrow + status badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0x990A0D18))
                            .border(1.2.dp, RoyalGold.copy(alpha = 0.8f), CircleShape)
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = RoyalGoldLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xAA0A0D18))
                            .border(1.dp, RoyalGold.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (snapshot.isNewYearArrived) {
                                "2027 LIVE • ${CountdownCalculator.formatElapsed(snapshot.elapsedSinceMidnightSeconds)}"
                            } else {
                                "PREVIEW • ${snapshot.daysFormatted}d ${snapshot.hoursFormatted}:${snapshot.minutesFormatted}:${snapshot.secondsFormatted}"
                            },
                            color = RoyalGoldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Glowing script "Happy New Year"
                GlowingGoldText(
                    text = "Happy\nNew Year",
                    fontSize = 54.sp,
                    lineHeight = 52.sp,
                    fontFamily = ScriptFontFamily,
                    fontWeight = FontWeight.Normal
                )

                // HUGE radiant 3D metallic gold 2027
                GlowingGoldText(
                    text = "2027",
                    fontSize = 86.sp,
                    lineHeight = 84.sp,
                    fontFamily = RoyalDisplayFontFamily,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 5.sp,
                    modifier = Modifier.scale(yearScale)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Ornate metallic crimson ribbon banner "★ Welcome 2027! ★"
                CrimsonWelcomeRibbon(
                    text = "Welcome 2027!",
                    fontFamily = ScriptFontFamily
                )

                // Open cinematic fireworks viewing area
                Spacer(modifier = Modifier.weight(1f))

                // Ornate gold-bordered celebration plaque
                OrnateGoldPlaque(
                    text = if (snapshot.isNewYearArrived) {
                        "New Year Celebration\nContinues..."
                    } else {
                        "Grand Celebration\nPreview Show"
                    },
                    fontFamily = RoyalDisplayFontFamily
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 4 circular gold-rimmed controls matching RIGHT side of reference image
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top
                ) {
                    GoldCircleActionButton(
                        icon = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        label = if (isPaused) "Resume" else "Pause",
                        onClick = onTogglePause,
                        isActive = isPaused
                    )
                    GoldCircleActionButton(
                        icon = Icons.Default.Replay,
                        label = "Replay",
                        onClick = onReplay
                    )
                    GoldCircleActionButton(
                        icon = if (settings.audio.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        label = if (settings.audio.isMuted) "Sound\nOff" else "Sound\nOn",
                        onClick = onToggleMute,
                        isActive = !settings.audio.isMuted
                    )
                    GoldCircleActionButton(
                        icon = if (isImmersive) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        label = "Fullscreen",
                        onClick = onToggleImmersive
                    )
                }
            }
        }

        // Subtle hint badge in fullscreen mode
        AnimatedVisibility(
            visible = isImmersive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
        ) {
            Text(
                text = "Tap anywhere to show controls",
                color = RoyalGoldLight.copy(alpha = 0.55f),
                fontSize = 11.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x66000000))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}
