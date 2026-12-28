package com.michael.apm_sdk.event

import org.json.JSONObject

/**
 *
 * Created by michael on 2026/12/25
 * Describe:
 */
data class ApmEvent (
    val type: String,
    val ts: Long,
    val payload: Map<String, Any?> = emptyMap()
){
    fun toJson(): String {
        val payloadJson = JSONObject()
        payload.forEach { k, v ->
            payloadJson.put(k, v ?: JSONObject.NULL)
        }
        return JSONObject()
            .put("v",1)
            .put("type", type)
            .put("ts", ts)
            .put("payload", payloadJson)
            .toString()
    }
}

interface EventSink {
    fun emit(event: ApmEvent)
}