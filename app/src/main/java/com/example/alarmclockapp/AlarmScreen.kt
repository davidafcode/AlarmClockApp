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

data class AlarmItem(
    val id: Int,
    val time: String,
    val label: String,
    val isEnabled: Boolean
)

@Composable
fun AlarmScreen(innerPadding: PaddingValues) {
    // Lista de prueba para ver cómo queda
    var alarms by remember {
        mutableStateOf(
            listOf(
                AlarmItem(1, "07:30", "Despertador", true),
                AlarmItem(2, "09:00", "Gimnasio", false)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        // Lista de alarmas
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp)
        ) {
            items(alarms) { alarm ->
                AlarmCard(
                    alarm = alarm,
                    onToggle = { isChecked ->
                        // Actualiza el interruptor de la alarma tocada
                        alarms = alarms.map {
                            if (it.id == alarm.id) it.copy(isEnabled = isChecked) else it
                        }
                    }
                )
            }
        }
        FloatingActionButton(
            onClick = { /* TODO*/ },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Añadir alarma")
        }
    }
}

@Composable
fun AlarmCard(
    alarm: AlarmItem,
    onToggle: (Boolean) -> Unit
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
                Text(text= alarm.label, fontSize = 14.sp, color = myBackgroundColor)
            }
            Switch(
                checked = alarm.isEnabled,
                onCheckedChange = {nuevoEstado -> onToggle(nuevoEstado)}
            )
        }
    }
}