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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Offline celebration audio engine with:
 * - Separate channels for rockets, explosions, crackles, chimes, and celebration music
 * - Master / Music / Fireworks independent volume sliders & Mute
 * - Smooth music fade-in / fade-out transitions
 * - Proper Android AudioFocus handling (ducking & transient loss)
 */
class CelebrationAudioEngine(private val context: Context) {

    private val audioManager =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var soundPool: SoundPool? = null
    private var rocketId = 0
    private var boomDeepId = 0
    private var boomMediumId = 0
    private var boomGoldenId = 0
    private var crackleId = 0
    private var chimeId = 0
    private var gongId = 0

    private var mediaPlayer: MediaPlayer? = null
    private var fadeJob: Job? = null
    private var currentMusicGain = 0f

    @Volatile
    private var settings = AudioSettings()

    @Volatile
    private var isAppInForeground = false

    @Volatile
    private var musicDesired = false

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
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                hasAudioFocus = false
                pauseMusicInternal()
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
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
            .setMaxStreams(14)
            .setAudioAttributes(attrs)
            .build().apply {
                rocketId = load(context, R.raw.rocket_launch, 1)
                boomDeepId = load(context, R.raw.boom_deep, 1)
                boomMediumId = load(context, R.raw.boom_medium, 1)
                boomGoldenId = load(context, R.raw.boom_golden, 1)
                crackleId = load(context, R.raw.crackle_cluster, 1)
                chimeId = load(context, R.raw.countdown_chime, 2)
                gongId = load(context, R.raw.midnight_gong, 2)
            }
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
        settings = newSettings
        updateMusicTargetVolume()
    }

    fun onForeground() {
        isAppInForeground = true
        ensureInitialized()
        if (musicDesired && settings.musicEnabled && !settings.isMuted) {
            startMusicInternal()
        }
    }

    fun onBackground() {
        isAppInForeground = false
        pauseMusicInternal()
        soundPool?.autoPause()
        abandonFocus()
    }

    fun setCelebrationMusicActive(active: Boolean) {
        musicDesired = active
        if (active && isAppInForeground) {
            startMusicInternal()
        } else {
            fadeOutAndPauseMusic()
        }
    }

    private fun targetMusicGain(): Float {
        if (settings.isMuted || !settings.musicEnabled || !musicDesired || !isAppInForeground) {
            return 0f
        }
        val duckFactor = if (isDucked) 0.25f else 1.0f
        return (settings.masterVolume * settings.musicVolume * duckFactor).coerceIn(0f, 1f)
    }

    private fun startMusicInternal() {
        if (!isAppInForeground || settings.isMuted || !settings.musicEnabled) {
            updateMusicTargetVolume()
            return
        }
        if (!requestFocusIfNeeded()) return
        try {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(context.applicationContext, R.raw.celebration_music)?.apply {
                    isLooping = true
                    setVolume(0f, 0f)
                }
                currentMusicGain = 0f
            }
            mediaPlayer?.let { mp ->
                if (!mp.isPlaying) {
                    mp.start()
                }
            }
            fadeTo(targetMusicGain(), durationMs = 900L)
        } catch (_: Exception) {
            // Safely ignore playback errors on unusual headless/emulator audio stacks
        }
    }

    private fun updateMusicTargetVolume() {
        val target = targetMusicGain()
        if (target > 0.001f && isAppInForeground && musicDesired) {
            if (mediaPlayer?.isPlaying != true) {
                startMusicInternal()
            } else {
                fadeTo(target, durationMs = 260L)
            }
        } else {
            fadeOutAndPauseMusic()
        }
    }

    private fun fadeOutAndPauseMusic() {
        val mp = mediaPlayer ?: return
        if (!mp.isPlaying) return
        fadeTo(0f, durationMs = 450L) {
            runCatching {
                if (mediaPlayer?.isPlaying == true) {
                    mediaPlayer?.pause()
                }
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
        val duckFactor = if (isDucked) 0.3f else 1.0f
        return (settings.masterVolume * settings.fireworksVolume * multiplier * duckFactor).coerceIn(0f, 1f)
    }

    fun playRocketLaunch(pan: Float = 0f) {
        if (!settings.rocketSoundEnabled) return
        val g = sfxGain(0.42f)
        if (g <= 0.01f || rocketId == 0) return
        val left = (g * (1f - pan.coerceIn(0f, 1f) * 0.45f)).coerceIn(0f, 1f)
        val right = (g * (1f + pan.coerceIn(-1f, 0f) * 0.45f)).coerceIn(0f, 1f)
        val rate = 0.90f + (Math.random().toFloat() * 0.24f)
        soundPool?.play(rocketId, left, right, 1, 0, rate)
    }

    fun playExplosion(type: FireworkType, intensity: Float = 1.0f, pan: Float = 0f) {
        if (!settings.explosionSoundEnabled) return
        val g = sfxGain(0.88f * intensity.coerceIn(0.35f, 1.1f))
        if (g <= 0.01f) return
        val sampleId = when (type) {
            FireworkType.GOLDEN_AERIAL, FireworkType.WILLOW, FireworkType.FINALE_BROCADE -> boomGoldenId
            FireworkType.CHRYSANTHEMUM, FireworkType.MULTICOLOR -> boomDeepId
            else -> boomMediumId
        }
        if (sampleId == 0) return
        val left = (g * (1f - pan.coerceIn(0f, 1f) * 0.5f)).coerceIn(0f, 1f)
        val right = (g * (1f + pan.coerceIn(-1f, 0f) * 0.5f)).coerceIn(0f, 1f)
        val rate = when (type) {
            FireworkType.FINALE_BROCADE -> 0.84f + Math.random().toFloat() * 0.14f
            FireworkType.PEONY -> 0.98f + Math.random().toFloat() * 0.22f
            else -> 0.88f + Math.random().toFloat() * 0.22f
        }
        soundPool?.play(sampleId, left, right, 2, 0, rate)

        if (settings.crackleSoundEnabled && (type == FireworkType.CRACKLING || type == FireworkType.FINALE_BROCADE || type == FireworkType.GOLDEN_AERIAL)) {
            scope.launch {
                delay(240L + (Math.random() * 200L).toLong())
                playCrackle(pan, 0.55f * intensity)
            }
        }
    }

    fun playCrackle(pan: Float = 0f, intensity: Float = 0.6f) {
        if (!settings.crackleSoundEnabled) return
        val g = sfxGain(0.65f * intensity.coerceIn(0.25f, 1.0f))
        if (g <= 0.01f || crackleId == 0) return
        val left = (g * (1f - pan.coerceIn(0f, 1f) * 0.45f)).coerceIn(0f, 1f)
        val right = (g * (1f + pan.coerceIn(-1f, 0f) * 0.45f)).coerceIn(0f, 1f)
        val rate = 0.90f + Math.random().toFloat() * 0.28f
        soundPool?.play(crackleId, left, right, 1, 0, rate)
    }

    fun playCountdownChime(isFinalSecond: Boolean = false) {
        val g = if (!isAppInForeground || settings.isMuted) 0f else (settings.masterVolume * 0.82f).coerceIn(0f, 1f)
        if (g <= 0.01f || chimeId == 0) return
        soundPool?.play(chimeId, g, g, 3, 0, if (isFinalSecond) 1.12f else 1.0f)
    }

    fun playMidnightGong() {
        val g = if (!isAppInForeground || settings.isMuted) 0f else (settings.masterVolume * 0.95f).coerceIn(0f, 1f)
        if (g <= 0.01f || gongId == 0) return
        soundPool?.play(gongId, g, g, 4, 0, 1.0f)
    }

    fun release() {
        fadeJob?.cancel()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        soundPool?.release()
        soundPool = null
        abandonFocus()
    }
}
