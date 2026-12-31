package com.grandcelebration.newyear2027

import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.grandcelebration.newyear2027.audio.CelebrationAudioEngine
import com.grandcelebration.newyear2027.gl.FireworksSimulation
import com.grandcelebration.newyear2027.gl.FireworksSurfaceView
import com.grandcelebration.newyear2027.model.CelebrationPhase
import com.grandcelebration.newyear2027.model.FireworkType
import com.grandcelebration.newyear2027.model.ScreenOrientationMode
import com.grandcelebration.newyear2027.model.TargetFps
import com.grandcelebration.newyear2027.ui.screens.CelebrationScreen
import com.grandcelebration.newyear2027.ui.screens.Farewell2026Screen
import com.grandcelebration.newyear2027.ui.screens.HomeScreen
import com.grandcelebration.newyear2027.ui.screens.SettingsScreen
import com.grandcelebration.newyear2027.ui.theme.NewYearCountdownTheme

enum class AppScreen {
    HOME, FAREWELL_2026, CELEBRATION, SETTINGS
}

class MainActivity : ComponentActivity() {

    private lateinit var app: NewYearApp
    private lateinit var simulation: FireworksSimulation
    private var glView: FireworksSurfaceView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        app = application as NewYearApp

        simulation = FireworksSimulation(
            soundListener = object : FireworksSimulation.SoundListener {
                override fun onRocketLaunched(pan: Float) {
                    app.audioEngine.playRocketLaunch(pan)
                }

                override fun onExplosion(type: FireworkType, intensity: Float, pan: Float) {
                    app.audioEngine.playExplosion(type, intensity, pan)
                }

                override fun onCrackle(pan: Float, intensity: Float) {
                    app.audioEngine.playCrackle(pan, intensity)
                }
            }
        )

        setContent {
            NewYearCountdownTheme {
                NewYearRootApp(
                    app = app,
                    simulation = simulation,
                    onGlViewReady = { glView = it },
                    onApplySystemUi = { orientation, fullscreen, keepAwake, targetFps ->
                        applyWindowSettings(orientation, fullscreen, keepAwake, targetFps)
                    }
                )
            }
        }
    }

    private fun applyWindowSettings(
        orientation: ScreenOrientationMode,
        fullscreen: Boolean,
        keepAwake: Boolean,
        targetFps: TargetFps
    ) {
        requestedOrientation = when (orientation) {
            ScreenOrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            ScreenOrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            ScreenOrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }

        if (keepAwake) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        // Request preferred display refresh rate (40 / 60 Hz) cleanly on supported devices
        val params = window.attributes
        params.preferredRefreshRate = targetFps.fps.toFloat()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            glView?.holder?.surface?.let { surface ->
                if (surface.isValid) {
                    runCatching {
                        surface.setFrameRate(
                            targetFps.fps.toFloat(),
                            android.view.Surface.FRAME_RATE_COMPATIBILITY_DEFAULT
                        )
                    }
                }
            }
        }
        window.attributes = params

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (fullscreen) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            app.clockEngine.stop()
            app.audioEngine.onBackground()
        }
    }
}

@Composable
private fun NewYearRootApp(
    app: NewYearApp,
    simulation: FireworksSimulation,
    onGlViewReady: (FireworksSurfaceView) -> Unit,
    onApplySystemUi: (ScreenOrientationMode, Boolean, Boolean, TargetFps) -> Unit
) {
    val settings by app.settingsRepository.settings.collectAsState()
    val lanternNotes by app.lanternRepository.lanterns.collectAsState()
    val snapshot by app.clockEngine.snapshot.collectAsState()

    var currentScreen by rememberSaveable { mutableStateOf(AppScreen.HOME) }
    var isPaused by rememberSaveable { mutableStateOf(false) }
    var celebrationImmersive by rememberSaveable { mutableStateOf(false) }
    var hasAutoTriggeredMidnight by rememberSaveable { mutableStateOf(false) }
    var lastChimedSecond by rememberSaveable { mutableStateOf(-1L) }
    var liveFps by remember { mutableIntStateOf(60) }

    val lifecycleOwner = LocalLifecycleOwner.current
    var glSurfaceRef by remember { mutableStateOf<FireworksSurfaceView?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    app.clockEngine.start()
                    app.clockEngine.refreshNow()
                    app.audioEngine.onForeground()
                    glSurfaceRef?.onResume()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    glSurfaceRef?.onPause()
                    app.audioEngine.onBackground()
                    app.clockEngine.stop()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(settings, currentScreen, isPaused, snapshot.phase) {
        simulation.quality = settings.graphicsQuality
        simulation.theme = settings.fireworksTheme
        simulation.phase = snapshot.phase
        simulation.isCelebrationScreen = currentScreen == AppScreen.CELEBRATION
        simulation.isFarewellScreen = currentScreen == AppScreen.FAREWELL_2026
        simulation.enable3dCameraMotion = settings.enable3dCameraMotion
        simulation.isPaused = isPaused
        glSurfaceRef?.setTargetFps(settings.targetFps)

        app.audioEngine.updateSettings(settings.audio)

        // Emotional piano gently plays on Farewell 2026 & Home; triumphant orchestral score on Celebration/Midnight
        val mood = when {
            currentScreen == AppScreen.CELEBRATION -> CelebrationAudioEngine.MusicMood.CELEBRATION_2027
            snapshot.phase == CelebrationPhase.MIDNIGHT_FINALE || snapshot.isNewYearArrived ->
                CelebrationAudioEngine.MusicMood.CELEBRATION_2027
            else -> CelebrationAudioEngine.MusicMood.EMOTIONAL_2026
        }
        val shouldPlayMusic = !isPaused && (
            currentScreen == AppScreen.FAREWELL_2026 ||
                currentScreen == AppScreen.CELEBRATION ||
                snapshot.phase == CelebrationPhase.MIDNIGHT_FINALE ||
                snapshot.phase == CelebrationPhase.FINAL_TEN ||
                snapshot.isNewYearArrived
            )
        app.audioEngine.setMusicState(active = shouldPlayMusic, mood = mood)

        val effectiveFullscreen = settings.fullscreenMode ||
            (currentScreen == AppScreen.CELEBRATION && celebrationImmersive)
        onApplySystemUi(
            settings.orientationMode,
            effectiveFullscreen,
            settings.keepScreenAwake,
            settings.targetFps
        )
    }

    LaunchedEffect(snapshot.totalSecondsRemaining, snapshot.isNewYearArrived) {
        if (!snapshot.isNewYearArrived && snapshot.totalSecondsRemaining in 1L..10L) {
            if (lastChimedSecond != snapshot.totalSecondsRemaining) {
                lastChimedSecond = snapshot.totalSecondsRemaining
                app.audioEngine.playCountdownChime(isFinalSecond = snapshot.totalSecondsRemaining <= 3L)
            }
        }
        if (snapshot.isNewYearArrived && !hasAutoTriggeredMidnight) {
            hasAutoTriggeredMidnight = true
            app.audioEngine.playMidnightGong()
            currentScreen = AppScreen.CELEBRATION
            glSurfaceRef?.queueEvent { simulation.triggerGrandFinale() }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                FireworksSurfaceView(
                    context = ctx,
                    simulation = simulation,
                    onFpsMeasured = { measured -> liveFps = measured }
                ).also { view ->
                    view.setTargetFps(settings.targetFps)
                    glSurfaceRef = view
                    onGlViewReady(view)
                }
            }
        )

        Crossfade(
            targetState = currentScreen,
            animationSpec = tween(durationMillis = 520),
            label = "screenTransition"
        ) { screen ->
            when (screen) {
                AppScreen.HOME -> {
                    HomeScreen(
                        snapshot = snapshot,
                        settings = settings,
                        liveFps = liveFps,
                        onSelectTheme = { theme ->
                            app.settingsRepository.setFireworksTheme(theme)
                            glSurfaceRef?.queueEvent {
                                simulation.theme = theme
                                simulation.triggerThemeShowcaseBurst()
                            }
                        },
                        onSelectMusicTrack = { app.settingsRepository.setMusicTrack(it) },
                        onToggleMute = { app.settingsRepository.toggleMute() },
                        onMasterVolume = { app.settingsRepository.setMasterVolume(it) },
                        onMusicVolume = { app.settingsRepository.setMusicVolume(it) },
                        onFireworksVolume = { app.settingsRepository.setFireworksVolume(it) },
                        onToggleMusic = { app.settingsRepository.setMusicEnabled(it) },
                        onToggleRockets = { app.settingsRepository.setRocketSoundEnabled(it) },
                        onToggleExplosions = { app.settingsRepository.setExplosionSoundEnabled(it) },
                        onToggleCrackle = { app.settingsRepository.setCrackleSoundEnabled(it) },
                        onOpenFarewell2026 = {
                            isPaused = false
                            currentScreen = AppScreen.FAREWELL_2026
                            app.audioEngine.playLanternReleaseGlitter()
                        },
                        onOpenCelebration = {
                            isPaused = false
                            celebrationImmersive = false
                            currentScreen = AppScreen.CELEBRATION
                            app.audioEngine.playMidnightGong()
                            glSurfaceRef?.queueEvent { simulation.triggerGrandFinale() }
                        },
                        onOpenSettings = { currentScreen = AppScreen.SETTINGS }
                    )
                }

                AppScreen.FAREWELL_2026 -> {
                    Farewell2026Screen(
                        language = settings.tributeLanguage,
                        lanternNotes = lanternNotes,
                        onChangeLanguage = { app.settingsRepository.setTributeLanguage(it) },
                        onReleaseLantern = { msg ->
                            app.lanternRepository.addLantern(msg)
                            app.audioEngine.playLanternReleaseGlitter()
                            glSurfaceRef?.queueEvent { simulation.releaseUserMemoryLantern() }
                        },
                        onDeleteLantern = { app.lanternRepository.deleteLantern(it) },
                        onBack = { currentScreen = AppScreen.HOME }
                    )
                }

                AppScreen.CELEBRATION -> {
                    CelebrationScreen(
                        snapshot = snapshot,
                        settings = settings,
                        isPaused = isPaused,
                        isImmersive = celebrationImmersive,
                        onTogglePause = { isPaused = !isPaused },
                        onReplay = {
                            isPaused = false
                            app.audioEngine.playMidnightGong()
                            glSurfaceRef?.queueEvent { simulation.resetAndReplayShow() }
                        },
                        onToggleMute = { app.settingsRepository.toggleMute() },
                        onToggleImmersive = { celebrationImmersive = !celebrationImmersive },
                        onBack = {
                            celebrationImmersive = false
                            isPaused = false
                            currentScreen = AppScreen.HOME
                        }
                    )
                }

                AppScreen.SETTINGS -> {
                    SettingsScreen(
                        snapshot = snapshot,
                        settings = settings,
                        liveFps = liveFps,
                        onSelectQuality = { app.settingsRepository.setGraphicsQuality(it) },
                        onSelectTargetFps = {
                            app.settingsRepository.setTargetFps(it)
                            glSurfaceRef?.setTargetFps(it)
                        },
                        onShowFpsChange = { app.settingsRepository.setShowFpsCounter(it) },
                        on3dCameraChange = { app.settingsRepository.set3dCameraMotion(it) },
                        onSelectTheme = { theme ->
                            app.settingsRepository.setFireworksTheme(theme)
                            glSurfaceRef?.queueEvent {
                                simulation.theme = theme
                                simulation.triggerThemeShowcaseBurst()
                            }
                        },
                        onSelectMusicTrack = { app.settingsRepository.setMusicTrack(it) },
                        onSelectTributeLang = { app.settingsRepository.setTributeLanguage(it) },
                        onSelectOrientation = { app.settingsRepository.setOrientationMode(it) },
                        onFullscreenChange = { app.settingsRepository.setFullscreenMode(it) },
                        onKeepAwakeChange = { app.settingsRepository.setKeepScreenAwake(it) },
                        onShowSkylineChange = { app.settingsRepository.setShowSkyline(it) },
                        onMuteChange = { app.settingsRepository.setMuted(it) },
                        onMasterVolume = { app.settingsRepository.setMasterVolume(it) },
                        onMusicVolume = { app.settingsRepository.setMusicVolume(it) },
                        onFireworksVolume = { app.settingsRepository.setFireworksVolume(it) },
                        onRocketSfx = { app.settingsRepository.setRocketSoundEnabled(it) },
                        onExplosionSfx = { app.settingsRepository.setExplosionSoundEnabled(it) },
                        onCrackleSfx = { app.settingsRepository.setCrackleSoundEnabled(it) },
                        onMusicEnabled = { app.settingsRepository.setMusicEnabled(it) },
                        onBack = { currentScreen = AppScreen.HOME }
                    )
                }
            }
        }
    }
}
