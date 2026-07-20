package com.demo.appcalendar.mockup.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import com.demo.appcalendar.mockup.model.CalendarEvent
import com.demo.appcalendar.mockup.model.DailyJournal

class PlannerViewModel : ViewModel() {

    private val _amEventsByDay = MutableStateFlow<Map<Int, List<CalendarEvent>>>(emptyMap())
    val amEventsByDay: StateFlow<Map<Int, List<CalendarEvent>>> = _amEventsByDay.asStateFlow()

    private val _pmEventsByDay = MutableStateFlow<Map<Int, List<CalendarEvent>>>(emptyMap())
    val pmEventsByDay: StateFlow<Map<Int, List<CalendarEvent>>> = _pmEventsByDay.asStateFlow()

    private val _notesByDate = MutableStateFlow<Map<String, String>>(emptyMap())
    val notesByDate: StateFlow<Map<String, String>> = _notesByDate.asStateFlow()

    private val _journalsByDate = MutableStateFlow<Map<String, DailyJournal>>(emptyMap())
    val journalsByDate: StateFlow<Map<String, DailyJournal>> = _journalsByDate.asStateFlow()

    private val _currentDate = MutableStateFlow(LocalDate.now())
    val currentDate: StateFlow<LocalDate> = _currentDate.asStateFlow()

    // Mock settings
    val showTasksInPlanner = MutableStateFlow(true)
    val showEventsInPlanner = MutableStateFlow(true)
    val showJournalInPlanner = MutableStateFlow(true)
    val showDayNameInPlanner = MutableStateFlow(true)
    val showDateNumberInPlanner = MutableStateFlow(true)
    val plannerAmRatio = MutableStateFlow(0.5f)
    val plannerAmElements = MutableStateFlow("todo,tasks")
    val plannerPmElements = MutableStateFlow("schedule")
    val syncState = MutableStateFlow<Any?>(null) // Mock SyncState

    fun changeDate(newDate: LocalDate) {
        _currentDate.value = newDate
    }

    fun updateNoteContent(date: String, content: String) {
        val currentMap = _notesByDate.value.toMutableMap()
        currentMap[date] = content
        _notesByDate.value = currentMap
    }

    fun saveJournal(
        dateKey: String,
        answer1: String,
        answer2: String,
        answer3: String,
        selectedTask: String?
    ) {
        val journal = DailyJournal(
            dateKey = dateKey,
            answer1Presence = answer1,
            answer2Celebration = answer2,
            answer3Value = answer3,
            selectedTaskTitle = selectedTask,
            lastModifiedMillis = System.currentTimeMillis()
        )

        val currentMap = _journalsByDate.value.toMutableMap()
        currentMap[dateKey] = journal
        _journalsByDate.value = currentMap
    }

    class Factory : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PlannerViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return PlannerViewModel() as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
