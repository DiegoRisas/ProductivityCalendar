package com.demo.appcalendar.mockup.ui.containers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.demo.appcalendar.mockup.model.CalendarEventType
import com.demo.appcalendar.mockup.ui.components.DailyJournalDialog
import com.demo.appcalendar.mockup.viewmodel.DashboardViewModel
import com.demo.appcalendar.mockup.viewmodel.PlannerViewModel
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun JournalDialogContainer(
    date: LocalDate,
    plannerViewModel: PlannerViewModel,
    dashboardViewModel: DashboardViewModel,
    onDismiss: () -> Unit
) {
    val journalsByDate by plannerViewModel.journalsByDate.collectAsState()
    val sortedTasks by dashboardViewModel.sortedTasks.collectAsState()
    val calendarTasks by dashboardViewModel.calendarTasks.collectAsState()

    val dateKeyStr = date.toString()
    val existingJournal = journalsByDate[dateKeyStr]

    val dayOfWeekName = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("es", "ES"))
        .replaceFirstChar { it.uppercase() }
    val displayDate = "$dayOfWeekName, ${date.dayOfMonth} de ${date.month.getDisplayName(TextStyle.FULL, Locale("es", "ES"))}"

    val zoneId = ZoneId.systemDefault()
    val completedGoogleTasks = sortedTasks.filter { task ->
        task.isCompleted && task.deadlineMillis != null &&
        java.time.Instant.ofEpochMilli(task.deadlineMillis).atZone(zoneId).toLocalDate() == date
    }.map { it.title }
    val completedCalendarTasks = calendarTasks.filter { event ->
        event.type == CalendarEventType.TASK_COMPLETED &&
        java.time.Instant.ofEpochMilli(event.startTime).atZone(zoneId).toLocalDate() == date
    }.map { it.title }
    val allCompletedTasks = (completedGoogleTasks + completedCalendarTasks).distinct()

    DailyJournalDialog(
        dateKey = dateKeyStr,
        displayDate = displayDate,
        existingJournal = existingJournal,
        completedTasks = allCompletedTasks,
        onSave = { a1, a2, a3, selectedTask ->
            plannerViewModel.saveJournal(dateKeyStr, a1, a2, a3, selectedTask)
        },
        onDismiss = onDismiss
    )
}
