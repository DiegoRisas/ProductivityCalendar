package com.demo.appcalendar.mockup.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.demo.appcalendar.mockup.model.CalendarEvent
import com.demo.appcalendar.mockup.model.CalendarEventType
import com.demo.appcalendar.mockup.model.ShoppingItem
import com.demo.appcalendar.mockup.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

class DashboardViewModel : ViewModel() {

    private val _sortedTasks = MutableStateFlow<List<Task>>(emptyList())
    val sortedTasks = _sortedTasks.asStateFlow()
    
    private val _inboxTasks = MutableStateFlow<List<Task>>(emptyList())
    val inboxTasks = _inboxTasks.asStateFlow()

    private val _calendarTasks = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val calendarTasks = _calendarTasks.asStateFlow()
    val pendingCalendarTasks = _calendarTasks.map { list -> list.filter { e -> e.type == CalendarEventType.TASK_PENDING } }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _shoppingItems = MutableStateFlow<List<ShoppingItem>>(emptyList())
    val shoppingItems = _shoppingItems.asStateFlow()

    private val _eventCountByDay = MutableStateFlow<Map<LocalDate, Int>>(emptyMap())
    val eventCountByDay = _eventCountByDay.asStateFlow()
    private var activeYearMonth: YearMonth? = null

    // Mock Settings
    val showWidgetCalendar = MutableStateFlow(true)
    val showWidgetTasks = MutableStateFlow(true)
    val showWidgetNotes = MutableStateFlow(true)
    val showWidgetSchedule = MutableStateFlow(true)
    val showWidgetTodo = MutableStateFlow(true)
    val showWidgetShopping = MutableStateFlow(true)

    val homeColumn1 = MutableStateFlow("calendar,todo")
    val homeColumn2 = MutableStateFlow("tasks,shopping,notes")
    val dashColumn1 = MutableStateFlow("calendar")
    val dashColumn2 = MutableStateFlow("todo,schedule")
    val dashColumn3 = MutableStateFlow("tasks,shopping,notes")

    val weightTasks = MutableStateFlow(1f)
    val weightNotes = MutableStateFlow(1f)
    val weightTodo = MutableStateFlow(1f)
    val weightSchedule = MutableStateFlow(1f)
    val weightShopping = MutableStateFlow(1f)

    fun loadEventCountsForMonth(ym: YearMonth) { 
        activeYearMonth = ym
    }
    
    fun refreshSync() { 
    }
    
    fun addItem(
        title: String, 
        deadlineMillis: Long? = null, 
        reminderMinutes: Int? = null, 
        isTask: Boolean = false,
        description: String? = null,
        location: String? = null,
        eventColorId: String? = null,
        transparency: String? = null,
        visibility: String? = null,
        recurrenceRules: String? = null,
        attendeesEmails: String? = null,
        googleEventType: String? = null
    ) { 
    }
    
    fun addTask(title: String, deadlineMillis: Long? = null, reminderMinutes: Int? = null, notes: String? = null) { 
    }
    
    fun updateTask(taskId: String, newTitle: String, newDeadlineMillis: Long?, reminderMinutes: Int? = null, isTask: Boolean = true, notes: String? = null) { 
    }
    
    fun updateEvent(
        eventId: Long, 
        newTitle: String, 
        newDeadlineMillis: Long?, 
        reminderMinutes: Int? = null, 
        isTask: Boolean = false,
        description: String? = null,
        location: String? = null,
        eventColorId: String? = null,
        transparency: String? = null,
        visibility: String? = null,
        recurrenceRules: String? = null,
        attendeesEmails: String? = null,
        googleEventType: String? = null
    ) { 
    }
    
    fun toggleCalendarTask(id: Long) {}
    fun deleteEvent(id: Long) {}
    suspend fun getReminderMinutesForEvent(id: Long) = 0
    
    fun toggleTask(id: String) {}
    fun deleteTask(id: String) {}
    
    fun addShoppingItem(name: String) {}
    fun toggleShoppingItem(id: String) {}
    fun deleteShoppingItem(id: String) {}

    class Factory : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return DashboardViewModel() as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
