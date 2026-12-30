package com.grandcelebration.newyear2027.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grandcelebration.newyear2027.model.CountdownSnapshot
import com.grandcelebration.newyear2027.model.DateSnapshot
import kotlin.math.cos
import kotlin.math.sin

private val MechanicalEase = CubicBezierEasing(0.22f, 0.92f, 0.30f, 1.04f) // crisp subtle detent settle
private val GoldBright = Color(0xFFFFE57F)
private val GoldCore = Color(0xFFFFC93C)
private val GoldDeep = Color(0xFFB87B14)
private val GlassDarkTop = Color(0xEE171A29)
private val GlassDarkMid = Color(0xF2080A12)
private val GlassDarkBottom = Color(0xF5040509)

/**
 * Single cylindrical 3D mechanical odometer drum slot.
 *
 * When [value] changes:
 * - The old value rotates upward and backward around the X-axis (0° -> -90°)
 *   with realistic vertical cylinder offset, perspective cameraDistance, and dimming.
 * - The new value rotates upward from underneath (+90° -> 0°) with specular highlight.
 * - Never abruptly swaps text; never flickers.
 */
@Composable
fun MechanicalWheelDrum(
    value: String,
    modifier: Modifier = Modifier,
    width: Dp,
    height: Dp,
    fontSize: TextUnit,
    fontFamily: FontFamily = FontFamily.SansSerif,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    textColor: Color = GoldBright,
    durationMs: Int = 520,
    showHousing: Boolean = true,
    cornerRadius: Dp = 8.dp,
    letterSpacing: TextUnit = 0.5.sp
) {
    val density = LocalDensity.current
    val heightPx = with(density) { height.toPx() }
    val camDistance = 12f * density.density

    var previousValue by remember { mutableStateOf(value) }
    var currentValue by remember { mutableStateOf(value) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(value) {
        if (value != currentValue) {
            previousValue = currentValue
            currentValue = value
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = MechanicalEase)
            )
        }
    }

    val p = progress.value.coerceIn(0f, 1.05f)
    val pClamped = p.coerceIn(0f, 1f)
    val isAnimating = pClamped < 0.999f

    val shape = RoundedCornerShape(cornerRadius)
    val goldBrush = Brush.verticalGradient(
        colors = listOf(GoldBright, GoldCore, GoldDeep, GoldCore)
    )

    val boxModifier = if (showHousing) {
        modifier
            .width(width)
            .height(height)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF04050B),
                        GlassDarkTop,
                        GlassDarkMid,
                        GlassDarkBottom,
                        Color(0xFF020307)
                    )
                )
            )
            .border(width = 1.dp, brush = goldBrush, shape = shape)
    } else {
        modifier
            .width(width)
            .height(height)
            .clip(shape)
    }

    Box(
        modifier = boxModifier,
        contentAlignment = Alignment.Center
    ) {
        // Outgoing face rotating upward & away on cylindrical surface
        if (isAnimating) {
            val outAngleDeg = 90f * pClamped
            val outRad = Math.toRadians(outAngleDeg.toDouble())
            val outTranslationY = -(sin(outRad) * (heightPx * 0.56f)).toFloat()
            val outAlpha = (cos(outRad)).toFloat().coerceIn(0f, 1f)
            val outScale = (0.88f + 0.12f * cos(outRad)).toFloat()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        cameraDistance = camDistance
                        rotationX = outAngleDeg
                        translationY = outTranslationY
                        scaleX = outScale
                        scaleY = outScale
                        alpha = outAlpha
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                    },
                contentAlignment = Alignment.Center
            ) {
                DrumGlyphText(
                    text = previousValue,
                    fontSize = fontSize,
                    fontFamily = fontFamily,
                    fontWeight = fontWeight,
                    textColor = textColor,
                    letterSpacing = letterSpacing
                )
            }
        }

        // Incoming face rotating up from underneath into front viewing window
        val inAngleDeg = -90f * (1f - pClamped)
        val inRad = Math.toRadians(inAngleDeg.toDouble())
        val inTranslationY = if (isAnimating) -(sin(inRad) * (heightPx * 0.56f)).toFloat() else 0f
        val inAlpha = if (isAnimating) (cos(inRad)).toFloat().coerceIn(0f, 1f) else 1f
        val inScale = if (isAnimating) (0.88f + 0.12f * cos(inRad)).toFloat() else 1f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    cameraDistance = camDistance
                    rotationX = inAngleDeg
                    translationY = inTranslationY
                    scaleX = inScale
                    scaleY = inScale
                    alpha = inAlpha
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                },
            contentAlignment = Alignment.Center
        ) {
            DrumGlyphText(
                text = currentValue,
                fontSize = fontSize,
                fontFamily = fontFamily,
                fontWeight = fontWeight,
                textColor = textColor,
                letterSpacing = letterSpacing
            )
        }

        // Subtle cylindrical depth shadow (top & bottom curve vignette) + center glass reflection sheen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xBB000000),
                        0.20f to Color(0x33000000),
                        0.40f to Color(0x16FFF5CC),
                        0.50f to Color(0x00000000),
                        0.80f to Color(0x35000000),
                        1.0f to Color(0xCC000000)
                    )
                )
        )

        // Subtle horizontal metallic specular line near top-middle drum curve
        if (showHousing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .align(Alignment.TopCenter)
                    .background(Color(0x55FFE082))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .align(Alignment.Center)
                    .background(Color(0x28000000))
            )
        }
    }
}

@Composable
private fun DrumGlyphText(
    text: String,
    fontSize: TextUnit,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    textColor: Color,
    letterSpacing: TextUnit
) {
    Text(
        text = text,
        style = TextStyle(
            fontFamily = fontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            letterSpacing = letterSpacing,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFF8DC),
                    textColor,
                    Color(0xFFE09A1F),
                    Color(0xFFFFDF7A)
                )
            ),
            shadow = Shadow(
                color = Color(0xCCFFB300),
                offset = Offset(0f, 0f),
                blurRadius = 14f
            ),
            fontFeatureSettings = "tnum"
        ),
        textAlign = TextAlign.Center,
        maxLines = 1,
        softWrap = false
    )
}

/**
 * SIGNATURE 3D ROLLING COUNTDOWN PANEL matching the reference UI:
 * Black glass rounded card with glowing metallic gold border and 4 sections:
 * DAYS | HOURS | MINUTES | SECONDS
 * Each individual digit sits on an independent 3D mechanical odometer drum.
 */
@Composable
fun GrandCountdownOdometerPanel(
    snapshot: CountdownSnapshot,
    modifier: Modifier = Modifier,
    displayFont: FontFamily = FontFamily.SansSerif,
    labelFont: FontFamily = FontFamily.SansSerif,
    compact: Boolean = false
) {
    val shape = RoundedCornerShape(18.dp)
    val digitW = if (compact) 25.dp else 29.dp
    val digitH = if (compact) 46.dp else 54.dp
    val digitFontSize = if (compact) 29.sp else 35.sp

    val daysStr = snapshot.daysFormatted
    val hoursStr = snapshot.hoursFormatted
    val minsStr = snapshot.minutesFormatted
    val secsStr = snapshot.secondsFormatted

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = Color(0xFFFFC107),
                spotColor = Color(0xFFFFB300)
            )
            .drawBehind {
                // Soft outer golden aura glow matching reference image
                drawRoundRect(
                    color = Color(0x40FFB300),
                    topLeft = Offset(-3.dp.toPx(), -3.dp.toPx()),
                    size = Size(size.width + 6.dp.toPx(), size.height + 6.dp.toPx()),
                    cornerRadius = CornerRadius(20.dp.toPx(), 20.dp.toPx())
                )
            }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xE8131624),
                        Color(0xEE07080F),
                        Color(0xF204050A)
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(GoldDeep, GoldBright, GoldCore, GoldBright, GoldDeep)
                ),
                shape = shape
            )
            .padding(horizontal = 8.dp, vertical = if (compact) 10.dp else 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CountdownSection(
                label = "Days",
                digits = daysStr,
                digitW = digitW,
                digitH = digitH,
                digitFontSize = digitFontSize,
                displayFont = displayFont,
                labelFont = labelFont,
                durationMs = 760
            )
            GoldVerticalDivider(height = if (compact) 58.dp else 68.dp)
            CountdownSection(
                label = "Hours",
                digits = hoursStr,
                digitW = digitW,
                digitH = digitH,
                digitFontSize = digitFontSize,
                displayFont = displayFont,
                labelFont = labelFont,
                durationMs = 680
            )
            GoldVerticalDivider(height = if (compact) 58.dp else 68.dp)
            CountdownSection(
                label = "Minutes",
                digits = minsStr,
                digitW = digitW,
                digitH = digitH,
                digitFontSize = digitFontSize,
                displayFont = displayFont,
                labelFont = labelFont,
                durationMs = 580
            )
            GoldVerticalDivider(height = if (compact) 58.dp else 68.dp)
            CountdownSection(
                label = "Seconds",
                digits = secsStr,
                digitW = digitW,
                digitH = digitH,
                digitFontSize = digitFontSize,
                displayFont = displayFont,
                labelFont = labelFont,
                durationMs = 460
            )
        }
    }
}

@Composable
private fun CountdownSection(
    label: String,
    digits: String,
    digitW: Dp,
    digitH: Dp,
    digitFontSize: TextUnit,
    displayFont: FontFamily,
    labelFont: FontFamily,
    durationMs: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            fontFamily = labelFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFFFFF4D2)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            digits.forEach { ch ->
                MechanicalWheelDrum(
                    value = ch.toString(),
                    width = if (digits.length >= 3) digitW * 0.82f else digitW,
                    height = digitH,
                    fontSize = if (digits.length >= 3) digitFontSize * 0.82f else digitFontSize,
                    fontFamily = displayFont,
                    fontWeight = FontWeight.ExtraBold,
                    durationMs = durationMs,
                    showHousing = false,
                    cornerRadius = 6.dp
                )
            }
        }
    }
}

@Composable
private fun GoldVerticalDivider(height: Dp) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(height)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0x00FFD54F),
                        Color(0xAAFFD54F),
                        Color(0x55FFB300),
                        Color(0x00FFD54F)
                    )
                )
            )
    )
}

/**
 * SIGNATURE 3D MECHANICAL ROLLING CALENDAR DATE DRUM:
 * Displays Day of Week | Day | Month | Year on independent cylindrical rotating drums.
 * Transitions smoothly on real midnight calendar changes:
 *   WED | 30 | DEC | 2026  -->  THU | 31 | DEC | 2026  -->  FRI | 01 | JAN | 2027
 */
@Composable
fun MechanicalRollingDateBar(
    date: DateSnapshot,
    modifier: Modifier = Modifier,
    displayFont: FontFamily = FontFamily.SansSerif
) {
    val pillShape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .clip(pillShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xEE141827), Color(0xF5060810))
                )
            )
            .border(
                width = 1.4.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(GoldDeep, GoldBright, GoldCore, GoldBright, GoldDeep)
                ),
                shape = pillShape
            )
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Day of Week wheel (e.g. WED -> THU -> FRI)
            MechanicalWheelDrum(
                value = date.dayOfWeekShort,
                width = 50.dp,
                height = 30.dp,
                fontSize = 12.sp,
                fontFamily = displayFont,
                fontWeight = FontWeight.Bold,
                durationMs = 820,
                cornerRadius = 6.dp,
                letterSpacing = 1.sp
            )
            // Date number wheel (e.g. 30 -> 31 -> 01)
            MechanicalWheelDrum(
                value = date.dayFormatted,
                width = 40.dp,
                height = 30.dp,
                fontSize = 15.sp,
                fontFamily = displayFont,
                fontWeight = FontWeight.ExtraBold,
                durationMs = 880,
                cornerRadius = 6.dp,
                letterSpacing = 0.8.sp
            )
            // Month wheel (e.g. DEC -> JAN)
            MechanicalWheelDrum(
                value = date.monthShort,
                width = 50.dp,
                height = 30.dp,
                fontSize = 13.sp,
                fontFamily = displayFont,
                fontWeight = FontWeight.Bold,
                durationMs = 960,
                cornerRadius = 6.dp,
                letterSpacing = 1.sp
            )
            // Year wheel (e.g. 2026 -> 2027)
            MechanicalWheelDrum(
                value = date.year.toString(),
                width = 58.dp,
                height = 30.dp,
                fontSize = 14.sp,
                fontFamily = displayFont,
                fontWeight = FontWeight.ExtraBold,
                durationMs = 1120,
                cornerRadius = 6.dp,
                letterSpacing = 0.8.sp
            )
        }
    }
}
