package com.michael.apm_sdk.collect

import android.os.Handler
import android.os.Looper
import com.michael.apm_sdk.model.JankEvent
import com.michael.apm_sdk.model.JankListener
import java.util.concurrent.atomic.AtomicLong

class WatchDog(
    private val thresholdMs: Long = 100,
    private val listener: JankListener
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val lastHeartbeat = AtomicLong(0)
    @Volatile private var running = false
    private var thread: Thread? = null

    fun start() {
        if (running) return
        running = true
        lastHeartbeat.set(System.currentTimeMillis())
        thread = Thread {
            while (running) {
                val sentAt = System.currentTimeMillis()
                mainHandler.post { lastHeartbeat.set(System.currentTimeMillis()) }
                Thread.sleep(thresholdMs)
                if (lastHeartbeat.get() < sentAt) {
                    // 心跳没被处理，主线程卡住，抓栈
                    val stack = Looper.getMainLooper().thread.stackTrace
                        .take(10)
                        .joinToString("\n") { "  at ${it.className}.${it.methodName}(${it.fileName}:${it.lineNumber})" }
                    listener.onJank(
                        JankEvent(
                            frameIntervalMs = System.currentTimeMillis() - sentAt,
                            droppedFrames = ((System.currentTimeMillis() - sentAt) / 16.7).toInt(),
                            sdkCostMs = 0,
                            timestampMs = System.currentTimeMillis(),
                            mainThreadStack = stack
                        )
                    )
                    while (running && lastHeartbeat.get() < sentAt) {
                        Thread.sleep(50)
                    }
                }
            }
        }.apply { name = "apm-watchdog"; isDaemon = true; start() }
    }

    fun stop() {
        running = false
        thread?.interrupt()
        thread = null
    }
}