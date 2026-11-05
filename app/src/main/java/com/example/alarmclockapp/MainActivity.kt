package com.example.alarmclockapp

import androidx.compose.material3.Icon
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.runtime.mutableIntStateOf
import com.example.alarmclockapp.ui.theme.AlarmClockAppTheme
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlarmClockAppTheme {
                var selectedTab by remember {
                    mutableIntStateOf(0)}
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        BottomMenu(
                            selectedTab = selectedTab,
                            onTabSelected = {nuevoIndice -> selectedTab = nuevoIndice}
                        )
                    }
                ) { innerPadding ->
                    when (selectedTab) {
                        0 -> ClockScreen(innerPadding = innerPadding)
                        1 -> AlarmScreen(innerPadding = innerPadding)
                        2 -> TimerScreen ( innerPadding = innerPadding)
                        3 -> StopwatchScreen(innerPadding = innerPadding)

                    }
                }
            }
        }
    }
}





@Preview(showBackground = true)
@Composable
fun ClockScreen(innerPadding: PaddingValues = PaddingValues(0.dp)){
    /* LocalTime.now() sirve para leer la hora en el instante en el que se le llama
    * MutableStateOf() se encarga de avisar al motor de renderizado de cuando la variable
    * currentTime ha cambiado para que se redibuje
    * remember() se encarga de que la referencia en la RAM de la variable currentTime
    * no se borre, y se siga leyendo desde el mismo sitio. Sin esto, Compose inicializaría
    * la variable tod el rato en nuevas posiciones de memoria, y no se pintarían en
    * pantalla
    * por último, by es un atajo que hace que cuando lea o escriba en la variable
    * currentTime, se lea y escriba en currentTime.value. Es una tontería que simplemente
    * evita tener que escribir .value tod el rato (es decir, si asignasemos el código
    * directamente a la variable, la variable sería de tipo MutableState en lugar
    * de un LocalTime*/
    var currentTime by remember{ mutableStateOf(LocalTime.now()) }

    LaunchedEffect(Unit) {
        while(true) {
            currentTime = LocalTime.now()
            delay(1000L.milliseconds)
        }
    }

    val formatter = remember {DateTimeFormatter.ofPattern("HH:mm:ss")}
    val timeString = currentTime.format(formatter)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,

    ) {
        Text(
            text = stringResource(R.string.clock_title),
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFCFBABA)
            )
        Spacer(modifier = Modifier.height(60.dp))
        Text(text = timeString,
            fontSize = 60.sp,
            color = Color(0xFFCFBABA)
        )


    }
}

@Preview
@Composable
fun BottomMenu(
    selectedTab: Int = 0,
    onTabSelected: (Int) -> Unit = {}
) {
    NavigationBar (
    ){
        NavigationBarItem(
            icon = { Icon(imageVector = Icons.Default.Schedule, contentDescription = "Reloj")},
            label = { Text("Reloj") },
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) }
        )
        NavigationBarItem(
            icon = { Icon(imageVector = Icons.Default.Alarm, contentDescription = "Alarma")},
            label = { Text("Alarma") },
            selected = selectedTab == 1,
            onClick = { onTabSelected(1) }
        )
        NavigationBarItem(
            icon = {Icon(imageVector = Icons.Default.Timer, contentDescription = "Temporizador") },
            label = { Text("Temporizador") },
            selected = selectedTab == 2,
            onClick = { onTabSelected(2) }
        )
        NavigationBarItem(
            icon = {Icon(imageVector = Icons.Default.MoreTime, contentDescription = "Cronómetro") },
            label = { Text("Cronómetro") },
            selected = selectedTab == 3,
            onClick = { onTabSelected(3) }
        )
    }
}