package com.grandcelebration.newyear2027.model

import androidx.compose.ui.graphics.Color

enum class GraphicsQuality(
    val displayName: String,
    val description: String,
    val maxParticles: Int,
    val maxTrails: Int,
    val maxSmoke: Int,
    val maxConfetti: Int,
    val spawnMultiplier: Float,
    val reflectionEnabled: Boolean,
    val glowScale: Float
) {
    LOW(
        displayName = "Low",
        description = "Optimized particle count & battery saving for basic phones.",
        maxParticles = 950,
        maxTrails = 280,
        maxSmoke = 0,
        maxConfetti = 90,
        spawnMultiplier = 0.65f,
        reflectionEnabled = false,
        glowScale = 0.85f
    ),
    MEDIUM(
        displayName = "Medium",
        description = "Balanced 3D glow, trails, light smoke and smooth 60 FPS.",
        maxParticles = 2400,
        maxTrails = 900,
        maxSmoke = 80,
        maxConfetti = 220,
        spawnMultiplier = 1.0f,
        reflectionEnabled = true,
        glowScale = 1.0f
    ),
    HIGH(
        displayName = "High",
        description = "Maximum particles, volumetric smoke, bloom & water reflections.",
        maxParticles = 5200,
        maxTrails = 2200,
        maxSmoke = 180,
        maxConfetti = 420,
        spawnMultiplier = 1.45f,
        reflectionEnabled = true,
        glowScale = 1.25f
    )
}

enum class FireworksTheme(
    val displayName: String,
    val subtitle: String,
    val accentHex: Long,
    val paletteRgb: List<FloatArray>
) {
    GRAND_RAINBOW(
        displayName = "Grand Rainbow",
        subtitle = "Gold, magenta, cyan & royal violet",
        accentHex = 0xFFFFD54F,
        paletteRgb = listOf(
            floatArrayOf(1.0f, 0.84f, 0.30f), // Metallic Gold
            floatArrayOf(1.0f, 0.25f, 0.62f), // Magenta Rose
            floatArrayOf(0.22f, 0.78f, 1.0f), // Electric Cyan
            floatArrayOf(0.72f, 0.35f, 1.0f), // Royal Violet
            floatArrayOf(1.0f, 0.52f, 0.16f), // Amber Flame
            floatArrayOf(0.28f, 1.0f, 0.64f)  // Emerald Spark
        )
    ),
    ROYAL_GOLD(
        displayName = "Royal Gold",
        subtitle = "Pure champagne, amber & molten gold",
        accentHex = 0xFFFFCA28,
        paletteRgb = listOf(
            floatArrayOf(1.0f, 0.86f, 0.36f),
            floatArrayOf(1.0f, 0.72f, 0.15f),
            floatArrayOf(1.0f, 0.96f, 0.78f),
            floatArrayOf(0.95f, 0.56f, 0.12f),
            floatArrayOf(1.0f, 0.82f, 0.50f)
        )
    ),
    MIDNIGHT_SAPPHIRE(
        displayName = "Midnight Sapphire",
        subtitle = "Ice blue, silver starlight & gold",
        accentHex = 0xFF38BDF8,
        paletteRgb = listOf(
            floatArrayOf(0.32f, 0.78f, 1.0f),
            floatArrayOf(0.18f, 0.45f, 1.0f),
            floatArrayOf(0.92f, 0.96f, 1.0f),
            floatArrayOf(1.0f, 0.85f, 0.36f),
            floatArrayOf(0.45f, 1.0f, 0.95f)
        )
    ),
    CRIMSON_GALA(
        displayName = "Crimson Gala",
        subtitle = "Ruby red, rose gold & warm champagne",
        accentHex = 0xFFF43F5E,
        paletteRgb = listOf(
            floatArrayOf(1.0f, 0.18f, 0.30f),
            floatArrayOf(1.0f, 0.42f, 0.65f),
            floatArrayOf(1.0f, 0.82f, 0.32f),
            floatArrayOf(1.0f, 0.93f, 0.76f),
            floatArrayOf(0.96f, 0.28f, 0.15f)
        )
    );

    val accentColor: Color get() = Color(accentHex)
}

enum class ScreenOrientationMode(val displayName: String) {
    AUTO("Auto"),
    PORTRAIT("Portrait"),
    LANDSCAPE("Landscape")
}

enum class FireworkType {
    GOLDEN_AERIAL,
    CHRYSANTHEMUM,
    PEONY,
    WILLOW,
    RING_3D,
    CRACKLING,
    MULTICOLOR,
    FOUNTAIN,
    FINALE_BROCADE
}

enum class CelebrationPhase {
    AMBIENT_COUNTDOWN,      // More than 1 hour left
    EXCITEMENT_BUILDUP,     // 1 hour down to 1 minute
    FINAL_MINUTE,           // 60s down to 11s
    FINAL_TEN,              // 10s down to 1s
    MIDNIGHT_FINALE,        // 0s to 5 minutes post-midnight
    CELEBRATION_CONTINUES   // Beyond 5 minutes post-midnight
}

data class AudioSettings(
    val isMuted: Boolean = false,
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.55f,
    val fireworksVolume: Float = 0.85f,
    val rocketSoundEnabled: Boolean = true,
    val explosionSoundEnabled: Boolean = true,
    val crackleSoundEnabled: Boolean = true,
    val musicEnabled: Boolean = true
)

data class AppSettings(
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val fireworksTheme: FireworksTheme = FireworksTheme.GRAND_RAINBOW,
    val orientationMode: ScreenOrientationMode = ScreenOrientationMode.PORTRAIT,
    val fullscreenMode: Boolean = false,
    val keepScreenAwake: Boolean = true,
    val showSkyline: Boolean = true,
    val audio: AudioSettings = AudioSettings()
)

data class DateSnapshot(
    val dayOfWeekShort: String,   // e.g. "WED", "THU", "FRI"
    val dayOfMonth: Int,          // e.g. 30, 31, 1
    val dayFormatted: String,     // e.g. "30", "31", "01"
    val monthShort: String,       // e.g. "DEC", "JAN"
    val monthFull: String,        // e.g. "December", "January"
    val year: Int,                // e.g. 2026, 2027
    val hour24: Int,
    val hour12Formatted: String,  // e.g. "07"
    val minuteFormatted: String,  // e.g. "44"
    val secondFormatted: String,  // e.g. "05"
    val amPm: String,             // "AM" / "PM"
    val timezoneId: String,
    val utcOffset: String,
    val epochSecond: Long
)

data class CountdownSnapshot(
    val currentDate: DateSnapshot,
    val days: Long,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val totalSecondsRemaining: Long,
    val totalMillisRemaining: Long,
    val elapsedSinceMidnightSeconds: Long,
    val isNewYearArrived: Boolean,
    val phase: CelebrationPhase,
    val targetDisplay: String
) {
    val daysFormatted: String get() = days.coerceAtMost(999L).toString().padStart(2, '0')
    val hoursFormatted: String get() = hours.toString().padStart(2, '0')
    val minutesFormatted: String get() = minutes.toString().padStart(2, '0')
    val secondsFormatted: String get() = seconds.toString().padStart(2, '0')
}
