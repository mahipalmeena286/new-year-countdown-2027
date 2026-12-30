package com.grandcelebration.newyear2027

import com.grandcelebration.newyear2027.gl.FireworksSimulation
import com.grandcelebration.newyear2027.model.FireworkType
import com.grandcelebration.newyear2027.model.GraphicsQuality
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FireworksSimulationTest {

    @Test
    fun allFireworkTypes_spawnParticlesAndTriggerAudioCallbacks() {
        var launches = 0
        var explosions = 0
        var crackles = 0

        val sim = FireworksSimulation(
            random = Random(42),
            soundListener = object : FireworksSimulation.SoundListener {
                override fun onRocketLaunched(pan: Float) { launches++ }
                override fun onExplosion(type: FireworkType, intensity: Float, pan: Float) { explosions++ }
                override fun onCrackle(pan: Float, intensity: Float) { crackles++ }
            }
        )
        sim.clearAll()
        launches = 0
        explosions = 0

        FireworkType.entries.forEach { type ->
            sim.explodeDirect(0f, 0.45f, type)
        }
        sim.launchRocket(0f, 0.5f, FireworkType.CHRYSANTHEMUM)
        repeat(60) { sim.step(0.033f) }

        assertTrue("Expected rocket launches", launches >= 1)
        assertTrue("Expected explosions for all aerial types", explosions >= 8)
        assertTrue("Expected active particles", sim.activeParticleCount > 0)
        assertTrue("Simulation time should advance", sim.getElapsedTime() > 1.5f)
    }

    @Test
    fun graphicsQualityTiers_enforceParticleLimits() {
        GraphicsQuality.entries.forEach { quality ->
            val sim = FireworksSimulation(random = Random(7))
            sim.quality = quality
            sim.clearAll()
            repeat(12) { sim.explodeDirect(0f, 0.5f, FireworkType.FINALE_BROCADE) }
            sim.step(0.016f)
            assertTrue(
                "Particle count ${sim.activeParticleCount} exceeded ${quality.maxParticles} for $quality",
                sim.activeParticleCount <= quality.maxParticles
            )
        }
    }

    @Test
    fun pause_freezesSimulationState() {
        val sim = FireworksSimulation(random = Random(11))
        sim.step(0.03f)
        val tBefore = sim.getElapsedTime()
        sim.isPaused = true
        repeat(10) { sim.step(0.03f) }
        assertEquals(tBefore, sim.getElapsedTime(), 0.0001f)
    }

    @Test
    fun grandFinale_launchesVolleysAndConfetti() {
        val sim = FireworksSimulation(random = Random(2027))
        sim.quality = GraphicsQuality.HIGH
        sim.isCelebrationScreen = true
        sim.resetAndReplayShow()
        repeat(30) { sim.step(0.033f) }

        assertTrue("Grand finale should spawn particles", sim.activeParticleCount > 100)
        assertTrue("Grand finale should spawn confetti", sim.activeConfettiCount > 20)
    }
}
