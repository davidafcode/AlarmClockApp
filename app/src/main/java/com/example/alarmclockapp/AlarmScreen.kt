package com.example.alarmclockapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.alarmclockapp.ui.theme.myBackgroundColor
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import com.example.alarmclockapp.receiver.AlarmReceiver
import java.util.Calendar
data class AlarmItem(
    val id: Int,
    val time: String,
    val label: String,
    val isEnabled: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen(innerPadding: PaddingValues) {
    val context = LocalContext.current
    // Lista de prueba para ver cómo queda
    var alarms by remember {
        mutableStateOf(
            listOf(
                AlarmItem(1, "07:30", "Despertador", true),
                AlarmItem(2, "09:00", "Gimnasio", false)
            )
        )
    }

    var showDialog by remember { mutableStateOf(false) }

    var alarmToDelete by remember { mutableStateOf<AlarmItem?>(null) }

    val timePickerState = rememberTimePickerState(
        initialHour = 8,
        initialMinute = 0,
        is24Hour = true
    )

    var labelInput by remember { mutableStateOf("Nueva alarma") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
        ) {
            items(alarms) { alarm ->
                AlarmCard(
                    alarm = alarm,
                    onToggle = { isChecked ->
                        alarms = alarms.map {
                            if (it.id == alarm.id) it.copy(isEnabled = isChecked) else it
                        }
                    },
                    onDeleteClick = {
                        alarmToDelete = alarm
                    }
                )
            }
        }

        FloatingActionButton(
            onClick = {
                labelInput = "Nueva alarma"
                showDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Añadir alarma")
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                confirmButton = {
                    TextButton(onClick = {
                        val hour = timePickerState.hour
                        val minute = timePickerState.minute

                        val formattedHour = String.format("%02d", hour)
                        val formattedMinute = String.format("%02d", minute)

                        val newAlarm = AlarmItem(
                            id = alarms.size + 1,
                            time = "$formattedHour:$formattedMinute",
                            label = labelInput,
                            isEnabled = true
                        )
                        alarms = alarms + newAlarm

                        val calendar = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, hour)
                            set(Calendar.MINUTE, minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                            if (timeInMillis <= System.currentTimeMillis()) {
                                add(Calendar.DAY_OF_YEAR, 1)
                            }
                        }

                        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                        val intent = Intent(context, AlarmReceiver::class.java)
                        val pendingIntent = PendingIntent.getBroadcast(
                            context,
                            newAlarm.id,
                            intent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )

                        try {
                            alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                calendar.timeInMillis,
                                pendingIntent
                            )
                        } catch (e: SecurityException) {
                            Log.e("AlarmScreen","Alarma bloqueada por seguridad (permisos y esas cosas)", e)
                        }

                        showDialog = false
                    }) {
                        Text("Aceptar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancelar")
                    }
                },
                title = { Text("Añadir alarma") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OutlinedTextField(
                            value = labelInput,
                            onValueChange = { labelInput = it },
                            label = { Text("Nombre de la alarma") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        TimePicker(state = timePickerState)
                    }
                }
            )
        }

        if (alarmToDelete != null) {
            AlertDialog(
                onDismissRequest = { alarmToDelete = null },
                confirmButton = {
                    TextButton(
                        onClick = {
                            alarms = alarms.filter { it.id != alarmToDelete?.id }
                            alarmToDelete = null
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error // <--- Aquí le dices al botón que use el color "error" de tu Theme.kt
                        )
                    ) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { alarmToDelete = null }) {
                        Text("Cancelar")
                    }
                },
                title = { Text("Eliminar alarma") },
                text = { Text("¿Estás seguro de que deseas eliminar esta alarma?") }
            )
        }
    }
}

@Composable
fun AlarmCard(
    alarm: AlarmItem,
    onToggle: (Boolean) -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = alarm.time, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = myBackgroundColor)
                Text(text = alarm.label, fontSize = 14.sp, color = myBackgroundColor)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = { nuevoEstado -> onToggle(nuevoEstado) }
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar alarma",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}