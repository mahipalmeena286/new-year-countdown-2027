package com.grandcelebration.newyear2027.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grandcelebration.newyear2027.model.AudioSettings
import com.grandcelebration.newyear2027.model.FireworksTheme
import com.grandcelebration.newyear2027.model.MusicTrack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FireworksThemeSheet(
    currentTheme: FireworksTheme,
    onSelectTheme: (FireworksTheme) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0A0D18),
        contentColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(RoyalGold.copy(alpha = 0.6f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Fireworks Theme", color = RoyalGoldLight, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("Select a palette and watch an instant 3D aerial showcase.", color = Color(0xFFB8BDD0), fontSize = 13.sp)
            Spacer(modifier = Modifier.height(2.dp))
            FireworksTheme.entries.forEach { theme ->
                val selected = theme == currentTheme
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) Color(0xFF1A1F33) else Color(0xFF101423))
                        .border(
                            width = if (selected) 1.6.dp else 1.dp,
                            color = if (selected) theme.accentColor else Color(0x33FFD54F),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelectTheme(theme) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        theme.paletteRgb.take(4).forEach { rgb ->
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(rgb[0], rgb[1], rgb[2]))
                                    .border(0.7.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(theme.displayName, color = if (selected) RoyalGoldLight else Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(theme.subtitle, color = Color(0xFF9EA5BB), fontSize = 12.sp)
                    }
                    if (selected) {
                        Icon(Icons.Default.CheckCircle, "Selected", tint = RoyalGold, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioControlSheet(
    audio: AudioSettings,
    onToggleMute: () -> Unit,
    onSelectMusicTrack: (MusicTrack) -> Unit,
    onMasterChange: (Float) -> Unit,
    onMusicChange: (Float) -> Unit,
    onFireworksChange: (Float) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleRockets: (Boolean) -> Unit,
    onToggleExplosions: (Boolean) -> Unit,
    onToggleCrackle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0A0D18),
        contentColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(RoyalGold.copy(alpha = 0.6f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Real Audio & Music", color = RoyalGoldLight, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(
                                if (audio.isMuted) listOf(Color(0xFF421515), Color(0xFF280D0D))
                                else listOf(Color(0xFF3E2D09), Color(0xFF1F1707))
                            )
                        )
                        .border(1.dp, if (audio.isMuted) Color(0xFFEF5350) else RoyalGold, RoundedCornerShape(20.dp))
                        .clickable { onToggleMute() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = if (audio.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = if (audio.isMuted) Color(0xFFEF5350) else RoyalGoldLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (audio.isMuted) "Muted" else "Sound On",
                            color = if (audio.isMuted) Color(0xFFFFCDD2) else RoyalGoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Real Music Track Picker
            Text("Music Soundtrack", color = RoyalGold, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MusicTrack.entries.forEach { track ->
                    val selected = track == audio.musicTrack
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Color(0xFF1E2034) else Color(0xFF101321))
                            .border(
                                if (selected) 1.4.dp else 0.8.dp,
                                if (selected) RoyalGold else Color(0x28FFD54F),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectMusicTrack(track) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = if (selected) RoyalGoldLight else Color(0xFF8C94AC),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.displayName, color = if (selected) RoyalGoldLight else Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(track.subtitle, color = Color(0xFF9EA5BB), fontSize = 11.sp)
                        }
                        if (selected) {
                            Icon(Icons.Default.CheckCircle, "Selected", tint = RoyalGold, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            GoldVolumeSlider("Master Volume", audio.masterVolume, onMasterChange)
            GoldVolumeSlider("Music Volume", audio.musicVolume, onMusicChange)
            GoldVolumeSlider("Real Fireworks SFX", audio.fireworksVolume, onFireworksChange)

            GoldToggleRow("Background Music", audio.musicEnabled, onToggleMusic)
            GoldToggleRow("Rocket Whistle & Whoosh", audio.rocketSoundEnabled, onToggleRockets)
            GoldToggleRow("Real Aerial Explosions", audio.explosionSoundEnabled, onToggleExplosions)
            GoldToggleRow("Real Crackle & Pops", audio.crackleSoundEnabled, onToggleCrackle)
        }
    }
}

@Composable
fun GoldVolumeSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color(0xFFE8ECF5), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text("${(value * 100).toInt()}%", color = RoyalGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = RoyalGoldLight,
                activeTrackColor = RoyalGold,
                inactiveTrackColor = Color(0x33FFD54F)
            )
        )
    }
}

@Composable
fun GoldToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color(0xFFD9DEEA), fontSize = 14.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = RoyalGoldLight,
                checkedTrackColor = Color(0xFF9C680B),
                uncheckedThumbColor = Color(0xFF8B92A6),
                uncheckedTrackColor = Color(0xFF1A1F2E)
            )
        )
    }
}
