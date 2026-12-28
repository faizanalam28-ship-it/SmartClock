package com.example.smartclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.smartclock.ui.AlarmScreen
import com.example.smartclock.ui.StopwatchScreen
import com.example.smartclock.ui.TimerScreen
import com.example.smartclock.ui.WorldClockScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val oneUiColors = lightColorScheme(
                primary = Color(0xFF2B65EC),
                background = Color(0xFFF2F2F2),
                surface = Color.White
            )
            MaterialTheme(colorScheme = oneUiColors) {
                var selectedTab by remember { mutableIntStateOf(0) }
                val tabs = listOf("Alarm", "World Clock", "Stopwatch", "Timer")
                val icons = listOf(
                    Icons.Default.Alarm,
                    Icons.Default.Public,
                    Icons.Default.Timer,
                    Icons.Default.HourglassEmpty
                )

                Scaffold(
                    bottomBar = {
                        NavigationBar(containerColor = Color(0xFFF2F2F2)) {
                            tabs.forEachIndexed { index, title ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    icon = { Icon(icons[index], contentDescription = title) },
                                    label = { Text(title) }
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        when (selectedTab) {
                            0 -> AlarmScreen()
                            1 -> WorldClockScreen()
                            2 -> StopwatchScreen()
                            3 -> TimerScreen()
                        }
                    }
                }
            }
        }
    }
}
