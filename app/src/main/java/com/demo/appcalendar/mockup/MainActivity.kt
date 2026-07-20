package com.demo.appcalendar.mockup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.demo.appcalendar.mockup.ui.screens.WeeklyPlannerScreen
import com.demo.appcalendar.mockup.ui.theme.AppCalendarioTheme
import com.demo.appcalendar.mockup.viewmodel.DashboardViewModel
import com.demo.appcalendar.mockup.viewmodel.PlannerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppCalendarioTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val plannerViewModel: PlannerViewModel = viewModel(
                        factory = PlannerViewModel.Factory()
                    )
                    val dashboardViewModel: DashboardViewModel = viewModel(
                        factory = DashboardViewModel.Factory()
                    )
                    
                    WeeklyPlannerScreen(
                        plannerViewModel = plannerViewModel,
                        dashboardViewModel = dashboardViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
