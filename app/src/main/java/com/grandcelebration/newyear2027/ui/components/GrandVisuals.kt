package com.grandcelebration.newyear2027.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.sin

val RoyalGoldLight = Color(0xFFFFF3B0)
val RoyalGold = Color(0xFFFFD54F)
val RoyalGoldMid = Color(0xFFF5A623)
val RoyalGoldDeep = Color(0xFFB3740D)
val ObsidianBg = Color(0xFF05060C)
val GlassPanelBg = Color(0xCC0A0D18)

/**
 * Radiant animated metallic gold title text with multi-stop shimmer and soft amber glow.
 */
@Composable
fun GlowingGoldText(
    text: String,
    fontSize: TextUnit,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.Bold,
    letterSpacing: TextUnit = 0.5.sp,
    lineHeight: TextUnit = TextUnit.Unspecified,
    shimmer: Boolean = true,
    textAlign: TextAlign = TextAlign.Center
) {
    val infinite = rememberInfiniteTransition(label = "goldShimmer")
    val shift by infinite.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shift"
    )

    val brush = if (shimmer) {
        Brush.linearGradient(
            colors = listOf(
                RoyalGoldDeep,
                RoyalGoldMid,
                RoyalGoldLight,
                Color(0xFFFFFFFF),
                RoyalGoldLight,
                RoyalGoldMid,
                RoyalGoldDeep
            ),
            start = Offset((shift - 0.5f) * 600f, 0f),
            end = Offset((shift + 0.5f) * 600f, 220f)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(RoyalGoldLight, RoyalGold, RoyalGoldMid, RoyalGoldDeep)
        )
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Dark metallic extrusion/stroke shadow for crisp readability over bright fireworks
        Text(
            text = text,
            style = TextStyle(
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = fontSize,
                letterSpacing = letterSpacing,
                lineHeight = lineHeight,
                color = Color(0xE60B0600),
                drawStyle = Stroke(width = 7f, join = StrokeJoin.Round, cap = StrokeCap.Round),
                shadow = Shadow(
                    color = Color(0xAAFFB300),
                    offset = Offset(0f, 0f),
                    blurRadius = 26f
                )
            ),
            textAlign = textAlign
        )
        Text(
            text = text,
            style = TextStyle(
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                fontSize = fontSize,
                letterSpacing = letterSpacing,
                lineHeight = lineHeight,
                brush = brush,
                shadow = Shadow(
                    color = Color(0x99FFA000),
                    offset = Offset(0f, 2f),
                    blurRadius = 18f
                )
            ),
            textAlign = textAlign
        )
    }
}

/**
 * Royal golden crown emblem displayed above "New Year Countdown 2027".
 */
@Composable
fun GoldenCrownEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 56.dp, height = 34.dp)) {
        val w = size.width
        val h = size.height

        // Soft aura behind crown
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55FFD54F), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.52f),
                radius = w * 0.58f
            ),
            radius = w * 0.58f,
            center = Offset(w * 0.5f, h * 0.52f)
        )

        val crown = Path().apply {
            moveTo(w * 0.14f, h * 0.78f)
            lineTo(w * 0.08f, h * 0.30f)
            lineTo(w * 0.32f, h * 0.55f)
            lineTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.68f, h * 0.55f)
            lineTo(w * 0.92f, h * 0.30f)
            lineTo(w * 0.86f, h * 0.78f)
            close()
        }
        drawPath(
            path = crown,
            brush = Brush.verticalGradient(
                colors = listOf(RoyalGoldLight, RoyalGold, RoyalGoldDeep)
            )
        )
        drawPath(
            path = crown,
            color = Color(0xFF7A4B00),
            style = Stroke(width = 1.6f, join = StrokeJoin.Round)
        )
        // Base band
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(RoyalGoldDeep, RoyalGoldLight, RoyalGold, RoyalGoldDeep)
            ),
            topLeft = Offset(w * 0.13f, h * 0.76f),
            size = Size(w * 0.74f, h * 0.16f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
        )
        // Crown jewels on tips
        drawCircle(RoyalGoldLight, radius = 3.2.dp.toPx(), center = Offset(w * 0.08f, h * 0.27f))
        drawCircle(Color.White, radius = 3.6.dp.toPx(), center = Offset(w * 0.50f, h * 0.12f))
        drawCircle(RoyalGoldLight, radius = 3.2.dp.toPx(), center = Offset(w * 0.92f, h * 0.27f))
    }
}

/**
 * Circular gold-rimmed glass action button matching the reference UI (both Home & Celebration screens).
 */
@Composable
fun GoldCircleActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    diameter: Dp = 56.dp,
    isActive: Boolean = false
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(diameter)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFFFFC107),
                    spotColor = Color(0xFFFFB300)
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = if (isActive) {
                            listOf(Color(0xEE3D2B07), Color(0xEE11121D), Color(0xF506070E))
                        } else {
                            listOf(Color(0xDD1A1F33), Color(0xE80A0C15), Color(0xF505060B))
                        }
                    )
                )
                .border(
                    width = 1.9.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(RoyalGoldDeep, RoyalGoldLight, RoyalGold, RoyalGoldDeep, RoyalGoldLight, RoyalGoldDeep)
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) RoyalGoldLight else RoyalGold,
                modifier = Modifier.size(diameter * 0.44f)
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFF6E7BE),
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

/**
 * Ornate metallic crimson ribbon banner reading "★ Welcome 2027! ★" (Celebration screen).
 */
@Composable
fun CrimsonWelcomeRibbon(
    text: String,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(14.dp, RoundedCornerShape(10.dp), spotColor = Color(0xFFD50000))
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE53935),
                        Color(0xFFB71C1C),
                        Color(0xFF7F0000),
                        Color(0xFFB71C1C)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(RoyalGoldDeep, RoyalGoldLight, RoyalGold, RoyalGoldLight, RoyalGoldDeep)
                ),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 20.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = RoyalGoldLight,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = RoyalGoldLight,
                    shadow = Shadow(
                        color = Color(0xCC3B0000),
                        offset = Offset(0f, 2f),
                        blurRadius = 6f
                    )
                )
            )
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = RoyalGoldLight,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Ornate gold-framed celebration plaque reading "New Year Celebration Continues...".
 */
@Composable
fun OrnateGoldPlaque(
    text: String,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .shadow(12.dp, shape, spotColor = RoyalGold)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xDD1A140B), Color(0xE80A0912))
                )
            )
            .border(
                width = 1.6.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(RoyalGoldDeep, RoyalGoldLight, RoyalGold, RoyalGoldLight, RoyalGoldDeep)
                ),
                shape = shape
            )
            .padding(horizontal = 22.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(14.dp))
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = RoyalGoldLight,
                    shadow = Shadow(Color(0xAAFFB300), Offset.Zero, 10f)
                ),
                textAlign = TextAlign.Center
            )
            Icon(Icons.Default.Star, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(14.dp))
        }
    }
}

/**
 * High-detail architectural city skyline silhouette with warm glowing windows,
 * cathedral dome centerpiece, spires, shoreline trees, and glowing water reflections.
 * Matches the iconic skyline band seen in the attached reference image.
 */
@Composable
fun CitySkylineOverlay(
    modifier: Modifier = Modifier,
    withCrowd: Boolean = false
) {
    Canvas(modifier = modifier.fillMaxWidth()) {
        val w = size.width
        val h = size.height
        val horizonY = if (withCrowd) h * 0.62f else h * 0.56f

        // Building blocks: (startFrac, widthFrac, heightFrac, style)
        // style 0=flat tower, 1=spire tower, 2=central gilded dome
        data class Tower(val x: Float, val tw: Float, val th: Float, val style: Int)
        val towers = listOf(
            Tower(0.00f, 0.06f, 0.34f, 0),
            Tower(0.055f, 0.05f, 0.68f, 1),
            Tower(0.105f, 0.048f, 0.40f, 0),
            Tower(0.15f, 0.058f, 0.52f, 0),
            Tower(0.205f, 0.042f, 0.36f, 0),
            Tower(0.245f, 0.055f, 0.60f, 1),
            Tower(0.298f, 0.065f, 0.44f, 0),
            Tower(0.362f, 0.046f, 0.50f, 0),
            Tower(0.406f, 0.185f, 0.72f, 2), // Grand central golden dome landmark
            Tower(0.588f, 0.048f, 0.48f, 0),
            Tower(0.635f, 0.06f, 0.58f, 1),
            Tower(0.692f, 0.054f, 0.38f, 0),
            Tower(0.744f, 0.046f, 0.64f, 1),
            Tower(0.79f, 0.062f, 0.46f, 0),
            Tower(0.85f, 0.052f, 0.80f, 1), // Tall dramatic skyscraper on right
            Tower(0.90f, 0.052f, 0.50f, 0),
            Tower(0.95f, 0.06f, 0.36f, 0)
        )

        val skylineMaxH = horizonY * 0.92f
        val bodyBrush = Brush.verticalGradient(
            colors = listOf(Color(0xFF0A0D18), Color(0xFF05060C))
        )

        for (t in towers) {
            val left = w * t.x
            val bw = w * t.tw
            val bh = skylineMaxH * t.th
            val top = horizonY - bh

            if (t.style == 2) {
                // Ornate central dome building
                val baseTop = horizonY - bh * 0.56f
                drawRect(brush = bodyBrush, topLeft = Offset(left, baseTop), size = Size(bw, bh * 0.56f))
                val domePath = Path().apply {
                    moveTo(left + bw * 0.18f, baseTop)
                    quadraticTo(left + bw * 0.5f, top - bh * 0.08f, left + bw * 0.82f, baseTop)
                    close()
                }
                drawPath(
                    path = domePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFD54F), Color(0xFFB3740D), Color(0xFF1A140B))
                    )
                )
                // Golden spire finial
                drawLine(
                    color = Color(0xFFFFE57F),
                    start = Offset(left + bw * 0.5f, top - bh * 0.05f),
                    end = Offset(left + bw * 0.5f, top - bh * 0.24f),
                    strokeWidth = 2.5f
                )
                // Warm lit colonnade windows
                for (row in 0..3) {
                    val wy = baseTop + bh * (0.12f + row * 0.11f)
                    for (col in 0..7) {
                        val wx = left + bw * (0.09f + col * 0.11f)
                        drawRect(
                            color = Color(0xEEFFD27A),
                            topLeft = Offset(wx, wy),
                            size = Size(bw * 0.055f, 3.5f)
                        )
                    }
                }
            } else {
                drawRect(brush = bodyBrush, topLeft = Offset(left, top), size = Size(bw, bh))
                if (t.style == 1) {
                    // Stepped crown + glowing spire
                    drawRect(
                        color = Color(0xFF0E1222),
                        topLeft = Offset(left + bw * 0.2f, top - bh * 0.10f),
                        size = Size(bw * 0.6f, bh * 0.10f)
                    )
                    drawLine(
                        color = Color(0xFFFFDF7A),
                        start = Offset(left + bw * 0.5f, top - bh * 0.10f),
                        end = Offset(left + bw * 0.5f, top - bh * 0.28f),
                        strokeWidth = 2f
                    )
                    drawCircle(
                        color = Color(0xFFFFE57F),
                        radius = 2.5f,
                        center = Offset(left + bw * 0.5f, top - bh * 0.28f)
                    )
                }
                // Warm glowing office window grid
                val cols = 3
                val rows = (t.th * 12).toInt().coerceAtLeast(3)
                for (r in 0 until rows) {
                    val wy = top + 6f + r * ((bh - 10f) / rows)
                    for (c in 0 until cols) {
                        val litHash = abs(sin((t.x * 137f + r * 31f + c * 17f).toDouble()))
                        if (litHash > 0.34) {
                            val wx = left + bw * (0.18f + c * 0.25f)
                            val winCol = if (litHash > 0.72) Color(0xEEFFE49E) else Color(0xAAFFB74D)
                            drawRect(
                                color = winCol,
                                topLeft = Offset(wx, wy),
                                size = Size(bw * 0.12f, 2.8f)
                            )
                        }
                    }
                }
            }
        }

        // Golden shoreline promenade lights band
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x88FFCC4D), Color(0x18FFB300), Color.Transparent)
            ),
            topLeft = Offset(0f, horizonY - 2f),
            size = Size(w, h * 0.10f)
        )
        // Sparkling waterfront lights dots
        val dotCount = 44
        for (i in 0 until dotCount) {
            val dx = (i + 0.5f) * (w / dotCount)
            val glow = 0.5f + 0.5f * abs(sin(i * 1.9f))
            drawCircle(
                color = Color(0xFFFFD54F).copy(alpha = 0.45f + 0.45f * glow),
                radius = 1.8f + glow * 1.5f,
                center = Offset(dx, horizonY + 2f)
            )
            // Soft vertical reflection streak in water
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x66FFC107).copy(alpha = 0.45f * glow), Color.Transparent)
                ),
                topLeft = Offset(dx - 1.5f, horizonY + 4f),
                size = Size(3f, h * (0.14f + 0.14f * glow))
            )
        }

        // Optional cheering festival crowd silhouette for Celebration screen
        if (withCrowd) {
            val crowdBase = h
            val count = 18
            for (i in 0 until count) {
                val cx = w * ((i + 0.4f) / count)
                val headR = w * (0.024f + 0.008f * abs(sin(i * 2.3f)))
                val shouldersY = h * (0.76f + 0.06f * sin(i * 1.7f))
                val headY = shouldersY - headR * 1.65f
                val rimColor = Color(0x44FFB74D)

                // Raised celebratory arms on alternating people
                if (i % 2 == 0 || i % 3 == 0) {
                    val leftArmX = cx - headR * 1.8f
                    val leftArmY = headY - headR * (1.2f + 0.8f * abs(sin(i * 3.1f)))
                    drawLine(
                        color = Color(0xFF06060B),
                        start = Offset(cx - headR * 0.9f, shouldersY + 4f),
                        end = Offset(leftArmX, leftArmY),
                        strokeWidth = headR * 0.58f,
                        cap = StrokeCap.Round
                    )
                }
                if (i % 2 == 1 || i % 5 == 0) {
                    val rightArmX = cx + headR * 1.8f
                    val rightArmY = headY - headR * (1.3f + 0.7f * abs(cos(i * 2.7f)))
                    drawLine(
                        color = Color(0xFF06060B),
                        start = Offset(cx + headR * 0.9f, shouldersY + 4f),
                        end = Offset(rightArmX, rightArmY),
                        strokeWidth = headR * 0.58f,
                        cap = StrokeCap.Round
                    )
                }

                // Head & rim light
                drawCircle(color = rimColor, radius = headR + 1.5f, center = Offset(cx, headY - 1f))
                drawCircle(color = Color(0xFF05050A), radius = headR, center = Offset(cx, headY))

                // Torso silhouette
                val torso = Path().apply {
                    moveTo(cx - headR * 1.55f, crowdBase)
                    lineTo(cx - headR * 1.3f, shouldersY + headR * 0.4f)
                    quadraticTo(cx, shouldersY - headR * 0.3f, cx + headR * 1.3f, shouldersY + headR * 0.4f)
                    lineTo(cx + headR * 1.55f, crowdBase)
                    close()
                }
                drawPath(torso, color = Color(0xFF040408))
            }
            // Subtle bottom vignette grounding buttons
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xEE04050A))
                ),
                topLeft = Offset(0f, h * 0.80f),
                size = Size(w, h * 0.20f)
            )
        }
    }
}

private fun cos(v: Float): Float = kotlin.math.cos(v.toDouble()).toFloat()
