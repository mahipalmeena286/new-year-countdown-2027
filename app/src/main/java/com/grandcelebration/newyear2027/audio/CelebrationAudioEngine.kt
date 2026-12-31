package com.grandcelebration.newyear2027.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import com.grandcelebration.newyear2027.R
import com.grandcelebration.newyear2027.model.AudioSettings
import com.grandcelebration.newyear2027.model.FireworkType
import com.grandcelebration.newyear2027.model.MusicTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Real-audio celebration sound engine using studio-recorded, loudness-normalized
 * royalty-free fireworks SFX & real orchestral/piano recordings (44.1 kHz stereo).
 */
class CelebrationAudioEngine(private val context: Context) {

    enum class MusicMood {
        EMOTIONAL_2026,
        CELEBRATION_2027
    }

    private val audioManager =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var soundPool: SoundPool? = null
    private var rocketId = 0
    private var rocketWhooshId = 0
    private var boomDeepId = 0
    private var boomMediumId = 0
    private var boomGoldenId = 0
    private var boomFinaleId = 0
    private var crackleId = 0
    private var chimeId = 0
    private var gongId = 0
    private var glitterId = 0

    private var mediaPlayer: MediaPlayer? = null
    private var currentLoadedRawRes: Int = 0
    private var fadeJob: Job? = null
    private var currentMusicGain = 0f

    @Volatile
    private var settings = AudioSettings()

    @Volatile
    private var isAppInForeground = false

    @Volatile
    private var musicDesired = false

    @Volatile
    private var currentMood = MusicMood.EMOTIONAL_2026

    @Volatile
    private var hasAudioFocus = false

    @Volatile
    private var isDucked = false

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                hasAudioFocus = true
                isDucked = false
                updateMusicTargetVolume()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                isDucked = true
                updateMusicTargetVolume()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT, AudioManager.AUDIOFOCUS_LOSS -> {
                hasAudioFocus = false
                pauseMusicInternal()
            }
        }
    }

    private val focusRequest: AudioFocusRequest =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAcceptsDelayedFocusGain(true)
            .setOnAudioFocusChangeListener(focusChangeListener)
            .build()

    private fun ensureInitialized() {
        if (soundPool != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder()
            .setMaxStreams(16)
            .setAudioAttributes(attrs)
            .build().apply {
                rocketId = load(context, R.raw.rocket_launch, 1)
                rocketWhooshId = load(context, R.raw.rocket_whoosh, 1)
                boomDeepId = load(context, R.raw.boom_deep, 2)
                boomMediumId = load(context, R.raw.boom_medium, 1)
                boomGoldenId = load(context, R.raw.boom_golden, 2)
                boomFinaleId = load(context, R.raw.boom_finale, 2)
                crackleId = load(context, R.raw.crackle_cluster, 1)
                chimeId = load(context, R.raw.countdown_chime, 3)
                gongId = load(context, R.raw.midnight_gong, 3)
                glitterId = load(context, R.raw.magic_glitter, 2)
            }
    }

    private fun resolveTrackRawRes(): Int = when (settings.musicTrack) {
        MusicTrack.AUTO_MOOD -> when (currentMood) {
            MusicMood.EMOTIONAL_2026 -> R.raw.emotional_2026_music
            MusicMood.CELEBRATION_2027 -> R.raw.celebration_music
        }
        MusicTrack.EMOTIONAL_2026 -> R.raw.emotional_2026_music
        MusicTrack.CELEBRATION_2027 -> R.raw.celebration_music
        MusicTrack.AULD_LANG_SYNE -> R.raw.auld_lang_syne
    }

    private fun requestFocusIfNeeded(): Boolean {
        if (hasAudioFocus) return true
        val res = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioManager.requestAudioFocus(focusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }
        hasAudioFocus = res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasAudioFocus
    }

    private fun abandonFocus() {
        if (!hasAudioFocus) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioManager.abandonAudioFocusRequest(focusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(focusChangeListener)
        }
        hasAudioFocus = false
    }

    fun updateSettings(newSettings: AudioSettings) {
        val prevTrack = settings.musicTrack
        settings = newSettings
        if (prevTrack != newSettings.musicTrack && musicDesired && isAppInForeground) {
            switchTrackSmoothly(resolveTrackRawRes())
        } else {
            updateMusicTargetVolume()
        }
    }

    fun setMusicState(active: Boolean, mood: MusicMood) {
        val moodChanged = mood != currentMood
        musicDesired = active
        currentMood = mood
        if (!active || !isAppInForeground) {
            fadeOutAndPauseMusic()
            return
        }
        val desiredRes = resolveTrackRawRes()
        if (desiredRes != currentLoadedRawRes || moodChanged) {
            switchTrackSmoothly(desiredRes)
        } else {
            startMusicInternal(desiredRes)
        }
    }

    fun onForeground() {
        isAppInForeground = true
        ensureInitialized()
        if (musicDesired && settings.musicEnabled && !settings.isMuted) {
            startMusicInternal(resolveTrackRawRes())
        }
    }

    fun onBackground() {
        isAppInForeground = false
        pauseMusicInternal()
        soundPool?.autoPause()
        abandonFocus()
    }

    private fun targetMusicGain(): Float {
        if (settings.isMuted || !settings.musicEnabled || !musicDesired || !isAppInForeground) {
            return 0f
        }
        val duckFactor = if (isDucked) 0.25f else 1.0f
        return (settings.masterVolume * settings.musicVolume * duckFactor).coerceIn(0f, 1f)
    }

    private fun switchTrackSmoothly(rawRes: Int) {
        if (!isAppInForeground || settings.isMuted || !settings.musicEnabled || !musicDesired) {
            currentLoadedRawRes = 0
            fadeOutAndPauseMusic()
            return
        }
        if (mediaPlayer?.isPlaying == true && currentLoadedRawRes != rawRes) {
            fadeTo(0f, durationMs = 420L) {
                releaseMediaPlayerOnly()
                startMusicInternal(rawRes)
            }
        } else {
            if (currentLoadedRawRes != rawRes) releaseMediaPlayerOnly()
            startMusicInternal(rawRes)
        }
    }

    private fun startMusicInternal(rawRes: Int) {
        if (!isAppInForeground || settings.isMuted || !settings.musicEnabled || !musicDesired) {
            updateMusicTargetVolume()
            return
        }
        if (!requestFocusIfNeeded()) return
        try {
            if (mediaPlayer == null || currentLoadedRawRes != rawRes) {
                releaseMediaPlayerOnly()
                mediaPlayer = MediaPlayer.create(context.applicationContext, rawRes)?.apply {
                    isLooping = true
                    setVolume(0f, 0f)
                }
                currentLoadedRawRes = rawRes
                currentMusicGain = 0f
            }
            mediaPlayer?.let { mp ->
                if (!mp.isPlaying) mp.start()
            }
            fadeTo(targetMusicGain(), durationMs = 950L)
        } catch (_: Exception) {
            // Safely ignore playback errors on unsupported headless stacks
        }
    }

    private fun updateMusicTargetVolume() {
        val target = targetMusicGain()
        if (target > 0.001f && isAppInForeground && musicDesired) {
            val desiredRes = resolveTrackRawRes()
            if (mediaPlayer?.isPlaying != true || currentLoadedRawRes != desiredRes) {
                startMusicInternal(desiredRes)
            } else {
                fadeTo(target, durationMs = 240L)
            }
        } else {
            fadeOutAndPauseMusic()
        }
    }

    private fun fadeOutAndPauseMusic() {
        val mp = mediaPlayer ?: return
        if (!mp.isPlaying) return
        fadeTo(0f, durationMs = 420L) {
            runCatching {
                if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
            }
        }
    }

    private fun pauseMusicInternal() {
        fadeJob?.cancel()
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.pause()
            }
        }
        currentMusicGain = 0f
    }

    private fun releaseMediaPlayerOnly() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        currentLoadedRawRes = 0
        currentMusicGain = 0f
    }

    private fun fadeTo(target: Float, durationMs: Long, onDone: (() -> Unit)? = null) {
        fadeJob?.cancel()
        val start = currentMusicGain
        val steps = (durationMs / 30L).coerceAtLeast(1L).toInt()
        fadeJob = scope.launch {
            for (i in 1..steps) {
                val frac = i.toFloat() / steps
                val v = start + (target - start) * frac
                currentMusicGain = v
                runCatching { mediaPlayer?.setVolume(v, v) }
                delay(30L)
            }
            currentMusicGain = target
            runCatching { mediaPlayer?.setVolume(target, target) }
            onDone?.invoke()
        }
    }

    private fun sfxGain(multiplier: Float = 1.0f): Float {
        if (!isAppInForeground || settings.isMuted) return 0f
        val duckFactor = if (isDucked) 0.30f else 1.0f
        return (settings.masterVolume * settings.fireworksVolume * multiplier * duckFactor).coerceIn(0f, 1f)
    }

    fun playRocketLaunch(pan: Float = 0f) {
        if (!settings.rocketSoundEnabled) return
        val g = sfxGain(0.45f)
        if (g <= 0.01f) return
        val id = if (Math.random() < 0.55) rocketId else rocketWhooshId
        if (id == 0) return
        val left = (g * (1f - pan.coerceIn(0f, 1f) * 0.45f)).coerceIn(0f, 1f)
        val right = (g * (1f + pan.coerceIn(-1f, 0f) * 0.45f)).coerceIn(0f, 1f)
        val rate = 0.92f + (Math.random().toFloat() * 0.18f)
        soundPool?.play(id, left, right, 1, 0, rate)
    }

    fun playExplosion(type: FireworkType, intensity: Float = 1.0f, pan: Float = 0f) {
        if (!settings.explosionSoundEnabled) return
        val g = sfxGain(0.92f * intensity.coerceIn(0.35f, 1.15f))
        if (g <= 0.01f) return
        val sampleId = when (type) {
            FireworkType.FINALE_BROCADE -> boomFinaleId
            FireworkType.GOLDEN_AERIAL, FireworkType.WILLOW, FireworkType.HEART_3D -> boomGoldenId
            FireworkType.CHRYSANTHEMUM, FireworkType.MULTICOLOR, FireworkType.SPIRAL_HELIX -> boomDeepId
            else -> boomMediumId
        }
        if (sampleId == 0) return
        val left = (g * (1f - pan.coerceIn(0f, 1f) * 0.52f)).coerceIn(0f, 1f)
        val right = (g * (1f + pan.coerceIn(-1f, 0f) * 0.52f)).coerceIn(0f, 1f)
        val rate = when (type) {
            FireworkType.FINALE_BROCADE -> 0.90f + Math.random().toFloat() * 0.12f
            FireworkType.PEONY, FireworkType.STAR_3D -> 0.96f + Math.random().toFloat() * 0.18f
            else -> 0.91f + Math.random().toFloat() * 0.18f
        }
        soundPool?.play(sampleId, left, right, 2, 0, rate)

        if (settings.crackleSoundEnabled && (type == FireworkType.CRACKLING || type == FireworkType.FINALE_BROCADE)) {
            scope.launch {
                delay(260L + (Math.random() * 220L).toLong())
                playCrackle(pan, 0.55f * intensity)
            }
        }
    }

    fun playCrackle(pan: Float = 0f, intensity: Float = 0.6f) {
        if (!settings.crackleSoundEnabled) return
        val g = sfxGain(0.60f * intensity.coerceIn(0.25f, 1.0f))
        if (g <= 0.01f || crackleId == 0) return
        val left = (g * (1f - pan.coerceIn(0f, 1f) * 0.45f)).coerceIn(0f, 1f)
        val right = (g * (1f + pan.coerceIn(-1f, 0f) * 0.45f)).coerceIn(0f, 1f)
        soundPool?.play(crackleId, left, right, 1, 0, 0.94f + Math.random().toFloat() * 0.16f)
    }

    fun playCountdownChime(isFinalSecond: Boolean = false) {
        val g = if (!isAppInForeground || settings.isMuted) 0f else (settings.masterVolume * 0.88f).coerceIn(0f, 1f)
        if (g <= 0.01f || chimeId == 0) return
        soundPool?.play(chimeId, g, g, 3, 0, if (isFinalSecond) 1.08f else 1.0f)
    }

    fun playMidnightGong() {
        val g = if (!isAppInForeground || settings.isMuted) 0f else (settings.masterVolume * 0.98f).coerceIn(0f, 1f)
        if (g <= 0.01f || gongId == 0) return
        soundPool?.play(gongId, g, g, 4, 0, 1.0f)
    }

    fun playLanternReleaseGlitter() {
        val g = if (!isAppInForeground || settings.isMuted) 0f else (settings.masterVolume * 0.78f).coerceIn(0f, 1f)
        if (g <= 0.01f || glitterId == 0) return
        soundPool?.play(glitterId, g, g, 3, 0, 1.0f)
    }

    fun release() {
        fadeJob?.cancel()
        releaseMediaPlayerOnly()
        soundPool?.release()
        soundPool = null
        abandonFocus()
    }
}
