package com.demo.appcalendar.mockup.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.demo.appcalendar.mockup.model.DailyJournal

/**
 * Preguntas de reflexión diaria.
 * Hardcodeadas como constantes. En el futuro, se pueden mover a SharedPreferences
 * para permitir personalización por usuario.
 */
object JournalQuestions {
    val QUESTION_1 = "¿En qué momento de hoy te sentiste más presente y en ti mismo?"
    val QUESTION_2 = "¿Qué he hecho hoy, por pequeño que sea, que pueda celebrar?"
    val QUESTION_3 = "¿Qué dice esto de mí? ¿Qué valor mío asocio a esa celebración? ¿Por qué es importante celebrar eso para mí?"
}

/**
 * Modal Zen de reflexión diaria.
 * Fondo oscurecido, diálogo minimalista sin distracciones, 3 preguntas de journaling.
 * Pregunta 2 incluye opción de ver tareas completadas del día como helper.
 */
@Composable
fun DailyJournalDialog(
    dateKey: String,
    displayDate: String,
    existingJournal: DailyJournal?,
    completedTasks: List<String>,
    onSave: (answer1: String, answer2: String, answer3: String, selectedTask: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var answer1 by remember(dateKey) { mutableStateOf(existingJournal?.answer1Presence ?: "") }
    var answer2 by remember(dateKey) { mutableStateOf(existingJournal?.answer2Celebration ?: "") }
    var answer3 by remember(dateKey) { mutableStateOf(existingJournal?.answer3Value ?: "") }
    var selectedTask by remember(dateKey) { mutableStateOf(existingJournal?.selectedTaskTitle) }
    var showCompletedTasks by remember { mutableStateOf(false) }

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = true, // Set to true to avoid Compose focus bug, we handle outside clicks manually
            usePlatformDefaultWidth = false
        )
    ) {
        // Fondo oscurecido fullscreen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.85f))
                .clickable(
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ) { /* No hacer nada para evitar cierre accidental */ },
            contentAlignment = Alignment.Center
        ) {
            // Card central zen
            Box(
                modifier = Modifier
                    .then(if (isTablet) Modifier.widthIn(max = 520.dp) else Modifier.fillMaxWidth(1f))
                    .fillMaxHeight(if (isTablet) 0.85f else 1f)
                    .clip(if (isTablet) RoundedCornerShape(24.dp) else RoundedCornerShape(0.dp))
                    .background(Color(0xFF1A1A1A))
                    .border(1.dp, Color(0xFF2A2A2A), if (isTablet) RoundedCornerShape(24.dp) else RoundedCornerShape(0.dp))
                    .clickable(
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ) { /* Interceptar clicks para no cerrar al tocar la card */ }
                    .padding(28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Header: Luna + Fecha
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🌙",
                            fontSize = 32.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = displayDate,
                            color = Color(0xFFFFD54F),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Reflexión del día",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontStyle = FontStyle.Italic
                        )
                    }

                    HorizontalDivider(color = Color(0xFF2A2A2A), thickness = 1.dp)

                    // Pregunta 1
                    JournalQuestionSection(
                        questionNumber = 1,
                        questionText = JournalQuestions.QUESTION_1,
                        answer = answer1,
                        onAnswerChange = { answer1 = it }
                    )

                    HorizontalDivider(color = Color(0xFF2A2A2A), thickness = 1.dp)

                    // Pregunta 2 (con helper de tareas completadas)
                    JournalQuestionSection(
                        questionNumber = 2,
                        questionText = JournalQuestions.QUESTION_2,
                        answer = answer2,
                        onAnswerChange = { answer2 = it }
                    )

                    // Helper: Tareas completadas del día
                    if (completedTasks.isNotEmpty()) {
                        Text(
                            text = if (showCompletedTasks) "▾ Ocultar tareas completadas" else "💡 Ver lo que he completado hoy",
                            color = Color(0xFFFFB74D).copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clickable { showCompletedTasks = !showCompletedTasks }
                                .padding(start = 4.dp, top = 2.dp)
                        )

                        AnimatedVisibility(
                            visible = showCompletedTasks,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                completedTasks.forEach { taskTitle ->
                                    val isSelected = selectedTask == taskTitle
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSelected) Color(0xFFFFD54F).copy(alpha = 0.15f)
                                                else Color(0xFF252525)
                                            )
                                            .border(
                                                1.dp,
                                                if (isSelected) Color(0xFFFFD54F).copy(alpha = 0.4f)
                                                else Color(0xFF333333),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                selectedTask = if (isSelected) null else taskTitle
                                                // Concatenar al texto de answer2 si no está ya
                                                if (!isSelected && !answer2.contains(taskTitle)) {
                                                    answer2 = if (answer2.isBlank()) taskTitle
                                                    else "$answer2, $taskTitle"
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "✓",
                                                color = Color(0xFF4CAF50),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = taskTitle,
                                                color = Color.White.copy(alpha = 0.85f),
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFF2A2A2A), thickness = 1.dp)

                    // Pregunta 3
                    JournalQuestionSection(
                        questionNumber = 3,
                        questionText = JournalQuestions.QUESTION_3,
                        answer = answer3,
                        onAnswerChange = { answer3 = it }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Footer: Botones
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                    ) {
                        // Cancelar
                        Text(
                            text = "Cancelar",
                            color = Color.Gray,
                            fontSize = 14.sp,
                            modifier = Modifier
                                .clickable { onDismiss() }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )

                        // Guardar
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFB74D))
                                .clickable {
                                    onSave(answer1, answer2, answer3, selectedTask)
                                    onDismiss()
                                }
                                .padding(horizontal = 24.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Guardar",
                                color = Color.Black,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Sección individual de pregunta con campo de respuesta.
 */
@Composable
private fun JournalQuestionSection(
    questionNumber: Int,
    questionText: String,
    answer: String,
    onAnswerChange: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "$questionNumber.",
                color = Color(0xFFFFD54F),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = questionText,
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                lineHeight = 18.sp
            )
        }
        OutlinedTextField(
            value = answer,
            onValueChange = onAnswerChange,
            placeholder = {
                Text(
                    text = "Responde aquí",
                    color = Color.Gray.copy(alpha = 0.4f),
                    fontSize = 13.sp
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 80.dp),
            textStyle = TextStyle(
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFFFD54F).copy(alpha = 0.5f),
                unfocusedBorderColor = Color(0xFF333333),
                cursorColor = Color(0xFFFFD54F),
                focusedContainerColor = Color(0xFF151515),
                unfocusedContainerColor = Color(0xFF151515)
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = false,
            minLines = 3
        )
    }
}
