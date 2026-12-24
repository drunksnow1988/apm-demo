package com.michael.apm_sdk.store

import android.content.Context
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
    fun append(event: JankEvent){
        val line = "${event.timestampMs}|${event.frameIntervalMs}|${event.droppedFrames}|${event.sdkCostMs}|${event.mainThreadStack.replace("\n", "\\n")}\n"
        file.appendText(line)
    }

    @Synchronized
    fun readAll(): List<String> =
        if (file.exists()) file.readLines() else emptyList()

    @Synchronized
    fun clear(){
        if (file.exists()) file.writeText("")
    }
}