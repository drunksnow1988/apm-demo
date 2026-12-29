package com.michael.apm_sdk.plugin

import com.michael.apm_sdk.event.ApmEvent
import com.michael.apm_sdk.store.EventStore
import java.io.PrintWriter
import java.io.StringWriter

/**
 *
 * Created by michael on 2026/12/28
 * Describe:
 */
class CrashPlugin(private val store: EventStore) : ApmPlugin {

    override val id: String = "crash"

    private var previousHandler: Thread.UncaughtExceptionHandler ? = null
    private var installed = false

    override fun onInit(context: android.content.Context, sink: com.michael.apm_sdk.event.EventSink) {
        if (installed) return
     installed = true

        previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
          runCatching {
              val sw = StringWriter()
              throwable.printStackTrace(PrintWriter(sw))
              store.append(
                  ApmEvent(
                      type = "crash",
                      ts = System.currentTimeMillis(),
                      payload = mapOf(
                          "exception" to throwable.javaClass.name,
                          "message" to (throwable.message ?: ""),
                          "thread" to thread.name,
                          "stack" to sw.toString(),
                      )
                  )
              )
          }

            // Call the previous handler if it exists
            previousHandler?.uncaughtException(thread, throwable)
        }
    // No initialization needed for crash plugin
    }

    override fun onStart() {
        // No start logic needed for crash plugin
    }

    override fun onStop() {
        // No stop logic needed for crash plugin
    }
}