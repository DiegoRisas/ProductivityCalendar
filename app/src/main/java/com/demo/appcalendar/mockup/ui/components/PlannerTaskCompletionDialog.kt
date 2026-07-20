package com.demo.appcalendar.mockup.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.demo.appcalendar.mockup.model.Task
import java.util.Calendar

/**
 * Diálogo interactivo premium que permite ver, editar, completar y eliminar
 * una tarea directamente desde la vista del planificador semanal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerTaskCompletionDialog(
    task: Task,
    onDismiss: () -> Unit,
    onSave: (taskId: String, newTitle: String, newDeadlineMillis: Long?, isCompleted: Boolean, newNotes: String?) -> Unit,
    onDelete: (taskId: String) -> Unit
) {
    var title by remember { mutableStateOf(task.title) }
    var notes by remember { mutableStateOf(task.notes ?: "") }
    var isCompleted by remember { mutableStateOf(task.isCompleted) }
    var deadlineMillis by remember { mutableStateOf(task.deadlineMillis) }
    var showAdvanced by remember { mutableStateOf(task.notes != null && task.notes!!.isNotBlank()) }

    val context = LocalContext.current

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    val deadlineText = remember(deadlineMillis) {
        deadlineMillis?.let {
            val cal = Calendar.getInstance().apply { timeInMillis = it }
            "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
        } ?: "Sin fecha límite"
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
                    .fillMaxWidth(if (isTablet) 0.9f else 1f)
                    .then(if (isTablet) Modifier.wrapContentHeight() else Modifier.fillMaxHeight(1f))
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
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DETALLE DE TAREA",
                        color = Color(0xFFFFB74D),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Status Badge
                    Box(
                        modifier = Modifier
                            .background(
                                if (isCompleted) Color(0xFF2E7D32).copy(alpha = 0.2f) else Color(0xFF1565C0).copy(alpha = 0.2f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isCompleted) "COMPLETADA" else "PENDIENTE",
                            color = if (isCompleted) Color(0xFF81C784) else Color(0xFF64B5F6),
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
                    label = { Text("Título de la tarea", color = Color.Gray, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFB74D),
                        unfocusedBorderColor = Color(0xFF2C2C2C),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFFFFB74D)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Toggle Advanced Options
                TextButton(
                    onClick = { showAdvanced = !showAdvanced },
                    modifier = Modifier.align(Alignment.Start),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(if (showAdvanced) "− Ocultar Notas" else "+ Añadir Notas", color = Color(0xFFFFB74D), fontSize = 11.sp)
                }

                if (showAdvanced) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notas Adicionales", color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFFB74D),
                            unfocusedBorderColor = Color(0xFF2C2C2C),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = Color(0xFFFFB74D)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp, max = 200.dp),
                        maxLines = 10
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Toggle Completion Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF222222))
                        .clickable { isCompleted = !isCompleted }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📥", fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                        Column {
                            Text("Estado de Finalización", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                if (isCompleted) "Finalizada (Se ocultará del planificador)" else "Pendiente (Visible en el día asignado)",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = { isCompleted = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFFFFB74D),
                            uncheckedColor = Color.Gray,
                            checkmarkColor = Color.Black
                        )
                    )
                }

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
                        Text("Fecha Límite", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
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
                                        val selectedCal = Calendar.getInstance().apply {
                                            set(year, month, dayOfMonth, 12, 0, 0) // default noon
                                        }
                                        deadlineMillis = selectedCal.timeInMillis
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
                            Text("Cambiar", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Bottom actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Delete Button (Left side)
                    TextButton(
                        onClick = { 
                            onDelete(task.id)
                            onDismiss()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE57373))
                    ) {
                        Text("🗑️ Eliminar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancelar", color = Color.Gray, fontSize = 12.sp)
                        }
                        
                        Button(
                            onClick = {
                                onSave(task.id, title, deadlineMillis, isCompleted, notes.takeIf { it.isNotBlank() })
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB74D)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Guardar", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        } // Cierra el Box
    }
}
