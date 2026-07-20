package com.demo.appcalendar.mockup.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.appcalendar.mockup.model.CalendarEvent
import com.demo.appcalendar.mockup.model.CalendarEventType
import com.demo.appcalendar.mockup.model.ShoppingItem
import com.demo.appcalendar.mockup.model.Task
import java.time.LocalDate
import java.time.YearMonth

/**
 * Panel derecho del Dashboard Semanal con renderizado dinámico de columnas, toggles de visibilidad,
 * posiciones configurables y weights/tamaños de widgets personalizables desde Ajustes.
 */
@Composable
fun WeeklyDashboard(
    calendarTasks: List<CalendarEvent>,
    inboxTasks: List<Task>,
    shoppingItems: List<ShoppingItem>,
    currentYearMonth: YearMonth,
    eventCountByDay: Map<LocalDate, Int>,
    isFullDashboard: Boolean,
    onToggleCalendarTask: (Long) -> Unit,
    onDeleteCalendarTask: (Long) -> Unit,
    onAddItem: (String, Long?, Int?, Boolean, String?, String?, String?, String?, String?, String?, String?, String?) -> Unit,
    onUpdateEvent: (Long, String, Long?, Int?, Boolean, String?, String?, String?, String?, String?, String?, String?, String?) -> Unit,
    onGetReminder: suspend (Long) -> Int?,
    onToggleInboxTask: (String) -> Unit,
    onDeleteInboxTask: (String) -> Unit,
    onAddInboxTask: (String) -> Unit,
    onUpdateInboxTask: (String, String, Long?, Int?, Boolean, String?) -> Unit,
    onToggleShoppingItem: (String) -> Unit,
    onDeleteShoppingItem: (String) -> Unit,
    onAddShoppingItem: (String) -> Unit,
    onDayClick: (LocalDate) -> Unit,
    onMonthChanged: (YearMonth) -> Unit,
    dashboardViewModel: com.demo.appcalendar.mockup.viewmodel.DashboardViewModel,
    modifier: Modifier = Modifier
) {
    // Estado para edición de Calendar Tasks
    var calendarTaskToEdit by remember { mutableStateOf<CalendarEvent?>(null) }
    var draftNewTaskTitle by remember { mutableStateOf<String?>(null) }

    // Estado para creación de Inbox Tasks
    var draftNewInboxTaskTitle by remember { mutableStateOf<String?>(null) }

    // Estado para edición de Inbox Tasks
    var inboxTaskToEdit by remember { mutableStateOf<Task?>(null) }

    // Hoisted text states for widgets to clear only on save
    var toDoInputText by remember { mutableStateOf("") }
    var inboxInputText by remember { mutableStateOf("") }

    // 1. Toggles de visibilidad del repositorio
    val showCalendar by dashboardViewModel.showWidgetCalendar.collectAsState()
    val showTasks by dashboardViewModel.showWidgetTasks.collectAsState()
    val showNotes by dashboardViewModel.showWidgetNotes.collectAsState()
    val showSchedule by dashboardViewModel.showWidgetSchedule.collectAsState()
    val showTodo by dashboardViewModel.showWidgetTodo.collectAsState()
    val showShopping by dashboardViewModel.showWidgetShopping.collectAsState()

    // 2. Distribución de columnas (Layout strings)
    val homeCol1 by dashboardViewModel.homeColumn1.collectAsState()
    val homeCol2 by dashboardViewModel.homeColumn2.collectAsState()
    val dashCol1 by dashboardViewModel.dashColumn1.collectAsState()
    val dashCol2 by dashboardViewModel.dashColumn2.collectAsState()
    val dashCol3 by dashboardViewModel.dashColumn3.collectAsState()

    // 3. Pesos/Tamaños de widgets
    val wTasks by dashboardViewModel.weightTasks.collectAsState()
    val wNotes by dashboardViewModel.weightNotes.collectAsState()
    val wTodo by dashboardViewModel.weightTodo.collectAsState()
    val wSchedule by dashboardViewModel.weightSchedule.collectAsState()
    val wShopping by dashboardViewModel.weightShopping.collectAsState()

    // Diálogos de Creación/Edición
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

    calendarTaskToEdit?.let { event ->
        val reminderForEvent = remember(event.id) { mutableStateOf<Int?>(null) }
        LaunchedEffect(event.id) {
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

    draftNewInboxTaskTitle?.let { title ->
        val dummyTask = Task(id = "", title = title, isCompleted = false)
        PlannerTaskCompletionDialog(
            task = dummyTask,
            onDismiss = { draftNewInboxTaskTitle = null },
            onSave = { _, newTitle, newDeadlineMillis, isCompleted, newNotes ->
                // onAddItem maneja tanto eventos con fecha como tareas Inbox puras si la fecha es null
                onAddItem(newTitle, newDeadlineMillis, null, true, newNotes, null, null, null, null, null, null, null)
                draftNewInboxTaskTitle = null
                inboxInputText = "" // Clear input on save
            },
            onDelete = { draftNewInboxTaskTitle = null }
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

    // Composable interno para renderizar dinámicamente el contenido de una columna
    @Composable
    fun DynamicWidgetColumn(
        layoutString: String,
        columnModifier: Modifier = Modifier,
        isHomeMode: Boolean
    ) {
        val widgetIds = layoutString.split(",").filter { it.isNotBlank() }
        val activeWidgets = widgetIds.filter { id ->
            when (id) {
                "calendar" -> showCalendar
                "tasks" -> showTasks
                "notes" -> showNotes
                "schedule" -> showSchedule
                "todo" -> showTodo
                "shopping" -> showShopping
                else -> false
            }
        }

        Column(
            modifier = columnModifier.fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            activeWidgets.forEach { id ->
                when (id) {
                    "calendar" -> {
                        CalendarMiniviewWidget(
                            yearMonth = currentYearMonth,
                            eventCountByDay = eventCountByDay,
                            onDayClick = onDayClick,
                            onMonthChanged = onMonthChanged
                        )
                    }
                    "todo" -> {
                        ToDoWidget(
                            calendarTasks = calendarTasks,
                            onToggleCalendarTask = onToggleCalendarTask,
                            onDeleteCalendarTask = onDeleteCalendarTask,
                            onCalendarTaskClick = { calendarTaskToEdit = it },
                            onAddNewTaskRequest = { draftNewTaskTitle = it },
                            modifier = Modifier.weight(wTodo),
                            inputText = toDoInputText,
                            onInputTextChange = { toDoInputText = it }
                        )
                    }
                    "tasks" -> {
                        HabitsInboxWidget(
                            tasks = inboxTasks,
                            onToggleTask = onToggleInboxTask,
                            onDeleteTask = onDeleteInboxTask,
                            onTaskClick = { inboxTaskToEdit = it },
                            onAddNewTaskRequest = { draftNewInboxTaskTitle = it },
                            modifier = Modifier.weight(wTasks),
                            inputText = inboxInputText,
                            onInputTextChange = { inboxInputText = it }
                        )
                    }
                    "shopping" -> {
                        ToBuyWidget(
                            items = shoppingItems,
                            onToggleItem = onToggleShoppingItem,
                            onDeleteItem = onDeleteShoppingItem,
                            onAddItem = onAddShoppingItem,
                            modifier = Modifier.weight(wShopping)
                        )
                    }
                    "schedule" -> {
                        DashboardBox("SCHEDULE", modifier = Modifier.weight(wSchedule))
                    }
                    "notes" -> {
                        if (isHomeMode && activeWidgets.size > 1) {
                            // En modo Home, si comparte espacio con otros widgets, notas es de tamaño fijo a una línea
                            DashboardBox(title = "NOTES", onClick = { /* Logic for later */ })
                        } else {
                            // En modo Dashboard completo o única en su columna, hereda su peso dinámico
                            DashboardBox(title = "NOTES", modifier = Modifier.weight(wNotes), onClick = { /* Logic for later */ })
                        }
                    }
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("WEEKLY DASHBOARD", color = Color.White, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(16.dp))

        val configuration = androidx.compose.ui.platform.LocalConfiguration.current
        val isTablet = configuration.screenWidthDp >= 600

        if (isFullDashboard && isTablet) {
            // ── MODO DASHBOARD COMPLETO: 3 Columnas Dinámicas ──
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DynamicWidgetColumn(
                    layoutString = dashCol1,
                    columnModifier = Modifier.weight(1f),
                    isHomeMode = false
                )
                DynamicWidgetColumn(
                    layoutString = dashCol2,
                    columnModifier = Modifier.weight(1f),
                    isHomeMode = false
                )
                DynamicWidgetColumn(
                    layoutString = dashCol3,
                    columnModifier = Modifier.weight(1f),
                    isHomeMode = false
                )
            }
        } else {
            // ── MODO HOME O SMARTPHONE: 2 Columnas Dinámicas ──
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DynamicWidgetColumn(
                    layoutString = homeCol1,
                    columnModifier = Modifier.weight(1f),
                    isHomeMode = true
                )
                DynamicWidgetColumn(
                    layoutString = homeCol2,
                    columnModifier = Modifier.weight(1f),
                    isHomeMode = true
                )
            }
        }
    }
}

@Composable
fun DashboardBox(
    title: String, 
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val clickableModifier = if (onClick != null) {
        modifier.clickable { onClick() }
    } else {
        modifier
    }
    Box(
        modifier = clickableModifier
            .fillMaxWidth()
            .border(1.dp, Color.DarkGray)
            .padding(8.dp)
    ) {
        Text(title, color = Color.Gray, fontSize = 10.sp)
    }
}
