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

    fun init(context: Context, listener: JankListener) {
        watchDog?.stop()
        watchDog = WatchDog(listener = listener).also { it.start() }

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