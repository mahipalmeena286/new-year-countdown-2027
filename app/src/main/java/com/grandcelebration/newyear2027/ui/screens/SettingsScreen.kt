package com.grandcelebration.newyear2027.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grandcelebration.newyear2027.BuildConfig
import com.grandcelebration.newyear2027.model.AppSettings
import com.grandcelebration.newyear2027.model.CountdownSnapshot
import com.grandcelebration.newyear2027.model.FireworksTheme
import com.grandcelebration.newyear2027.model.GraphicsQuality
import com.grandcelebration.newyear2027.model.ScreenOrientationMode
import com.grandcelebration.newyear2027.ui.components.GoldToggleRow
import com.grandcelebration.newyear2027.ui.components.GoldVolumeSlider
import com.grandcelebration.newyear2027.ui.components.RoyalGold
import com.grandcelebration.newyear2027.ui.components.RoyalGoldDeep
import com.grandcelebration.newyear2027.ui.components.RoyalGoldLight
import com.grandcelebration.newyear2027.ui.theme.RoyalDisplayFontFamily

@Composable
fun SettingsScreen(
    snapshot: CountdownSnapshot,
    settings: AppSettings,
    onSelectQuality: (GraphicsQuality) -> Unit,
    onSelectTheme: (FireworksTheme) -> Unit,
    onSelectOrientation: (ScreenOrientationMode) -> Unit,
    onFullscreenChange: (Boolean) -> Unit,
    onKeepAwakeChange: (Boolean) -> Unit,
    onShowSkylineChange: (Boolean) -> Unit,
    onMuteChange: (Boolean) -> Unit,
    onMasterVolume: (Float) -> Unit,
    onMusicVolume: (Float) -> Unit,
    onFireworksVolume: (Float) -> Unit,
    onRocketSfx: (Boolean) -> Unit,
    onExplosionSfx: (Boolean) -> Unit,
    onCrackleSfx: (Boolean) -> Unit,
    onMusicEnabled: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD805060C))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF141827))
                        .border(1.4.dp, RoyalGold, CircleShape)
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
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Settings",
                        fontFamily = RoyalDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = RoyalGoldLight
                    )
                    Text(
                        text = "Graphics, audio, display & clock calibration",
                        fontSize = 12.sp,
                        color = Color(0xFFAAB2C8)
                    )
                }
            }

            // Graphics Quality Section
            SettingsGlassCard(title = "Graphics Quality", icon = Icons.Default.Speed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GraphicsQuality.entries.forEach { q ->
                        val selected = q == settings.graphicsQuality
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) Brush.verticalGradient(listOf(Color(0xFF47330A), Color(0xFF211706)))
                                    else Brush.verticalGradient(listOf(Color(0xFF141827), Color(0xFF0C0F19)))
                                )
                                .border(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) RoyalGold else Color(0x33FFD54F),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectQuality(q) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = q.displayName.uppercase(),
                                color = if (selected) RoyalGoldLight else Color(0xFFC2C8DA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = settings.graphicsQuality.description,
                    color = Color(0xFFC2C8DA),
                    fontSize = 12.sp
                )
                Text(
                    text = "Max particles: ${settings.graphicsQuality.maxParticles} • Reflections: ${if (settings.graphicsQuality.reflectionEnabled) "ON" else "OFF"} • Smoke: ${if (settings.graphicsQuality.maxSmoke > 0) "ON" else "OFF"}",
                    color = RoyalGold.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Fireworks Color Theme
            SettingsGlassCard(title = "Fireworks Palette", icon = Icons.Default.Palette) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FireworksTheme.entries.forEach { t ->
                        val selected = t == settings.fireworksTheme
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color(0xFF1D2238) else Color(0xFF0E1220))
                                .border(
                                    width = if (selected) 1.5.dp else 0.8.dp,
                                    color = if (selected) t.accentColor else Color(0x28FFD54F),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectTheme(t) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                t.paletteRgb.take(4).forEach { rgb ->
                                    Box(
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clip(CircleShape)
                                            .background(Color(rgb[0], rgb[1], rgb[2]))
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = t.displayName,
                                color = if (selected) RoyalGoldLight else Color.White,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Text("ACTIVE", color = RoyalGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Sound Settings
            SettingsGlassCard(title = "Sound Settings", icon = Icons.Default.GraphicEq) {
                GoldToggleRow("Mute All Audio", settings.audio.isMuted, onMuteChange)
                GoldVolumeSlider("Master Volume", settings.audio.masterVolume, onMasterVolume)
                GoldVolumeSlider("Celebration Music", settings.audio.musicVolume, onMusicVolume)
                GoldVolumeSlider("Fireworks Volume", settings.audio.fireworksVolume, onFireworksVolume)
                GoldToggleRow("Background Music", settings.audio.musicEnabled, onMusicEnabled)
                GoldToggleRow("Rocket Launches", settings.audio.rocketSoundEnabled, onRocketSfx)
                GoldToggleRow("Explosion Sounds", settings.audio.explosionSoundEnabled, onExplosionSfx)
                GoldToggleRow("Crackling Sparks", settings.audio.crackleSoundEnabled, onCrackleSfx)
            }

            // Display & Screen Settings
            SettingsGlassCard(title = "Display & Orientation", icon = Icons.Default.DisplaySettings) {
                Text(
                    text = "Screen Orientation",
                    color = Color(0xFFD9DEEA),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScreenOrientationMode.entries.forEach { mode ->
                        val selected = mode == settings.orientationMode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0xFF3A2B0A) else Color(0xFF121626))
                                .border(
                                    1.2.dp,
                                    if (selected) RoyalGold else Color(0x33FFD54F),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectOrientation(mode) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.displayName,
                                color = if (selected) RoyalGoldLight else Color(0xFFC2C8DA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                GoldToggleRow("Immersive Fullscreen Mode", settings.fullscreenMode, onFullscreenChange)
                GoldToggleRow("Keep Screen Awake", settings.keepScreenAwake, onKeepAwakeChange)
                GoldToggleRow("Show City Skyline & Crowd", settings.showSkyline, onShowSkylineChange)
            }

            // Clock & Timezone Info
            SettingsGlassCard(title = "Live Time & Target", icon = Icons.Default.Schedule) {
                InfoRow("Current Date", "${snapshot.currentDate.dayOfWeekShort}, ${snapshot.currentDate.dayFormatted} ${snapshot.currentDate.monthFull} ${snapshot.currentDate.year}")
                InfoRow("Local Time", "${snapshot.currentDate.hour12Formatted}:${snapshot.currentDate.minuteFormatted}:${snapshot.currentDate.secondFormatted} ${snapshot.currentDate.amPm}")
                InfoRow("Timezone", "${snapshot.currentDate.timezoneId} (${snapshot.currentDate.utcOffset})")
                InfoRow("Target Midnight", "1 January 2027 • 00:00:00")
                InfoRow("Timeline Phase", snapshot.phase.name.replace('_', ' '))
            }

            // Offline & Version Info
            SettingsGlassCard(title = "About", icon = Icons.Default.Verified) {
                InfoRow("Application", "New Year Countdown 2027")
                InfoRow("Edition", "The Grand Celebration")
                InfoRow("Version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                InfoRow("Architecture", "Offline-First • OpenGL ES + Compose")
                InfoRow("Graphics Engine", "Real-Time 3D Particle Physics")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsGlassCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xE80C101E))
            .border(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(listOf(RoyalGoldDeep, RoyalGold.copy(alpha = 0.7f), RoyalGoldDeep)),
                shape = shape
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
            Text(
                text = title,
                color = RoyalGoldLight,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        content()
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color(0xFFAAB2C8), fontSize = 12.5.sp)
        Text(value, color = RoyalGoldLight, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
    }
}
