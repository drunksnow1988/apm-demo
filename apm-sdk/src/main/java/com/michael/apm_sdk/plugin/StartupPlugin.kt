package com.michael.apm_sdk.plugin

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import android.view.ViewTreeObserver
import com.michael.apm_sdk.event.ApmEvent
import com.michael.apm_sdk.event.EventSink
import com.michael.apm_sdk.store.EventStore

class StartupPlugin(private val store: EventStore) : ApmPlugin {

    override val id: String = "startup"

    private var initElapsedMs: Long = 0L
    private var reported = false
    private var sink: EventSink? = null

    override fun onInit(context: Context, sink: EventSink) {
        this.sink = sink
        initElapsedMs = SystemClock.elapsedRealtime()
        val app = context.applicationContext as? Application ?: return
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                attachFirstFrameListener(activity)
            }
            override fun onActivityStarted(activity: Activity) {
                attachFirstFrameListener(activity)
            }
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    private fun attachFirstFrameListener(activity: Activity) {
        if (reported) return
        val decorView = activity.window.decorView
        decorView.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (decorView.viewTreeObserver.isAlive) {
                    decorView.viewTreeObserver.removeOnPreDrawListener(this)
                }
                reportFirstFrame()
                return true
            }
        })
    }

    private fun reportFirstFrame() {
        if (reported) return
        reported = true
        val firstFrameMs = SystemClock.elapsedRealtime()
        val processStartMs = Process.getStartElapsedRealtime()
        val event = ApmEvent(
            type = "startup",
            ts = System.currentTimeMillis(),
            payload = mapOf(
                "totalMs" to (firstFrameMs - processStartMs),
                "beforeInitMs" to (initElapsedMs - processStartMs),
                "initToFirstFrameMs" to (firstFrameMs - initElapsedMs),
            )
        )
        runCatching { store.append(event) }
        sink?.emit(event)
    }

    override fun onStart() {}
    override fun onStop() {}
}