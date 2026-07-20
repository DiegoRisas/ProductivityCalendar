package com.demo.appcalendar.mockup.ui.containers

import androidx.compose.runtime.Composable
import com.demo.appcalendar.mockup.model.Task
import com.demo.appcalendar.mockup.ui.components.PlannerTaskCompletionDialog
import com.demo.appcalendar.mockup.viewmodel.DashboardViewModel

@Composable
fun PlannerTaskDialogContainer(
    task: Task,
    dashboardViewModel: DashboardViewModel,
    onDismiss: () -> Unit
) {
    PlannerTaskCompletionDialog(
        task = task,
        onDismiss = onDismiss,
        onSave = { taskId, newTitle, newDeadline, isCompleted, newNotes ->
            dashboardViewModel.updateTask(taskId, newTitle, newDeadline, reminderMinutes = null, isTask = true, notes = newNotes)
            if (task.isCompleted != isCompleted) {
                dashboardViewModel.toggleTask(taskId)
            }
        },
        onDelete = { taskId -> dashboardViewModel.deleteTask(taskId) }
    )
}
