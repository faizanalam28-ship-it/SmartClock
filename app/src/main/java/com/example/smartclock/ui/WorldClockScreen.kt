package com.example.smartclock.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WorldClockScreen() {
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            currentTime = System.currentTimeMillis()
        }
    }

    val zones = listOf(
        "Islamabad" to "Asia/Karachi",
        "London" to "Europe/London",
        "New York" to "America/New_York",
        "Dubai" to "Asia/Dubai",
        "Tokyo" to "Asia/Tokyo"
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Spacer(modifier = Modifier.height(28.dp))
        Text("World Clock", fontSize = 36.sp, modifier = Modifier.padding(bottom = 16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(zones) { (city, zoneId) ->
                val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault()).apply {
                    timeZone = TimeZone.getTimeZone(zoneId)
                }
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(city, fontSize = 20.sp)
                        Text(sdf.format(Date(currentTime)), fontSize = 24.sp)
                    }
                }
            }
        }
    }
}
