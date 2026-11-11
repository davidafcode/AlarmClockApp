
package com.example.alarmclockapp

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.ui.graphics.Brush


@Composable
fun TimerScreen(innerPadding: PaddingValues) {

    var selectedSeconds by remember { mutableStateOf(300) }
    var remainingSeconds by remember { mutableStateOf(300) }
    var isRunning by remember { mutableStateOf(false) }

    // Cuenta regresiva
    LaunchedEffect(isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)

            if (remainingSeconds == 0) {
                isRunning = false
            }
        }
    }

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeText = "%02d:%02d".format(minutes, seconds)

    val backgroundColor = Color(0xFF080A09)
    val panelColor = Color(0xFF10130F)
    val accentColor = Color(0xFFFFA500)
    val textColor = Color(0xFFE9E9DF)
    val secondaryColor = Color(0xFF78D64B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(innerPadding)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {

        // Cabecera del sistema
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, accentColor)
                .padding(12.dp)
        ) {
            Text(
                text = "CHRONOS // TIME CONTROL",
                color = textColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "TEMPORAL MANAGEMENT SYSTEM",
                color = accentColor,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        }

        // Panel de tiempo
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(panelColor, CutCornerShape(16.dp))
                .border(
                    width = 2.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0xFFE85B12),
                            accentColor,
                            secondaryColor
                        )
                    ),
                    shape = CutCornerShape(16.dp)
                )
                .padding(vertical = 28.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TIME REMAINING",
                color = accentColor,
                fontSize = 13.sp,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            DigitalTimerDisplay(
                timeText = timeText,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when {
                    remainingSeconds == 0 -> "■ TIME COMPLETED"
                    isRunning -> "● COUNTDOWN ACTIVE"
                    remainingSeconds < selectedSeconds -> "Ⅱ SYSTEM PAUSED"
                    else -> "◆ SYSTEM STANDBY"},
                color = when {
                    remainingSeconds == 0 -> Color(0xFFFF3B30)
                    isRunning -> secondaryColor
                    remainingSeconds < selectedSeconds -> accentColor
                    else -> Color.Gray
                },
            )
        }

        // Ajuste del tiempo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ControlButton(
                text = "− 1 MIN",
                enabled = !isRunning && selectedSeconds >= 60
            ) {
                selectedSeconds -= 60
                remainingSeconds = selectedSeconds
            }

            Spacer(modifier = Modifier.width(16.dp))

            ControlButton(
                text = "+ 1 MIN",
                enabled = !isRunning && selectedSeconds < 5940
            ) {
                selectedSeconds += 60
                remainingSeconds = selectedSeconds
            }
        }

        // Controles principales
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (remainingSeconds > 0) {
                        isRunning = !isRunning
                    }
                },
                enabled = remainingSeconds > 0,
                modifier = Modifier.weight(1f).height(55.dp),
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor
                )
            ) {
                Text(
                    text = if (isRunning) "PAUSE" else "START",
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = {
                    isRunning = false
                    remainingSeconds = selectedSeconds
                },
                modifier = Modifier.weight(1f).height(55.dp),
                shape = RectangleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = panelColor,
                    contentColor = textColor
                ),
                border = BorderStroke(1.dp, accentColor)
            ) {
                Text(
                    text = "RESET",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Información técnica
        Text(
            text = "INTERNAL CONTROL SYSTEM // CHRONOS V1.0",
            color = Color.Gray,
            fontSize = 9.sp,
            letterSpacing = 1.sp
        )
    }
}


@Composable
fun ControlButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = CutCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF171A14),
            contentColor = Color(0xFFFFA500),
            disabledContainerColor = Color(0xFF10130F),
            disabledContentColor = Color.DarkGray
        ),
        border = BorderStroke(
            1.dp,
            if (enabled) Color(0xFFFFA500)
            else Color.DarkGray
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}

// DISPLAY DIGITAL DE SIETE SEGMENTOS
@Composable
fun DigitalTimerDisplay(
    timeText: String,
    modifier: Modifier = Modifier
) {
    val activeColor = Color(0xFFFFA500)
    val inactiveColor = Color(0xFF292719)

    val digits = mapOf(
        '0' to listOf(true, true, true, true, true, true, false),
        '1' to listOf(false, true, true, false, false, false, false),
        '2' to listOf(true, true, false, true, true, false, true),
        '3' to listOf(true, true, true, true, false, false, true),
        '4' to listOf(false, true, true, false, false, true, true),
        '5' to listOf(true, false, true, true, false, true, true),
        '6' to listOf(true, false, true, true, true, true, true),
        '7' to listOf(true, true, true, false, false, false, false),
        '8' to listOf(true, true, true, true, true, true, true),
        '9' to listOf(true, true, true, true, false, true, true)
    )

    Canvas(modifier = modifier) {
        val digitWidth = size.width * 0.17f
        val digitHeight = size.height * 0.76f
        val gap = size.width * 0.035f
        val colonWidth = size.width * 0.05f

        val totalWidth = digitWidth * 4 + gap * 4 + colonWidth
        val startX = (size.width - totalWidth) / 2f
        val startY = (size.height - digitHeight) / 2f

        val stroke = digitWidth * 0.12f
        val inset = stroke / 2f

        fun drawSegment(
            x1: Float,
            y1: Float,
            x2: Float,
            y2: Float,
            active: Boolean
        ) {
            drawLine(
                color = if (active) activeColor else inactiveColor,
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = stroke,
                cap = StrokeCap.Butt
            )
        }

        fun drawDigit(character: Char, x: Float) {
            val segments = digits[character] ?: return

            val left = x + inset
            val right = x + digitWidth - inset
            val top = startY + inset
            val middle = startY + digitHeight / 2f
            val bottom = startY + digitHeight - inset

            drawSegment(
                left + stroke, top,
                right - stroke, top, segments[0]
            )

            drawSegment(
                right, top + stroke,
                right, middle - stroke, segments[1]
            )

            drawSegment(
                right, middle + stroke,
                right, bottom - stroke, segments[2]
            )

            drawSegment(
                left + stroke, bottom,
                right - stroke, bottom, segments[3]
            )

            drawSegment(
                left, middle + stroke,
                left, bottom - stroke, segments[4]
            )

            drawSegment(
                left, top + stroke,
                left, middle - stroke, segments[5]
            )

            drawSegment(
                left + stroke, middle,
                right - stroke, middle, segments[6]
            )
        }

        var x = startX

        timeText.forEach { character ->
            if (character.isDigit()) {
                drawDigit(character, x)
                x += digitWidth + gap
            } else if (character == ':') {
                val radius = stroke * 0.45f
                val centerX = x + colonWidth / 2f

                drawCircle(
                    color = activeColor,
                    radius = radius,
                    center = Offset(
                        centerX,
                        startY + digitHeight * 0.32f
                    )
                )

                drawCircle(
                    color = activeColor,
                    radius = radius,
                    center = Offset(
                        centerX,
                        startY + digitHeight * 0.68f
                    )
                )

                x += colonWidth + gap
            }
        }
    }
}

