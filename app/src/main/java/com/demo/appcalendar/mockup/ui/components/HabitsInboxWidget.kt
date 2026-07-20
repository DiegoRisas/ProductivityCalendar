package com.demo.appcalendar.mockup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.appcalendar.mockup.model.Task

/**
 * Widget de Inbox / Habits.
 * Muestra las tareas de Google Tasks que NO tienen fecha (Inbox puro).
 * Permite crear, completar y eliminar tareas rápidas sin fecha.
 * Si el usuario toca una tarea y le asigna fecha desde el detalle,
 * el ViewModel se encarga de migrarla a Google Calendar con prefijo [TO-DO].
 */
@Composable
fun HabitsInboxWidget(
    tasks: List<Task>,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onTaskClick: (Task) -> Unit,
    onAddNewTaskRequest: (String) -> Unit,
    modifier: Modifier = Modifier,
    inputText: String? = null,
    onInputTextChange: ((String) -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color.DarkGray)
            .padding(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text("TASKS", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(tasks) { task ->
                    val textColor = if (task.isCompleted) Color.Gray else Color(0xFF64B5F6) // Azul
                    val textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E1E1E), RoundedCornerShape(4.dp))
                            .padding(end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = { onToggleTask(task.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color.DarkGray,
                                uncheckedColor = Color.Gray,
                                checkmarkColor = Color.Black
                            )
                        )

                        Text(
                            text = task.title,
                            color = textColor,
                            fontSize = 11.sp,
                            textDecoration = textDecoration,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onTaskClick(task) }
                                .padding(vertical = 4.dp)
                        )

                        Text(
                            text = "X",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clickable { onDeleteTask(task.id) }
                                .padding(4.dp)
                        )
                    }
                }
            }

            // Campo de Input rápido (sin fecha → Inbox)
            var localText by remember { mutableStateOf("") }
            val currentText = inputText ?: localText
            val onTextChange = { newVal: String ->
                if (onInputTextChange != null) {
                    onInputTextChange(newVal)
                } else {
                    localText = newVal
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .background(Color(0xFF1A1A1A), RoundedCornerShape(4.dp))
                    .border(1.dp, Color.DarkGray, RoundedCornerShape(4.dp))
                    .padding(8.dp)
            ) {
                BasicTextField(
                    value = currentText,
                    onValueChange = onTextChange,
                    textStyle = TextStyle(color = Color.White, fontSize = 11.sp),
                    cursorBrush = SolidColor(Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (currentText.isNotBlank()) {
                                onAddNewTaskRequest(currentText)
                            }
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (currentText.isEmpty()) {
                    Text("Añadir tarea rápida...", color = Color.DarkGray, fontSize = 11.sp)
                }
            }
        }
    }
}
