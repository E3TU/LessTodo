package com.example.todoapp.ui.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.todoapp.ui.icons.AppIcons

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Home")
    data object Settings : Screen("settings", "Settings")
}

/** The two list tabs shown on the home screen. */
enum class Destination(val label: String, val contentDescription: String) {
    TODO("Todo", "Todo"),
    COMPLETED("Completed", "Completed")
}

/** Drawer entries, in display order. */
val drawerScreens: List<Screen> = listOf(Screen.Home, Screen.Settings)

val Screen.icon: ImageVector
    get() = when (this) {
        Screen.Home -> AppIcons.List
        Screen.Settings -> AppIcons.Settings
    }

val Destination.icon: ImageVector
    get() = when (this) {
        Destination.TODO -> AppIcons.List
        Destination.COMPLETED -> AppIcons.CheckCircle
    }
