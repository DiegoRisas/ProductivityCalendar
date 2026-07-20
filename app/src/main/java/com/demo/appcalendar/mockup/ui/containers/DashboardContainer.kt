package com.demo.appcalendar.mockup.ui.containers

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.demo.appcalendar.mockup.ui.components.WeeklyDashboard
import com.demo.appcalendar.mockup.viewmodel.DashboardViewModel
import com.demo.appcalendar.mockup.viewmodel.PlannerViewModel
import java.time.YearMonth

@Composable
fun DashboardContainer(
    dashboardViewModel: DashboardViewModel,
    plannerViewModel: PlannerViewModel,
    currentYearMonth: YearMonth,
    isFullDashboard: Boolean,
    modifier: Modifier = Modifier
) {
    val pendingCalendarTasks by dashboardViewModel.pendingCalendarTasks.collectAsState()
    val inboxTasks by dashboardViewModel.inboxTasks.collectAsState()
    val shoppingItems by dashboardViewModel.shoppingItems.collectAsState()
    val eventCountByDay by dashboardViewModel.eventCountByDay.collectAsState()

    WeeklyDashboard(
        calendarTasks = pendingCalendarTasks,
        inboxTasks = inboxTasks,
        shoppingItems = shoppingItems,
        currentYearMonth = currentYearMonth,
        eventCountByDay = eventCountByDay,
        isFullDashboard = isFullDashboard,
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
        onToggleShoppingItem = dashboardViewModel::toggleShoppingItem,
        onDeleteShoppingItem = dashboardViewModel::deleteShoppingItem,
        onAddShoppingItem = dashboardViewModel::addShoppingItem,
        onDayClick = { date -> plannerViewModel.changeDate(date) },
        onMonthChanged = { yearMonth -> dashboardViewModel.loadEventCountsForMonth(yearMonth) },
        dashboardViewModel = dashboardViewModel,
        modifier = modifier
    )
}
