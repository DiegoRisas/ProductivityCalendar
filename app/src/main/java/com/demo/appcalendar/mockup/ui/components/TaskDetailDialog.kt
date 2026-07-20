package com.demo.appcalendar.mockup.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailDialog(
    initialTitle: String,
    initialDeadlineMillis: Long?,
    initialReminderMinutes: Int?,
    initialIsTask: Boolean = false,
    initialDescription: String? = null,
    initialLocation: String? = null,
    initialEventColorId: String? = null,
    initialTransparency: String? = null,
    initialVisibility: String? = null,
    initialRecurrenceRules: String? = null,
    initialAttendeesEmails: String? = null,
    initialGoogleEventType: String? = null,
    onDismiss: () -> Unit,
    onSave: (String, Long?, Int?, Boolean, String?, String?, String?, String?, String?, String?, String?, String?) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var deadlineMillis by remember { mutableStateOf(initialDeadlineMillis) }
    var reminderMinutes by remember(initialReminderMinutes) { mutableStateOf(initialReminderMinutes ?: (24 * 60)) }
    var isTaskTodo by remember { mutableStateOf(initialIsTask) }
    
    var description by remember { mutableStateOf(initialDescription ?: "") }
    var location by remember { mutableStateOf(initialLocation ?: "") }
    var eventType by remember { mutableStateOf(initialGoogleEventType ?: "default") }
    var visibility by remember { mutableStateOf(initialVisibility ?: "default") }
    var transparency by remember { mutableStateOf(initialTransparency ?: "opaque") }
    var recurrence by remember { mutableStateOf(initialRecurrenceRules ?: "") }
    var attendees by remember { mutableStateOf(initialAttendeesEmails ?: "") }
    
    var showAdvancedOptions by remember { mutableStateOf(false) }
    var showCustomReminderDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    val deadlineText = remember(deadlineMillis) {
        deadlineMillis?.let {
            val cal = Calendar.getInstance().apply { timeInMillis = it }
            "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)} " +
            "${String.format("%02d", cal.get(Calendar.HOUR_OF_DAY))}:${String.format("%02d", cal.get(Calendar.MINUTE))}"
        } ?: "No asignada (Inbox)"
    }

    if (showCustomReminderDialog) {
        var customAmount by remember { mutableStateOf("") }
        var customUnit by remember { mutableStateOf("Minutos") }

        AlertDialog(
            onDismissRequest = { showCustomReminderDialog = false },
            title = { Text("Recordatorio personalizado", color = Color.White) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = customAmount,
                        onValueChange = { if (it.all { char -> char.isDigit() }) customAmount = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        placeholder = { Text("Ej: 2", color = Color.Gray) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    var unitExpanded by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { unitExpanded = true }) {
                            Text(customUnit, color = Color(0xFFFFB74D))
                        }
                        DropdownMenu(
                            expanded = unitExpanded, 
                            onDismissRequest = { unitExpanded = false },
                            modifier = Modifier.background(Color(0xFF2C2C2C))
                        ) {
                            listOf("Minutos", "Horas", "Días").forEach { unit ->
                                DropdownMenuItem(
                                    text = { Text(unit, color = Color.White) }, 
                                    onClick = { customUnit = unit; unitExpanded = false }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = customAmount.toIntOrNull() ?: 0
                    if (amt > 0) {
                        val mins = when (customUnit) {
                            "Minutos" -> amt
                            "Horas" -> amt * 60
                            "Días" -> amt * 24 * 60
                            else -> amt
                        }
                        reminderMinutes = mins
                    }
                    showCustomReminderDialog = false
                }) {
                    Text("Guardar", color = Color(0xFFFFB74D))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomReminderDialog = false }) {
                    Text("Cancelar", color = Color.Gray)
                }
            },
            containerColor = Color(0xFF2C2C2C)
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) { /* No hacer nada para evitar cierre accidental */ },
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(if (isTablet) 0.95f else 1f)
                    .fillMaxHeight(if (isTablet) 0.85f else 1f)
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ) { /* Consumir clics en la tarjeta para que no caigan al fondo */ },
            shape = if (isTablet) RoundedCornerShape(16.dp) else RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2C2C2C))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isTaskTodo) "📝 DETALLES DE TAREA (TO-DO)" else "📅 DETALLES DE EVENTO",
                        color = Color(0xFFFFB74D),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Box(
                        modifier = Modifier
                            .background(
                                if (isTaskTodo) Color(0xFF1565C0).copy(alpha = 0.2f) else Color(0xFF2E7D32).copy(alpha = 0.2f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isTaskTodo) "SINC. TASKS" else "SINC. CALENDAR",
                            color = if (isTaskTodo) Color(0xFF64B5F6) else Color(0xFF81C784),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título de la actividad", color = Color.Gray, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFB74D),
                        unfocusedBorderColor = Color(0xFF2C2C2C),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFFFFB74D)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Date Picker row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF222222))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Fecha y Hora", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(deadlineText, color = Color.White, fontSize = 12.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (deadlineMillis != null) {
                            TextButton(
                                onClick = { deadlineMillis = null },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE57373))
                            ) {
                                Text("Quitar", fontSize = 11.sp)
                            }
                        }
                        Button(
                            onClick = {
                                val cal = Calendar.getInstance()
                                if (deadlineMillis != null) cal.timeInMillis = deadlineMillis!!
                                
                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        val timeCal = Calendar.getInstance()
                                        if (deadlineMillis != null) timeCal.timeInMillis = deadlineMillis!!
                                        
                                        TimePickerDialog(
                                            context,
                                            { _, hourOfDay, minute ->
                                                val finalCal = Calendar.getInstance()
                                                finalCal.set(year, month, dayOfMonth, hourOfDay, minute)
                                                deadlineMillis = finalCal.timeInMillis
                                            },
                                            timeCal.get(Calendar.HOUR_OF_DAY),
                                            timeCal.get(Calendar.MINUTE),
                                            true
                                        ).show()
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2C)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text("Elegir", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                if (deadlineMillis != null) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF222222))
                            .clickable { isTaskTodo = !isTaskTodo }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⚡", fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                            Column {
                                Text("Es una tarea (To-Do)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Aparecerá en Prioridades", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                        Checkbox(
                            checked = isTaskTodo,
                            onCheckedChange = { isTaskTodo = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFFFFB74D),
                                uncheckedColor = Color.Gray,
                                checkmarkColor = Color.Black
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Reminder Picker
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF222222))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔔", fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                            Column {
                                Text("Recordatorio", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Notificación de Calendario", color = Color.Gray, fontSize = 10.sp)
                            }
                        }

                        var reminderExpanded by remember { mutableStateOf(false) }
                        val reminderText = when (reminderMinutes) {
                            -1 -> "Sin recordatorio"
                            0 -> "A la hora"
                            15 -> "15 min antes"
                            30 -> "30 min antes"
                            60 -> "1 hora antes"
                            24 * 60 -> "1 día antes"
                            else -> {
                                if (reminderMinutes % (24 * 60) == 0) "${reminderMinutes / (24 * 60)} días antes"
                                else if (reminderMinutes % 60 == 0) "${reminderMinutes / 60} horas antes"
                                else "$reminderMinutes min antes"
                            }
                        }

                        Box {
                            TextButton(onClick = { reminderExpanded = true }) {
                                Text(reminderText, color = Color(0xFFFFB74D), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            DropdownMenu(
                                expanded = reminderExpanded,
                                onDismissRequest = { reminderExpanded = false },
                                modifier = Modifier.background(Color(0xFF2C2C2C))
                            ) {
                                val options = listOf(
                                    -1 to "Sin recordatorio",
                                    0 to "A la hora",
                                    15 to "15 min antes",
                                    30 to "30 min antes",
                                    60 to "1 hora antes",
                                    24 * 60 to "1 día antes",
                                    -2 to "Personalizado..."
                                )
                                options.forEach { (minutes, text) ->
                                    DropdownMenuItem(
                                        text = { Text(text, color = Color.White) },
                                        onClick = { 
                                            if (minutes == -2) {
                                                showCustomReminderDialog = true
                                                reminderExpanded = false
                                            } else {
                                                reminderMinutes = minutes
                                                reminderExpanded = false 
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Toggle Opciones Avanzadas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAdvancedOptions = !showAdvancedOptions }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showAdvancedOptions) "Ocultar Opciones Avanzadas" else "Opciones Avanzadas",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = if (showAdvancedOptions) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expandir/Contraer",
                        tint = Color.Gray
                    )
                }

                if (showAdvancedOptions) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Description
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción", color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFB74D),
                            unfocusedBorderColor = Color(0xFF2C2C2C),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = Color(0xFFFFB74D)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Location
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Ubicación", color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFB74D),
                            unfocusedBorderColor = Color(0xFF2C2C2C),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = Color(0xFFFFB74D)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Attendees
                    OutlinedTextField(
                        value = attendees,
                        onValueChange = { attendees = it },
                        label = { Text("Invitados (Emails separados por coma)", color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFB74D),
                            unfocusedBorderColor = Color(0xFF2C2C2C),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = Color(0xFFFFB74D)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dropdowns de configuración (Recurrencia, Visibilidad, Tipo)
                    var recurrenceExpanded by remember { mutableStateOf(false) }
                    val recurrenceMap = mapOf(
                        "" to "No se repite",
                        "RRULE:FREQ=DAILY" to "Diariamente",
                        "RRULE:FREQ=WEEKLY" to "Semanalmente",
                        "RRULE:FREQ=MONTHLY" to "Mensualmente",
                        "RRULE:FREQ=YEARLY" to "Anualmente"
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Repetición:", color = Color.White, fontSize = 12.sp)
                        Box {
                            TextButton(onClick = { recurrenceExpanded = true }) {
                                Text(recurrenceMap[recurrence] ?: "Personalizada", color = Color(0xFFFFB74D), fontSize = 12.sp)
                            }
                            DropdownMenu(
                                expanded = recurrenceExpanded,
                                onDismissRequest = { recurrenceExpanded = false },
                                modifier = Modifier.background(Color(0xFF2C2C2C))
                            ) {
                                recurrenceMap.forEach { (rule, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label, color = Color.White) },
                                        onClick = { recurrence = rule; recurrenceExpanded = false }
                                    )
                                }
                            }
                        }
                    }

                    var visibilityExpanded by remember { mutableStateOf(false) }
                    val visibilityMap = mapOf("default" to "Por Defecto", "public" to "Público", "private" to "Privado")
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Visibilidad:", color = Color.White, fontSize = 12.sp)
                        Box {
                            TextButton(onClick = { visibilityExpanded = true }) {
                                Text(visibilityMap[visibility] ?: "Por Defecto", color = Color(0xFFFFB74D), fontSize = 12.sp)
                            }
                            DropdownMenu(
                                expanded = visibilityExpanded,
                                onDismissRequest = { visibilityExpanded = false },
                                modifier = Modifier.background(Color(0xFF2C2C2C))
                            ) {
                                visibilityMap.forEach { (key, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label, color = Color.White) },
                                        onClick = { visibility = key; visibilityExpanded = false }
                                    )
                                }
                            }
                        }
                    }

                    var eventTypeExpanded by remember { mutableStateOf(false) }
                    val eventTypeMap = mapOf("default" to "Estándar", "focusTime" to "Tiempo de Concentración", "outOfOffice" to "Fuera de la Oficina")
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tipo de Evento:", color = Color.White, fontSize = 12.sp)
                        Box {
                            TextButton(onClick = { eventTypeExpanded = true }) {
                                Text(eventTypeMap[eventType] ?: "Estándar", color = Color(0xFFFFB74D), fontSize = 12.sp)
                            }
                            DropdownMenu(
                                expanded = eventTypeExpanded,
                                onDismissRequest = { eventTypeExpanded = false },
                                modifier = Modifier.background(Color(0xFF2C2C2C))
                            ) {
                                eventTypeMap.forEach { (key, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label, color = Color.White) },
                                        onClick = { eventType = key; eventTypeExpanded = false }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar", color = Color.Gray, fontSize = 12.sp)
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { 
                            val finalReminder = if (deadlineMillis == null || reminderMinutes == -1) null else reminderMinutes
                            val finalIsTask = if (deadlineMillis != null) isTaskTodo else false
                            val finalDesc = description.takeIf { it.isNotBlank() }
                            val finalLoc = location.takeIf { it.isNotBlank() }
                            val finalAtten = attendees.takeIf { it.isNotBlank() }
                            val finalRecur = recurrence.takeIf { it.isNotBlank() }
                            
                            onSave(title, deadlineMillis, finalReminder, finalIsTask, finalDesc, finalLoc, null, transparency, visibility, finalRecur, finalAtten, eventType)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB74D)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Guardar", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        } // Cierra el Box
    }
}
