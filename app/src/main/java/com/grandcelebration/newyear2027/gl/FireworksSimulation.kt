package com.grandcelebration.newyear2027.gl

import com.grandcelebration.newyear2027.model.CelebrationPhase
import com.grandcelebration.newyear2027.model.FireworkType
import com.grandcelebration.newyear2027.model.FireworksTheme
import com.grandcelebration.newyear2027.model.GraphicsQuality
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Pure Kotlin real-time 3D particle physics engine with true (x, y, z) coordinates:
 * - All classic fireworks: Golden Aerial, Chrysanthemum, Peony, Willow, Crackling, Multicolor, Fountains, Finale Brocade
 * - True 3D geometric fireworks: Dual Tilted Saturn Ring, 3D Parametric Heart, 3D Double-Helix Spiral, 3D Golden Star
 * - 3D Floating Sky Lanterns for the emotional 2026 Farewell Tribute & user wish releases
 * - 3D Orbiting Golden Crown Halo ring for the Celebration screen
 * - 3D Tumbling Volumetric Confetti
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
        var z1: Float = 0f,
        var x2: Float = 0f,
        var y2: Float = 0f,
        var z2: Float = 0f,
        var r: Float = 1f,
        var g: Float = 0.85f,
        var b: Float = 0.35f,
        var age: Float = 0f,
        var maxAge: Float = 0.35f
    )

    class SkyLantern(
        var active: Boolean = false,
        var x: Float = 0f,
        var y: Float = 0f,
        var z: Float = 0f,
        var vx: Float = 0f,
        var vy: Float = 0.14f,
        var swayPhase: Float = 0f,
        var swaySpeed: Float = 1.2f,
        var flickerPhase: Float = 0f,
        var scale: Float = 1f,
        var age: Float = 0f,
        var maxAge: Float = 16f,
        var isUserWish: Boolean = false,
        var emberTimer: Float = 0f
    )

    class ConfettiPiece(
        var active: Boolean = false,
        var x: Float = 0f,
        var y: Float = 0f,
        var z: Float = 0f,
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

    // Pre-allocated pools for GC-free 40–60 FPS smoothness
    private val maxHardParticles = 5400
    private val maxHardTrails = 2400
    private val maxHardSmoke = 200
    private val maxHardConfetti = 440
    private val maxHardLanterns = 40

    val particles = Array(maxHardParticles) { Particle() }
    val trails = Array(maxHardTrails) { TrailSegment() }
    val smokePuffs = Array(maxHardSmoke) { Particle(isSmoke = true) }
    val confetti = Array(maxHardConfetti) { ConfettiPiece() }
    val lanterns = Array(maxHardLanterns) { SkyLantern() }
    val rockets = mutableListOf<Rocket>()
    val flashes = mutableListOf<SkyFlash>()

    private var particleCursor = 0
    private var trailCursor = 0
    private var smokeCursor = 0
    private var confettiCursor = 0
    private var lanternCursor = 0

    @Volatile var quality: GraphicsQuality = GraphicsQuality.HIGH
    @Volatile var theme: FireworksTheme = FireworksTheme.GRAND_RAINBOW
    @Volatile var phase: CelebrationPhase = CelebrationPhase.AMBIENT_COUNTDOWN
    @Volatile var isCelebrationScreen: Boolean = false
    @Volatile var isFarewellScreen: Boolean = false
    @Volatile var enable3dCameraMotion: Boolean = true
    @Volatile var isPaused: Boolean = false

    private var launchTimer = 0.35f
    private var lanternSpawnTimer = 0.9f
    private var fountainTimer = 0f
    private var finaleTimer = 0f
    private var finaleWaveCount = 0
    private var finaleActive = false
    private var confettiActive = false
    private var elapsedTime = 0f

    var activeParticleCount: Int = 0
        private set
    var activeTrailCount: Int = 0
        private set
    var activeRocketCount: Int = 0
        private set
    var activeConfettiCount: Int = 0
        private set
    var activeLanternCount: Int = 0
        private set

    init {
        launchRocket(x = -0.52f, targetY = 0.48f, type = FireworkType.CHRYSANTHEMUM)
        launchRocket(x = 0.50f, targetY = 0.54f, type = FireworkType.RING_3D)
        explodeDirect(x = 0.0f, y = 0.42f, type = FireworkType.GOLDEN_AERIAL)
        // Seed 5 gentle sky lanterns immediately for warm 3D atmospheric depth
        repeat(5) {
            spawnSkyLantern(
                startX = random.nextFloat() * 1.4f - 0.7f,
                startY = -0.45f + random.nextFloat() * 0.9f,
                startZ = -0.9f + random.nextFloat() * 0.9f,
                isUserWish = false
            )
        }
    }

    fun triggerGrandFinale() {
        finaleActive = true
        finaleTimer = 0f
        finaleWaveCount = 0
        confettiActive = true
        explodeDirect(-0.55f, 0.56f, FireworkType.STAR_3D)
        explodeDirect(0.55f, 0.56f, FireworkType.STAR_3D)
        explodeDirect(0.0f, 0.62f, FireworkType.FINALE_BROCADE)
        launchRocket(-0.28f, 0.46f, FireworkType.HEART_3D)
        launchRocket(0.28f, 0.46f, FireworkType.RING_3D)
        repeat(quality.maxConfetti / 2) {
            spawnConfetti(randomStartY = true)
        }
        repeat(6) {
            spawnSkyLantern(
                startX = random.nextFloat() * 1.6f - 0.8f,
                startY = -0.60f,
                startZ = -0.55f + random.nextFloat() * 0.75f,
                isUserWish = false
            )
        }
    }

    fun releaseUserMemoryLantern() {
        spawnSkyLantern(
            startX = (random.nextFloat() - 0.5f) * 0.35f,
            startY = -0.55f,
            startZ = 0.25f + random.nextFloat() * 0.20f,
            isUserWish = true
        )
        // Soft golden heart or halo burst celebrating the released 2026 memory
        explodeDirect(
            x = (random.nextFloat() - 0.5f) * 0.25f,
            y = 0.42f + random.nextFloat() * 0.14f,
            type = FireworkType.HEART_3D
        )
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
        lanterns.forEach { it.active = false }
        activeParticleCount = 0
        activeTrailCount = 0
        activeRocketCount = 0
        activeConfettiCount = 0
        activeLanternCount = 0
    }

    fun launchInteractiveBurst(ndcX: Float, ndcY: Float) {
        val clampedX = ndcX.coerceIn(-0.88f, 0.88f)
        val clampedY = ndcY.coerceIn(0.05f, 0.82f)
        val types = listOf(
            FireworkType.GOLDEN_AERIAL,
            FireworkType.CHRYSANTHEMUM,
            FireworkType.HEART_3D,
            FireworkType.SPIRAL_HELIX,
            FireworkType.STAR_3D,
            FireworkType.RING_3D,
            FireworkType.MULTICOLOR,
            FireworkType.WILLOW
        )
        val type = types[random.nextInt(types.size)]
        launchRocket(x = clampedX + random.nextFloat() * 0.08f - 0.04f, targetY = clampedY, type = type)
    }

    fun triggerThemeShowcaseBurst() {
        explodeDirect(-0.42f, 0.48f, FireworkType.SPIRAL_HELIX)
        explodeDirect(0.42f, 0.50f, FireworkType.RING_3D)
        launchRocket(0.0f, 0.62f, FireworkType.STAR_3D)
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

    private fun nextLantern(): SkyLantern {
        val idx = lanternCursor % maxHardLanterns
        lanternCursor = (idx + 1) % maxHardLanterns
        return lanterns[idx]
    }

    fun spawnSkyLantern(
        startX: Float = random.nextFloat() * 1.5f - 0.75f,
        startY: Float = -0.64f,
        startZ: Float = -0.75f + random.nextFloat() * 1.05f,
        isUserWish: Boolean = false
    ) {
        val l = nextLantern()
        l.active = true
        l.x = startX
        l.y = startY
        l.z = startZ
        l.vx = (random.nextFloat() - 0.5f) * 0.04f
        l.vy = if (isUserWish) 0.16f else (0.09f + random.nextFloat() * 0.07f)
        l.swayPhase = random.nextFloat() * 6.28f
        l.swaySpeed = 0.8f + random.nextFloat() * 0.9f
        l.flickerPhase = random.nextFloat() * 12f
        l.scale = if (isUserWish) 1.38f else (0.62f + random.nextFloat() * 0.58f)
        l.age = 0f
        l.maxAge = 20f
        l.isUserWish = isUserWish
        l.emberTimer = 0f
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
        rockets.add(
            Rocket(
                x = x,
                y = startY,
                z = (random.nextFloat() - 0.5f) * 0.65f,
                vx = vx,
                vy = vy,
                vz = (random.nextFloat() - 0.5f) * 0.10f,
                targetY = targetY,
                life = 0f,
                maxLife = maxLife,
                type = type,
                primaryColor = pickColor(),
                secondaryColor = pickColor(),
                tertiaryColor = pickColor(),
                wobblePhase = random.nextFloat() * (PI.toFloat() * 2f)
            )
        )
        soundListener?.onRocketLaunched(x.coerceIn(-1f, 1f))
    }

    private fun randomAerialType(): FireworkType {
        if (isFarewellScreen) {
            return when (random.nextInt(100)) {
                in 0..38 -> FireworkType.HEART_3D
                in 39..68 -> FireworkType.WILLOW
                in 69..85 -> FireworkType.GOLDEN_AERIAL
                else -> FireworkType.RING_3D
            }
        }
        val roll = random.nextInt(100)
        return when {
            roll < 15 -> FireworkType.GOLDEN_AERIAL
            roll < 29 -> FireworkType.CHRYSANTHEMUM
            roll < 40 -> FireworkType.PEONY
            roll < 52 -> FireworkType.WILLOW
            roll < 64 -> FireworkType.RING_3D
            roll < 74 -> FireworkType.HEART_3D
            roll < 84 -> FireworkType.SPIRAL_HELIX
            roll < 92 -> FireworkType.STAR_3D
            roll < 96 -> FireworkType.MULTICOLOR
            else -> FireworkType.CRACKLING
        }
    }

    fun step(rawDt: Float) {
        if (isPaused) return
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        elapsedTime += dt

        // Sky lantern cadence: abundant & dreamy on Farewell 2026 screen, gentle on Home/Celebration
        lanternSpawnTimer -= dt
        val lanternInterval = when {
            isFarewellScreen -> 0.95f
            isCelebrationScreen -> 2.1f
            else -> 3.4f
        }
        if (lanternSpawnTimer <= 0f) {
            lanternSpawnTimer = lanternInterval * (0.7f + random.nextFloat() * 0.6f)
            val cap = if (isFarewellScreen) 24 else 10
            if (activeLanternCount < cap) {
                spawnSkyLantern()
            }
        }

        val inHighIntensity = isCelebrationScreen ||
            phase == CelebrationPhase.FINAL_MINUTE ||
            phase == CelebrationPhase.FINAL_TEN ||
            phase == CelebrationPhase.MIDNIGHT_FINALE

        val baseInterval = when {
            isFarewellScreen -> 2.4f // gentle emotional pace so piano & lanterns shine
            finaleActive -> 0.24f
            phase == CelebrationPhase.MIDNIGHT_FINALE -> 0.28f
            phase == CelebrationPhase.FINAL_TEN -> 0.30f
            phase == CelebrationPhase.FINAL_MINUTE -> 0.50f
            isCelebrationScreen -> 0.46f
            phase == CelebrationPhase.CELEBRATION_CONTINUES -> 0.60f
            phase == CelebrationPhase.EXCITEMENT_BUILDUP -> 0.85f
            else -> 1.35f
        } / quality.spawnMultiplier

        launchTimer -= dt
        if (launchTimer <= 0f) {
            launchTimer = baseInterval * (0.65f + random.nextFloat() * 0.72f)
            val maxRockets = when {
                isFarewellScreen -> 2
                finaleActive || phase == CelebrationPhase.MIDNIGHT_FINALE -> 10
                isCelebrationScreen || phase == CelebrationPhase.FINAL_TEN -> 7
                else -> 5
            }
            if (rockets.size < maxRockets) {
                launchRocket()
                if (inHighIntensity && !isFarewellScreen && random.nextFloat() < 0.48f && rockets.size < maxRockets) {
                    launchRocket()
                }
            }
        }

        if (finaleActive) {
            finaleTimer += dt
            if (finaleTimer > 1.32f && finaleWaveCount < 10) {
                finaleTimer = 0f
                finaleWaveCount++
                when (finaleWaveCount % 5) {
                    1 -> {
                        launchRocket(-0.66f, 0.52f, FireworkType.CHRYSANTHEMUM)
                        launchRocket(-0.22f, 0.62f, FireworkType.RING_3D)
                        launchRocket(0.22f, 0.62f, FireworkType.RING_3D)
                        launchRocket(0.66f, 0.52f, FireworkType.CHRYSANTHEMUM)
                    }
                    2 -> {
                        explodeDirect(-0.46f, 0.48f, FireworkType.HEART_3D)
                        explodeDirect(0.46f, 0.48f, FireworkType.STAR_3D)
                        launchRocket(0.0f, 0.68f, FireworkType.FINALE_BROCADE)
                    }
                    3 -> {
                        launchRocket(-0.55f, 0.42f, FireworkType.SPIRAL_HELIX)
                        launchRocket(0.0f, 0.54f, FireworkType.MULTICOLOR)
                        launchRocket(0.55f, 0.42f, FireworkType.SPIRAL_HELIX)
                    }
                    4 -> {
                        explodeDirect(-0.48f, 0.44f, FireworkType.CRACKLING)
                        explodeDirect(0.48f, 0.44f, FireworkType.CRACKLING)
                        launchRocket(0.0f, 0.58f, FireworkType.WILLOW)
                    }
                    0 -> {
                        explodeDirect(-0.35f, 0.58f, FireworkType.GOLDEN_AERIAL)
                        explodeDirect(0.35f, 0.58f, FireworkType.GOLDEN_AERIAL)
                        explodeDirect(0.0f, 0.42f, FireworkType.FINALE_BROCADE)
                    }
                }
            }
            if (finaleWaveCount >= 10 && finaleTimer > 3.5f) {
                finaleActive = false
            }
        }

        val showFountains = isCelebrationScreen ||
            phase == CelebrationPhase.MIDNIGHT_FINALE ||
            phase == CelebrationPhase.CELEBRATION_CONTINUES ||
            phase == CelebrationPhase.FINAL_TEN ||
            finaleActive
        if (showFountains && !isFarewellScreen) {
            fountainTimer -= dt
            if (fountainTimer <= 0f) {
                fountainTimer = 0.042f / quality.spawnMultiplier
                spawnGoldenFountain(-0.58f, -0.58f, angleTilt = 0.14f)
                spawnGoldenFountain(-0.26f, -0.58f, angleTilt = 0.06f)
                spawnGoldenFountain(0.26f, -0.58f, angleTilt = -0.06f)
                spawnGoldenFountain(0.58f, -0.58f, angleTilt = -0.14f)
            }
        }

        confettiActive = (isCelebrationScreen ||
            phase == CelebrationPhase.MIDNIGHT_FINALE ||
            phase == CelebrationPhase.CELEBRATION_CONTINUES ||
            finaleActive) && !isFarewellScreen
        if (confettiActive && activeConfettiCount < quality.maxConfetti) {
            val spawnRate = if (finaleActive || phase == CelebrationPhase.MIDNIGHT_FINALE) 4 else 2
            repeat(spawnRate) {
                if (random.nextFloat() < 0.55f) spawnConfetti(randomStartY = false)
            }
        }

        updateRockets(dt)
        updateLanterns(dt)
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
            val prevZ = r.z
            r.life += dt
            val wobble = sin(r.life * 16f + r.wobblePhase) * 0.10f
            r.vy -= 0.42f * dt
            r.x += (r.vx + wobble) * dt
            r.y += r.vy * dt
            r.z += r.vz * dt

            val seg = nextTrail()
            seg.active = true
            seg.x1 = prevX; seg.y1 = prevY; seg.z1 = prevZ
            seg.x2 = r.x; seg.y2 = r.y; seg.z2 = r.z
            seg.r = 1.0f; seg.g = 0.88f; seg.b = 0.52f
            seg.age = 0f; seg.maxAge = 0.24f

            r.trailTimer -= dt
            if (r.trailTimer <= 0f) {
                r.trailTimer = 0.016f
                spawnSpark(
                    x = r.x, y = r.y, z = r.z,
                    vx = (random.nextFloat() - 0.5f) * 0.08f,
                    vy = -0.18f - random.nextFloat() * 0.14f,
                    vz = (random.nextFloat() - 0.5f) * 0.06f,
                    color = floatArrayOf(1.0f, 0.84f, 0.42f),
                    maxAge = 0.26f + random.nextFloat() * 0.20f,
                    size = 5.5f + random.nextFloat() * 3.5f,
                    drag = 0.94f,
                    gravity = 0.18f
                )
            }

            if (r.y >= r.targetY || r.life >= r.maxLife || r.vy <= 0.12f) {
                explode(r)
                iter.remove()
            }
        }
        activeRocketCount = rockets.size
    }

    private fun updateLanterns(dt: Float) {
        var count = 0
        for (i in 0 until maxHardLanterns) {
            val l = lanterns[i]
            if (!l.active) continue
            l.age += dt
            if (l.age >= l.maxAge || l.y > 1.25f) {
                l.active = false
                continue
            }
            l.y += l.vy * dt
            l.x += (l.vx + sin(elapsedTime * l.swaySpeed + l.swayPhase) * 0.036f) * dt
            l.z += cos(elapsedTime * 0.6f + l.swayPhase) * 0.018f * dt

            // Trailing golden warmth embers drifting from each sky lantern
            l.emberTimer -= dt
            if (l.emberTimer <= 0f && quality != GraphicsQuality.LOW) {
                l.emberTimer = if (l.isUserWish) 0.10f else 0.26f
                spawnSpark(
                    x = l.x + (random.nextFloat() - 0.5f) * 0.02f,
                    y = l.y - 0.025f * l.scale,
                    z = l.z,
                    vx = (random.nextFloat() - 0.5f) * 0.025f,
                    vy = -0.04f - random.nextFloat() * 0.03f,
                    vz = (random.nextFloat() - 0.5f) * 0.02f,
                    color = floatArrayOf(1.0f, 0.72f, 0.25f),
                    maxAge = 0.75f + random.nextFloat() * 0.45f,
                    size = if (l.isUserWish) 6.5f else 4.2f,
                    drag = 0.96f,
                    gravity = 0.04f
                )
            }
            count++
        }
        activeLanternCount = count
    }

    fun explodeDirect(x: Float, y: Float, type: FireworkType) {
        explode(
            Rocket(
                x = x, y = y, z = (random.nextFloat() - 0.5f) * 0.45f,
                vx = 0f, vy = 0f, vz = 0f, targetY = y, life = 0f, maxLife = 1f,
                type = type,
                primaryColor = pickColor(),
                secondaryColor = pickColor(),
                tertiaryColor = pickColor()
            )
        )
    }

    private fun explode(r: Rocket) {
        val qScale = quality.spawnMultiplier
        val gold = floatArrayOf(1.0f, 0.84f, 0.32f)
        val warmWhite = floatArrayOf(1.0f, 0.96f, 0.84f)
        val roseHeart = floatArrayOf(1.0f, 0.26f, 0.54f)

        flashes.add(
            SkyFlash(
                x = r.x, y = r.y,
                r = when (r.type) {
                    FireworkType.GOLDEN_AERIAL, FireworkType.WILLOW, FireworkType.STAR_3D -> gold[0]
                    FireworkType.HEART_3D -> roseHeart[0]
                    else -> r.primaryColor[0]
                },
                g = when (r.type) {
                    FireworkType.GOLDEN_AERIAL, FireworkType.WILLOW, FireworkType.STAR_3D -> gold[1]
                    FireworkType.HEART_3D -> roseHeart[1]
                    else -> r.primaryColor[1]
                },
                b = when (r.type) {
                    FireworkType.GOLDEN_AERIAL, FireworkType.WILLOW, FireworkType.STAR_3D -> gold[2]
                    FireworkType.HEART_3D -> roseHeart[2]
                    else -> r.primaryColor[2]
                },
                intensity = if (r.type == FireworkType.FINALE_BROCADE) 0.42f else 0.26f,
                maxAge = if (r.type == FireworkType.FINALE_BROCADE) 0.95f else 0.65f
            )
        )

        spawnSpark(
            x = r.x, y = r.y, z = r.z,
            vx = 0f, vy = 0f, vz = 0f,
            color = warmWhite,
            maxAge = 0.22f,
            size = 50f * quality.glowScale,
            drag = 1.0f,
            gravity = 0f,
            isCoreFlash = true
        )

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
                spawnSphereBurst(
                    r.x, r.y, r.z, (125 * qScale).toInt().coerceAtLeast(50),
                    0.18f, 0.56f, gold, warmWhite, 1.25f, 2.15f, 9.5f, 0.962f, 0.28f, true, 0.12f
                )
            }
            FireworkType.CHRYSANTHEMUM -> {
                val count = (155 * qScale).toInt().coerceAtLeast(65)
                spawnSphereBurst(
                    r.x, r.y, r.z, count,
                    0.34f, 0.62f, r.primaryColor, warmWhite, 1.3f, 1.95f, 8.5f, 0.968f, 0.24f, true, 0.04f
                )
                spawnSphereBurst(
                    r.x, r.y, r.z, (count * 0.35f).toInt(),
                    0.15f, 0.26f, r.secondaryColor, gold, 0.9f, 1.3f, 7.5f, 0.955f, 0.20f, false, 0f
                )
            }
            FireworkType.PEONY -> {
                spawnSphereBurst(
                    r.x, r.y, r.z, (115 * qScale).toInt().coerceAtLeast(45),
                    0.22f, 0.54f, r.primaryColor, r.secondaryColor, 0.95f, 1.65f, 11.5f, 0.958f, 0.26f, false, 0f
                )
            }
            FireworkType.WILLOW -> {
                val willowColor = if (random.nextBoolean()) gold else floatArrayOf(0.95f, 0.92f, 0.80f)
                spawnSphereBurst(
                    r.x, r.y, r.z, (130 * qScale).toInt().coerceAtLeast(50),
                    0.16f, 0.48f, willowColor, floatArrayOf(1.0f, 0.68f, 0.22f), 2.0f, 3.1f, 7.8f, 0.946f, 0.42f, true, 0.06f
                )
            }
            FireworkType.RING_3D -> {
                // Dual orthogonal 3D tilted Saturn rings with true z-depth!
                val count = (88 * qScale).toInt().coerceAtLeast(40)
                spawnTilted3DRing(r.x, r.y, r.z, count, 0.48f, tiltX = 0.55f, tiltY = random.nextFloat() * 1.4f, r.primaryColor, gold)
                spawnTilted3DRing(r.x, r.y, r.z, (count * 0.7f).toInt(), 0.34f, tiltX = -0.65f, tiltY = random.nextFloat() * 1.4f, r.secondaryColor, warmWhite)
            }
            FireworkType.HEART_3D -> {
                // True glowing 3D parametric heart shell (x = 16 sin^3 t, y = 13 cos t - 5 cos 2t - 2 cos 3t - cos 4t)
                val count = (96 * qScale).toInt().coerceAtLeast(46)
                val scale = 0.026f + random.nextFloat() * 0.008f
                val yaw = (random.nextFloat() - 0.5f) * 0.75f
                val cy = cos(yaw); val sy = sin(yaw)
                for (i in 0 until count) {
                    val t = (i.toFloat() / count) * (2f * PI.toFloat())
                    val hx = 16f * sin(t).pow(3) * scale
                    val hy = (13f * cos(t) - 5f * cos(2f * t) - 2f * cos(3f * t) - cos(4f * t)) * scale
                    val hz = sin(t * 2f) * 0.08f
                    val rx = hx * cy + hz * sy
                    val rz = -hx * sy + hz * cy
                    spawnSpark(
                        r.x, r.y, r.z,
                        rx, hy, rz,
                        if (i % 5 == 0) gold else roseHeart,
                        maxAge = 1.65f + random.nextFloat() * 0.45f,
                        size = 10.5f,
                        drag = 0.962f,
                        gravity = 0.14f,
                        withTrail = true
                    )
                }
                spawnSphereBurst(
                    r.x, r.y, r.z, (20 * qScale).toInt().coerceAtLeast(8),
                    0.04f, 0.14f, warmWhite, gold, 1.0f, 1.4f, 8.5f, 0.95f, 0.14f, false, 0f
                )
            }
            FireworkType.SPIRAL_HELIX -> {
                // 3D Double-Helix DNA-like spiraling ribbons
                val count = (120 * qScale).toInt().coerceAtLeast(52)
                val yaw = random.nextFloat() * 3.14f
                for (i in 0 until count) {
                    val u = i.toFloat() / count
                    val strand = if (i % 2 == 0) 0f else PI.toFloat()
                    val ang = u * 6f * PI.toFloat() + strand + yaw
                    val rad = 0.12f + u * 0.44f
                    val vx = cos(ang) * rad
                    val vy = (u - 0.5f) * 0.72f
                    val vz = sin(ang) * rad
                    spawnSpark(
                        r.x, r.y, r.z,
                        vx, vy, vz,
                        if (i % 2 == 0) r.primaryColor else gold,
                        maxAge = 1.55f + random.nextFloat() * 0.5f,
                        size = 9.5f,
                        drag = 0.965f,
                        gravity = 0.16f,
                        withTrail = true
                    )
                }
            }
            FireworkType.STAR_3D -> {
                // Crisp glowing 3D 5-pointed star burst
                val points = 5
                val segPerEdge = (14 * qScale).toInt().coerceAtLeast(6)
                val outerR = 0.56f
                val innerR = 0.23f
                val yaw = (random.nextFloat() - 0.5f) * 0.65f
                val cy = cos(yaw); val sy = sin(yaw)
                val verts = Array(points * 2) { idx ->
                    val ang = (idx.toFloat() / (points * 2)) * 2f * PI.toFloat() - PI.toFloat() / 2f
                    val rad = if (idx % 2 == 0) outerR else innerR
                    Pair(cos(ang) * rad, sin(ang) * rad)
                }
                for (idx in verts.indices) {
                    val a = verts[idx]
                    val b = verts[(idx + 1) % verts.size]
                    for (s in 0 until segPerEdge) {
                        val f = s.toFloat() / segPerEdge
                        val lx = a.first + (b.first - a.first) * f
                        val ly = a.second + (b.second - a.second) * f
                        val lz = (f - 0.5f) * 0.08f
                        spawnSpark(
                            r.x, r.y, r.z,
                            lx * cy + lz * sy, ly, -lx * sy + lz * cy,
                            if (s % 3 == 0) warmWhite else gold,
                            maxAge = 1.55f + random.nextFloat() * 0.4f,
                            size = 10.2f,
                            drag = 0.964f,
                            gravity = 0.15f,
                            withTrail = true
                        )
                    }
                }
            }
            FireworkType.CRACKLING -> {
                spawnSphereBurst(
                    r.x, r.y, r.z, (95 * qScale).toInt().coerceAtLeast(40),
                    0.22f, 0.56f, r.primaryColor, warmWhite, 0.72f, 1.15f, 9.2f, 0.956f, 0.28f, true, 0.52f
                )
            }
            FireworkType.MULTICOLOR -> {
                spawnSphereBurst(r.x, r.y, r.z, (105 * qScale).toInt().coerceAtLeast(42), 0.42f, 0.58f, r.primaryColor, r.primaryColor, 1.25f, 1.75f, 9.5f, 0.964f, 0.24f, true, 0.05f)
                spawnSphereBurst(r.x, r.y, r.z, (65 * qScale).toInt().coerceAtLeast(24), 0.26f, 0.36f, r.secondaryColor, r.secondaryColor, 1.05f, 1.45f, 8.8f, 0.96f, 0.22f, false, 0.08f)
                spawnSphereBurst(r.x, r.y, r.z, (38 * qScale).toInt().coerceAtLeast(16), 0.10f, 0.19f, r.tertiaryColor, gold, 0.85f, 1.20f, 8.2f, 0.955f, 0.18f, false, 0f)
            }
            FireworkType.FINALE_BROCADE -> {
                spawnSphereBurst(
                    r.x, r.y, r.z, (210 * qScale).toInt().coerceAtLeast(90),
                    0.20f, 0.72f, gold, r.primaryColor, 1.65f, 2.75f, 10.2f, 0.956f, 0.34f, true, 0.26f
                )
            }
            FireworkType.FOUNTAIN -> spawnGoldenFountain(r.x, r.y, 0f)
        }
    }

    private fun spawnTilted3DRing(
        x: Float, y: Float, z: Float,
        count: Int, speed: Float, tiltX: Float, tiltY: Float,
        c1: FloatArray, c2: FloatArray
    ) {
        val cx = cos(tiltX); val sx = sin(tiltX)
        val cy = cos(tiltY); val sy = sin(tiltY)
        for (i in 0 until count) {
            val theta = (i.toFloat() / count) * (2f * PI.toFloat())
            val lx = cos(theta) * speed
            val ly = sin(theta) * speed
            val rx = lx * cy
            val rz1 = -lx * sy
            val ry = ly * cx - rz1 * sx
            val rz = ly * sx + rz1 * cx
            spawnSpark(
                x, y, z, rx, ry, rz,
                if (i % 4 == 0) c2 else c1,
                maxAge = 1.48f + random.nextFloat() * 0.4f,
                size = 10.0f,
                drag = 0.962f,
                gravity = 0.16f,
                withTrail = true
            )
        }
    }

    private fun spawnSphereBurst(
        x: Float, y: Float, z: Float,
        count: Int, speedMin: Float, speedMax: Float,
        color1: FloatArray, color2: FloatArray,
        lifeMin: Float, lifeMax: Float,
        size: Float, drag: Float, gravity: Float,
        withTrail: Boolean, crackleChance: Float
    ) {
        val goldenAngle = PI.toFloat() * (3f - sqrt(5f))
        for (i in 0 until count) {
            val t = if (count > 1) 1f - (i.toFloat() / (count - 1)) * 2f else 0f
            val radiusAtY = sqrt((1f - t * t).coerceAtLeast(0f))
            val theta = goldenAngle * i + random.nextFloat() * 0.22f
            val dx = cos(theta) * radiusAtY
            val dy = t
            val dz = sin(theta) * radiusAtY
            val speed = speedMin + random.nextFloat() * (speedMax - speedMin)
            val c = if (i % 3 == 0) color2 else color1
            spawnSpark(
                x, y, z,
                dx * speed, dy * speed, dz * speed,
                c,
                lifeMin + random.nextFloat() * (lifeMax - lifeMin),
                (size + (random.nextFloat() - 0.5f) * 2.2f).coerceIn(4f, 16f),
                drag, gravity,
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
                baseX + (random.nextFloat() - 0.5f) * 0.025f, baseY, 0.05f,
                cos(angle) * speed * 0.55f, sin(angle) * speed, (random.nextFloat() - 0.5f) * 0.18f,
                c, 0.72f + random.nextFloat() * 0.58f, 6.2f + random.nextFloat() * 3.8f,
                0.975f, 0.88f, withTrail = quality == GraphicsQuality.HIGH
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
        p.z = (random.nextFloat() - 0.5f) * 0.9f
        p.vx = (random.nextFloat() - 0.5f) * 0.18f
        p.vy = -(0.16f + random.nextFloat() * 0.24f)
        p.rot = random.nextFloat() * (PI.toFloat() * 2f)
        p.rotSpeed = (random.nextFloat() - 0.5f) * 6.5f
        p.tiltPhase = random.nextFloat() * (PI.toFloat() * 2f)
        p.tiltSpeed = 3.2f + random.nextFloat() * 5.0f
        p.width = 0.012f + random.nextFloat() * 0.008f
        p.height = 0.024f + random.nextFloat() * 0.014f
        p.r = c[0]; p.g = c[1]; p.b = c[2]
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
        p.x = x; p.y = y; p.z = z
        p.prevX = x; p.prevY = y; p.prevZ = z
        p.vx = vx; p.vy = vy; p.vz = vz
        p.r = color[0]; p.g = color[1]; p.b = color[2]
        p.age = 0f; p.maxAge = maxAge
        p.size = size * quality.glowScale
        p.drag = drag; p.gravity = gravity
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
            if (i >= limit) { p.active = false; continue }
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
            p.prevX = p.x; p.prevY = p.y; p.prevZ = p.z
            val frameDrag = p.drag.pow(dt * 60f)
            p.vx *= frameDrag
            p.vy = p.vy * frameDrag - p.gravity * dt
            p.vz *= frameDrag
            p.x += p.vx * dt; p.y += p.vy * dt; p.z += p.vz * dt

            if (p.hasTrail && !p.isCoreFlash) {
                p.trailCooldown -= dt
                if (p.trailCooldown <= 0f) {
                    p.trailCooldown = if (quality == GraphicsQuality.HIGH) 0.022f else 0.036f
                    val lifeFrac = (1f - p.age / p.maxAge).coerceIn(0f, 1f)
                    if (lifeFrac > 0.14f) {
                        val seg = nextTrail()
                        seg.active = true
                        seg.x1 = p.prevX; seg.y1 = p.prevY; seg.z1 = p.prevZ
                        seg.x2 = p.x; seg.y2 = p.y; seg.z2 = p.z
                        seg.r = p.r * 0.96f; seg.g = p.g * 0.90f; seg.b = p.b * 0.85f
                        seg.age = 0f; seg.maxAge = 0.28f * lifeFrac + 0.10f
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
                x, y, z, cos(ang) * spd, sin(ang) * spd, (random.nextFloat() - 0.5f) * 0.1f,
                crackleWhite, 0.16f + random.nextFloat() * 0.16f, 6.5f, 0.92f, 0.18f
            )
        }
    }

    private fun updateSmoke(dt: Float) {
        val limit = quality.maxSmoke.coerceAtMost(maxHardSmoke)
        for (i in 0 until maxHardSmoke) {
            val s = smokePuffs[i]
            if (!s.active) continue
            if (i >= limit) { s.active = false; continue }
            s.age += dt
            if (s.age >= s.maxAge) { s.active = false; continue }
            s.x += (s.vx + 0.018f) * dt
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
            if (i >= limit) { t.active = false; continue }
            t.age += dt
            if (t.age >= t.maxAge) { t.active = false; continue }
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
            if (c.y < -1.12f) { c.active = false; continue }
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

    fun getElapsedTime(): Float = elapsedTime

    /** Smooth gentle 3D camera sway offset (in world units). */
    fun cameraOffsetX(): Float = if (enable3dCameraMotion) sin(elapsedTime * 0.38f) * 0.14f else 0f
    fun cameraOffsetY(): Float = if (enable3dCameraMotion) cos(elapsedTime * 0.27f) * 0.05f else 0f
    fun getFlashGlowLevel(): Float {
        var boost = 0f
        for (f in flashes) {
            boost += f.intensity * exp(-f.age * 4.5f)
        }
        return boost.coerceIn(0f, 0.55f)
    }

    @Suppress("unused")
    fun safeAbs(v: Float): Float = abs(v)
}
