package com.grandcelebration.newyear2027.gl

import com.grandcelebration.newyear2027.model.CelebrationPhase
import com.grandcelebration.newyear2027.model.FireworkType
import com.grandcelebration.newyear2027.model.FireworksTheme
import com.grandcelebration.newyear2027.model.GraphicsQuality
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Pure Kotlin real-time 3D particle physics engine for all 10 firework types:
 * 1. Rocket launches (ascending trail)
 * 2. Golden aerial explosions
 * 3. Chrysanthemum fireworks (long glowing streak trails)
 * 4. Peony fireworks (vibrant spherical star burst)
 * 5. Willow fireworks (heavy drooping golden/silver arcs)
 * 6. Ring-shaped fireworks (tilted 3D rotating ring)
 * 7. Crackling explosions (delayed secondary micro-burst pops)
 * 8. Multicolor bursts (dual/triple concentric shells)
 * 9. Golden fountains (ground-level continuous spark geysers)
 * 10. Massive grand finale (choreographed multi-volley barrage)
 *
 * Uses normalized NDC-like world coordinates: x in [-1, 1], y in [-1, 1], z in [-0.6, 0.6].
 */
class FireworksSimulation(
    private val random: Random = Random.Default,
    private val soundListener: SoundListener? = null
) {
    interface SoundListener {
        fun onRocketLaunched(pan: Float)
        fun onExplosion(type: FireworkType, intensity: Float, pan: Float)
        fun onCrackle(pan: Float, intensity: Float)
    }

    class Rocket(
        var x: Float,
        var y: Float,
        var z: Float,
        var vx: Float,
        var vy: Float,
        var vz: Float,
        var targetY: Float,
        var life: Float,
        var maxLife: Float,
        val type: FireworkType,
        val primaryColor: FloatArray,
        val secondaryColor: FloatArray,
        val tertiaryColor: FloatArray,
        var trailTimer: Float = 0f,
        var wobblePhase: Float = 0f
    )

    class Particle(
        var active: Boolean = false,
        var x: Float = 0f,
        var y: Float = 0f,
        var z: Float = 0f,
        var prevX: Float = 0f,
        var prevY: Float = 0f,
        var prevZ: Float = 0f,
        var vx: Float = 0f,
        var vy: Float = 0f,
        var vz: Float = 0f,
        var r: Float = 1f,
        var g: Float = 0.85f,
        var b: Float = 0.35f,
        var age: Float = 0f,
        var maxAge: Float = 1.5f,
        var size: Float = 8f,
        var drag: Float = 0.96f,
        var gravity: Float = 0.35f,
        var flicker: Float = 0f,
        var crackleOnDeath: Boolean = false,
        var hasTrail: Boolean = false,
        var isCoreFlash: Boolean = false,
        var isSmoke: Boolean = false,
        var trailCooldown: Float = 0f
    )

    class TrailSegment(
        var active: Boolean = false,
        var x1: Float = 0f,
        var y1: Float = 0f,
        var x2: Float = 0f,
        var y2: Float = 0f,
        var r: Float = 1f,
        var g: Float = 0.85f,
        var b: Float = 0.35f,
        var age: Float = 0f,
        var maxAge: Float = 0.35f
    )

    class ConfettiPiece(
        var active: Boolean = false,
        var x: Float = 0f,
        var y: Float = 0f,
        var vx: Float = 0f,
        var vy: Float = 0f,
        var rot: Float = 0f,
        var rotSpeed: Float = 0f,
        var tiltPhase: Float = 0f,
        var tiltSpeed: Float = 0f,
        var width: Float = 0.015f,
        var height: Float = 0.028f,
        var r: Float = 1f,
        var g: Float = 0.84f,
        var b: Float = 0.25f
    )

    class SkyFlash(
        var x: Float,
        var y: Float,
        var r: Float,
        var g: Float,
        var b: Float,
        var intensity: Float,
        var age: Float = 0f,
        var maxAge: Float = 0.65f
    )

    // Pre-allocated pools to eliminate GC stutters on mobile devices
    private val maxHardParticles = 5400
    private val maxHardTrails = 2400
    private val maxHardSmoke = 200
    private val maxHardConfetti = 440

    val particles = Array(maxHardParticles) { Particle() }
    val trails = Array(maxHardTrails) { TrailSegment() }
    val smokePuffs = Array(maxHardSmoke) { Particle(isSmoke = true) }
    val confetti = Array(maxHardConfetti) { ConfettiPiece() }
    val rockets = mutableListOf<Rocket>()
    val flashes = mutableListOf<SkyFlash>()

    private var particleCursor = 0
    private var trailCursor = 0
    private var smokeCursor = 0
    private var confettiCursor = 0

    @Volatile var quality: GraphicsQuality = GraphicsQuality.HIGH
    @Volatile var theme: FireworksTheme = FireworksTheme.GRAND_RAINBOW
    @Volatile var phase: CelebrationPhase = CelebrationPhase.AMBIENT_COUNTDOWN
    @Volatile var isCelebrationScreen: Boolean = false
    @Volatile var isPaused: Boolean = false

    private var launchTimer = 0.35f
    private var fountainTimer = 0f
    private var finaleTimer = 0f
    private var finaleWaveCount = 0
    private var finaleActive = false
    private var confettiActive = false
    private var elapsedTime = 0f
    private var burstCounter = 0

    var activeParticleCount: Int = 0
        private set
    var activeTrailCount: Int = 0
        private set
    var activeRocketCount: Int = 0
        private set
    var activeConfettiCount: Int = 0
        private set

    init {
        // Seed initial beauty burst immediately so frame 1 is never empty
        launchRocket(x = -0.52f, targetY = 0.48f, type = FireworkType.CHRYSANTHEMUM)
        launchRocket(x = 0.50f, targetY = 0.54f, type = FireworkType.MULTICOLOR)
        explodeDirect(x = 0.0f, y = 0.42f, type = FireworkType.GOLDEN_AERIAL)
    }

    fun triggerGrandFinale() {
        finaleActive = true
        finaleTimer = 0f
        finaleWaveCount = 0
        confettiActive = true
        // Burst immediate opening royal volley
        explodeDirect(-0.55f, 0.56f, FireworkType.GOLDEN_AERIAL)
        explodeDirect(0.55f, 0.56f, FireworkType.GOLDEN_AERIAL)
        explodeDirect(0.0f, 0.62f, FireworkType.FINALE_BROCADE)
        launchRocket(-0.28f, 0.44f, FireworkType.RING_3D)
        launchRocket(0.28f, 0.46f, FireworkType.MULTICOLOR)
        repeat(quality.maxConfetti / 2) {
            spawnConfetti(randomStartY = true)
        }
    }

    fun resetAndReplayShow() {
        clearAll()
        triggerGrandFinale()
    }

    fun clearAll() {
        rockets.clear()
        flashes.clear()
        particles.forEach { it.active = false }
        trails.forEach { it.active = false }
        smokePuffs.forEach { it.active = false }
        confetti.forEach { it.active = false }
        activeParticleCount = 0
        activeTrailCount = 0
        activeRocketCount = 0
        activeConfettiCount = 0
    }

    /** User tap interaction — launches a firework straight toward tapped NDC point. */
    fun launchInteractiveBurst(ndcX: Float, ndcY: Float) {
        val clampedX = ndcX.coerceIn(-0.88f, 0.88f)
        val clampedY = ndcY.coerceIn(0.05f, 0.82f)
        val types = listOf(
            FireworkType.GOLDEN_AERIAL,
            FireworkType.CHRYSANTHEMUM,
            FireworkType.PEONY,
            FireworkType.WILLOW,
            FireworkType.RING_3D,
            FireworkType.CRACKLING,
            FireworkType.MULTICOLOR
        )
        val type = types[random.nextInt(types.size)]
        launchRocket(x = clampedX + random.nextFloat() * 0.08f - 0.04f, targetY = clampedY, type = type)
    }

    fun triggerThemeShowcaseBurst() {
        explodeDirect(-0.42f, 0.48f, FireworkType.CHRYSANTHEMUM)
        explodeDirect(0.42f, 0.50f, FireworkType.RING_3D)
        launchRocket(0.0f, 0.62f, FireworkType.MULTICOLOR)
    }

    private fun pickColor(): FloatArray {
        val palette = theme.paletteRgb
        return palette[random.nextInt(palette.size)]
    }

    private fun nextParticle(): Particle {
        val limit = quality.maxParticles.coerceAtMost(maxHardParticles)
        for (i in 0 until limit) {
            val idx = (particleCursor + i) % limit
            if (!particles[idx].active) {
                particleCursor = (idx + 1) % limit
                return particles[idx]
            }
        }
        val idx = particleCursor % limit
        particleCursor = (idx + 1) % limit
        return particles[idx]
    }

    private fun nextTrail(): TrailSegment {
        val limit = quality.maxTrails.coerceAtMost(maxHardTrails)
        val idx = trailCursor % limit
        trailCursor = (idx + 1) % limit
        return trails[idx]
    }

    private fun nextSmoke(): Particle? {
        val limit = quality.maxSmoke.coerceAtMost(maxHardSmoke)
        if (limit <= 0) return null
        val idx = smokeCursor % limit
        smokeCursor = (idx + 1) % limit
        return smokePuffs[idx]
    }

    private fun nextConfetti(): ConfettiPiece {
        val limit = quality.maxConfetti.coerceAtMost(maxHardConfetti)
        val idx = confettiCursor % limit
        confettiCursor = (idx + 1) % limit
        return confetti[idx]
    }

    fun launchRocket(
        x: Float = random.nextFloat() * 1.44f - 0.72f,
        targetY: Float = 0.22f + random.nextFloat() * 0.54f,
        type: FireworkType = randomAerialType()
    ) {
        val startY = -0.62f
        val distance = (targetY - startY).coerceAtLeast(0.35f)
        val vy = 0.88f + sqrt(distance) * 0.58f + random.nextFloat() * 0.14f
        val vx = (random.nextFloat() - 0.5f) * 0.18f
        val maxLife = (distance / (vy * 0.80f)).coerceIn(0.65f, 1.45f)
        val c1 = pickColor()
        val c2 = pickColor()
        val c3 = pickColor()
        rockets.add(
            Rocket(
                x = x,
                y = startY,
                z = (random.nextFloat() - 0.5f) * 0.45f,
                vx = vx,
                vy = vy,
                vz = (random.nextFloat() - 0.5f) * 0.08f,
                targetY = targetY,
                life = 0f,
                maxLife = maxLife,
                type = type,
                primaryColor = c1,
                secondaryColor = c2,
                tertiaryColor = c3,
                wobblePhase = random.nextFloat() * (PI.toFloat() * 2f)
            )
        )
        soundListener?.onRocketLaunched(x.coerceIn(-1f, 1f))
    }

    private fun randomAerialType(): FireworkType {
        val roll = random.nextInt(100)
        return when {
            roll < 18 -> FireworkType.GOLDEN_AERIAL
            roll < 36 -> FireworkType.CHRYSANTHEMUM
            roll < 52 -> FireworkType.PEONY
            roll < 66 -> FireworkType.WILLOW
            roll < 78 -> FireworkType.RING_3D
            roll < 90 -> FireworkType.MULTICOLOR
            else -> FireworkType.CRACKLING
        }
    }

    fun step(rawDt: Float) {
        if (isPaused) return
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        elapsedTime += dt

        // Determine automatic timeline intensity
        val inHighIntensity = isCelebrationScreen ||
            phase == CelebrationPhase.FINAL_MINUTE ||
            phase == CelebrationPhase.FINAL_TEN ||
            phase == CelebrationPhase.MIDNIGHT_FINALE

        val baseInterval = when {
            finaleActive -> 0.24f
            phase == CelebrationPhase.MIDNIGHT_FINALE -> 0.28f
            phase == CelebrationPhase.FINAL_TEN -> 0.30f
            phase == CelebrationPhase.FINAL_MINUTE -> 0.50f
            isCelebrationScreen -> 0.48f
            phase == CelebrationPhase.CELEBRATION_CONTINUES -> 0.62f
            phase == CelebrationPhase.EXCITEMENT_BUILDUP -> 0.85f
            else -> 1.38f
        } / quality.spawnMultiplier

        launchTimer -= dt
        if (launchTimer <= 0f) {
            launchTimer = baseInterval * (0.65f + random.nextFloat() * 0.72f)
            val maxRockets = when {
                finaleActive || phase == CelebrationPhase.MIDNIGHT_FINALE -> 10
                isCelebrationScreen || phase == CelebrationPhase.FINAL_TEN -> 7
                else -> 5
            }
            if (rockets.size < maxRockets) {
                launchRocket()
                if (inHighIntensity && random.nextFloat() < 0.48f && rockets.size < maxRockets) {
                    launchRocket()
                }
            }
        }

        // Choreographed Grand Finale waves (14 seconds per grand wave)
        if (finaleActive) {
            finaleTimer += dt
            if (finaleTimer > 1.35f && finaleWaveCount < 9) {
                finaleTimer = 0f
                finaleWaveCount++
                when (finaleWaveCount % 4) {
                    1 -> {
                        launchRocket(-0.66f, 0.52f, FireworkType.CHRYSANTHEMUM)
                        launchRocket(-0.22f, 0.62f, FireworkType.RING_3D)
                        launchRocket(0.22f, 0.62f, FireworkType.RING_3D)
                        launchRocket(0.66f, 0.52f, FireworkType.CHRYSANTHEMUM)
                    }
                    2 -> {
                        explodeDirect(-0.48f, 0.45f, FireworkType.CRACKLING)
                        explodeDirect(0.48f, 0.45f, FireworkType.CRACKLING)
                        launchRocket(0.0f, 0.68f, FireworkType.FINALE_BROCADE)
                    }
                    3 -> {
                        launchRocket(-0.55f, 0.40f, FireworkType.WILLOW)
                        launchRocket(0.0f, 0.52f, FireworkType.MULTICOLOR)
                        launchRocket(0.55f, 0.40f, FireworkType.WILLOW)
                    }
                    0 -> {
                        explodeDirect(-0.35f, 0.58f, FireworkType.GOLDEN_AERIAL)
                        explodeDirect(0.35f, 0.58f, FireworkType.GOLDEN_AERIAL)
                        explodeDirect(0.0f, 0.42f, FireworkType.FINALE_BROCADE)
                    }
                }
            }
            if (finaleWaveCount >= 9 && finaleTimer > 3.5f) {
                finaleActive = false
            }
        }

        // Golden ground fountains during Celebration screen, Final Ten, or Midnight Finale
        val showFountains = isCelebrationScreen ||
            phase == CelebrationPhase.MIDNIGHT_FINALE ||
            phase == CelebrationPhase.CELEBRATION_CONTINUES ||
            phase == CelebrationPhase.FINAL_TEN ||
            finaleActive
        if (showFountains) {
            fountainTimer -= dt
            if (fountainTimer <= 0f) {
                fountainTimer = 0.042f / quality.spawnMultiplier
                spawnGoldenFountain(-0.58f, -0.58f, angleTilt = 0.14f)
                spawnGoldenFountain(-0.26f, -0.58f, angleTilt = 0.06f)
                spawnGoldenFountain(0.26f, -0.58f, angleTilt = -0.06f)
                spawnGoldenFountain(0.58f, -0.58f, angleTilt = -0.14f)
            }
        }

        // Confetti shower during celebration or finale
        confettiActive = isCelebrationScreen ||
            phase == CelebrationPhase.MIDNIGHT_FINALE ||
            phase == CelebrationPhase.CELEBRATION_CONTINUES ||
            finaleActive
        if (confettiActive && activeConfettiCount < quality.maxConfetti) {
            val spawnRate = if (finaleActive || phase == CelebrationPhase.MIDNIGHT_FINALE) 4 else 2
            repeat(spawnRate) {
                if (random.nextFloat() < 0.55f) spawnConfetti(randomStartY = false)
            }
        }

        updateRockets(dt)
        updateParticles(dt)
        updateSmoke(dt)
        updateTrails(dt)
        updateConfetti(dt)
        updateFlashes(dt)
    }

    private fun updateRockets(dt: Float) {
        val iter = rockets.iterator()
        while (iter.hasNext()) {
            val r = iter.next()
            val prevX = r.x
            val prevY = r.y
            r.life += dt
            val wobble = sin(r.life * 16f + r.wobblePhase) * 0.10f
            r.vy -= 0.42f * dt // gentle gravity slowdown near apex
            r.x += (r.vx + wobble) * dt
            r.y += r.vy * dt
            r.z += r.vz * dt

            // Glowing comet tail segment
            val seg = nextTrail()
            seg.active = true
            seg.x1 = prevX
            seg.y1 = prevY
            seg.x2 = r.x
            seg.y2 = r.y
            seg.r = 1.0f
            seg.g = 0.88f
            seg.b = 0.52f
            seg.age = 0f
            seg.maxAge = 0.24f

            // Flickering spark trail from nozzle
            r.trailTimer -= dt
            if (r.trailTimer <= 0f) {
                r.trailTimer = 0.016f
                val sp = nextParticle()
                sp.active = true
                sp.isSmoke = false
                sp.isCoreFlash = false
                sp.hasTrail = false
                sp.crackleOnDeath = false
                sp.x = r.x
                sp.y = r.y
                sp.z = r.z
                sp.prevX = r.x
                sp.prevY = r.y
                sp.prevZ = r.z
                sp.vx = (random.nextFloat() - 0.5f) * 0.08f
                sp.vy = -0.18f - random.nextFloat() * 0.14f
                sp.vz = (random.nextFloat() - 0.5f) * 0.04f
                sp.r = 1.0f
                sp.g = 0.82f + random.nextFloat() * 0.15f
                sp.b = 0.35f + random.nextFloat() * 0.25f
                sp.age = 0f
                sp.maxAge = 0.25f + random.nextFloat() * 0.22f
                sp.size = 5.5f + random.nextFloat() * 3.5f
                sp.drag = 0.94f
                sp.gravity = 0.18f
                sp.flicker = random.nextFloat() * 10f
            }

            if (r.y >= r.targetY || r.life >= r.maxLife || r.vy <= 0.12f) {
                explode(r)
                iter.remove()
            }
        }
        activeRocketCount = rockets.size
    }

    fun explodeDirect(x: Float, y: Float, type: FireworkType) {
        val dummy = Rocket(
            x = x,
            y = y,
            z = (random.nextFloat() - 0.5f) * 0.3f,
            vx = 0f,
            vy = 0f,
            vz = 0f,
            targetY = y,
            life = 0f,
            maxLife = 1f,
            type = type,
            primaryColor = pickColor(),
            secondaryColor = pickColor(),
            tertiaryColor = pickColor()
        )
        explode(dummy)
    }

    private fun explode(r: Rocket) {
        burstCounter++
        val qScale = quality.spawnMultiplier
        val gold = floatArrayOf(1.0f, 0.84f, 0.32f)
        val warmWhite = floatArrayOf(1.0f, 0.96f, 0.84f)

        // Bright atmospheric flash illumination for sky & water reflection
        flashes.add(
            SkyFlash(
                x = r.x,
                y = r.y,
                r = if (r.type == FireworkType.GOLDEN_AERIAL || r.type == FireworkType.WILLOW) gold[0] else r.primaryColor[0],
                g = if (r.type == FireworkType.GOLDEN_AERIAL || r.type == FireworkType.WILLOW) gold[1] else r.primaryColor[1],
                b = if (r.type == FireworkType.GOLDEN_AERIAL || r.type == FireworkType.WILLOW) gold[2] else r.primaryColor[2],
                intensity = if (r.type == FireworkType.FINALE_BROCADE) 0.42f else 0.26f,
                maxAge = if (r.type == FireworkType.FINALE_BROCADE) 0.95f else 0.65f
            )
        )

        // Central hot bloom flash core
        spawnSpark(
            x = r.x, y = r.y, z = r.z,
            vx = 0f, vy = 0f, vz = 0f,
            color = warmWhite,
            maxAge = 0.22f,
            size = 48f * quality.glowScale,
            drag = 1.0f,
            gravity = 0f,
            isCoreFlash = true
        )

        // Soft drifting smoke puffs (Medium & High quality)
        if (quality.maxSmoke > 0) {
            repeat(if (r.type == FireworkType.FINALE_BROCADE) 8 else 5) {
                nextSmoke()?.let { s ->
                    s.active = true
                    s.x = r.x + (random.nextFloat() - 0.5f) * 0.14f
                    s.y = r.y + (random.nextFloat() - 0.5f) * 0.12f
                    s.z = r.z
                    s.vx = (random.nextFloat() - 0.5f) * 0.08f
                    s.vy = 0.02f + random.nextFloat() * 0.04f
                    s.r = 0.45f + r.primaryColor[0] * 0.35f
                    s.g = 0.42f + r.primaryColor[1] * 0.30f
                    s.b = 0.48f + r.primaryColor[2] * 0.28f
                    s.age = 0f
                    s.maxAge = 2.6f + random.nextFloat() * 1.4f
                    s.size = 54f + random.nextFloat() * 38f
                }
            }
        }

        val intensity = if (r.type == FireworkType.FINALE_BROCADE) 1.05f else 0.72f + random.nextFloat() * 0.28f
        soundListener?.onExplosion(r.type, intensity, r.x.coerceIn(-1f, 1f))

        when (r.type) {
            FireworkType.GOLDEN_AERIAL -> {
                val count = (125 * qScale).toInt().coerceAtLeast(50)
                spawnSphereBurst(
                    r.x, r.y, r.z, count,
                    speedMin = 0.18f, speedMax = 0.56f,
                    color1 = gold, color2 = warmWhite,
                    lifeMin = 1.25f, lifeMax = 2.15f,
                    size = 9.5f, drag = 0.962f, gravity = 0.28f,
                    withTrail = true, crackleChance = 0.12f
                )
            }
            FireworkType.CHRYSANTHEMUM -> {
                val count = (155 * qScale).toInt().coerceAtLeast(65)
                spawnSphereBurst(
                    r.x, r.y, r.z, count,
                    speedMin = 0.34f, speedMax = 0.62f,
                    color1 = r.primaryColor, color2 = warmWhite,
                    lifeMin = 1.3f, lifeMax = 1.95f,
                    size = 8.5f, drag = 0.968f, gravity = 0.24f,
                    withTrail = true, crackleChance = 0.04f
                )
                // Inner bright core ring
                spawnSphereBurst(
                    r.x, r.y, r.z, (count * 0.35f).toInt(),
                    speedMin = 0.15f, speedMax = 0.26f,
                    color1 = r.secondaryColor, color2 = gold,
                    lifeMin = 0.9f, lifeMax = 1.3f,
                    size = 7.5f, drag = 0.955f, gravity = 0.20f,
                    withTrail = false, crackleChance = 0f
                )
            }
            FireworkType.PEONY -> {
                val count = (115 * qScale).toInt().coerceAtLeast(45)
                spawnSphereBurst(
                    r.x, r.y, r.z, count,
                    speedMin = 0.22f, speedMax = 0.54f,
                    color1 = r.primaryColor, color2 = r.secondaryColor,
                    lifeMin = 0.95f, lifeMax = 1.65f,
                    size = 11.5f, drag = 0.958f, gravity = 0.26f,
                    withTrail = false, crackleChance = 0f
                )
            }
            FireworkType.WILLOW -> {
                val count = (130 * qScale).toInt().coerceAtLeast(50)
                val willowColor = if (random.nextBoolean()) gold else floatArrayOf(0.95f, 0.92f, 0.80f)
                spawnSphereBurst(
                    r.x, r.y, r.z, count,
                    speedMin = 0.16f, speedMax = 0.48f,
                    color1 = willowColor, color2 = floatArrayOf(1.0f, 0.68f, 0.22f),
                    lifeMin = 2.0f, lifeMax = 3.1f,
                    size = 7.8f, drag = 0.946f, gravity = 0.42f,
                    withTrail = true, crackleChance = 0.06f
                )
            }
            FireworkType.RING_3D -> {
                val count = (96 * qScale).toInt().coerceAtLeast(42)
                val tiltX = (random.nextFloat() - 0.5f) * 1.1f
                val tiltY = (random.nextFloat() - 0.5f) * 0.9f
                val speed = 0.46f + random.nextFloat() * 0.14f
                for (i in 0 until count) {
                    val theta = (i.toFloat() / count) * (2f * PI.toFloat())
                    val lx = cos(theta) * speed
                    val ly = sin(theta) * speed
                    val lz = 0f
                    // Rotate ring in 3D space
                    val rx = lx * cos(tiltY) + lz * sin(tiltY)
                    val rz1 = -lx * sin(tiltY) + lz * cos(tiltY)
                    val ry = ly * cos(tiltX) - rz1 * sin(tiltX)
                    val rz = ly * sin(tiltX) + rz1 * cos(tiltX)
                    val depthScale = 1f + rz * 0.35f
                    spawnSpark(
                        r.x, r.y, r.z,
                        rx * depthScale, ry * depthScale, rz,
                        if (i % 4 == 0) gold else r.primaryColor,
                        maxAge = 1.45f + random.nextFloat() * 0.4f,
                        size = (10.5f + rz * 4.5f).coerceIn(5.5f, 15f),
                        drag = 0.962f,
                        gravity = 0.16f,
                        withTrail = true
                    )
                }
                // Central core dot cluster
                spawnSphereBurst(
                    r.x, r.y, r.z, (24 * qScale).toInt().coerceAtLeast(10),
                    speedMin = 0.05f, speedMax = 0.16f,
                    color1 = warmWhite, color2 = gold,
                    lifeMin = 0.95f, lifeMax = 1.25f,
                    size = 9f, drag = 0.95f, gravity = 0.18f,
                    withTrail = false, crackleChance = 0f
                )
            }
            FireworkType.CRACKLING -> {
                val count = (95 * qScale).toInt().coerceAtLeast(40)
                spawnSphereBurst(
                    r.x, r.y, r.z, count,
                    speedMin = 0.22f, speedMax = 0.56f,
                    color1 = r.primaryColor, color2 = warmWhite,
                    lifeMin = 0.72f, lifeMax = 1.15f,
                    size = 9.2f, drag = 0.956f, gravity = 0.28f,
                    withTrail = true, crackleChance = 0.52f
                )
            }
            FireworkType.MULTICOLOR -> {
                val outer = (105 * qScale).toInt().coerceAtLeast(42)
                val mid = (65 * qScale).toInt().coerceAtLeast(24)
                val inner = (38 * qScale).toInt().coerceAtLeast(16)
                spawnSphereBurst(
                    r.x, r.y, r.z, outer,
                    speedMin = 0.42f, speedMax = 0.58f,
                    color1 = r.primaryColor, color2 = r.primaryColor,
                    lifeMin = 1.25f, lifeMax = 1.75f,
                    size = 9.5f, drag = 0.964f, gravity = 0.24f,
                    withTrail = true, crackleChance = 0.05f
                )
                spawnSphereBurst(
                    r.x, r.y, r.z, mid,
                    speedMin = 0.26f, speedMax = 0.36f,
                    color1 = r.secondaryColor, color2 = r.secondaryColor,
                    lifeMin = 1.05f, lifeMax = 1.45f,
                    size = 8.8f, drag = 0.96f, gravity = 0.22f,
                    withTrail = false, crackleChance = 0.08f
                )
                spawnSphereBurst(
                    r.x, r.y, r.z, inner,
                    speedMin = 0.10f, speedMax = 0.19f,
                    color1 = r.tertiaryColor, color2 = gold,
                    lifeMin = 0.85f, lifeMax = 1.20f,
                    size = 8.2f, drag = 0.955f, gravity = 0.18f,
                    withTrail = false, crackleChance = 0f
                )
            }
            FireworkType.FINALE_BROCADE -> {
                val count = (210 * qScale).toInt().coerceAtLeast(90)
                spawnSphereBurst(
                    r.x, r.y, r.z, count,
                    speedMin = 0.20f, speedMax = 0.72f,
                    color1 = gold, color2 = r.primaryColor,
                    lifeMin = 1.65f, lifeMax = 2.75f,
                    size = 10.2f, drag = 0.956f, gravity = 0.34f,
                    withTrail = true, crackleChance = 0.26f
                )
            }
            FireworkType.FOUNTAIN -> spawnGoldenFountain(r.x, r.y, 0f)
        }
    }

    private fun spawnSphereBurst(
        x: Float, y: Float, z: Float,
        count: Int,
        speedMin: Float, speedMax: Float,
        color1: FloatArray, color2: FloatArray,
        lifeMin: Float, lifeMax: Float,
        size: Float, drag: Float, gravity: Float,
        withTrail: Boolean, crackleChance: Float
    ) {
        val goldenAngle = PI.toFloat() * (3f - sqrt(5f))
        for (i in 0 until count) {
            // Fibonacci sphere distribution for ultra-realistic spherical 3D symmetry
            val t = if (count > 1) 1f - (i.toFloat() / (count - 1)) * 2f else 0f
            val radiusAtY = sqrt((1f - t * t).coerceAtLeast(0f))
            val theta = goldenAngle * i + random.nextFloat() * 0.22f
            val dx = cos(theta) * radiusAtY
            val dy = t
            val dz = sin(theta) * radiusAtY

            val speed = speedMin + random.nextFloat() * (speedMax - speedMin)
            val depthBoost = 1f + dz * 0.22f
            val c = if (i % 3 == 0) color2 else color1
            spawnSpark(
                x = x, y = y, z = z,
                vx = dx * speed * depthBoost,
                vy = dy * speed * depthBoost,
                vz = dz * speed,
                color = c,
                maxAge = lifeMin + random.nextFloat() * (lifeMax - lifeMin),
                size = (size + dz * 2.8f + (random.nextFloat() - 0.5f) * 2.2f).coerceIn(4f, 16f),
                drag = drag,
                gravity = gravity,
                withTrail = withTrail && (quality != GraphicsQuality.LOW || i % 2 == 0),
                crackleOnDeath = random.nextFloat() < crackleChance
            )
        }
    }

    private fun spawnGoldenFountain(baseX: Float, baseY: Float, angleTilt: Float) {
        val gold = floatArrayOf(1.0f, 0.85f, 0.34f)
        val amber = floatArrayOf(1.0f, 0.62f, 0.16f)
        val sparkWhite = floatArrayOf(1.0f, 0.96f, 0.82f)
        val count = if (quality == GraphicsQuality.LOW) 1 else 2
        repeat(count) {
            val angle = (PI.toFloat() * 0.5f) + angleTilt + (random.nextFloat() - 0.5f) * 0.26f
            val speed = 0.72f + random.nextFloat() * 0.55f
            val c = when (random.nextInt(4)) {
                0 -> sparkWhite
                1 -> amber
                else -> gold
            }
            spawnSpark(
                x = baseX + (random.nextFloat() - 0.5f) * 0.025f,
                y = baseY,
                z = 0f,
                vx = cos(angle) * speed * 0.55f,
                vy = sin(angle) * speed,
                vz = (random.nextFloat() - 0.5f) * 0.1f,
                color = c,
                maxAge = 0.72f + random.nextFloat() * 0.58f,
                size = 6.2f + random.nextFloat() * 3.8f,
                drag = 0.975f,
                gravity = 0.88f,
                withTrail = quality == GraphicsQuality.HIGH
            )
        }
    }

    private fun spawnConfetti(randomStartY: Boolean) {
        val palette = listOf(
            floatArrayOf(1.0f, 0.84f, 0.26f),
            floatArrayOf(1.0f, 0.24f, 0.36f),
            floatArrayOf(0.28f, 0.82f, 1.0f),
            floatArrayOf(0.95f, 0.95f, 0.98f),
            floatArrayOf(0.76f, 0.38f, 1.0f),
            floatArrayOf(1.0f, 0.56f, 0.18f)
        )
        val c = palette[random.nextInt(palette.size)]
        val p = nextConfetti()
        p.active = true
        p.x = random.nextFloat() * 2.1f - 1.05f
        p.y = if (randomStartY) random.nextFloat() * 1.9f - 0.8f else 1.08f + random.nextFloat() * 0.25f
        p.vx = (random.nextFloat() - 0.5f) * 0.18f
        p.vy = -(0.16f + random.nextFloat() * 0.24f)
        p.rot = random.nextFloat() * (PI.toFloat() * 2f)
        p.rotSpeed = (random.nextFloat() - 0.5f) * 6.5f
        p.tiltPhase = random.nextFloat() * (PI.toFloat() * 2f)
        p.tiltSpeed = 3.2f + random.nextFloat() * 5.0f
        p.width = 0.011f + random.nextFloat() * 0.008f
        p.height = 0.022f + random.nextFloat() * 0.014f
        p.r = c[0]
        p.g = c[1]
        p.b = c[2]
    }

    private fun spawnSpark(
        x: Float, y: Float, z: Float,
        vx: Float, vy: Float, vz: Float,
        color: FloatArray,
        maxAge: Float,
        size: Float,
        drag: Float,
        gravity: Float,
        isCoreFlash: Boolean = false,
        withTrail: Boolean = false,
        crackleOnDeath: Boolean = false
    ) {
        val p = nextParticle()
        p.active = true
        p.isSmoke = false
        p.isCoreFlash = isCoreFlash
        p.x = x
        p.y = y
        p.z = z
        p.prevX = x
        p.prevY = y
        p.prevZ = z
        p.vx = vx
        p.vy = vy
        p.vz = vz
        p.r = color[0]
        p.g = color[1]
        p.b = color[2]
        p.age = 0f
        p.maxAge = maxAge
        p.size = size * quality.glowScale
        p.drag = drag
        p.gravity = gravity
        p.flicker = random.nextFloat() * 14f
        p.hasTrail = withTrail
        p.crackleOnDeath = crackleOnDeath
        p.trailCooldown = 0.015f
    }

    private fun updateParticles(dt: Float) {
        val limit = quality.maxParticles.coerceAtMost(maxHardParticles)
        var count = 0
        var crackleTriggeredThisFrame = false
        for (i in 0 until maxHardParticles) {
            val p = particles[i]
            if (!p.active) continue
            if (i >= limit) {
                p.active = false
                continue
            }
            p.age += dt
            if (p.age >= p.maxAge) {
                p.active = false
                if (p.crackleOnDeath) {
                    spawnCrackleMiniBurst(p.x, p.y, p.z)
                    if (!crackleTriggeredThisFrame) {
                        crackleTriggeredThisFrame = true
                        soundListener?.onCrackle(p.x.coerceIn(-1f, 1f), 0.35f)
                    }
                }
                continue
            }
            p.prevX = p.x
            p.prevY = p.y
            p.prevZ = p.z

            val frameDrag = p.drag.pow(dt * 60f)
            p.vx *= frameDrag
            p.vy = p.vy * frameDrag - p.gravity * dt
            p.vz *= frameDrag
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.z += p.vz * dt

            if (p.hasTrail && !p.isCoreFlash) {
                p.trailCooldown -= dt
                if (p.trailCooldown <= 0f) {
                    p.trailCooldown = if (quality == GraphicsQuality.HIGH) 0.022f else 0.036f
                    val lifeFrac = (1f - p.age / p.maxAge).coerceIn(0f, 1f)
                    if (lifeFrac > 0.14f) {
                        val seg = nextTrail()
                        seg.active = true
                        seg.x1 = p.prevX
                        seg.y1 = p.prevY
                        seg.x2 = p.x
                        seg.y2 = p.y
                        seg.r = p.r * 0.96f
                        seg.g = p.g * 0.90f
                        seg.b = p.b * 0.85f
                        seg.age = 0f
                        seg.maxAge = 0.28f * lifeFrac + 0.10f
                    }
                }
            }
            count++
        }
        activeParticleCount = count
    }

    private fun spawnCrackleMiniBurst(x: Float, y: Float, z: Float) {
        val sparks = if (quality == GraphicsQuality.LOW) 3 else 5
        val crackleWhite = floatArrayOf(1.0f, 0.95f, 0.78f)
        repeat(sparks) {
            val ang = random.nextFloat() * 2f * PI.toFloat()
            val spd = 0.06f + random.nextFloat() * 0.14f
            spawnSpark(
                x, y, z,
                cos(ang) * spd, sin(ang) * spd, (random.nextFloat() - 0.5f) * 0.08f,
                crackleWhite,
                maxAge = 0.16f + random.nextFloat() * 0.16f,
                size = 6.5f,
                drag = 0.92f,
                gravity = 0.18f
            )
        }
    }

    private fun updateSmoke(dt: Float) {
        val limit = quality.maxSmoke.coerceAtMost(maxHardSmoke)
        for (i in 0 until maxHardSmoke) {
            val s = smokePuffs[i]
            if (!s.active) continue
            if (i >= limit) {
                s.active = false
                continue
            }
            s.age += dt
            if (s.age >= s.maxAge) {
                s.active = false
                continue
            }
            s.x += (s.vx + 0.018f) * dt // gentle breeze
            s.y += s.vy * dt
            s.size += dt * 16f
        }
    }

    private fun updateTrails(dt: Float) {
        val limit = quality.maxTrails.coerceAtMost(maxHardTrails)
        var count = 0
        for (i in 0 until maxHardTrails) {
            val t = trails[i]
            if (!t.active) continue
            if (i >= limit) {
                t.active = false
                continue
            }
            t.age += dt
            if (t.age >= t.maxAge) {
                t.active = false
                continue
            }
            count++
        }
        activeTrailCount = count
    }

    private fun updateConfetti(dt: Float) {
        var count = 0
        for (i in 0 until maxHardConfetti) {
            val c = confetti[i]
            if (!c.active) continue
            c.x += (c.vx + sin(elapsedTime * 2.2f + c.tiltPhase) * 0.08f) * dt
            c.y += c.vy * dt
            c.rot += c.rotSpeed * dt
            c.tiltPhase += c.tiltSpeed * dt
            if (c.y < -1.12f) {
                c.active = false
                continue
            }
            count++
        }
        activeConfettiCount = count
    }

    private fun updateFlashes(dt: Float) {
        val iter = flashes.iterator()
        while (iter.hasNext()) {
            val f = iter.next()
            f.age += dt
            if (f.age >= f.maxAge) iter.remove()
        }
    }

    /** Returns normalized atmospheric glow contribution from active explosions. */
    fun computeSkyAmbientBoost(): Float {
        var boost = 0f
        for (f in flashes) {
            val life = (1f - f.age / f.maxAge).coerceIn(0f, 1f)
            boost += f.intensity * exp(-f.age * 4.5f) * life
        }
        return boost.coerceIn(0f, 0.45f)
    }

    fun getElapsedTime(): Float = elapsedTime
}
