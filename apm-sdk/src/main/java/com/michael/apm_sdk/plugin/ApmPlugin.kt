package com.michael.apm_sdk.plugin

import android.content.Context
import com.michael.apm_sdk.event.EventSink

/**
 *
 * Created by michael on 2026/12/25
 * Describe:
 */
interface ApmPlugin {
    val id: String
    fun onInit(context: Context, sink: EventSink)
    fun onStart()
    fun onStop()
}