package com.michael.apm_sdk

import android.content.Context

/**
 *
 * Created by michael on 2026/12/23
 * Describe:
 */
object Apm {
    private var detector: JankDetector? = null
    private var watchDog: WatchDog? = null

    private var store: EventStore? = null

    fun init(context: Context, listener: JankListener) {
        store = EventStore(context.applicationContext)
        watchDog?.stop()
        watchDog = WatchDog {
            event ->
            store?.append(event)
            listener.onJank(event)
        }.also { it.start() }

        // context 先留着，后面落盘、上报要用；这一课还不用
//        detector?.stop()
//        detector = JankDetector(listener = listener).also {
//            it.start()
//        }
    }

    fun stop(){
        watchDog?.stop()
        watchDog = null
    }
}