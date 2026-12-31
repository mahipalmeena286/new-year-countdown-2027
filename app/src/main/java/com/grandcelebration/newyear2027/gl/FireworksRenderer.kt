package com.grandcelebration.newyear2027.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.grandcelebration.newyear2027.model.TargetFps
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Hardware-accelerated TRUE 3D OpenGL ES renderer with:
 * - Real 3D perspective camera projection (Matrix.perspectiveM + Matrix.setLookAtM) + gentle orbital breathing drift
 * - Dynamic sky flash illumination, twinkling stars & shimmering midnight water reflections
 * - Drifting volumetric smoke puffs
 * - True 3D perspective-scaled additive glow particles, ribbon trails, and 3D golden halo ring behind 2027
 * - Warm glowing 3D Sky Lanterns (paper lantern gradient + inner flickering candle core)
 * - 3D tumbling metallic confetti
 * - Rock-solid 40 FPS / 60 FPS nanosecond frame pacing + real live FPS reporting
 */
class FireworksRenderer(
    val simulation: FireworksSimulation,
    private val onFpsMeasured: ((Int) -> Unit)? = null
) : GLSurfaceView.Renderer {

    @Volatile
    var targetFps: TargetFps = TargetFps.FPS_60

    private var skyProgram = 0
    private var particleProgram = 0
    private var lineProgram = 0
    private var lanternProgram = 0

    // Sky handles
    private var skyPosHandle = 0
    private var skyTimeHandle = 0
    private var skyFlashPosHandle = 0
    private var skyFlashColorHandle = 0
    private var skyFlashIntensityHandle = 0
    private var skyWaterlineHandle = 0
    private var skyResolutionHandle = 0

    // 3D Particle handles
    private var ptPosHandle = 0
    private var ptColorHandle = 0
    private var ptSizeHandle = 0
    private var ptMvpHandle = 0
    private var ptIsSmokeHandle = 0
    private var ptScaleHandle = 0

    // 3D Line / Confetti handles
    private var lnPosHandle = 0
    private var lnColorHandle = 0
    private var lnMvpHandle = 0

    // 3D Sky Lantern handles
    private var lntPosHandle = 0
    private var lntColorHandle = 0
    private var lntSizeHandle = 0
    private var lntMvpHandle = 0
    private var lntScaleHandle = 0

    // 3D camera matrices
    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    // Pre-allocated GPU buffers
    private lateinit var quadBuffer: FloatBuffer
    private lateinit var particleBuffer: FloatBuffer
    private lateinit var smokeBuffer: FloatBuffer
    private lateinit var reflectionBuffer: FloatBuffer
    private lateinit var lanternBuffer: FloatBuffer
    private lateinit var lineBuffer: FloatBuffer
    private lateinit var confettiBuffer: FloatBuffer

    // Layout: x, y, z, r, g, b, a, size (8 floats)
    private val particleArray = FloatArray(5600 * 8)
    private val smokeArray = FloatArray(200 * 8)
    private val reflectionArray = FloatArray(1400 * 8)
    private val lanternArray = FloatArray(45 * 8)
    // Layout: x, y, z, r, g, b, a (7 floats)
    private val lineArray = FloatArray(2400 * 2 * 7)
    private val confettiArray = FloatArray(440 * 6 * 7)

    private var surfaceWidth = 1080
    private var surfaceHeight = 2400
    private var lastFrameNanos = 0L
    private var fpsAccumFrames = 0
    private var fpsAccumStartNanos = 0L
    private val waterLineNdc = -0.58f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.02f, 0.025f, 0.055f, 1.0f)
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)

        skyProgram = createProgram(SKY_VERTEX_SHADER, SKY_FRAGMENT_SHADER)
        skyPosHandle = GLES20.glGetAttribLocation(skyProgram, "aPos")
        skyTimeHandle = GLES20.glGetUniformLocation(skyProgram, "uTime")
        skyFlashPosHandle = GLES20.glGetUniformLocation(skyProgram, "uFlashPos")
        skyFlashColorHandle = GLES20.glGetUniformLocation(skyProgram, "uFlashColor")
        skyFlashIntensityHandle = GLES20.glGetUniformLocation(skyProgram, "uFlashIntensity")
        skyWaterlineHandle = GLES20.glGetUniformLocation(skyProgram, "uWaterline")
        skyResolutionHandle = GLES20.glGetUniformLocation(skyProgram, "uResolution")

        particleProgram = createProgram(PARTICLE_3D_VS, PARTICLE_3D_FS)
        ptPosHandle = GLES20.glGetAttribLocation(particleProgram, "aPos")
        ptColorHandle = GLES20.glGetAttribLocation(particleProgram, "aColor")
        ptSizeHandle = GLES20.glGetAttribLocation(particleProgram, "aSize")
        ptMvpHandle = GLES20.glGetUniformLocation(particleProgram, "uMvp")
        ptIsSmokeHandle = GLES20.glGetUniformLocation(particleProgram, "uIsSmoke")
        ptScaleHandle = GLES20.glGetUniformLocation(particleProgram, "uScale")

        lanternProgram = createProgram(PARTICLE_3D_VS, LANTERN_3D_FS)
        lntPosHandle = GLES20.glGetAttribLocation(lanternProgram, "aPos")
        lntColorHandle = GLES20.glGetAttribLocation(lanternProgram, "aColor")
        lntSizeHandle = GLES20.glGetAttribLocation(lanternProgram, "aSize")
        lntMvpHandle = GLES20.glGetUniformLocation(lanternProgram, "uMvp")
        lntScaleHandle = GLES20.glGetUniformLocation(lanternProgram, "uScale")

        lineProgram = createProgram(LINE_3D_VS, LINE_3D_FS)
        lnPosHandle = GLES20.glGetAttribLocation(lineProgram, "aPos")
        lnColorHandle = GLES20.glGetAttribLocation(lineProgram, "aColor")
        lnMvpHandle = GLES20.glGetUniformLocation(lineProgram, "uMvp")

        val quadVerts = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)
        quadBuffer = allocFloatBuffer(quadVerts.size).apply { put(quadVerts); position(0) }
        particleBuffer = allocFloatBuffer(particleArray.size)
        smokeBuffer = allocFloatBuffer(smokeArray.size)
        reflectionBuffer = allocFloatBuffer(reflectionArray.size)
        lanternBuffer = allocFloatBuffer(lanternArray.size)
        lineBuffer = allocFloatBuffer(lineArray.size)
        confettiBuffer = allocFloatBuffer(confettiArray.size)

        lastFrameNanos = System.nanoTime()
        fpsAccumStartNanos = lastFrameNanos
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        surfaceWidth = width.coerceAtLeast(1)
        surfaceHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, surfaceWidth, surfaceHeight)
        // Perspective camera matched so x/y [-1, 1] at z=0 fills viewport cleanly with true 3D depth!
        Matrix.frustumM(projMatrix, 0, -0.78f, 0.78f, -0.78f, 0.78f, 1.8f, 10.0f)
    }

    override fun onDrawFrame(gl: GL10?) {
        // Precise 40 FPS / 60 FPS frame pacing
        val frameStart = System.nanoTime()
        val targetInterval = targetFps.frameIntervalNanos
        val elapsedSinceLast = frameStart - lastFrameNanos
        if (elapsedSinceLast in 1 until targetInterval) {
            val sleepNanos = targetInterval - elapsedSinceLast
            val sleepMs = sleepNanos / 1_000_000L
            val sleepRemNanos = (sleepNanos % 1_000_000L).toInt()
            if (sleepMs > 0 || sleepRemNanos > 50_000) {
                try {
                    Thread.sleep(sleepMs, sleepRemNanos)
                } catch (_: InterruptedException) {
                    // ignore
                }
            }
        }

        val nowNanos = System.nanoTime()
        val dt = ((nowNanos - lastFrameNanos) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
        lastFrameNanos = nowNanos

        // Measure live FPS every ~0.8s
        fpsAccumFrames++
        val fpsWindow = nowNanos - fpsAccumStartNanos
        if (fpsWindow >= 800_000_000L) {
            val measured = ((fpsAccumFrames * 1_000_000_000.0) / fpsWindow).toInt().coerceIn(1, 120)
            onFpsMeasured?.invoke(measured)
            fpsAccumFrames = 0
            fpsAccumStartNanos = nowNanos
        }

        simulation.step(dt)

        // Update gentle 3D camera orbit breathing matrix
        val camX = simulation.cameraOffsetX()
        val camY = simulation.cameraOffsetY()
        Matrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, 2.30f,   // camera eye
            0f, 0f, -0.15f,      // look-at focal center
            0f, 1f, 0f           // up vector
        )
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        drawSkyAndWater()
        if (simulation.quality.maxSmoke > 0) drawSmoke()
        if (simulation.quality.reflectionEnabled) drawWaterReflections()
        drawLanterns()
        drawTrails()
        drawParticles()
        drawConfetti()
    }

    private fun drawSkyAndWater() {
        GLES20.glUseProgram(skyProgram)
        GLES20.glDisable(GLES20.GL_BLEND)
        GLES20.glUniform1f(skyTimeHandle, simulation.getElapsedTime())
        GLES20.glUniform1f(skyWaterlineHandle, waterLineNdc)
        GLES20.glUniform2f(skyResolutionHandle, surfaceWidth.toFloat(), surfaceHeight.toFloat())

        var bestIntensity = 0f
        var fx = 0f; var fy = 0.4f; var fr = 1f; var fg = 0.85f; var fb = 0.35f
        for (fl in simulation.flashes) {
            val power = fl.intensity * exp(-fl.age * 4.2f)
            if (power > bestIntensity) {
                bestIntensity = power
                fx = fl.x; fy = fl.y; fr = fl.r; fg = fl.g; fb = fl.b
            }
        }
        GLES20.glUniform2f(skyFlashPosHandle, fx, fy)
        GLES20.glUniform3f(skyFlashColorHandle, fr, fg, fb)
        GLES20.glUniform1f(skyFlashIntensityHandle, bestIntensity.coerceIn(0f, 0.65f))

        quadBuffer.position(0)
        GLES20.glEnableVertexAttribArray(skyPosHandle)
        GLES20.glVertexAttribPointer(skyPosHandle, 2, GLES20.GL_FLOAT, false, 0, quadBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        GLES20.glDisableVertexAttribArray(skyPosHandle)
        GLES20.glEnable(GLES20.GL_BLEND)
    }

    private fun drawSmoke() {
        var idx = 0; var count = 0
        for (s in simulation.smokePuffs) {
            if (!s.active) continue
            val life = (s.age / s.maxAge).coerceIn(0f, 1f)
            val alpha = (life / 0.15f).coerceAtMost(1f) * (1f - life) * (1f - life) * 0.14f
            smokeArray[idx++] = s.x; smokeArray[idx++] = s.y; smokeArray[idx++] = s.z
            smokeArray[idx++] = s.r; smokeArray[idx++] = s.g; smokeArray[idx++] = s.b; smokeArray[idx++] = alpha
            smokeArray[idx++] = s.size
            count++
        }
        if (count == 0) return
        smokeBuffer.clear(); smokeBuffer.put(smokeArray, 0, idx); smokeBuffer.position(0)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        draw3DPointBatch(smokeBuffer, count, isSmoke = true)
    }

    private fun drawWaterReflections() {
        val time = simulation.getElapsedTime()
        var idx = 0; var count = 0
        val waterTop = waterLineNdc
        for (i in simulation.particles.indices) {
            if (count >= 1350) break
            val p = simulation.particles[i]
            if (!p.active || p.y < waterTop) continue
            if (i % 3 != 0 && !p.isCoreFlash) continue
            val distAbove = p.y - waterTop
            val ry = waterTop - distAbove * 0.42f
            if (ry < -1.04f) continue
            val waveOffset = sin(ry * 46f + time * 4.2f) * 0.018f * (1f - distAbove * 0.3f).coerceAtLeast(0.25f)
            val life = (1f - p.age / p.maxAge).coerceIn(0f, 1f)
            val alpha = life * 0.24f * (1f - distAbove * 0.45f).coerceIn(0.15f, 1f)
            reflectionArray[idx++] = p.x + waveOffset; reflectionArray[idx++] = ry; reflectionArray[idx++] = p.z * 0.6f
            reflectionArray[idx++] = p.r; reflectionArray[idx++] = p.g; reflectionArray[idx++] = p.b; reflectionArray[idx++] = alpha
            reflectionArray[idx++] = (p.size * 1.35f).coerceAtLeast(6f)
            count++
        }
        if (count == 0) return
        reflectionBuffer.clear(); reflectionBuffer.put(reflectionArray, 0, idx); reflectionBuffer.position(0)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        draw3DPointBatch(reflectionBuffer, count, isSmoke = false)
    }

    private fun drawLanterns() {
        val time = simulation.getElapsedTime()
        var idx = 0; var count = 0
        for (l in simulation.lanterns) {
            if (!l.active) continue
            val life = (l.age / l.maxAge).coerceIn(0f, 1f)
            val fadeIn = (l.age / 0.8f).coerceAtMost(1f)
            val fadeOut = (1f - life).coerceIn(0f, 1f)
            val flicker = 0.88f + 0.12f * sin(time * 9f + l.flickerPhase)
            val alpha = fadeIn * fadeOut * flicker * (if (l.isUserWish) 1.0f else 0.90f)
            lanternArray[idx++] = l.x; lanternArray[idx++] = l.y; lanternArray[idx++] = l.z
            lanternArray[idx++] = 1.0f; lanternArray[idx++] = if (l.isUserWish) 0.82f else 0.68f; lanternArray[idx++] = 0.26f
            lanternArray[idx++] = alpha
            lanternArray[idx++] = 42f * l.scale
            count++
        }
        if (count == 0) return
        lanternBuffer.clear(); lanternBuffer.put(lanternArray, 0, idx); lanternBuffer.position(0)

        val stride = 8 * 4
        val densityScale = (surfaceWidth.coerceAtMost(surfaceHeight) / 1080f).coerceIn(0.65f, 2.2f)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glUseProgram(lanternProgram)
        GLES20.glUniformMatrix4fv(lntMvpHandle, 1, false, mvpMatrix, 0)
        GLES20.glUniform1f(lntScaleHandle, densityScale * 1.45f)

        lanternBuffer.position(0)
        GLES20.glEnableVertexAttribArray(lntPosHandle)
        GLES20.glVertexAttribPointer(lntPosHandle, 3, GLES20.GL_FLOAT, false, stride, lanternBuffer)

        lanternBuffer.position(3)
        GLES20.glEnableVertexAttribArray(lntColorHandle)
        GLES20.glVertexAttribPointer(lntColorHandle, 4, GLES20.GL_FLOAT, false, stride, lanternBuffer)

        lanternBuffer.position(7)
        GLES20.glEnableVertexAttribArray(lntSizeHandle)
        GLES20.glVertexAttribPointer(lntSizeHandle, 1, GLES20.GL_FLOAT, false, stride, lanternBuffer)

        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, count)

        GLES20.glDisableVertexAttribArray(lntPosHandle)
        GLES20.glDisableVertexAttribArray(lntColorHandle)
        GLES20.glDisableVertexAttribArray(lntSizeHandle)
    }

    private fun drawParticles() {
        val time = simulation.getElapsedTime()
        var idx = 0; var count = 0
        for (p in simulation.particles) {
            if (!p.active) continue
            val lifeFrac = (1f - p.age / p.maxAge).coerceIn(0f, 1f)
            val flicker = if (p.isCoreFlash) 1f else (0.78f + 0.22f * sin(time * 26f + p.flicker))
            val alpha = if (p.isCoreFlash) lifeFrac * lifeFrac * 0.92f else (lifeFrac * lifeFrac * 0.95f * flicker)
            val heat = (lifeFrac * lifeFrac * lifeFrac) * 0.32f
            particleArray[idx++] = p.x; particleArray[idx++] = p.y; particleArray[idx++] = p.z
            particleArray[idx++] = (p.r + heat).coerceAtMost(1f)
            particleArray[idx++] = (p.g + heat * 0.9f).coerceAtMost(1f)
            particleArray[idx++] = (p.b + heat * 0.65f).coerceAtMost(1f)
            particleArray[idx++] = alpha
            particleArray[idx++] = p.size * (0.45f + 0.55f * lifeFrac)
            count++
        }

        // Orbiting 3D golden royal crown halo ring behind "2027" on Celebration screen!
        if (simulation.isCelebrationScreen) {
            val haloDots = 48
            val spin = time * 0.65f
            for (i in 0 until haloDots) {
                val theta = (i.toFloat() / haloDots) * (2f * PI.toFloat()) + spin
                val hx = cos(theta) * 0.56f
                val hz = sin(theta) * 0.38f - 0.12f
                val hy = 0.26f + sin(theta * 2f + time) * 0.08f
                val shimmer = 0.35f + 0.55f * (0.5f + 0.5f * sin(time * 5f + i))
                particleArray[idx++] = hx; particleArray[idx++] = hy; particleArray[idx++] = hz
                particleArray[idx++] = 1.0f; particleArray[idx++] = 0.88f; particleArray[idx++] = 0.42f
                particleArray[idx++] = shimmer * 0.72f
                particleArray[idx++] = 8.5f
                count++
            }
        }

        if (count == 0) return
        particleBuffer.clear(); particleBuffer.put(particleArray, 0, idx); particleBuffer.position(0)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        draw3DPointBatch(particleBuffer, count, isSmoke = false)
    }

    private fun draw3DPointBatch(buffer: FloatBuffer, count: Int, isSmoke: Boolean) {
        val stride = 8 * 4
        val densityScale = (surfaceWidth.coerceAtMost(surfaceHeight) / 1080f).coerceIn(0.6f, 2.2f)
        GLES20.glUseProgram(particleProgram)
        GLES20.glUniformMatrix4fv(ptMvpHandle, 1, false, mvpMatrix, 0)
        GLES20.glUniform1f(ptIsSmokeHandle, if (isSmoke) 1f else 0f)
        GLES20.glUniform1f(ptScaleHandle, densityScale * 1.45f)

        buffer.position(0)
        GLES20.glEnableVertexAttribArray(ptPosHandle)
        GLES20.glVertexAttribPointer(ptPosHandle, 3, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(3)
        GLES20.glEnableVertexAttribArray(ptColorHandle)
        GLES20.glVertexAttribPointer(ptColorHandle, 4, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(7)
        GLES20.glEnableVertexAttribArray(ptSizeHandle)
        GLES20.glVertexAttribPointer(ptSizeHandle, 1, GLES20.GL_FLOAT, false, stride, buffer)

        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, count)

        GLES20.glDisableVertexAttribArray(ptPosHandle)
        GLES20.glDisableVertexAttribArray(ptColorHandle)
        GLES20.glDisableVertexAttribArray(ptSizeHandle)
    }

    private fun drawTrails() {
        var idx = 0; var verts = 0
        for (t in simulation.trails) {
            if (!t.active) continue
            val life = (1f - t.age / t.maxAge).coerceIn(0f, 1f)
            lineArray[idx++] = t.x1; lineArray[idx++] = t.y1; lineArray[idx++] = t.z1
            lineArray[idx++] = t.r; lineArray[idx++] = t.g; lineArray[idx++] = t.b; lineArray[idx++] = life * life * 0.14f

            lineArray[idx++] = t.x2; lineArray[idx++] = t.y2; lineArray[idx++] = t.z2
            lineArray[idx++] = (t.r + 0.15f).coerceAtMost(1f)
            lineArray[idx++] = (t.g + 0.12f).coerceAtMost(1f)
            lineArray[idx++] = (t.b + 0.08f).coerceAtMost(1f)
            lineArray[idx++] = life * 0.78f
            verts += 2
        }
        if (verts == 0) return
        lineBuffer.clear(); lineBuffer.put(lineArray, 0, idx); lineBuffer.position(0)
        GLES20.glUseProgram(lineProgram)
        GLES20.glUniformMatrix4fv(lnMvpHandle, 1, false, mvpMatrix, 0)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        GLES20.glLineWidth(2.6f)
        val stride = 7 * 4
        lineBuffer.position(0)
        GLES20.glEnableVertexAttribArray(lnPosHandle)
        GLES20.glVertexAttribPointer(lnPosHandle, 3, GLES20.GL_FLOAT, false, stride, lineBuffer)
        lineBuffer.position(3)
        GLES20.glEnableVertexAttribArray(lnColorHandle)
        GLES20.glVertexAttribPointer(lnColorHandle, 4, GLES20.GL_FLOAT, false, stride, lineBuffer)
        GLES20.glDrawArrays(GLES20.GL_LINES, 0, verts)
        GLES20.glDisableVertexAttribArray(lnPosHandle)
        GLES20.glDisableVertexAttribArray(lnColorHandle)
    }

    private fun drawConfetti() {
        val aspect = surfaceHeight.toFloat() / surfaceWidth.toFloat()
        var idx = 0; var verts = 0
        for (c in simulation.confetti) {
            if (!c.active) continue
            val tumble = cos(c.tiltPhase)
            val hw = c.width
            val hh = (c.height / aspect) * (0.25f + 0.75f * abs(tumble))
            val cs = cos(c.rot); val sn = sin(c.rot)
            val x0 = c.x + (-hw * cs + hh * sn); val y0 = c.y + (-hw * sn - hh * cs)
            val x1 = c.x + (hw * cs + hh * sn);  val y1 = c.y + (hw * sn - hh * cs)
            val x2 = c.x + (hw * cs - hh * sn);  val y2 = c.y + (hw * sn + hh * cs)
            val x3 = c.x + (-hw * cs - hh * sn); val y3 = c.y + (-hw * sn + hh * cs)
            val shimmer = 0.65f + 0.35f * abs(tumble)
            val r = (c.r * shimmer).coerceIn(0f, 1f)
            val g = (c.g * shimmer).coerceIn(0f, 1f)
            val b = (c.b * shimmer).coerceIn(0f, 1f)
            val a = 0.90f
            val z = c.z

            confettiArray[idx++] = x0; confettiArray[idx++] = y0; confettiArray[idx++] = z; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            confettiArray[idx++] = x1; confettiArray[idx++] = y1; confettiArray[idx++] = z; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            confettiArray[idx++] = x2; confettiArray[idx++] = y2; confettiArray[idx++] = z; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            confettiArray[idx++] = x0; confettiArray[idx++] = y0; confettiArray[idx++] = z; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            confettiArray[idx++] = x2; confettiArray[idx++] = y2; confettiArray[idx++] = z; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            confettiArray[idx++] = x3; confettiArray[idx++] = y3; confettiArray[idx++] = z; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            verts += 6
        }
        if (verts == 0) return
        confettiBuffer.clear(); confettiBuffer.put(confettiArray, 0, idx); confettiBuffer.position(0)
        GLES20.glUseProgram(lineProgram)
        GLES20.glUniformMatrix4fv(lnMvpHandle, 1, false, mvpMatrix, 0)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        val stride = 7 * 4
        confettiBuffer.position(0)
        GLES20.glEnableVertexAttribArray(lnPosHandle)
        GLES20.glVertexAttribPointer(lnPosHandle, 3, GLES20.GL_FLOAT, false, stride, confettiBuffer)
        confettiBuffer.position(3)
        GLES20.glEnableVertexAttribArray(lnColorHandle)
        GLES20.glVertexAttribPointer(lnColorHandle, 4, GLES20.GL_FLOAT, false, stride, confettiBuffer)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, verts)
        GLES20.glDisableVertexAttribArray(lnPosHandle)
        GLES20.glDisableVertexAttribArray(lnColorHandle)
    }

    private fun allocFloatBuffer(capacity: Int): FloatBuffer =
        ByteBuffer.allocateDirect(capacity * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()

    private fun loadShader(type: Int, code: String): Int =
        GLES20.glCreateShader(type).also {
            GLES20.glShaderSource(it, code)
            GLES20.glCompileShader(it)
        }

    private fun createProgram(vsCode: String, fsCode: String): Int =
        GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, loadShader(GLES20.GL_VERTEX_SHADER, vsCode))
            GLES20.glAttachShader(it, loadShader(GLES20.GL_FRAGMENT_SHADER, fsCode))
            GLES20.glLinkProgram(it)
        }

    companion object {
        private const val SKY_VERTEX_SHADER = """
            attribute vec2 aPos;
            varying vec2 vNdc;
            void main() {
                vNdc = aPos;
                gl_Position = vec4(aPos, 0.0, 1.0);
            }
        """

        private const val SKY_FRAGMENT_SHADER = """
            precision mediump float;
            varying vec2 vNdc;
            uniform float uTime;
            uniform vec2 uFlashPos;
            uniform vec3 uFlashColor;
            uniform float uFlashIntensity;
            uniform float uWaterline;
            uniform vec2 uResolution;

            float hash(vec2 p) {
                return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
            }

            void main() {
                vec2 p = vNdc;
                if (p.y >= uWaterline) {
                    float h = (p.y - uWaterline) / (1.0 - uWaterline);
                    vec3 top = vec3(0.012, 0.016, 0.048);
                    vec3 mid = vec3(0.036, 0.064, 0.168);
                    vec3 horizon = vec3(0.150, 0.088, 0.080);
                    vec3 col = mix(horizon, mid, smoothstep(0.0, 0.34, h));
                    col = mix(col, top, smoothstep(0.28, 1.0, h));

                    float horizGlow = exp(-h * 7.5) * (0.45 + 0.55 * exp(-p.x * p.x * 2.2));
                    col += vec3(0.34, 0.20, 0.05) * horizGlow;

                    vec2 starUv = floor((p * vec2(1.0, uResolution.y / uResolution.x)) * 58.0);
                    float rnd = hash(starUv);
                    if (rnd > 0.991 && h > 0.14) {
                        float tw = 0.45 + 0.55 * sin(uTime * (2.2 + rnd * 4.5) + rnd * 91.0);
                        col += vec3(0.95, 0.96, 1.0) * tw * 0.68 * smoothstep(0.12, 0.5, h);
                    }

                    float dist = length(p - uFlashPos);
                    col += uFlashColor * (exp(-dist * 2.4) * uFlashIntensity);
                    gl_FragColor = vec4(col, 1.0);
                } else {
                    float d = (uWaterline - p.y) / (uWaterline + 1.0);
                    vec3 nearShore = vec3(0.14, 0.09, 0.07);
                    vec3 deepWater = vec3(0.014, 0.030, 0.092);
                    vec3 col = mix(nearShore, deepWater, smoothstep(0.0, 0.85, d));

                    float rip = sin(p.y * 120.0 + uTime * 3.8 + sin(p.x * 16.0) * 1.4) * 0.5 + 0.5;
                    float rip2 = sin(p.y * 210.0 - uTime * 2.4 + p.x * 9.0) * 0.5 + 0.5;
                    float shimmer = rip * 0.6 + rip2 * 0.4;
                    float cityBand = exp(-d * 4.2) * (0.4 + 0.6 * abs(sin(p.x * 9.5)));
                    col += vec3(0.38, 0.25, 0.08) * cityBand * shimmer * 0.68;

                    float distX = abs(p.x - uFlashPos.x);
                    col += uFlashColor * (exp(-distX * 3.4) * exp(-d * 2.0) * uFlashIntensity * (0.6 + 0.6 * shimmer));
                    gl_FragColor = vec4(col, 1.0);
                }
            }
        """

        private const val PARTICLE_3D_VS = """
            uniform mat4 uMvp;
            uniform float uScale;
            attribute vec3 aPos;
            attribute vec4 aColor;
            attribute float aSize;
            varying vec4 vColor;
            void main() {
                vec4 clip = uMvp * vec4(aPos, 1.0);
                gl_Position = clip;
                float depthFactor = clamp(2.3 / max(clip.w, 0.4), 0.45, 2.2);
                gl_PointSize = clamp(aSize * uScale * depthFactor, 1.5, 180.0);
                vColor = aColor;
            }
        """

        private const val PARTICLE_3D_FS = """
            precision mediump float;
            varying vec4 vColor;
            uniform float uIsSmoke;
            void main() {
                vec2 c = gl_PointCoord - vec2(0.5);
                float d = length(c) * 2.0;
                if (d > 1.0) discard;
                if (uIsSmoke > 0.5) {
                    float soft = pow(1.0 - d, 2.2);
                    gl_FragColor = vec4(vColor.rgb, vColor.a * soft);
                } else {
                    float halo = exp(-d * d * 4.2);
                    float core = exp(-d * d * 17.5);
                    vec3 rgb = vColor.rgb * halo + vec3(1.0, 0.98, 0.92) * core * 0.68;
                    gl_FragColor = vec4(rgb, vColor.a * halo);
                }
            }
        """

        // Custom warm glowing paper sky-lantern fragment shader (cylindrical lantern + candle flame core)
        private const val LANTERN_3D_FS = """
            precision mediump float;
            varying vec4 vColor;
            void main() {
                vec2 c = gl_PointCoord - vec2(0.5);
                float dist = length(c) * 2.0;
                if (dist > 1.0) discard;

                // Soft atmospheric outer halo
                float aura = exp(-dist * dist * 3.8) * 0.42;

                // Tapered warm paper lantern silhouette
                vec2 lp = vec2(c.x * 2.25, c.y * 1.95);
                float widthAtY = 0.56 - 0.16 * smoothstep(-0.3, 0.6, lp.y);
                float inBody = smoothstep(widthAtY + 0.08, widthAtY - 0.06, abs(lp.x))
                             * smoothstep(0.68, 0.48, abs(lp.y));
                float flame = exp(-((lp.x * lp.x * 9.0) + ((lp.y - 0.25) * (lp.y - 0.25) * 6.5)));

                vec3 paperCol = mix(vec3(0.95, 0.42, 0.08), vec3(1.0, 0.88, 0.42), clamp(lp.y + 0.65, 0.0, 1.0));
                vec3 col = paperCol * inBody + vec3(1.0, 0.98, 0.82) * flame * 0.85 + vColor.rgb * aura;
                float alpha = clamp((inBody * 0.92 + aura) * vColor.a, 0.0, 1.0);
                gl_FragColor = vec4(col, alpha);
            }
        """

        private const val LINE_3D_VS = """
            uniform mat4 uMvp;
            attribute vec3 aPos;
            attribute vec4 aColor;
            varying vec4 vColor;
            void main() {
                gl_Position = uMvp * vec4(aPos, 1.0);
                vColor = aColor;
            }
        """

        private const val LINE_3D_FS = """
            precision mediump float;
            varying vec4 vColor;
            void main() {
                gl_FragColor = vColor;
            }
        """
    }
}
