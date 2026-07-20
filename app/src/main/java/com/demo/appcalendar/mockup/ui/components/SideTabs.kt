package com.demo.appcalendar.mockup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SideTabs(
    selectedTab: String,
    onTabClick: (String) -> Unit,
    showHomeTab: Boolean = true,
    modifier: Modifier = Modifier
) {
    val allTabs = listOf(
        "HOME" to Color(0xFF4FC3F7), 
        "PLANNER" to Color(0xFF29B6F6), 
        "DASHBOARD" to Color(0xFF81C784), 
        "TO-DO" to Color(0xFFAED581),
        "EXTRA 1" to Color(0xFFFFD54F), 
        "CONFIG" to Color(0xFFFFB74D)
    )
    val tabs = if (showHomeTab) allTabs else allTabs.filter { it.first != "HOME" }

    Column(modifier = modifier.width(36.dp).fillMaxHeight().background(Color(0xFF111111))) {
        tabs.forEach { (title, color) ->
            val isSelected = selectedTab == title
            val bgColor = if (isSelected) color else Color.DarkGray
            val textColor = if (isSelected) Color.Black else Color.Gray

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(bgColor)
                    .clickable { onTabClick(title) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    color = textColor,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.rotate(-90f)
                )
            }
        }
    }
}
