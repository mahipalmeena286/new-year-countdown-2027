package com.grandcelebration.newyear2027.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grandcelebration.newyear2027.data.Farewell2026Quotes
import com.grandcelebration.newyear2027.model.AppSettings
import com.grandcelebration.newyear2027.model.CelebrationPhase
import com.grandcelebration.newyear2027.model.CountdownSnapshot
import com.grandcelebration.newyear2027.model.FireworksTheme
import com.grandcelebration.newyear2027.model.MusicTrack
import com.grandcelebration.newyear2027.time.CountdownCalculator
import com.grandcelebration.newyear2027.ui.components.AudioControlSheet
import com.grandcelebration.newyear2027.ui.components.CitySkylineOverlay
import com.grandcelebration.newyear2027.ui.components.FireworksThemeSheet
import com.grandcelebration.newyear2027.ui.components.GlowingGoldText
import com.grandcelebration.newyear2027.ui.components.GoldCircleActionButton
import com.grandcelebration.newyear2027.ui.components.GoldenCrownEmblem
import com.grandcelebration.newyear2027.ui.components.GrandCountdownOdometerPanel
import com.grandcelebration.newyear2027.ui.components.MechanicalRollingDateBar
import com.grandcelebration.newyear2027.ui.components.RoyalGold
import com.grandcelebration.newyear2027.ui.components.RoyalGoldDeep
import com.grandcelebration.newyear2027.ui.components.RoyalGoldLight
import com.grandcelebration.newyear2027.ui.theme.CleanUiFontFamily
import com.grandcelebration.newyear2027.ui.theme.RoyalDisplayFontFamily
import com.grandcelebration.newyear2027.ui.theme.ScriptFontFamily
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    snapshot: CountdownSnapshot,
    settings: AppSettings,
    liveFps: Int,
    onSelectTheme: (FireworksTheme) -> Unit,
    onSelectMusicTrack: (MusicTrack) -> Unit,
    onToggleMute: () -> Unit,
    onMasterVolume: (Float) -> Unit,
    onMusicVolume: (Float) -> Unit,
    onFireworksVolume: (Float) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleRockets: (Boolean) -> Unit,
    onToggleExplosions: (Boolean) -> Unit,
    onToggleCrackle: (Boolean) -> Unit,
    onOpenFarewell2026: () -> Unit,
    onOpenCelebration: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var showThemeSheet by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }
    var whisperIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(6500L)
            whisperIndex = (whisperIndex + 1) % 10
        }
    }

    val motion = rememberInfiniteTransition(label = "home3dMotion")
    val ctaGlow by motion.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "scale"
    )
    // Gentle real-time 3D breathing parallax matching the OpenGL ES 3D camera
    val yearTiltY by motion.animateFloat(
        initialValue = -5.5f,
        targetValue = 5.5f,
        animationSpec = infiniteRepeatable(tween(5200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "yearTiltY"
    )
    val panelTiltX by motion.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(tween(4600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "panelTiltX"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        if (settings.showSkyline) {
            CitySkylineOverlay(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .height(235.dp),
                withCrowd = false
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.TopCenter)
                .background(Brush.verticalGradient(listOf(Color(0x8803040A), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .align(Alignment.BottomCenter)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC04050B))))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Top live clock, optional live FPS badge & timezone pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${snapshot.currentDate.hour12Formatted}:${snapshot.currentDate.minuteFormatted}:${snapshot.currentDate.secondFormatted} ${snapshot.currentDate.amPm}",
                    color = RoyalGoldLight.copy(alpha = 0.92f),
                    fontFamily = CleanUiFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (settings.showFpsCounter) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xAA0A1A14))
                                .border(0.8.dp, Color(0x8834D399), RoundedCornerShape(10.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$liveFps FPS",
                                color = Color(0xFF6EE7B7),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x990A0D18))
                            .border(0.8.dp, Color(0x55FFD54F), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = snapshot.currentDate.timezoneId.substringAfterLast('/'),
                            color = Color(0xFFE7D39B),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            GoldenCrownEmblem()

            GlowingGoldText(
                text = "New Year\nCountdown",
                fontSize = 42.sp,
                lineHeight = 40.sp,
                fontFamily = ScriptFontFamily,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.fillMaxWidth()
            )

            // Massive metallic gold 2027 with true 3D perspective breathing rotation
            GlowingGoldText(
                text = "2027",
                fontSize = 66.sp,
                lineHeight = 66.sp,
                fontFamily = RoyalDisplayFontFamily,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                modifier = Modifier.graphicsLayer {
                    if (settings.enable3dCameraMotion) {
                        cameraDistance = 12f * density.density
                        rotationY = yearTiltY
                    }
                }
            )

            // Emotional 2026 rotating whisper line
            AnimatedContent(
                targetState = whisperIndex,
                transitionSpec = { fadeIn(tween(750)) togetherWith fadeOut(tween(550)) },
                label = "whisperAnim"
            ) { idx ->
                Text(
                    text = Farewell2026Quotes.pickWhisper(idx, settings.tributeLanguage),
                    color = Color(0xFFF6EFE0),
                    fontFamily = CleanUiFontFamily,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp),
                    style = TextStyle(shadow = Shadow(Color(0xCC000000), Offset(0f, 2f), 8f))
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3D Mechanical Rolling Countdown Odometer Panel with gentle 3D tilt
            GrandCountdownOdometerPanel(
                snapshot = snapshot,
                displayFont = RoyalDisplayFontFamily,
                labelFont = CleanUiFontFamily,
                modifier = Modifier.graphicsLayer {
                    if (settings.enable3dCameraMotion) {
                        cameraDistance = 14f * density.density
                        rotationX = panelTiltX
                    }
                }
            )

            Spacer(modifier = Modifier.height(9.dp))

            // 3D Mechanical Rolling Date Drum (WED | 31 | DEC | 2026 -> FRI | 01 | JAN | 2027)
            MechanicalRollingDateBar(
                date = snapshot.currentDate,
                displayFont = RoyalDisplayFontFamily
            )

            Spacer(modifier = Modifier.height(7.dp))

            // Target date + Emotional Farewell 2026 quick-pill row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xD90A0C16))
                        .border(1.dp, Brush.horizontalGradient(listOf(RoyalGoldDeep, RoyalGoldLight, RoyalGoldDeep)), RoundedCornerShape(20.dp))
                        .padding(horizontal = 11.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.CalendarMonth, null, tint = RoyalGold, modifier = Modifier.size(13.dp))
                        Text(
                            text = if (snapshot.isNewYearArrived) "2027 Live!" else "1 Jan 2027 • 12 AM",
                            color = RoyalGoldLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xDD2E131E), Color(0xDD1A0E16)))
                        )
                        .border(1.1.dp, Color(0xFFFF8AA6), RoundedCornerShape(20.dp))
                        .clickable { onOpenFarewell2026() }
                        .padding(horizontal = 11.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(Icons.Default.Favorite, null, tint = Color(0xFFFF6B8B), modifier = Modifier.size(13.dp))
                        Text(
                            text = "Farewell 2026",
                            color = Color(0xFFFFDDE6),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = true).height(62.dp))

            GlowingGoldText(
                text = "Happy\nNew Year!",
                fontSize = 35.sp,
                lineHeight = 34.sp,
                fontFamily = ScriptFontFamily,
                fontWeight = FontWeight.Normal,
                shimmer = false
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 4 circular gold-rimmed action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Top
            ) {
                GoldCircleActionButton(
                    icon = Icons.Default.Celebration,
                    label = "Fireworks\nTheme",
                    onClick = { showThemeSheet = true },
                    isActive = showThemeSheet
                )
                GoldCircleActionButton(
                    icon = if (settings.audio.isMuted) Icons.Default.MusicOff else Icons.Default.MusicNote,
                    label = "Music &\nAudio",
                    onClick = { showAudioSheet = true },
                    isActive = showAudioSheet
                )
                GoldCircleActionButton(
                    icon = Icons.Default.Settings,
                    label = "Settings",
                    onClick = onOpenSettings
                )
                GoldCircleActionButton(
                    icon = Icons.Default.Share,
                    label = "Share",
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "New Year Countdown 2027")
                            putExtra(Intent.EXTRA_TEXT, CountdownCalculator.formatShareText(snapshot))
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share New Year 2027"))
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val ctaShape = RoundedCornerShape(28.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .scale(ctaGlow)
                    .shadow(14.dp, ctaShape, spotColor = RoyalGold)
                    .clip(ctaShape)
                    .background(Brush.horizontalGradient(listOf(Color(0xEE1A1307), Color(0xEE2B1E08), Color(0xEE1A1307))))
                    .border(1.6.dp, Brush.horizontalGradient(listOf(RoyalGoldDeep, RoyalGoldLight, RoyalGold, RoyalGoldLight, RoyalGoldDeep)), ctaShape)
                    .clickable { onOpenCelebration() }
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.AutoAwesome, null, tint = RoyalGoldLight, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (snapshot.isNewYearArrived) "Watch the Grand 2027 Celebration!" else "Get Ready for the Grand Celebration!",
                        color = RoyalGoldLight,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Cinematic final-10-seconds overlay
        AnimatedVisibility(
            visible = snapshot.phase == CelebrationPhase.FINAL_TEN && !snapshot.isNewYearArrived,
            enter = fadeIn() + scaleIn(initialScale = 1.5f),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color(0xB0060812))
                    .border(2.dp, RoyalGold, RoundedCornerShape(32.dp))
                    .padding(horizontal = 36.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Thank you, 2026...",
                    color = Color(0xFFFFD1DC),
                    fontFamily = ScriptFontFamily,
                    fontSize = 24.sp
                )
                GlowingGoldText(
                    text = snapshot.seconds.toString(),
                    fontSize = 94.sp,
                    fontFamily = RoyalDisplayFontFamily,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }

    if (showThemeSheet) {
        FireworksThemeSheet(
            currentTheme = settings.fireworksTheme,
            onSelectTheme = onSelectTheme,
            onDismiss = { showThemeSheet = false }
        )
    }

    if (showAudioSheet) {
        AudioControlSheet(
            audio = settings.audio,
            onToggleMute = onToggleMute,
            onSelectMusicTrack = onSelectMusicTrack,
            onMasterChange = onMasterVolume,
            onMusicChange = onMusicVolume,
            onFireworksChange = onFireworksVolume,
            onToggleMusic = onToggleMusic,
            onToggleRockets = onToggleRockets,
            onToggleExplosions = onToggleExplosions,
            onToggleCrackle = onToggleCrackle,
            onDismiss = { showAudioSheet = false }
        )
    }
}
