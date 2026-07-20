package com.demo.appcalendar.mockup.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.appcalendar.mockup.model.Task
import com.demo.appcalendar.mockup.ui.components.PlannerDayRow
import com.demo.appcalendar.mockup.ui.components.SideTabs

import com.demo.appcalendar.mockup.ui.containers.TodoPopupContainer
import com.demo.appcalendar.mockup.ui.containers.DashboardContainer
import com.demo.appcalendar.mockup.ui.containers.PlannerTaskDialogContainer
import com.demo.appcalendar.mockup.ui.containers.JournalDialogContainer
import com.demo.appcalendar.mockup.viewmodel.DashboardViewModel
import com.demo.appcalendar.mockup.viewmodel.PlannerViewModel
import com.demo.appcalendar.mockup.model.GoogleAuthState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

@kotlin.OptIn(androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun WeeklyPlannerScreen(
    plannerViewModel: PlannerViewModel, 
    dashboardViewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val showTasksInPlanner by plannerViewModel.showTasksInPlanner.collectAsState()
    val showEventsInPlanner by plannerViewModel.showEventsInPlanner.collectAsState()
    val showJournalInPlanner by plannerViewModel.showJournalInPlanner.collectAsState()
    val showDayNameInPlanner by plannerViewModel.showDayNameInPlanner.collectAsState()
    val showDateNumberInPlanner by plannerViewModel.showDateNumberInPlanner.collectAsState()
    val amRatio by plannerViewModel.plannerAmRatio.collectAsState()
    val amElementsCsv by plannerViewModel.plannerAmElements.collectAsState()
    val pmElementsCsv by plannerViewModel.plannerPmElements.collectAsState()


    val amElements = remember(amElementsCsv) { amElementsCsv.split(",").filter { it.isNotBlank() } }
    val pmElements = remember(pmElementsCsv) { pmElementsCsv.split(",").filter { it.isNotBlank() } }

    val amEventsByDay by plannerViewModel.amEventsByDay.collectAsState()
    val pmEventsByDay by plannerViewModel.pmEventsByDay.collectAsState()
    val notesByDate by plannerViewModel.notesByDate.collectAsState()
    val currentDate by plannerViewModel.currentDate.collectAsState()
    val journalsByDate by plannerViewModel.journalsByDate.collectAsState()
    
    // sortedTasks needed for PlannerDayRow
    val sortedTasks by dashboardViewModel.sortedTasks.collectAsState()
    
    val syncState by plannerViewModel.syncState.collectAsState()

    val monday = currentDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val context = LocalContext.current

    val windowSizeClass = androidx.compose.material3.windowsizeclass.calculateWindowSizeClass(context as android.app.Activity)
    val isTablet = windowSizeClass.widthSizeClass >= androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Medium

    val initialTab = if (isTablet) "HOME" else "PLANNER"
    var currentNavDestination by remember { mutableStateOf(initialTab) }
    var isPlannerEditable by remember { mutableStateOf(false) }
    var showTodoPopup by remember { mutableStateOf(false) }
    var showConfigDialog by remember { mutableStateOf(false) }
    var taskToEditFromPlanner by remember { mutableStateOf<Task?>(null) }
    var journalDateToEdit by remember { mutableStateOf<LocalDate?>(null) }

    val currentYearMonth = YearMonth.from(currentDate)
    LaunchedEffect(currentYearMonth) {
        dashboardViewModel.loadEventCountsForMonth(currentYearMonth)
    }

    if (showTodoPopup) {
        TodoPopupContainer(
            dashboardViewModel = dashboardViewModel,
            onDismiss = { showTodoPopup = false }
        )
    }

    if (showConfigDialog) {
        // Mockup: settings dialog disabled or mocked
    }

    taskToEditFromPlanner?.let { task ->
        PlannerTaskDialogContainer(
            task = task,
            dashboardViewModel = dashboardViewModel,
            onDismiss = { taskToEditFromPlanner = null }
        )
    }

    journalDateToEdit?.let { date ->
        JournalDialogContainer(
            date = date,
            plannerViewModel = plannerViewModel,
            dashboardViewModel = dashboardViewModel,
            onDismiss = { journalDateToEdit = null }
        )
    }

    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    val onTabSelected: (String) -> Unit = { tab ->
        focusManager.clearFocus()
        if (tab == "TO-DO") {
            showTodoPopup = true
        } else if (tab == "CONFIG") {
            showConfigDialog = true
        } else if (tab == "HOME" || tab == "PLANNER" || tab == "DASHBOARD") {
            currentNavDestination = tab
        }
    }

    val mainContent = @Composable {
        Row(modifier = Modifier.fillMaxSize()) {
            val showPlanner = when {
                isTablet -> currentNavDestination == "HOME" || currentNavDestination == "PLANNER"
                else -> currentNavDestination == "PLANNER"
            }
            val showDashboard = when {
                isTablet -> (isLandscape && currentNavDestination == "HOME") || currentNavDestination == "DASHBOARD"
                else -> currentNavDestination == "DASHBOARD"
            }

            if (showPlanner) {
                val isEditable = (currentNavDestination == "PLANNER") || isPlannerEditable

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(
                            start = 16.dp, 
                            end = if (showDashboard) 8.dp else 16.dp, 
                            top = 16.dp, 
                            bottom = 16.dp
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "WEEKLY PLANNER", 
                                color = Color.White, 
                                fontSize = 18.sp
                            )
                            when (syncState) {
                                else -> {}
                            }
                        }
                        
                        val weekOfYear = currentDate.get(java.time.temporal.WeekFields.of(java.util.Locale.getDefault()).weekOfWeekBasedYear())
                        val monthStr = currentDate.month.name
                        val yearStr = currentDate.year
                        val dateText = "Semana $weekOfYear · $monthStr $yearStr"
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (currentNavDestination == "HOME") {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clickable { isPlannerEditable = !isPlannerEditable }
                                        .padding(end = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Editar",
                                        tint = if (isPlannerEditable) Color(0xFFFFB74D) else Color.Gray,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Checkbox(
                                        checked = isPlannerEditable,
                                        onCheckedChange = { isPlannerEditable = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = Color(0xFFFFB74D),
                                            uncheckedColor = Color.Gray,
                                            checkmarkColor = Color.Black
                                        ),
                                        modifier = Modifier.scale(0.7f).size(20.dp)
                                    )
                                }

                                var isRefreshing by remember { mutableStateOf(false) }
                                val rotationAngle by androidx.compose.animation.core.animateFloatAsState(
                                    targetValue = if (isRefreshing) 360f else 0f,
                                    animationSpec = androidx.compose.animation.core.tween(durationMillis = 1000, easing = androidx.compose.animation.core.LinearEasing),
                                    finishedListener = { isRefreshing = false }
                                )

                                androidx.compose.material3.IconButton(
                                    onClick = {
                                        if (!isRefreshing) {
                                            isRefreshing = true
                                            dashboardViewModel.refreshSync()
                                        }
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Recargar",
                                        tint = Color(0xFFFFB74D),
                                        modifier = Modifier.size(16.dp).rotate(rotationAngle)
                                    )
                                }
                            }

                            Text(
                                text = dateText,
                                color = Color.Gray,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clickable {
                                        android.app.DatePickerDialog(
                                            context,
                                            { _, year, month, dayOfMonth ->
                                                val newDate = LocalDate.of(year, month + 1, dayOfMonth)
                                                plannerViewModel.changeDate(newDate)
                                            },
                                            currentDate.year,
                                            currentDate.monthValue - 1,
                                            currentDate.dayOfMonth
                                        ).show()
                                    }
                            )
                        }
                    }
                    
                    val useScroll = (currentNavDestination == "PLANNER") && isLandscape
                    val containerModifier = if (useScroll) {
                        Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    } else {
                        Modifier.weight(1f)
                    }

                    Column(modifier = containerModifier) {
                        val days = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
                        days.forEachIndexed { index, dayName ->
                            val dateForDay = monday.plusDays(index.toLong())
                            val dayOfWeekValue = index + 1 // 1 = MON, 7 = SUN
                            val amEvents = amEventsByDay[dayOfWeekValue] ?: emptyList()
                            val pmEvents = pmEventsByDay[dayOfWeekValue] ?: emptyList()
                            val noteContent = notesByDate[dateForDay.toString()] ?: ""

                            val zoneId = java.time.ZoneId.systemDefault()
                            val tasksForDay = sortedTasks.filter { task ->
                                task.deadlineMillis != null && !task.isCompleted &&
                                java.time.Instant.ofEpochMilli(task.deadlineMillis).atZone(zoneId).toLocalDate() == dateForDay
                            }

                            val rowModifier = if (useScroll) {
                                Modifier.height(140.dp)
                            } else {
                                Modifier.weight(1f)
                            }

                            PlannerDayRow(
                                dayName = dayName, 
                                dateNumber = dateForDay.dayOfMonth.toString(),
                                dateKey = dateForDay,
                                noteContent = noteContent,
                                onNoteChange = { content ->
                                    if (isEditable) {
                                        plannerViewModel.updateNoteContent(dateForDay.toString(), content)
                                    }
                                },
                                amEvents = amEvents,
                                pmEvents = pmEvents,
                                isEditable = isEditable,
                                googleTasks = tasksForDay,
                                showTasks = showTasksInPlanner,
                                showEvents = showEventsInPlanner,
                                onTaskClick = { task -> taskToEditFromPlanner = task },
                                hasJournalEntry = journalsByDate[dateForDay.toString()]?.let {
                                    it.answer1Presence.isNotBlank() || it.answer2Celebration.isNotBlank() || it.answer3Value.isNotBlank()
                                } ?: false,
                                onJournalClick = { journalDateToEdit = dateForDay },
                                showJournal = showJournalInPlanner,
                                showDayName = showDayNameInPlanner,
                                showDateNumber = showDateNumberInPlanner,
                                amRatio = amRatio,
                                amElements = amElements,
                                pmElements = pmElements,
                                modifier = rowModifier
                            )
                            if (index < days.size - 1) {
                                HorizontalDivider(color = Color.DarkGray, thickness = 1.dp)
                            }
                        }
                    }
                }
            }

            if (showPlanner && showDashboard) {
                VerticalDivider(color = Color.Black, modifier = Modifier.fillMaxHeight().width(3.dp))
            }

            if (showDashboard) {
                DashboardContainer(
                    dashboardViewModel = dashboardViewModel,
                    plannerViewModel = plannerViewModel,
                    currentYearMonth = currentYearMonth,
                    isFullDashboard = currentNavDestination == "DASHBOARD",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (isTablet) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF111111))
        ) {
            SideTabs(
                selectedTab = currentNavDestination,
                onTabClick = onTabSelected,
                showHomeTab = true
            )
            Box(modifier = Modifier.weight(1f)) {
                mainContent()
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFF111111))
        ) {
            Box(modifier = Modifier.weight(1f)) {
                mainContent()
            }
            com.demo.appcalendar.mockup.ui.components.BottomTabs(
                selectedTab = currentNavDestination,
                onTabClick = onTabSelected,
                showHomeTab = false
            )
        }
    }
}
