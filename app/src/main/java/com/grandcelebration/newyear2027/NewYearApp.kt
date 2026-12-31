package com.grandcelebration.newyear2027

import android.app.Application
import com.grandcelebration.newyear2027.audio.CelebrationAudioEngine
import com.grandcelebration.newyear2027.data.MemoryLanternRepository
import com.grandcelebration.newyear2027.data.SettingsRepository
import com.grandcelebration.newyear2027.time.NewYearClockEngine

class NewYearApp : Application() {
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var lanternRepository: MemoryLanternRepository
        private set
    lateinit var clockEngine: NewYearClockEngine
        private set
    lateinit var audioEngine: CelebrationAudioEngine
        private set

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
        lanternRepository = MemoryLanternRepository(this)
        clockEngine = NewYearClockEngine(this)
        audioEngine = CelebrationAudioEngine(this)
    }
}
