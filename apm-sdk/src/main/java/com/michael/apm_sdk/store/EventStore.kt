package com.michael.apm_sdk.store

import android.content.Context
import com.michael.apm_sdk.event.ApmEvent
import com.michael.apm_sdk.model.JankEvent
import java.io.File

/**
 *
 * Created by michael on 2026/12/24
 * Describe:
 */
class EventStore(context: Context) {
    private val file = File(context.filesDir, "apm_events.log")

    @Synchronized
    fun readAll(): List<String> =
        if (file.exists()) file.readLines() else emptyList()

    @Synchronized
    fun clear(){
        if (file.exists()) file.writeText("")
    }

    @Synchronized
    fun append(event: ApmEvent) {
        file.appendText(event.toJson() + "\n")
    }
}