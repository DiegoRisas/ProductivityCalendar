package com.demo.appcalendar.mockup.model

enum class CalendarEventType {
    EVENT, TASK_PENDING, TASK_COMPLETED
}

data class CalendarEvent(
    val id: Long = 0,
    val title: String = "",
    val type: CalendarEventType = CalendarEventType.EVENT,
    val startTime: Long = 0,
    val endTime: Long = 0,
    val isAllDay: Boolean = false,
    val description: String? = null,
    val location: String? = null,
    val colorId: String? = null,
    val eventColorId: String? = null,
    val transparency: String? = null,
    val visibility: String? = null,
    val recurrenceRules: String? = null,
    val attendeesEmails: String? = null,
    val googleEventType: String? = null
)

data class DailyJournal(
    val dateKey: String = "",
    val answer1Presence: String = "",
    val answer2Celebration: String = "",
    val answer3Value: String = "",
    val selectedTaskTitle: String? = null,
    val lastModifiedMillis: Long = 0
)

data class Task(
    val id: String = "",
    val title: String = "",
    val deadlineMillis: Long? = null,
    val isCompleted: Boolean = false,
    val notes: String? = null
)

data class ShoppingItem(
    val id: String = "",
    val name: String = "",
    val isBought: Boolean = false
)

sealed class GoogleAuthState {
    object Unauthenticated : GoogleAuthState()
    object Authenticated : GoogleAuthState()
}

sealed class SyncState {
    object Idle : SyncState()
    object Syncing : SyncState()
}
