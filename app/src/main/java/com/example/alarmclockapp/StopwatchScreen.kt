
package com.example.alarmclockapp

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val ChronosBlack = Color(0xFF26001B)
private val ChronosAmber = Color(0xFF6D55B5)
private val ChronosOrange = Color(0xFF6D55B5)
private val ChronosGreen = Color(0xFF8B78B8)
private val ChronosWhite = Color(0xFFECE5EF)

@Composable
fun StopwatchScreen(innerPadding: PaddingValues) {

    var isRunning by remember { mutableStateOf(false) }
    var elapsedTime by remember { mutableLongStateOf(0L) }
    var startTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            elapsedTime = SystemClock.elapsedRealtime() - startTime
            delay(30L)
        }
    }

    val hours = (elapsedTime / 3_600_000).toInt()
    val minutes = ((elapsedTime / 60_000) % 60).toInt()
    val seconds = ((elapsedTime / 1_000) % 60).toInt()
    val centiseconds = ((elapsedTime % 1_000) / 10).toInt()

    val timeText = String.format(
        "%02d:%02d:%02d",
        hours, minutes, seconds
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(ChronosBlack)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // CABECERA CHRONOS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(ChronosAmber, ChronosGreen, ChronosAmber)
                    )
                )
                .padding(2.dp)
                .background(ChronosBlack)
                .padding(14.dp)
        ) {
            Text(
                text = "CRONÓMETRO",
                color = ChronosWhite,
                fontSize = 25.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 20.sp
            )

            Text(
                text = "SISTEMA DE CONTROL DEL TIEMPO /  CRONÓMETRO",
                color = ChronosAmber,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // PANEL PRINCIPAL DEL CRONOMETRO
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    BorderStroke(
                        2.dp,
                        Brush.horizontalGradient(
                            listOf(ChronosOrange, ChronosAmber, ChronosGreen)
                        )
                    ),
                    CutCornerShape(16.dp)
                )
                .background(Color(0xFFECE5EF))
                .padding(vertical = 28.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "CRONÓMETRO",
                color = ChronosAmber,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Text(
                text = "TIEMPO TRANSCURRIDO",
                color = ChronosWhite,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(25.dp))

            DigitalTimerDisplay(
                timeText = "$timeText:${centiseconds.toString().padStart(2, '0')}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            )

            Text(
                text = "CENTÉSIMAS  ${centiseconds.toString().padStart(2, '0')}",
                color = ChronosGreen,
                fontSize = 11.sp,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(25.dp))

            // INDICADORES DEL SISTEMA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatusIndicator(
                    label = "MODO",
                    value = if (isRunning) "ACTIVO" else "ESPERA",
                    color = ChronosAmber
                )

                StatusIndicator(
                    label = "SISTEMA",
                    value = "EN LÍNEA",
                    color = ChronosGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // CONTROLES
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (isRunning) {
                        elapsedTime = SystemClock.elapsedRealtime() - startTime
                        isRunning = false
                    } else {
                        startTime = SystemClock.elapsedRealtime() - elapsedTime
                        isRunning = true
                    }
                },
                modifier = Modifier.weight(1f).height(58.dp),
                shape = CutCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChronosOrange,
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = if (isRunning) "PAUSA" else "INICIAR",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp
                )
            }

            Button(
                onClick = {
                    isRunning = false
                    elapsedTime = 0L
                    startTime = 0L
                },
                modifier = Modifier.weight(1f).height(58.dp),
                shape = CutCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF252A25),
                    contentColor = ChronosWhite
                ),
                border = BorderStroke(1.dp, ChronosAmber)
            ) {
                Text(
                    text = "REINICIAR",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "CRONOMETRO  /  SISTEMA DE PRECISIÓN",
            color = ChronosGreen,
            fontSize = 9.sp,
            letterSpacing = 1.2.sp
        )
    }
}

@Composable
private fun StatusIndicator(
    label: String,
    value: String,
    color: Color
) {
    Column(
        modifier = Modifier
            .border(1.dp, color, CutCornerShape(5.dp))
            .padding(horizontal = 16.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = ChronosWhite,
            fontSize = 9.sp
        )

        Text(
            text = value,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
