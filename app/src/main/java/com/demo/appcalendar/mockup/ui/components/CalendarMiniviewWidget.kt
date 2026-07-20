package com.demo.appcalendar.mockup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth

/**
 * Vista compacta del mes con heatmap de carga y botones de navegación.
 *
 * - Cada día muestra puntos debajo según la cantidad de eventos:
 *   0 → sin punto, 1-2 → 1 punto verde, 3-4 → 2 puntos amarillos, 5+ → 3 puntos rojos.
 * - Tocar un día ejecuta [onDayClick] (Time Travel al Planner).
 * - Botones ◀ / ▶ navegan al mes anterior/siguiente y llaman [onMonthChanged]
 *   para que el padre recargue los datos del heatmap.
 * - Cuando [yearMonth] cambia externamente (ej. desde el Planner), el widget se resetea
 *   a mostrar ese mes.
 */
@Composable
fun CalendarMiniviewWidget(
    yearMonth: YearMonth,
    eventCountByDay: Map<LocalDate, Int> = emptyMap(),
    onDayClick: (LocalDate) -> Unit = {},
    onMonthChanged: (YearMonth) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Estado local del mes mostrado (puede diferir del yearMonth externo por navegación)
    var displayedYearMonth by remember(yearMonth) { mutableStateOf(yearMonth) }

    // Cuando el mes cambia (por botones), notificar al padre para que cargue heatmap data
    LaunchedEffect(displayedYearMonth) {
        onMonthChanged(displayedYearMonth)
    }

    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color.DarkGray)
            .padding(8.dp)
    ) {
        Column {
            // Header: ◀ MES AÑO ▶
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "◀",
                    color = Color(0xFF4FC3F7),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { 
                            focusManager.clearFocus()
                            displayedYearMonth = displayedYearMonth.minusMonths(1) 
                        }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )

                Text(
                    text = "${displayedYearMonth.month.name} ${displayedYearMonth.year}",
                    color = Color.White,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "▶",
                    color = Color(0xFF4FC3F7),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { 
                            focusManager.clearFocus()
                            displayedYearMonth = displayedYearMonth.plusMonths(1) 
                        }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            // Días de la semana
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                    Text(text = it, color = Color.Gray, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Cuadrícula dinámica de fechas
            val firstDayOfMonth = displayedYearMonth.atDay(1)
            val daysInMonth = displayedYearMonth.lengthOfMonth()
            // DayOfWeek.value: 1 = Lunes, 7 = Domingo
            val offset = firstDayOfMonth.dayOfWeek.value - 1
            
            var currentDay = 1
            val today = LocalDate.now()
            
            Column {
                for (row in 0 until 6) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        for (col in 0 until 7) {
                            val isCurrentMonthDay = (row == 0 && col >= offset) || (row > 0 && currentDay <= daysInMonth)
                            if (isCurrentMonthDay) {
                                val date = displayedYearMonth.atDay(currentDay)
                                val isToday = date == today
                                val color = if (isToday) Color(0xFF4FC3F7) else Color.White
                                val eventCount = eventCountByDay[date] ?: 0
                                
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { 
                                            focusManager.clearFocus()
                                            onDayClick(date) 
                                        }
                                        .padding(vertical = 1.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = currentDay.toString(),
                                        color = color,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    // Heatmap: puntos debajo del número
                                    HeatmapDots(eventCount)
                                }
                                currentDay++
                            } else {
                                // Espacio vacío
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                    if (currentDay > daysInMonth) break
                }
            }
        }
    }
}

/**
 * Renderiza puntos de heatmap según la cantidad de eventos:
 * - 0: nada
 * - 1-2: 1 punto verde
 * - 3-4: 2 puntos amarillos
 * - 5+: 3 puntos rojos
 */
@Composable
private fun HeatmapDots(eventCount: Int) {
    if (eventCount == 0) {
        // Placeholder para mantener la altura consistente
        Spacer(modifier = Modifier.height(6.dp))
        return
    }

    val dotCount: Int
    val dotColor: Color

    when {
        eventCount <= 2 -> {
            dotCount = 1
            dotColor = Color(0xFF66BB6A) // Verde
        }
        eventCount <= 4 -> {
            dotCount = 2
            dotColor = Color(0xFFFFCA28) // Amarillo
        }
        else -> {
            dotCount = 3
            dotColor = Color(0xFFEF5350) // Rojo
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally),
        modifier = Modifier.height(6.dp)
    ) {
        repeat(dotCount) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(dotColor.copy(alpha = 0.7f))
            )
        }
    }
}
