package com.grandcelebration.newyear2027.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grandcelebration.newyear2027.data.Farewell2026Quotes
import com.grandcelebration.newyear2027.model.MemoryLanternNote
import com.grandcelebration.newyear2027.model.TributeLanguage
import com.grandcelebration.newyear2027.ui.components.GlowingGoldText
import com.grandcelebration.newyear2027.ui.components.RoyalGold
import com.grandcelebration.newyear2027.ui.components.RoyalGoldDeep
import com.grandcelebration.newyear2027.ui.components.RoyalGoldLight
import com.grandcelebration.newyear2027.ui.theme.RoyalDisplayFontFamily
import com.grandcelebration.newyear2027.ui.theme.ScriptFontFamily
import kotlinx.coroutines.delay

/**
 * Heartfelt emotional tribute screen for saying goodbye to 2026:
 * - Plays real recorded emotional piano ("Piano Reflections")
 * - Warm glowing 3D Sky Lanterns float continuously through OpenGL ES midnight sky
 * - Rotating 4-chapter tribute in English / Hinglish / Both
 * - Interactive Memory Lantern release: write a gratitude note/wish for 2026->2027,
 *   plays real sparkling magic glitter SFX and launches a glowing 3D golden lantern!
 */
@Composable
fun Farewell2026Screen(
    language: TributeLanguage,
    lanternNotes: List<MemoryLanternNote>,
    onChangeLanguage: (TributeLanguage) -> Unit,
    onReleaseLantern: (String) -> Unit,
    onDeleteLantern: (Long) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var chapterIndex by remember { mutableIntStateOf(0) }
    var wishText by remember { mutableStateOf("") }
    var justReleasedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(7500L)
            chapterIndex = (chapterIndex + 1) % Farewell2026Quotes.chapters.size
        }
    }
    LaunchedEffect(justReleasedBanner) {
        if (justReleasedBanner) {
            delay(2800L)
            justReleasedBanner = false
        }
    }

    val breathe = rememberInfiniteTransition(label = "heartBreathe")
    val heartScale by breathe.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heart"
    )
    val cardTilt by breathe.animateFloat(
        initialValue = -1.8f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )

    val chapter = Farewell2026Quotes.chapters[chapterIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0x5504050D), Color(0x220D0A14), Color(0xAA08050A))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: Back, Language Switcher, Share Tribute
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xB00A0D18))
                        .border(1.3.dp, RoyalGold, CircleShape)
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

                // Language pill toggle
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xB80E101E))
                        .border(1.dp, Color(0x66FFD54F), RoundedCornerShape(20.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    TributeLanguage.entries.forEach { lang ->
                        val active = lang == language
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) Color(0xFF47330A) else Color.Transparent)
                                .clickable { onChangeLanguage(lang) }
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when (lang) {
                                    TributeLanguage.BOTH -> "Both"
                                    TributeLanguage.ENGLISH -> "EN"
                                    TributeLanguage.HINGLISH -> "HI"
                                },
                                color = if (active) RoyalGoldLight else Color(0xFFB5BCD1),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xB00A0D18))
                        .border(1.3.dp, RoyalGold, CircleShape)
                        .clickable {
                            val shareText = "Thank You, 2026 ❤️\n\n" +
                                "${chapter.messageEn}\n\n" +
                                "${chapter.messageHi}\n\n" +
                                "May 2027 bring peace, love & endless smiles. ✨"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Farewell 2026 • Welcome 2027")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share 2026 Tribute"))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share Tribute",
                        tint = RoyalGoldLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color(0xFFFF6B8B),
                modifier = Modifier
                    .size(34.dp)
                    .scale(heartScale)
            )

            GlowingGoldText(
                text = "Farewell, 2026",
                fontSize = 42.sp,
                fontFamily = ScriptFontFamily,
                fontWeight = FontWeight.Normal
            )

            // 3D gently breathing emotional chapter tribute card
            val cardShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        cameraDistance = 12f * density.density
                        rotationX = cardTilt
                    }
                    .shadow(16.dp, cardShape, spotColor = Color(0xFFFFAB40))
                    .clip(cardShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xD81A1318), Color(0xE20A0912))
                        )
                    )
                    .border(
                        width = 1.6.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFF8A65), RoyalGoldLight, RoyalGold, RoyalGoldDeep)
                        ),
                        shape = cardShape
                    )
                    .padding(20.dp)
            ) {
                AnimatedContent(
                    targetState = chapterIndex,
                    transitionSpec = { fadeIn(tween(800)) togetherWith fadeOut(tween(600)) },
                    label = "chapterAnim"
                ) { idx ->
                    val ch = Farewell2026Quotes.chapters[idx]
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = ch.chapterTag,
                            color = RoyalGold,
                            fontSize = 10.5.sp,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = ch.titleEn,
                            fontFamily = RoyalDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = RoyalGoldLight,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = Farewell2026Quotes.formatChapterMessage(ch, language),
                            color = Color(0xFFF3ECE2),
                            fontSize = 14.sp,
                            lineHeight = 21.sp,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Chapter navigation dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Farewell2026Quotes.chapters.indices.forEach { i ->
                    val active = i == chapterIndex
                    Box(
                        modifier = Modifier
                            .size(width = if (active) 24.dp else 8.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(if (active) RoyalGold else Color(0x44FFD54F))
                            .clickable { chapterIndex = i }
                    )
                }
            }

            // Interactive Sky Lantern Release Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xD90E101E))
                    .border(1.3.dp, RoyalGold.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = RoyalGoldLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Release a 2026 Memory Lantern",
                        color = RoyalGoldLight,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Write one thank-you, memory, or prayer to send into the 2027 sky as a glowing 3D golden lantern.",
                    color = Color(0xFFC3C9DC),
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )

                // Preset heartfelt chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Farewell2026Quotes.presetLanternWishes.forEach { preset ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1B1610))
                                .border(0.9.dp, RoyalGold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                                .clickable { wishText = preset }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = preset,
                                color = RoyalGoldLight,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = wishText,
                    onValueChange = { if (it.length <= 120) wishText = it },
                    placeholder = {
                        Text(
                            text = "e.g. Shukriya 2026… I grew stronger ♥",
                            color = Color(0xFF8B93AB),
                            fontSize = 13.sp
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalGold,
                        unfocusedBorderColor = Color(0x55FFD54F),
                        focusedTextColor = RoyalGoldLight,
                        unfocusedTextColor = Color.White,
                        cursorColor = RoyalGold
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                val releaseShape = RoundedCornerShape(24.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(releaseShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF9C5407), Color(0xFFD98A14), Color(0xFF9C5407))
                            )
                        )
                        .border(1.4.dp, RoyalGoldLight, releaseShape)
                        .clickable {
                            val finalMsg = wishText.trim().ifEmpty {
                                "Thank you, 2026 — welcome peace & light in 2027 ✨"
                            }
                            onReleaseLantern(finalMsg)
                            wishText = ""
                            justReleasedBanner = true
                        }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            tint = Color(0xFF1A0E00),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Release Lantern into 2027 Sky",
                            color = Color(0xFF1A0E00),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }
                }

                if (justReleasedBanner) {
                    Text(
                        text = "✨ Your glowing lantern is floating into 2027!",
                        color = RoyalGoldLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Saved Offline Lantern Wall
            if (lanternNotes.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Your Released Lanterns (${lanternNotes.size})",
                        color = RoyalGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    lanternNotes.forEach { note ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xC814121B))
                                .border(0.9.dp, Color(0x44FFD54F), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "“${note.message}”",
                                    color = Color(0xFFF6E7BE),
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic
                                )
                                Text(
                                    text = "Released at ${note.createdAtLabel}",
                                    color = Color(0xFF9EA5BB),
                                    fontSize = 10.5.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete",
                                tint = Color(0x99FFD54F),
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { onDeleteLantern(note.id) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
