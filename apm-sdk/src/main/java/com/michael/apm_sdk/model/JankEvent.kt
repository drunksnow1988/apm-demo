package com.michael.apm_sdk.model

/**
 *
 * Created by michael on 2026/12/23
 * Describe:
 */
data class JankEvent (
    val frameIntervalMs: Long,   // 这一帧实际间隔
    val droppedFrames: Int,      // 估算掉帧数
    val sdkCostMs: Long,         // SDK 回调自身耗时，自证用
    val timestampMs: Long,
    val mainThreadStack: String
)


fun interface JankListener {
    fun onJank(event: JankEvent)
}
