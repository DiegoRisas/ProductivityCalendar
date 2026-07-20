package com.demo.appcalendar.mockup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.appcalendar.mockup.model.CalendarEvent
import com.demo.appcalendar.mockup.model.CalendarEventType
import com.demo.appcalendar.mockup.model.Task
import java.time.LocalDate

/**
 * Representa un día individual en el Planner semanal.
 * Utiliza un diseño de lienzo híbrido con dos capas superpuestas:
 * - Capa Digital (Fondo): Bloques de colores de eventos AM/PM de Google Calendar (Solo lectura).
 * - Capa de Papel (Frontal): Un BasicTextField transparente multi-line para anotaciones libres.
 */
@Composable
fun PlannerDayRow(
    dayName: String,
    dateNumber: String,
    dateKey: LocalDate,
    noteContent: String,                                   // Contenido persistente de la nota local
    onNoteChange: (String) -> Unit,                        // Callback de guardado reactivo
    amEvents: List<CalendarEvent> = emptyList(),           // 00:00 - 13:59 → Gran Slot Izquierdo
    pmEvents: List<CalendarEvent> = emptyList(),           // 14:00 - 23:59 → Slot Derecho
    isEditable: Boolean = true,                            // Si es editable (en Home requiere lapiz activado)
    googleTasks: List<Task> = emptyList(),                 // Tareas de Google Tasks con fecha para mostrar puntitos azules
    showTasks: Boolean = true,
    showEvents: Boolean = true,
    onTaskClick: (Task) -> Unit = {},
    hasJournalEntry: Boolean = false,                      // Si el día tiene journal escrito
    onJournalClick: () -> Unit = {},                        // Callback al pulsar la luna
    showJournal: Boolean = true,
    showDayName: Boolean = true,
    showDateNumber: Boolean = true,
    amRatio: Float = 0.4f,
    amElements: List<String> = listOf("date", "tasks", "journal"),
    pmElements: List<String> = emptyList(),
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            // ─── CAPA DIGITAL (Fondo - Solo Lectura) ───
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.Top
            ) {
                // Zona AM (Background)
                DayZoneBackground(
                    weight = amRatio,
                    events = amEvents,
                    showEvents = showEvents,
                    showDividerLines = false,
                    elements = amElements,
                    showDayName = showDayName,
                    showDateNumber = showDateNumber,
                    showTasks = showTasks,
                    showJournal = showJournal,
                    googleTasks = googleTasks
                )

                // Zona PM (Background)
                DayZoneBackground(
                    weight = 1f - amRatio,
                    events = pmEvents,
                    showEvents = showEvents,
                    showDividerLines = true,
                    elements = pmElements,
                    showDayName = showDayName,
                    showDateNumber = showDateNumber,
                    showTasks = showTasks,
                    showJournal = showJournal,
                    googleTasks = googleTasks
                )
            }

            // ─── CAPA DE PAPEL (Frente - Escritura Interactiva) ───
            BasicTextField(
                value = noteContent,
                onValueChange = onNoteChange,
                enabled = isEditable,
                readOnly = !isEditable,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 4.dp, end = 4.dp, top = 2.dp),
                textStyle = TextStyle(
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                ),
                cursorBrush = SolidColor(Color(0xFFFFB74D)), // Cursor premium naranja
                singleLine = false
            )

            // ─── CAPA INTERACTIVA (Frente Superior - Botones) ───
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.Top
            ) {
                // Zona AM (Foreground)
                DayZoneForeground(
                    weight = amRatio,
                    elements = amElements,
                    showDayName = showDayName,
                    showDateNumber = showDateNumber,
                    showTasks = showTasks,
                    showJournal = showJournal,
                    googleTasks = googleTasks,
                    dayName = dayName,
                    dateNumber = dateNumber,
                    hasJournalEntry = hasJournalEntry,
                    onTaskClick = onTaskClick,
                    onJournalClick = onJournalClick
                )

                // Zona PM (Foreground)
                DayZoneForeground(
                    weight = 1f - amRatio,
                    elements = pmElements,
                    showDayName = showDayName,
                    showDateNumber = showDateNumber,
                    showTasks = showTasks,
                    showJournal = showJournal,
                    googleTasks = googleTasks,
                    dayName = dayName,
                    dateNumber = dateNumber,
                    hasJournalEntry = hasJournalEntry,
                    onTaskClick = onTaskClick,
                    onJournalClick = onJournalClick
                )
            }
        }
    }
}

@Composable
private fun RowScope.DayZoneBackground(
    weight: Float,
    events: List<CalendarEvent>,
    showEvents: Boolean,
    showDividerLines: Boolean,
    elements: List<String>,
    showDayName: Boolean,
    showDateNumber: Boolean,
    showTasks: Boolean,
    showJournal: Boolean,
    googleTasks: List<Task>
) {
    val visibleElements = elements.filter { id ->
        when (id) {
            "date" -> showDayName || showDateNumber
            "tasks" -> showTasks && googleTasks.isNotEmpty()
            "journal" -> showJournal
            else -> false
        }
    }

    Row(modifier = Modifier.weight(weight).fillMaxHeight()) {
        if (visibleElements.isNotEmpty()) {
            Spacer(modifier = Modifier.width(35.dp))
        }

        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            if (showDividerLines) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceEvenly) {
                    repeat(4) { HorizontalDivider(color = Color(0xFF262626), thickness = 1.dp) }
                }
            }
            if (showEvents) {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    events.take(4).forEach { EventBlock(it) }
                }
            }
        }
    }
}

@Composable
private fun RowScope.DayZoneForeground(
    weight: Float,
    elements: List<String>,
    showDayName: Boolean,
    showDateNumber: Boolean,
    showTasks: Boolean,
    showJournal: Boolean,
    googleTasks: List<Task>,
    dayName: String,
    dateNumber: String,
    hasJournalEntry: Boolean,
    onTaskClick: (Task) -> Unit,
    onJournalClick: () -> Unit
) {
    val visibleElements = elements.filter { id ->
        when (id) {
            "date" -> showDayName || showDateNumber
            "tasks" -> showTasks && googleTasks.isNotEmpty()
            "journal" -> showJournal
            else -> false
        }
    }

    Row(modifier = Modifier.weight(weight).fillMaxHeight()) {
        if (visibleElements.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .width(35.dp)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                visibleElements.forEach { id ->
                    when (id) {
                        "date" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (showDayName) {
                                Text(text = dayName, color = Color.LightGray, fontSize = 12.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                            if (showDateNumber) {
                                Text(text = dateNumber, color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                        "tasks" -> TaskDotsElement(googleTasks, onTaskClick)
                        "journal" -> JournalMoonElement(hasJournalEntry, onJournalClick)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TaskDotsElement(
    googleTasks: List<Task>,
    onTaskClick: (Task) -> Unit
) {
    var showTasksPopup by remember { mutableStateOf(false) }

    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    Box {
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable {
                    focusManager.clearFocus()
                    showTasksPopup = true
                }
                .padding(4.dp) // Mayor área de toque para stylus
        ) {
            googleTasks.forEach { _ ->
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color(0xFF2196F3), CircleShape)
                )
            }
        }

        if (showTasksPopup) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val popupOffset = with(density) {
                androidx.compose.ui.unit.IntOffset(30.dp.roundToPx(), (-10).dp.roundToPx())
            }
            Popup(
                alignment = Alignment.TopStart,
                offset = popupOffset,
                onDismissRequest = { showTasksPopup = false },
                properties = PopupProperties(focusable = true)
            ) {
                Box(modifier = Modifier.widthIn(max = 240.dp)) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF444444), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "TASKS",
                                color = Color(0xFFFFB74D), // Google Tasks premium color
                                fontSize = 11.sp,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                            googleTasks.forEach { task ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onTaskClick(task)
                                            showTasksPopup = false
                                        }
                                        .padding(vertical = 4.dp, horizontal = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 5.dp)
                                            .size(5.dp)
                                            .background(Color(0xFF2196F3), CircleShape)
                                    )
                                    Text(
                                        text = task.title,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        style = TextStyle(lineHeight = 15.sp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalMoonElement(
    hasJournalEntry: Boolean,
    onJournalClick: () -> Unit
) {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    Text(
        text = "🌙",
        fontSize = 14.sp,
        color = if (hasJournalEntry) Color.White else Color.White.copy(alpha = 0.35f),
        modifier = Modifier
            .clickable { 
                focusManager.clearFocus()
                onJournalClick() 
            }
            .padding(4.dp)
    )
}

/**
 * Bloque visual de un evento individual en el Planner.
 * - STANDARD_EVENT: Verde semi-transparente.
 * - TASK_PENDING ([TO-DO]): Azul semi-transparente.
 */
@Composable
private fun EventBlock(event: CalendarEvent) {
    val bgColor = when (event.type) {
        CalendarEventType.TASK_PENDING -> Color(0xFF1565C0) // Azul para [TO-DO]
        CalendarEventType.TASK_COMPLETED -> Color(0xFF424242) // Gris oscuro para completados
        else -> Color(0xFF1B5E20) // Verde para estándar
    }

    val textDecoration = if (event.type == CalendarEventType.TASK_COMPLETED) {
        androidx.compose.ui.text.style.TextDecoration.LineThrough
    } else {
        androidx.compose.ui.text.style.TextDecoration.None
    }

    val alphaBg = if (event.type == CalendarEventType.TASK_COMPLETED) 0.2f else 0.35f
    val alphaText = if (event.type == CalendarEventType.TASK_COMPLETED) 0.4f else 0.85f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
            .background(bgColor.copy(alpha = alphaBg), RoundedCornerShape(4.dp))
    ) {
        Text(
            text = event.title,
            color = Color.White.copy(alpha = alphaText),
            fontSize = 9.sp,
            maxLines = 1,
            textDecoration = textDecoration,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}
