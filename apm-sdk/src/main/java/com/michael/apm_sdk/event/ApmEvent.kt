package com.michael.apm_sdk.event

/**
 *
 * Created by michael on 2026/12/25
 * Describe:
 */
data class ApmEvent (
    val type: String,
    val ts: Long,
    val payload: Map<String, Any?> = emptyMap()
)

interface EventSink {
    fun emit(event: ApmEvent)
}