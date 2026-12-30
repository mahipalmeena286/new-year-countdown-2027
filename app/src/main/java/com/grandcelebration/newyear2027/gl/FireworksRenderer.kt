package com.grandcelebration.newyear2027.gl

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

/**
 * Hardware-accelerated OpenGL ES 2.0/3.0 renderer for New Year Countdown 2027.
 * Renders:
 * 1. Midnight-blue to obsidian sky gradient + dynamic explosion flash illumination + twinkling starfield
 * 2. Shimmering water surface below skyline reflecting live fireworks bursts in real time
 * 3. Drifting volumetric smoke puffs after explosions
 * 4. Ribbon trail segments behind rockets & chrysanthemum/willow sparks (additive blend)
 * 5. Glowing bloom particles with white-hot core + radial halo (additive blend)
 * 6. Inverted shimmering water reflection particles below horizon
 * 7. 3D tumbling metallic confetti during celebration & finale
 */
class FireworksRenderer(val simulation: FireworksSimulation) : GLSurfaceView.Renderer {

    // Programs
    private var skyProgram = 0
    private var particleProgram = 0
    private var lineProgram = 0
    private var confettiProgram = 0

    // Sky uniforms/attrs
    private var skyPosHandle = 0
    private var skyTimeHandle = 0
    private var skyFlashPosHandle = 0
    private var skyFlashColorHandle = 0
    private var skyFlashIntensityHandle = 0
    private var skyWaterlineHandle = 0
    private var skyResolutionHandle = 0

    // Particle uniforms/attrs
    private var ptPosHandle = 0
    private var ptColorHandle = 0
    private var ptSizeHandle = 0
    private var ptIsSmokeHandle = 0
    private var ptScaleHandle = 0

    // Line uniforms/attrs
    private var lnPosHandle = 0
    private var lnColorHandle = 0

    // Confetti uniforms/attrs
    private var cfPosHandle = 0
    private var cfColorHandle = 0

    // Buffers
    private lateinit var quadBuffer: FloatBuffer
    private lateinit var particleBuffer: FloatBuffer
    private lateinit var smokeBuffer: FloatBuffer
    private lateinit var reflectionBuffer: FloatBuffer
    private lateinit var lineBuffer: FloatBuffer
    private lateinit var confettiBuffer: FloatBuffer

    private val particleArray = FloatArray(5400 * 7)      // x, y, r, g, b, a, size
    private val smokeArray = FloatArray(200 * 7)
    private val reflectionArray = FloatArray(1600 * 7)
    private val lineArray = FloatArray(2400 * 2 * 6)      // 2 vertices * (x, y, r, g, b, a)
    private val confettiArray = FloatArray(440 * 6 * 6)   // 2 triangles = 6 verts * (x, y, r, g, b, a)

    private var surfaceWidth = 1080
    private var surfaceHeight = 2400
    private var lastFrameNanos = 0L
    private var waterLineNdc = -0.58f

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

        particleProgram = createProgram(PARTICLE_VERTEX_SHADER, PARTICLE_FRAGMENT_SHADER)
        ptPosHandle = GLES20.glGetAttribLocation(particleProgram, "aPos")
        ptColorHandle = GLES20.glGetAttribLocation(particleProgram, "aColor")
        ptSizeHandle = GLES20.glGetAttribLocation(particleProgram, "aSize")
        ptIsSmokeHandle = GLES20.glGetUniformLocation(particleProgram, "uIsSmoke")
        ptScaleHandle = GLES20.glGetUniformLocation(particleProgram, "uScale")

        lineProgram = createProgram(LINE_VERTEX_SHADER, LINE_FRAGMENT_SHADER)
        lnPosHandle = GLES20.glGetAttribLocation(lineProgram, "aPos")
        lnColorHandle = GLES20.glGetAttribLocation(lineProgram, "aColor")

        confettiProgram = createProgram(LINE_VERTEX_SHADER, LINE_FRAGMENT_SHADER)
        cfPosHandle = GLES20.glGetAttribLocation(confettiProgram, "aPos")
        cfColorHandle = GLES20.glGetAttribLocation(confettiProgram, "aColor")

        val quadVerts = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)
        quadBuffer = allocFloatBuffer(quadVerts.size).apply { put(quadVerts); position(0) }
        particleBuffer = allocFloatBuffer(particleArray.size)
        smokeBuffer = allocFloatBuffer(smokeArray.size)
        reflectionBuffer = allocFloatBuffer(reflectionArray.size)
        lineBuffer = allocFloatBuffer(lineArray.size)
        confettiBuffer = allocFloatBuffer(confettiArray.size)

        lastFrameNanos = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        surfaceWidth = width.coerceAtLeast(1)
        surfaceHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, surfaceWidth, surfaceHeight)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNanos = System.nanoTime()
        val dt = ((nowNanos - lastFrameNanos) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
        lastFrameNanos = nowNanos

        simulation.step(dt)

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

        drawSkyAndWater()
        if (simulation.quality.maxSmoke > 0) {
            drawSmoke()
        }
        if (simulation.quality.reflectionEnabled) {
            drawWaterReflections()
        }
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

        // Strongest active explosion flash lights the night sky & water
        var bestIntensity = 0f
        var fx = 0f
        var fy = 0.4f
        var fr = 1f
        var fg = 0.85f
        var fb = 0.35f
        for (fl in simulation.flashes) {
            val power = fl.intensity * exp(-fl.age * 4.2f)
            if (power > bestIntensity) {
                bestIntensity = power
                fx = fl.x
                fy = fl.y
                fr = fl.r
                fg = fl.g
                fb = fl.b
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
        var idx = 0
        var count = 0
        val puffs = simulation.smokePuffs
        for (i in puffs.indices) {
            val s = puffs[i]
            if (!s.active) continue
            val life = (s.age / s.maxAge).coerceIn(0f, 1f)
            val fadeIn = (life / 0.15f).coerceAtMost(1f)
            val fadeOut = (1f - life)
            val alpha = fadeIn * fadeOut * fadeOut * 0.14f
            smokeArray[idx++] = s.x
            smokeArray[idx++] = s.y
            smokeArray[idx++] = s.r
            smokeArray[idx++] = s.g
            smokeArray[idx++] = s.b
            smokeArray[idx++] = alpha
            smokeArray[idx++] = s.size
            count++
        }
        if (count == 0) return

        smokeBuffer.clear()
        smokeBuffer.put(smokeArray, 0, idx)
        smokeBuffer.position(0)

        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        drawPointBatch(smokeBuffer, count, isSmoke = true)
    }

    private fun drawWaterReflections() {
        val time = simulation.getElapsedTime()
        var idx = 0
        var count = 0
        val maxRefl = 1400
        val pts = simulation.particles
        val waterTop = waterLineNdc
        for (i in pts.indices) {
            if (count >= maxRefl) break
            val p = pts[i]
            if (!p.active || p.y < waterTop) continue
            if (i % 3 != 0 && !p.isCoreFlash) continue
            val distAbove = p.y - waterTop
            val ry = waterTop - distAbove * 0.42f
            if (ry < -1.02f) continue
            val waveOffset = sin(ry * 46f + time * 4.2f) * 0.018f * (1f - distAbove * 0.3f).coerceAtLeast(0.25f)
            val life = (1f - p.age / p.maxAge).coerceIn(0f, 1f)
            val alpha = life * 0.24f * (1f - distAbove * 0.45f).coerceIn(0.15f, 1f)
            reflectionArray[idx++] = p.x + waveOffset
            reflectionArray[idx++] = ry
            reflectionArray[idx++] = p.r
            reflectionArray[idx++] = p.g
            reflectionArray[idx++] = p.b
            reflectionArray[idx++] = alpha
            reflectionArray[idx++] = (p.size * 1.35f).coerceAtLeast(6f)
            count++
        }
        if (count == 0) return

        reflectionBuffer.clear()
        reflectionBuffer.put(reflectionArray, 0, idx)
        reflectionBuffer.position(0)

        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        drawPointBatch(reflectionBuffer, count, isSmoke = false)
    }

    private fun drawParticles() {
        val time = simulation.getElapsedTime()
        var idx = 0
        var count = 0
        val pts = simulation.particles
        for (i in pts.indices) {
            val p = pts[i]
            if (!p.active) continue
            val lifeFrac = (1f - p.age / p.maxAge).coerceIn(0f, 1f)
            val flicker = if (p.isCoreFlash) 1f else (0.78f + 0.22f * sin(time * 26f + p.flicker))
            val alpha = if (p.isCoreFlash) lifeFrac * lifeFrac * 0.92f else (lifeFrac * lifeFrac * 0.95f * flicker)
            particleArray[idx++] = p.x
            particleArray[idx++] = p.y
            // Hot core shifts slightly warmer white when young
            val heat = (lifeFrac * lifeFrac * lifeFrac) * 0.32f
            particleArray[idx++] = (p.r + heat).coerceAtMost(1f)
            particleArray[idx++] = (p.g + heat * 0.9f).coerceAtMost(1f)
            particleArray[idx++] = (p.b + heat * 0.65f).coerceAtMost(1f)
            particleArray[idx++] = alpha
            particleArray[idx++] = p.size * (0.45f + 0.55f * lifeFrac)
            count++
        }
        if (count == 0) return

        particleBuffer.clear()
        particleBuffer.put(particleArray, 0, idx)
        particleBuffer.position(0)

        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        drawPointBatch(particleBuffer, count, isSmoke = false)
    }

    private fun drawPointBatch(buffer: FloatBuffer, count: Int, isSmoke: Boolean) {
        val stride = 7 * 4
        val densityScale = (surfaceWidth.coerceAtMost(surfaceHeight) / 1080f).coerceIn(0.6f, 2.2f)

        GLES20.glUseProgram(particleProgram)
        GLES20.glUniform1f(ptIsSmokeHandle, if (isSmoke) 1f else 0f)
        GLES20.glUniform1f(ptScaleHandle, densityScale * 1.45f)

        buffer.position(0)
        GLES20.glEnableVertexAttribArray(ptPosHandle)
        GLES20.glVertexAttribPointer(ptPosHandle, 2, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(2)
        GLES20.glEnableVertexAttribArray(ptColorHandle)
        GLES20.glVertexAttribPointer(ptColorHandle, 4, GLES20.GL_FLOAT, false, stride, buffer)

        buffer.position(6)
        GLES20.glEnableVertexAttribArray(ptSizeHandle)
        GLES20.glVertexAttribPointer(ptSizeHandle, 1, GLES20.GL_FLOAT, false, stride, buffer)

        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, count)

        GLES20.glDisableVertexAttribArray(ptPosHandle)
        GLES20.glDisableVertexAttribArray(ptColorHandle)
        GLES20.glDisableVertexAttribArray(ptSizeHandle)
    }

    private fun drawTrails() {
        var idx = 0
        var verts = 0
        val segs = simulation.trails
        for (i in segs.indices) {
            val t = segs[i]
            if (!t.active) continue
            val life = (1f - t.age / t.maxAge).coerceIn(0f, 1f)
            val tailAlpha = life * life * 0.14f
            val headAlpha = life * 0.78f

            lineArray[idx++] = t.x1
            lineArray[idx++] = t.y1
            lineArray[idx++] = t.r
            lineArray[idx++] = t.g
            lineArray[idx++] = t.b
            lineArray[idx++] = tailAlpha

            lineArray[idx++] = t.x2
            lineArray[idx++] = t.y2
            lineArray[idx++] = (t.r + 0.15f).coerceAtMost(1f)
            lineArray[idx++] = (t.g + 0.12f).coerceAtMost(1f)
            lineArray[idx++] = (t.b + 0.08f).coerceAtMost(1f)
            lineArray[idx++] = headAlpha
            verts += 2
        }
        if (verts == 0) return

        lineBuffer.clear()
        lineBuffer.put(lineArray, 0, idx)
        lineBuffer.position(0)

        GLES20.glUseProgram(lineProgram)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        GLES20.glLineWidth(2.6f)

        val stride = 6 * 4
        lineBuffer.position(0)
        GLES20.glEnableVertexAttribArray(lnPosHandle)
        GLES20.glVertexAttribPointer(lnPosHandle, 2, GLES20.GL_FLOAT, false, stride, lineBuffer)

        lineBuffer.position(2)
        GLES20.glEnableVertexAttribArray(lnColorHandle)
        GLES20.glVertexAttribPointer(lnColorHandle, 4, GLES20.GL_FLOAT, false, stride, lineBuffer)

        GLES20.glDrawArrays(GLES20.GL_LINES, 0, verts)

        GLES20.glDisableVertexAttribArray(lnPosHandle)
        GLES20.glDisableVertexAttribArray(lnColorHandle)
    }

    private fun drawConfetti() {
        val pieces = simulation.confetti
        val aspect = surfaceHeight.toFloat() / surfaceWidth.toFloat()
        var idx = 0
        var verts = 0
        for (i in pieces.indices) {
            val c = pieces[i]
            if (!c.active) continue
            val tumbleScale = cos(c.tiltPhase)
            val hw = c.width
            val hh = (c.height / aspect) * (0.25f + 0.75f * kotlin.math.abs(tumbleScale))
            val cs = cos(c.rot)
            val sn = sin(c.rot)

            val x0 = c.x + (-hw * cs - -hh * sn)
            val y0 = c.y + (-hw * sn + -hh * cs)
            val x1 = c.x + (hw * cs - -hh * sn)
            val y1 = c.y + (hw * sn + -hh * cs)
            val x2 = c.x + (hw * cs - hh * sn)
            val y2 = c.y + (hw * sn + hh * cs)
            val x3 = c.x + (-hw * cs - hh * sn)
            val y3 = c.y + (-hw * sn + hh * cs)

            val shimmer = 0.65f + 0.35f * kotlin.math.abs(tumbleScale)
            val r = (c.r * shimmer).coerceIn(0f, 1f)
            val g = (c.g * shimmer).coerceIn(0f, 1f)
            val b = (c.b * shimmer).coerceIn(0f, 1f)
            val a = 0.90f

            // Triangle 1
            confettiArray[idx++] = x0; confettiArray[idx++] = y0; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            confettiArray[idx++] = x1; confettiArray[idx++] = y1; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            confettiArray[idx++] = x2; confettiArray[idx++] = y2; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            // Triangle 2
            confettiArray[idx++] = x0; confettiArray[idx++] = y0; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            confettiArray[idx++] = x2; confettiArray[idx++] = y2; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            confettiArray[idx++] = x3; confettiArray[idx++] = y3; confettiArray[idx++] = r; confettiArray[idx++] = g; confettiArray[idx++] = b; confettiArray[idx++] = a
            verts += 6
        }
        if (verts == 0) return

        confettiBuffer.clear()
        confettiBuffer.put(confettiArray, 0, idx)
        confettiBuffer.position(0)

        GLES20.glUseProgram(confettiProgram)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val stride = 6 * 4
        confettiBuffer.position(0)
        GLES20.glEnableVertexAttribArray(cfPosHandle)
        GLES20.glVertexAttribPointer(cfPosHandle, 2, GLES20.GL_FLOAT, false, stride, confettiBuffer)

        confettiBuffer.position(2)
        GLES20.glEnableVertexAttribArray(cfColorHandle)
        GLES20.glVertexAttribPointer(cfColorHandle, 4, GLES20.GL_FLOAT, false, stride, confettiBuffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, verts)

        GLES20.glDisableVertexAttribArray(cfPosHandle)
        GLES20.glDisableVertexAttribArray(cfColorHandle)
    }

    private fun allocFloatBuffer(capacity: Int): FloatBuffer =
        ByteBuffer.allocateDirect(capacity * 4).order(ByteOrder.nativeOrder()).asFloatBuffer()

    private fun loadShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        return shader
    }

    private fun createProgram(vsCode: String, fsCode: String): Int {
        val vs = loadShader(GLES20.GL_VERTEX_SHADER, vsCode)
        val fs = loadShader(GLES20.GL_FRAGMENT_SHADER, fsCode)
        return GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }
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
                    // Rich obsidian zenith to midnight sapphire blue + warm golden horizon glow
                    float h = (p.y - uWaterline) / (1.0 - uWaterline);
                    vec3 top = vec3(0.014, 0.018, 0.052);
                    vec3 mid = vec3(0.038, 0.068, 0.175);
                    vec3 horizon = vec3(0.145, 0.088, 0.082);
                    vec3 col = mix(horizon, mid, smoothstep(0.0, 0.34, h));
                    col = mix(col, top, smoothstep(0.28, 1.0, h));

                    // Subtle golden horizon warmth like a grand city gala
                    float horizGlow = exp(-h * 7.5) * (0.45 + 0.55 * exp(-p.x * p.x * 2.2));
                    col += vec3(0.32, 0.19, 0.05) * horizGlow;

                    // Crisp twinkling procedural stars
                    vec2 starUv = floor((p * vec2(1.0, uResolution.y / uResolution.x)) * 58.0);
                    float rnd = hash(starUv);
                    if (rnd > 0.992 && h > 0.14) {
                        float tw = 0.45 + 0.55 * sin(uTime * (2.2 + rnd * 4.5) + rnd * 91.0);
                        col += vec3(0.95, 0.96, 1.0) * tw * 0.65 * smoothstep(0.12, 0.5, h);
                    }

                    // Dynamic explosion sky flash illumination
                    float dist = length(p - uFlashPos);
                    float flash = exp(-dist * 2.4) * uFlashIntensity;
                    col += uFlashColor * flash;

                    gl_FragColor = vec4(col, 1.0);
                } else {
                    // Deep reflective midnight river below city skyline
                    float d = (uWaterline - p.y) / (uWaterline + 1.0);
                    vec3 nearShore = vec3(0.14, 0.09, 0.07);
                    vec3 deepWater = vec3(0.015, 0.032, 0.095);
                    vec3 col = mix(nearShore, deepWater, smoothstep(0.0, 0.85, d));

                    // Shimmering horizontal golden city light ripples
                    float rip = sin(p.y * 120.0 + uTime * 3.8 + sin(p.x * 16.0) * 1.4) * 0.5 + 0.5;
                    float rip2 = sin(p.y * 210.0 - uTime * 2.4 + p.x * 9.0) * 0.5 + 0.5;
                    float shimmer = rip * 0.6 + rip2 * 0.4;
                    float cityBand = exp(-d * 4.2) * (0.4 + 0.6 * abs(sin(p.x * 9.5)));
                    col += vec3(0.36, 0.24, 0.08) * cityBand * shimmer * 0.65;

                    // Reflected firework flash on water
                    float distX = abs(p.x - uFlashPos.x);
                    float reflFlash = exp(-distX * 3.4) * exp(-d * 2.0) * uFlashIntensity * (0.6 + 0.6 * shimmer);
                    col += uFlashColor * reflFlash;

                    gl_FragColor = vec4(col, 1.0);
                }
            }
        """

        private const val PARTICLE_VERTEX_SHADER = """
            attribute vec2 aPos;
            attribute vec4 aColor;
            attribute float aSize;
            uniform float uScale;
            varying vec4 vColor;
            void main() {
                gl_Position = vec4(aPos, 0.0, 1.0);
                gl_PointSize = clamp(aSize * uScale, 1.5, 160.0);
                vColor = aColor;
            }
        """

        private const val PARTICLE_FRAGMENT_SHADER = """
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
                    // Hot white center + wide soft Gaussian bloom halo
                    float halo = exp(-d * d * 4.4);
                    float core = exp(-d * d * 18.0);
                    vec3 rgb = vColor.rgb * halo + vec3(1.0, 0.98, 0.92) * core * 0.65;
                    gl_FragColor = vec4(rgb, vColor.a * halo);
                }
            }
        """

        private const val LINE_VERTEX_SHADER = """
            attribute vec2 aPos;
            attribute vec4 aColor;
            varying vec4 vColor;
            void main() {
                gl_Position = vec4(aPos, 0.0, 1.0);
                vColor = aColor;
            }
        """

        private const val LINE_FRAGMENT_SHADER = """
            precision mediump float;
            varying vec4 vColor;
            void main() {
                gl_FragColor = vColor;
            }
        """
    }
}
