package com.grandcelebration.newyear2027.gl

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent

/**
 * Interactive GLSurfaceView hosting the real-time 3D fireworks engine.
 * Tapping anywhere in the sky launches a firework toward that point.
 */
class FireworksSurfaceView(
    context: Context,
    val simulation: FireworksSimulation
) : GLSurfaceView(context) {

    val renderer: FireworksRenderer

    init {
        setEGLContextClientVersion(2)
        preserveEGLContextOnPause = true
        renderer = FireworksRenderer(simulation)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val ndcX = (event.x / width.coerceAtLeast(1)) * 2f - 1f
            val ndcY = 1f - (event.y / height.coerceAtLeast(1)) * 2f
            if (ndcY > -0.4f) {
                queueEvent {
                    simulation.launchInteractiveBurst(ndcX, ndcY)
                }
            }
        }
        // Let sibling overlays still receive taps if desired
        return false
    }
}
