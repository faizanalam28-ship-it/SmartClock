package com.example.smartclock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.smartclock.model.AlarmItem
import com.example.smartclock.model.RepeatMode

@Composable
fun AlarmEditDialog(
    initialAlarm: AlarmItem?,
    onDismiss: () -> Unit,
    onSave: (AlarmItem) -> Unit
) {
    var hour by remember { mutableIntStateOf(initialAlarm?.hour ?: 8) }
    var minute by remember { mutableIntStateOf(initialAlarm?.minute ?: 0) }
    var label by remember { mutableStateOf(initialAlarm?.label ?: "") }
    var repeatMode by remember { mutableStateOf(initialAlarm?.repeatMode ?: RepeatMode.MONTHLY_DATES) }
    var selectedWeekDays by remember { mutableStateOf(initialAlarm?.daysOfWeek ?: emptySet()) }
    var selectedMonthDates by remember { mutableStateOf(initialAlarm?.daysOfMonth ?: emptySet()) }
    var repeatEveryMonth by remember { mutableStateOf(initialAlarm?.repeatEveryMonth ?: true) }
    var snoozeEnabled by remember { mutableStateOf(initialAlarm?.snoozeEnabled ?: true) }
    var vibrate by remember { mutableStateOf(initialAlarm?.vibrate ?: true) }
    var soundEnabled by remember { mutableStateOf(initialAlarm?.soundEnabled ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initialAlarm == null) "New Alarm" else "Edit Alarm",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(onClick = { hour = (hour + 23) % 24 }) { Text("-") }
                    Text(String.format("%02d", hour), fontSize = 36.sp)
                    Button(onClick = { hour = (hour + 1) % 24 }) { Text("+") }
                    Text(":", fontSize = 36.sp)
                    Button(onClick = { minute = (minute + 59) % 60 }) { Text("-") }
                    Text(String.format("%02d", minute), fontSize = 36.sp)
                    Button(onClick = { minute = (minute + 1) % 60 }) { Text("+") }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = repeatMode == RepeatMode.WEEKLY,
                        onClick = { repeatMode = RepeatMode.WEEKLY },
                        label = { Text("Days of Week") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = repeatMode == RepeatMode.MONTHLY_DATES,
                        onClick = { repeatMode = RepeatMode.MONTHLY_DATES },
                        label = { Text("Dates of Month") },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (repeatMode == RepeatMode.WEEKLY) {
                    val days = listOf(1 to "S", 2 to "M", 3 to "T", 4 to "W", 5 to "T", 6 to "F", 7 to "S")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        days.forEach { (id, text) ->
                            val isSelected = selectedWeekDays.contains(id)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFEEEEEE))
                                    .clickable {
                                        selectedWeekDays = if (isSelected) selectedWeekDays - id else selectedWeekDays + id
                                    }
                            ) {
                                Text(
                                    text = text,
                                    color = if (isSelected) Color.White else Color.Black
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Select dates of the month:",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items((1..31).toList()) { day ->
                            val isSelected = selectedMonthDates.contains(day)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFEEEEEE))
                                    .clickable {
                                        selectedMonthDates = if (isSelected) selectedMonthDates - day else selectedMonthDates + day
                                    }
                            ) {
                                Text(
                                    text = day.toString(),
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White else Color.Black
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { repeatEveryMonth = !repeatEveryMonth }
                    ) {
                        Checkbox(
                            checked = repeatEveryMonth,
                            onCheckedChange = { repeatEveryMonth = it }
                        )
                        Text(
                            text = "Sound on these dates every month",
                            fontSize = 14.sp
                        )
                    }
                }

                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Alarm name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Alarm sound")
                    Switch(checked = soundEnabled, onCheckedChange = { soundEnabled = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Vibration")
                    Switch(checked = vibrate, onCheckedChange = { vibrate = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Snooze (5 min, 3 times)")
                    Switch(checked = snoozeEnabled, onCheckedChange = { snoozeEnabled = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val id = initialAlarm?.id ?: (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
                        onSave(
                            AlarmItem(
                                id = id,
                                hour = hour,
                                minute = minute,
                                label = label,
                                isEnabled = true,
                                repeatMode = repeatMode,
                                daysOfWeek = selectedWeekDays,
                                daysOfMonth = selectedMonthDates,
                                repeatEveryMonth = repeatEveryMonth,
                                snoozeEnabled = snoozeEnabled,
                                vibrate = vibrate,
                                soundEnabled = soundEnabled
                            )
                        )
                    }) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
