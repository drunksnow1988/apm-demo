package com.michael.apm_sdk

import android.content.Context
import com.michael.apm_sdk.collect.JankDetector
import com.michael.apm_sdk.collect.WatchDog
import com.michael.apm_sdk.model.JankListener
import com.michael.apm_sdk.store.EventStore
import com.michael.apm_sdk.upload.Uploader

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
        watchDog = WatchDog { event ->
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

    fun uploadNow() {
        store?.let { Uploader.upload(it, "http://10.0.2.2:3001/api/apm/events") }
    }
}