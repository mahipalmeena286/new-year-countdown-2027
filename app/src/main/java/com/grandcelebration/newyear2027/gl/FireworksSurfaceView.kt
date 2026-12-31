package com.grandcelebration.newyear2027.gl

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import com.grandcelebration.newyear2027.model.TargetFps

/**
 * Interactive GLSurfaceView hosting the true 3D fireworks & sky lantern engine.
 */
class FireworksSurfaceView(
    context: Context,
    val simulation: FireworksSimulation,
    onFpsMeasured: ((Int) -> Unit)? = null
) : GLSurfaceView(context) {

    val renderer: FireworksRenderer

    init {
        setEGLContextClientVersion(2)
        preserveEGLContextOnPause = true
        renderer = FireworksRenderer(simulation, onFpsMeasured)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    fun setTargetFps(target: TargetFps) {
        renderer.targetFps = target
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
        return false
    }
}
