package com.michael.apm_sdk.collect

import android.content.Context
import com.michael.apm_sdk.event.ApmEvent
import com.michael.apm_sdk.event.EventSink
import com.michael.apm_sdk.model.JankListener
import com.michael.apm_sdk.plugin.ApmPlugin
import com.michael.apm_sdk.store.EventStore

/**
 *
 * Created by michael on 2026/12/25
 * Describe:
 */
class JankPlugin(
    private val listener: JankListener,
    private val store: EventStore
) : ApmPlugin {

    override val id: String = "jank"

    private var watchDog: WatchDog? = null
    private var sink: EventSink? = null

    override fun onInit(context: Context, sink: EventSink) {
        this.sink = sink
    }


    override fun onStart() {
        watchDog?.stop()
        watchDog = WatchDog { event ->
            val apmEvent = ApmEvent(
                type = "jank",
                ts = event.timestampMs,
                payload = mapOf(
                    "intervalMs" to event.frameIntervalMs,
                    "droppedFrames" to event.droppedFrames,
                    "sdkCostMs" to event.sdkCostMs,
                    "stack" to event.mainThreadStack
                )
            )
            store.append(apmEvent)
            listener.onJank(event)
            sink?.emit(
                apmEvent
            )

        }.also { it.start() }
    }

    override fun onStop() {
        watchDog?.stop()
        watchDog = null
    }
}