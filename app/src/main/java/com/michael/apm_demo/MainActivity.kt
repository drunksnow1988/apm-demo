package com.michael.apm_demo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.michael.apm_demo.ui.theme.ApmdemoTheme
import com.michael.apm_sdk.Apm

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Apm.init(applicationContext) { event ->
            Log.d("APM", "jank interval=${event.frameIntervalMs}ms sdkCost=${event.sdkCostMs}ms\n${event.mainThreadStack}")        }
        setContent {
            ApmdemoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(24.dp)) {
        Text(text = "APM SDK 验证")
        Button(onClick = { Thread.sleep(300) }) {
            Text("制造卡顿")
        }

        Button(onClick = { Apm.uploadNow() }) {
            Text("Upload")
        }

        Button(onClick = { throw RuntimeException("Crash Test") }) {
            Text("Crash")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ApmdemoTheme {
        Greeting()
    }
}