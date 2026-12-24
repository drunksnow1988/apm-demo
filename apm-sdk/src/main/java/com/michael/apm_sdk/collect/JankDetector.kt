package com.michael.apm_sdk.collect

import android.os.Looper
import android.view.Choreographer
import com.michael.apm_sdk.model.JankEvent
import com.michael.apm_sdk.model.JankListener

/**
 *
 * Created by michael on 2026/12/23
 * Describe:
 */
class JankDetector(
    private val thresholdMs: Long = 100,
    private val listener: JankListener
) : Choreographer.FrameCallback {

    private var lastFrameTimeNanos: Long = 0L
    private var running = false

    fun start() {
        if ( running) return
        running = true
        lastFrameTimeNanos = 0
        Choreographer.getInstance().postFrameCallback(this)
    }

    fun stop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
    }
    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return

        val start = System.nanoTime()
        if (lastFrameTimeNanos != 0L) {
            val intervalMs = (frameTimeNanos - lastFrameTimeNanos) / 1_000_000
            if (intervalMs > thresholdMs) {
                val costMs = (System.nanoTime() - start) / 1_000_000
                val stack = Looper.getMainLooper().thread.stackTrace
                    .take(8)
                    .joinToString("\n") { "  at ${it.className}.${it.methodName}(${it.fileName}:${it.lineNumber})" }
                listener.onJank(
                    JankEvent(
                        frameIntervalMs = intervalMs,
                        droppedFrames = (intervalMs / 16.7).toInt(),
                        sdkCostMs = costMs,
                        timestampMs = System.currentTimeMillis(),
                        mainThreadStack = stack
                    )
                )
            }
        }
        lastFrameTimeNanos = frameTimeNanos
        Choreographer.getInstance().postFrameCallback(this)
    }
}