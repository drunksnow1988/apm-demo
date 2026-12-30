package com.michael.apm_sdk

import android.content.Context
import android.util.Log
import com.michael.apm_sdk.collect.JankPlugin
import com.michael.apm_sdk.event.ApmEvent
import com.michael.apm_sdk.event.EventSink
import com.michael.apm_sdk.model.JankListener
import com.michael.apm_sdk.plugin.ApmPlugin
import com.michael.apm_sdk.plugin.CrashPlugin
import com.michael.apm_sdk.plugin.StartupPlugin
import com.michael.apm_sdk.store.EventStore
import com.michael.apm_sdk.upload.Uploader

object Apm {
    private val plugins = mutableListOf<ApmPlugin>()
    private var store: EventStore? = null
    private var appContext: Context? = null

    private val sink = object : EventSink {
        override fun emit(event: ApmEvent) {
            Log.d("Apm", event.toJson())
        }
    }

    fun register(plugin: ApmPlugin) {
        if (plugins.any { it.id == plugin.id }) return
        plugins.add(plugin)
        appContext?.let { ctx ->
            runCatching { plugin.onInit(ctx, sink) }
            runCatching { plugin.onStart() }
        }
    }

    fun init(context: Context, listener: JankListener) {
        val ctx = context.applicationContext
        appContext = ctx
        val eventStore = EventStore(ctx)
        store = eventStore
        register(JankPlugin(listener, eventStore))
        register(CrashPlugin(eventStore))
        register(StartupPlugin(eventStore))
        uploadNow()
    }

    fun stop() {
        plugins.forEach { runCatching { it.onStop() } }
        plugins.clear()
    }

    fun uploadNow() {
        store?.let { Uploader.upload(it, "http://10.0.2.2:3001/api/apm/events") }
    }
}