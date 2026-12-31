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
        description = "Balanced 3D glow, trails, light smoke and smooth 40–60 FPS.",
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
        description = "Maximum 3D particles, volumetric smoke, bloom, lanterns & reflections.",
        maxParticles = 5200,
        maxTrails = 2200,
        maxSmoke = 180,
        maxConfetti = 420,
        spawnMultiplier = 1.45f,
        reflectionEnabled = true,
        glowScale = 1.25f
    )
}

enum class TargetFps(
    val fps: Int,
    val label: String,
    val description: String
) {
    FPS_40(40, "40 FPS", "Smooth balanced 3D motion & cooler battery"),
    FPS_60(60, "60 FPS", "Ultra-smooth full 60 FPS 3D animation");

    val frameIntervalNanos: Long get() = 1_000_000_000L / fps.toLong()
}

enum class MusicTrack(
    val displayName: String,
    val subtitle: String
) {
    AUTO_MOOD(
        displayName = "Auto (Emotional → Celebration)",
        subtitle = "Piano for 2026 Farewell, Orchestra for 2027"
    ),
    EMOTIONAL_2026(
        displayName = "Piano Reflections (2026)",
        subtitle = "Real studio emotional piano & strings"
    ),
    CELEBRATION_2027(
        displayName = "Dreaming Big (2027)",
        subtitle = "Real triumphant orchestral celebration"
    ),
    AULD_LANG_SYNE(
        displayName = "Auld Lang Syne (Live Band)",
        subtitle = "Live U.S. Army Band recording (Public Domain)"
    )
}

enum class TributeLanguage(val displayName: String) {
    BOTH("EN + Hinglish"),
    ENGLISH("English"),
    HINGLISH("Hinglish")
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
            floatArrayOf(1.0f, 0.84f, 0.30f),
            floatArrayOf(1.0f, 0.25f, 0.62f),
            floatArrayOf(0.22f, 0.78f, 1.0f),
            floatArrayOf(0.72f, 0.35f, 1.0f),
            floatArrayOf(1.0f, 0.52f, 0.16f),
            floatArrayOf(0.28f, 1.0f, 0.64f)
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
    HEART_3D,
    SPIRAL_HELIX,
    STAR_3D,
    CRACKLING,
    MULTICOLOR,
    FOUNTAIN,
    FINALE_BROCADE
}

enum class CelebrationPhase {
    AMBIENT_COUNTDOWN,
    EXCITEMENT_BUILDUP,
    FINAL_MINUTE,
    FINAL_TEN,
    MIDNIGHT_FINALE,
    CELEBRATION_CONTINUES
}

data class AudioSettings(
    val isMuted: Boolean = false,
    val masterVolume: Float = 0.90f,
    val musicVolume: Float = 0.60f,
    val fireworksVolume: Float = 0.88f,
    val rocketSoundEnabled: Boolean = true,
    val explosionSoundEnabled: Boolean = true,
    val crackleSoundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val musicTrack: MusicTrack = MusicTrack.AUTO_MOOD
)

data class AppSettings(
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val targetFps: TargetFps = TargetFps.FPS_60,
    val showFpsCounter: Boolean = false,
    val enable3dCameraMotion: Boolean = true,
    val fireworksTheme: FireworksTheme = FireworksTheme.GRAND_RAINBOW,
    val tributeLanguage: TributeLanguage = TributeLanguage.BOTH,
    val orientationMode: ScreenOrientationMode = ScreenOrientationMode.PORTRAIT,
    val fullscreenMode: Boolean = false,
    val keepScreenAwake: Boolean = true,
    val showSkyline: Boolean = true,
    val audio: AudioSettings = AudioSettings()
)

data class MemoryLanternNote(
    val id: Long,
    val message: String,
    val createdAtLabel: String
)

data class DateSnapshot(
    val dayOfWeekShort: String,
    val dayOfMonth: Int,
    val dayFormatted: String,
    val monthShort: String,
    val monthFull: String,
    val year: Int,
    val hour24: Int,
    val hour12Formatted: String,
    val minuteFormatted: String,
    val secondFormatted: String,
    val amPm: String,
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
