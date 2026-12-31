package com.grandcelebration.newyear2027.data

import android.content.Context
import android.content.SharedPreferences
import com.grandcelebration.newyear2027.model.AppSettings
import com.grandcelebration.newyear2027.model.AudioSettings
import com.grandcelebration.newyear2027.model.FireworksTheme
import com.grandcelebration.newyear2027.model.GraphicsQuality
import com.grandcelebration.newyear2027.model.MusicTrack
import com.grandcelebration.newyear2027.model.ScreenOrientationMode
import com.grandcelebration.newyear2027.model.TargetFps
import com.grandcelebration.newyear2027.model.TributeLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Offline-first settings repository backed by SharedPreferences and StateFlow.
 */
class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        val quality = prefs.getString(KEY_QUALITY, null)
            ?.let { runCatching { GraphicsQuality.valueOf(it) }.getOrNull() }
            ?: GraphicsQuality.HIGH
        val targetFps = prefs.getString(KEY_TARGET_FPS, null)
            ?.let { runCatching { TargetFps.valueOf(it) }.getOrNull() }
            ?: TargetFps.FPS_60
        val theme = prefs.getString(KEY_THEME, null)
            ?.let { runCatching { FireworksTheme.valueOf(it) }.getOrNull() }
            ?: FireworksTheme.GRAND_RAINBOW
        val orientation = prefs.getString(KEY_ORIENTATION, null)
            ?.let { runCatching { ScreenOrientationMode.valueOf(it) }.getOrNull() }
            ?: ScreenOrientationMode.PORTRAIT
        val musicTrack = prefs.getString(KEY_MUSIC_TRACK, null)
            ?.let { runCatching { MusicTrack.valueOf(it) }.getOrNull() }
            ?: MusicTrack.AUTO_MOOD
        val tributeLang = prefs.getString(KEY_TRIBUTE_LANG, null)
            ?.let { runCatching { TributeLanguage.valueOf(it) }.getOrNull() }
            ?: TributeLanguage.BOTH

        return AppSettings(
            graphicsQuality = quality,
            targetFps = targetFps,
            showFpsCounter = prefs.getBoolean(KEY_SHOW_FPS, false),
            enable3dCameraMotion = prefs.getBoolean(KEY_CAMERA_3D, true),
            fireworksTheme = theme,
            tributeLanguage = tributeLang,
            orientationMode = orientation,
            fullscreenMode = prefs.getBoolean(KEY_FULLSCREEN, false),
            keepScreenAwake = prefs.getBoolean(KEY_KEEP_AWAKE, true),
            showSkyline = prefs.getBoolean(KEY_SHOW_SKYLINE, true),
            audio = AudioSettings(
                isMuted = prefs.getBoolean(KEY_MUTED, false),
                masterVolume = prefs.getFloat(KEY_MASTER_VOL, 0.90f).coerceIn(0f, 1f),
                musicVolume = prefs.getFloat(KEY_MUSIC_VOL, 0.60f).coerceIn(0f, 1f),
                fireworksVolume = prefs.getFloat(KEY_FW_VOL, 0.88f).coerceIn(0f, 1f),
                rocketSoundEnabled = prefs.getBoolean(KEY_ROCKET_SFX, true),
                explosionSoundEnabled = prefs.getBoolean(KEY_BOOM_SFX, true),
                crackleSoundEnabled = prefs.getBoolean(KEY_CRACKLE_SFX, true),
                musicEnabled = prefs.getBoolean(KEY_MUSIC_ON, true),
                musicTrack = musicTrack
            )
        )
    }

    private fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        prefs.edit()
            .putString(KEY_QUALITY, updated.graphicsQuality.name)
            .putString(KEY_TARGET_FPS, updated.targetFps.name)
            .putBoolean(KEY_SHOW_FPS, updated.showFpsCounter)
            .putBoolean(KEY_CAMERA_3D, updated.enable3dCameraMotion)
            .putString(KEY_THEME, updated.fireworksTheme.name)
            .putString(KEY_TRIBUTE_LANG, updated.tributeLanguage.name)
            .putString(KEY_ORIENTATION, updated.orientationMode.name)
            .putBoolean(KEY_FULLSCREEN, updated.fullscreenMode)
            .putBoolean(KEY_KEEP_AWAKE, updated.keepScreenAwake)
            .putBoolean(KEY_SHOW_SKYLINE, updated.showSkyline)
            .putBoolean(KEY_MUTED, updated.audio.isMuted)
            .putFloat(KEY_MASTER_VOL, updated.audio.masterVolume)
            .putFloat(KEY_MUSIC_VOL, updated.audio.musicVolume)
            .putFloat(KEY_FW_VOL, updated.audio.fireworksVolume)
            .putBoolean(KEY_ROCKET_SFX, updated.audio.rocketSoundEnabled)
            .putBoolean(KEY_BOOM_SFX, updated.audio.explosionSoundEnabled)
            .putBoolean(KEY_CRACKLE_SFX, updated.audio.crackleSoundEnabled)
            .putBoolean(KEY_MUSIC_ON, updated.audio.musicEnabled)
            .putString(KEY_MUSIC_TRACK, updated.audio.musicTrack.name)
            .apply()
    }

    fun setGraphicsQuality(quality: GraphicsQuality) = update { it.copy(graphicsQuality = quality) }
    fun setTargetFps(fps: TargetFps) = update { it.copy(targetFps = fps) }
    fun setShowFpsCounter(enabled: Boolean) = update { it.copy(showFpsCounter = enabled) }
    fun set3dCameraMotion(enabled: Boolean) = update { it.copy(enable3dCameraMotion = enabled) }
    fun setFireworksTheme(theme: FireworksTheme) = update { it.copy(fireworksTheme = theme) }
    fun setTributeLanguage(lang: TributeLanguage) = update { it.copy(tributeLanguage = lang) }
    fun setOrientationMode(mode: ScreenOrientationMode) = update { it.copy(orientationMode = mode) }
    fun setFullscreenMode(enabled: Boolean) = update { it.copy(fullscreenMode = enabled) }
    fun setKeepScreenAwake(enabled: Boolean) = update { it.copy(keepScreenAwake = enabled) }
    fun setShowSkyline(enabled: Boolean) = update { it.copy(showSkyline = enabled) }

    fun toggleMute() = update { it.copy(audio = it.audio.copy(isMuted = !it.audio.isMuted)) }
    fun setMuted(muted: Boolean) = update { it.copy(audio = it.audio.copy(isMuted = muted)) }
    fun setMasterVolume(v: Float) = update { it.copy(audio = it.audio.copy(masterVolume = v.coerceIn(0f, 1f))) }
    fun setMusicVolume(v: Float) = update { it.copy(audio = it.audio.copy(musicVolume = v.coerceIn(0f, 1f))) }
    fun setFireworksVolume(v: Float) = update { it.copy(audio = it.audio.copy(fireworksVolume = v.coerceIn(0f, 1f))) }
    fun setRocketSoundEnabled(enabled: Boolean) = update { it.copy(audio = it.audio.copy(rocketSoundEnabled = enabled)) }
    fun setExplosionSoundEnabled(enabled: Boolean) = update { it.copy(audio = it.audio.copy(explosionSoundEnabled = enabled)) }
    fun setCrackleSoundEnabled(enabled: Boolean) = update { it.copy(audio = it.audio.copy(crackleSoundEnabled = enabled)) }
    fun setMusicEnabled(enabled: Boolean) = update { it.copy(audio = it.audio.copy(musicEnabled = enabled)) }
    fun setMusicTrack(track: MusicTrack) = update { it.copy(audio = it.audio.copy(musicTrack = track)) }

    companion object {
        private const val PREFS_NAME = "new_year_2027_settings"
        private const val KEY_QUALITY = "graphics_quality"
        private const val KEY_TARGET_FPS = "target_fps"
        private const val KEY_SHOW_FPS = "show_fps"
        private const val KEY_CAMERA_3D = "camera_3d_motion"
        private const val KEY_THEME = "fireworks_theme"
        private const val KEY_TRIBUTE_LANG = "tribute_language"
        private const val KEY_ORIENTATION = "orientation_mode"
        private const val KEY_FULLSCREEN = "fullscreen_mode"
        private const val KEY_KEEP_AWAKE = "keep_screen_awake"
        private const val KEY_SHOW_SKYLINE = "show_skyline"
        private const val KEY_MUTED = "audio_muted"
        private const val KEY_MASTER_VOL = "audio_master_vol"
        private const val KEY_MUSIC_VOL = "audio_music_vol"
        private const val KEY_FW_VOL = "audio_fw_vol"
        private const val KEY_ROCKET_SFX = "audio_rocket_sfx"
        private const val KEY_BOOM_SFX = "audio_boom_sfx"
        private const val KEY_CRACKLE_SFX = "audio_crackle_sfx"
        private const val KEY_MUSIC_ON = "audio_music_on"
        private const val KEY_MUSIC_TRACK = "audio_music_track"
    }
}
