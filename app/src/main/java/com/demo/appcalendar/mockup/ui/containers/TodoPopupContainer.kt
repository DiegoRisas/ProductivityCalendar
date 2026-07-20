package com.demo.appcalendar.mockup.ui.containers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.demo.appcalendar.mockup.ui.components.TodoPopupDialog
import com.demo.appcalendar.mockup.viewmodel.DashboardViewModel

@Composable
fun TodoPopupContainer(
    dashboardViewModel: DashboardViewModel,
    onDismiss: () -> Unit
) {
    val calendarTasks by dashboardViewModel.calendarTasks.collectAsState()
    val sortedTasks by dashboardViewModel.sortedTasks.collectAsState()

    TodoPopupDialog(
        calendarTasks = calendarTasks,
        inboxTasks = sortedTasks,
        onToggleCalendarTask = dashboardViewModel::toggleCalendarTask,
        onDeleteCalendarTask = dashboardViewModel::deleteEvent,
        onAddItem = dashboardViewModel::addItem,
        onUpdateEvent = { eventId, title, deadline, reminder, isTask, desc, loc, colorId, transp, vis, recur, atten, evType ->
            dashboardViewModel.updateEvent(eventId, title, deadline, reminder, isTask, desc, loc, colorId, transp, vis, recur, atten, evType)
        },
        onGetReminder = dashboardViewModel::getReminderMinutesForEvent,
        onToggleInboxTask = dashboardViewModel::toggleTask,
        onDeleteInboxTask = dashboardViewModel::deleteTask,
        onAddInboxTask = { title -> dashboardViewModel.addItem(title, null, null, isTask = false) },
        onUpdateInboxTask = { taskId, title, deadline, reminder, isTask, notes ->
            dashboardViewModel.updateTask(taskId, title, deadline, reminder, isTask, notes)
        },
        onDismissRequest = onDismiss
    )
}
