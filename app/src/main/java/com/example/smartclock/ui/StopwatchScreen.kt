package com.example.smartclock.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun StopwatchScreen() {
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(running) {
        while (running) {
            delay(50L)
            elapsedMs += 50L
        }
    }

    val minutes = (elapsedMs / 60000) % 60
    val seconds = (elapsedMs / 1000) % 60
    val centiseconds = (elapsedMs % 1000) / 10

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = String.format("%02d:%02d.%02d", minutes, seconds, centiseconds),
            fontSize = 56.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { running = !running }) {
                Text(if (running) "Stop" else "Start")
            }
            OutlinedButton(onClick = {
                running = false
                elapsedMs = 0L
            }) {
                Text("Reset")
            }
        }
    }
}
