package com.michael.apm_sdk.upload

import android.media.metrics.Event
import com.michael.apm_sdk.store.EventStore
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 *
 * Created by michael on 2026/12/24
 * Describe:
 */
object Uploader {
    fun upload(store: EventStore, url: String){
        thread {
            val lines = store.readAll()
            if (lines.isEmpty()) return@thread
            try {
                val body = JSONObject()
                    .put("lines", JSONArray(lines))
                    .toString()

                val conn = URL(url).openConnection() as HttpURLConnection

                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                conn.outputStream.use { it.write(body.toByteArray()) }
                if (conn.responseCode == 200) {
                    store.clear()
                }

            } catch (e: Exception){
                e.printStackTrace()
                android.util.Log.e("APM", "upload failed", e)
            }
        }
    }
}