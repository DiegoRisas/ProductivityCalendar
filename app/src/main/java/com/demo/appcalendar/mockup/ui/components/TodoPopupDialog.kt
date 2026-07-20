package com.demo.appcalendar.mockup.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.demo.appcalendar.mockup.model.CalendarEvent
import com.demo.appcalendar.mockup.model.CalendarEventType
import com.demo.appcalendar.mockup.model.Task

/**
 * Panel flotante de TO-DO (75% de pantalla).
 * Muestra dos secciones:
 * 1. Calendar Tasks ([TO-DO] / [DONE]) — Tareas con fecha de Google Calendar.
 * 2. Inbox Tasks — Tareas sin fecha de Google Tasks.
 */
@Composable
fun TodoPopupDialog(
    calendarTasks: List<CalendarEvent>,
    inboxTasks: List<Task>,
    // Calendar Task callbacks
    onToggleCalendarTask: (Long) -> Unit,
    onDeleteCalendarTask: (Long) -> Unit,
    onAddItem: (String, Long?, Int?, Boolean, String?, String?, String?, String?, String?, String?, String?, String?) -> Unit,
    onUpdateEvent: (Long, String, Long?, Int?, Boolean, String?, String?, String?, String?, String?, String?, String?, String?) -> Unit,
    onGetReminder: suspend (Long) -> Int?,
    // Inbox Task callbacks
    onToggleInboxTask: (String) -> Unit,
    onDeleteInboxTask: (String) -> Unit,
    onAddInboxTask: (String) -> Unit,
    onUpdateInboxTask: (String, String, Long?, Int?, Boolean, String?) -> Unit,
    onDismissRequest: () -> Unit
) {
    // Estado para edición de Calendar Tasks
    var calendarTaskToEdit by remember { mutableStateOf<CalendarEvent?>(null) }
    var draftNewTaskTitle by remember { mutableStateOf<String?>(null) }

    // Estado para creación de Inbox Tasks
    var draftNewInboxTaskTitle by remember { mutableStateOf<String?>(null) }

    // Estado para edición de Inbox Tasks
    var inboxTaskToEdit by remember { mutableStateOf<Task?>(null) }
    var showCompletedTasks by remember { mutableStateOf(false) }

    // Hoisted text states for widgets to clear only on save
    var toDoInputText by remember { mutableStateOf("") }
    var inboxInputText by remember { mutableStateOf("") }

    // Diálogo para crear NUEVA tarea/evento
    draftNewTaskTitle?.let { title ->
        TaskDetailDialog(
            initialTitle = title,
            initialDeadlineMillis = null,
            initialReminderMinutes = null,
            initialIsTask = true,
            onDismiss = { draftNewTaskTitle = null },
            onSave = { newTitle, deadlineMillis, reminderMinutes, isTask, desc, loc, colorId, transp, vis, recur, atten, evType ->
                onAddItem(newTitle, deadlineMillis, reminderMinutes, isTask, desc, loc, colorId, transp, vis, recur, atten, evType)
                draftNewTaskTitle = null
                toDoInputText = "" // Clear input on save
            }
        )
    }

    draftNewInboxTaskTitle?.let { title ->
        val dummyTask = Task(id = "", title = title, isCompleted = false)
        PlannerTaskCompletionDialog(
            task = dummyTask,
            onDismiss = { draftNewInboxTaskTitle = null },
            onSave = { _, newTitle, newDeadlineMillis, isCompleted, newNotes ->
                onAddItem(newTitle, newDeadlineMillis, null, true, newNotes, null, null, null, null, null, null, null)
                draftNewInboxTaskTitle = null
                inboxInputText = "" // Clear input on save
            },
            onDelete = { draftNewInboxTaskTitle = null }
        )
    }

    // Diálogo para EDITAR Calendar Task existente
    calendarTaskToEdit?.let { event ->
        val reminderForEvent = remember(event.id) { mutableStateOf<Int?>(null) }
        androidx.compose.runtime.LaunchedEffect(event.id) {
            reminderForEvent.value = onGetReminder(event.id)
        }

        TaskDetailDialog(
            initialTitle = event.title,
            initialDeadlineMillis = event.startTime,
            initialReminderMinutes = reminderForEvent.value,
            initialIsTask = event.type == CalendarEventType.TASK_PENDING || event.type == CalendarEventType.TASK_COMPLETED,
            initialDescription = event.description,
            initialLocation = event.location,
            initialEventColorId = event.eventColorId,
            initialTransparency = event.transparency,
            initialVisibility = event.visibility,
            initialRecurrenceRules = event.recurrenceRules,
            initialAttendeesEmails = event.attendeesEmails,
            initialGoogleEventType = event.googleEventType,
            onDismiss = { calendarTaskToEdit = null },
            onSave = { newTitle, deadlineMillis, reminderMinutes, isTask, desc, loc, colorId, transp, vis, recur, atten, evType ->
                onUpdateEvent(event.id, newTitle, deadlineMillis, reminderMinutes, isTask, desc, loc, colorId, transp, vis, recur, atten, evType)
                calendarTaskToEdit = null
            }
        )
    }

    inboxTaskToEdit?.let { task ->
        PlannerTaskCompletionDialog(
            task = task,
            onDismiss = { inboxTaskToEdit = null },
            onSave = { taskId, newTitle, newDeadlineMillis, isCompleted, newNotes ->
                onUpdateInboxTask(taskId, newTitle, newDeadlineMillis, null, true, newNotes)
                if (isCompleted != task.isCompleted) {
                    onToggleInboxTask(taskId)
                }
            },
            onDelete = { taskId ->
                onDeleteInboxTask(taskId)
            }
        )
    }

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(if (isTablet) 0.95f else 1f)
                .fillMaxHeight(if (isTablet) 0.75f else 1f),
            shape = if (isTablet) androidx.compose.foundation.shape.RoundedCornerShape(16.dp) else androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Sección 1: Calendar Tasks (TO-DO Priorities)
                Text("📅 TAREAS CON FECHA (Calendar)", color = Color(0xFF4FC3F7), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                ToDoWidget(
                    calendarTasks = calendarTasks,
                    onToggleCalendarTask = onToggleCalendarTask,
                    onDeleteCalendarTask = onDeleteCalendarTask,
                    onCalendarTaskClick = { event -> calendarTaskToEdit = event },
                    onAddNewTaskRequest = { draftNewTaskTitle = it },
                    modifier = Modifier.weight(1f),
                    inputText = toDoInputText,
                    onInputTextChange = { toDoInputText = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Sección 2: Tasks (Google Tasks)
                Text("📥 TASKS (Google Tasks)", color = Color(0xFF81C784), fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                
                val filteredInboxTasks = remember(inboxTasks, showCompletedTasks) {
                    if (showCompletedTasks) inboxTasks else inboxTasks.filter { !it.isCompleted }
                }

                HabitsInboxWidget(
                    tasks = filteredInboxTasks,
                    onToggleTask = onToggleInboxTask,
                    onDeleteTask = onDeleteInboxTask,
                    onTaskClick = { task -> inboxTaskToEdit = task },
                    onAddNewTaskRequest = { draftNewInboxTaskTitle = it },
                    modifier = Modifier.weight(1f),
                    inputText = inboxInputText,
                    onInputTextChange = { inboxInputText = it }
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Botón dinámico para mostrar/ocultar tareas completadas en la parte inferior
                androidx.compose.material3.TextButton(
                    onClick = { showCompletedTasks = !showCompletedTasks },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFF81C784)
                    )
                ) {
                    Text(
                        text = if (showCompletedTasks) "Ocultar tareas completadas" else "Mostrar tareas completadas",
                        fontSize = 11.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                    )
                }
            }
        }
    }
}
