package com.example.todoapp.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings

/**
 * Every Material icon the app renders, referenced from one place.
 *
 * Only icons from the base `material-icons-core` set are used here, so the app does
 * not need `material-icons-extended` (which ships thousands of unused icons).
 * Keeping the icon definitions in one file also makes the set easy to audit.
 */
object AppIcons {
    val Add = Icons.Filled.Add
    val CheckCircle = Icons.Filled.CheckCircle
    val Close = Icons.Filled.Close
    val Delete = Icons.Filled.Delete
    val Edit = Icons.Filled.Edit
    val List = Icons.AutoMirrored.Filled.List
    val Menu = Icons.Filled.Menu
    val Settings = Icons.Filled.Settings
}
