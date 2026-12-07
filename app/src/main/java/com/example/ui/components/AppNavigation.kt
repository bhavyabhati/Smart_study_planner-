package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AppScreen(val label: String, val iconFilled: ImageVector, val iconOutlined: ImageVector) {
    DASHBOARD("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    SYLLABUS("Syllabus", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    NOTES("Notes", Icons.Filled.Description, Icons.Outlined.Description),
    PYQS("PYQs", Icons.Filled.Quiz, Icons.Outlined.Quiz),
    LECTURES("Lectures", Icons.Filled.PlayCircle, Icons.Outlined.PlayCircleOutline),
    AI_TUTOR("AI Tutor", Icons.Filled.Psychology, Icons.Outlined.Psychology),
    TIMETABLE("Timetable", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    TRACKER("Tracker", Icons.Filled.Analytics, Icons.Outlined.Analytics),
    PLACEMENT("Placement", Icons.Filled.Work, Icons.Outlined.WorkOutline),
    LABS("Labs", Icons.Filled.Science, Icons.Outlined.Science),
    ADMIN("Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline)
}

@Composable
fun AppBottomNavigation(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    // 5 primary items in bottom bar, others accessible via dashboard shortcuts or tabs
    val primaryScreens = listOf(
        AppScreen.DASHBOARD,
        AppScreen.SYLLABUS,
        AppScreen.NOTES,
        AppScreen.PYQS,
        AppScreen.AI_TUTOR
    )

    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        tonalElevation = 6.dp,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        primaryScreens.forEach { screen ->
            val isSelected = currentScreen == screen
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) screen.iconFilled else screen.iconOutlined,
                        contentDescription = screen.label
                    )
                },
                label = {
                    Text(
                        text = screen.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.sp
                        )
                    )
                },
                modifier = Modifier.testTag("nav_item_${screen.name.lowercase()}")
            )
        }
    }
}

@Composable
fun AppNavigationRail(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        AppScreen.values().take(8).forEach { screen ->
            val isSelected = currentScreen == screen
            NavigationRailItem(
                selected = isSelected,
                onClick = { onNavigate(screen) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) screen.iconFilled else screen.iconOutlined,
                        contentDescription = screen.label
                    )
                },
                label = {
                    Text(
                        text = screen.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.sp
                        )
                    )
                },
                modifier = Modifier.testTag("rail_item_${screen.name.lowercase()}")
            )
        }
    }
}
