package com.example.smartclock.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smartclock.model.AlarmItem
import com.example.smartclock.model.RepeatMode
import com.example.smartclock.util.AlarmScheduler
import java.util.Locale

@Composable
fun AlarmScreen() {
    val context = LocalContext.current
    var alarms by remember {
        mutableStateOf(
            listOf(
                AlarmItem(
                    id = 1,
                    hour = 9,
                    minute = 0,
                    label = "Pay Rent",
                    repeatMode = RepeatMode.MONTHLY_DATES,
                    daysOfMonth = setOf(1, 15),
                    repeatEveryMonth = true
                )
            )
        )
    }
    var showDialog by remember { mutableStateOf(false) }
    var editingAlarm by remember { mutableStateOf<AlarmItem?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingAlarm = null
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Alarm")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "Alarm",
                fontSize = 36.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(alarms, key = { it.id }) { alarm ->
                    AlarmCard(
                        alarm = alarm,
                        onToggle = { enabled ->
                            alarms = alarms.map {
                                if (it.id == alarm.id) {
                                    val updated = it.copy(isEnabled = enabled)
                                    if (enabled) AlarmScheduler.schedule(context, updated)
                                    else AlarmScheduler.cancel(context, updated.id)
                                    updated
                                } else it
                            }
                        },
                        onClick = {
                            editingAlarm = alarm
                            showDialog = true
                        },
                        onDelete = {
                            AlarmScheduler.cancel(context, alarm.id)
                            alarms = alarms.filterNot { it.id == alarm.id }
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        AlarmEditDialog(
            initialAlarm = editingAlarm,
            onDismiss = { showDialog = false },
            onSave = { saved ->
                alarms = if (editingAlarm == null) {
                    alarms + saved
                } else {
                    alarms.map { if (it.id == saved.id) saved else it }
                }
                if (saved.isEnabled) AlarmScheduler.schedule(context, saved)
                showDialog = false
            }
        )
    }
}

@Composable
private fun AlarmCard(
    alarm: AlarmItem,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val timeText = String.format(Locale.getDefault(), "%02d:%02d", alarm.hour, alarm.minute)
    val dayNames = mapOf(1 to "Sun", 2 to "Mon", 3 to "Tue", 4 to "Wed", 5 to "Thu", 6 to "Fri", 7 to "Sat")
    val repeatSummary = when (alarm.repeatMode) {
        RepeatMode.WEEKLY -> {
            if (alarm.daysOfWeek.isEmpty()) "Once"
            else alarm.daysOfWeek.sorted().joinToString(", ") { dayNames[it] ?: "" }
        }
        RepeatMode.MONTHLY_DATES -> {
            val dates = alarm.daysOfMonth.sorted().joinToString(", ")
            val suffix = if (alarm.repeatEveryMonth) " (Every month)" else " (This month only)"
            if (dates.isEmpty()) "No dates selected" else "Dates: $dates$suffix"
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = timeText, fontSize = 32.sp, fontWeight = FontWeight.Light)
                if (alarm.label.isNotEmpty()) {
                    Text(text = alarm.label, fontSize = 14.sp, color = Color.DarkGray)
                }
                Text(
                    text = repeatSummary,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                }
                Switch(checked = alarm.isEnabled, onCheckedChange = onToggle)
            }
        }
    }
}
