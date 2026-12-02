package com.example.todoapp.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.todoapp.ui.home.HomeScreen
import com.example.todoapp.ui.icons.AppIcons
import com.example.todoapp.ui.settings.SettingsScreen
import com.example.todoapp.ui.todo.TodoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var selectedTab by rememberSaveable { mutableStateOf(Destination.TODO) }
    val snackbarHostState = remember { SnackbarHostState() }

    val title = drawerScreens.firstOrNull { it.route == currentRoute }?.title.orEmpty()
    val canGoBack = navController.previousBackStackEntry != null
    val showMenuIcon = currentRoute == Screen.Home.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                currentRoute = currentRoute,
                onScreenSelected = { screen ->
                    // Flat drawer navigation: never stack duplicates, and never leave a
                    // Home destination buried under Settings in the back stack.
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        navigationIcon = {
                            // Keep the drawer reachable from every top-level screen. The back
                            // arrow branch is currently unreachable, since the app has no
                            // destinations pushed on top of Home; it is kept for future screens.
                            if (canGoBack && !showMenuIcon) {
                                IconButton(onClick = { navController.navigateUp() }) {
                                    // Reuses the List vector: the base icon set has no back arrow.
                                    Icon(AppIcons.List, contentDescription = "Back")
                                }
                            } else {
                                IconButton(onClick = {
                                    scope.launch {
                                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                    }
                                }) {
                                    Icon(AppIcons.Menu, contentDescription = "Menu")
                                }
                            }
                        },
                        title = { Text(title) }
                    )
                    if (currentRoute == Screen.Home.route) {
                        PrimaryTabRow(selectedTabIndex = Destination.entries.indexOf(selectedTab)) {
                            Destination.entries.forEach { destination ->
                                Tab(
                                    selected = selectedTab == destination,
                                    onClick = { selectedTab = destination },
                                    text = {
                                        Text(
                                            text = destination.label,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                composable(Screen.Home.route) {
                    val homeViewModel: TodoViewModel = viewModel()
                    HomeScreen(
                        selectedTab = selectedTab,
                        contentPadding = innerPadding,
                        snackbarHostState = snackbarHostState,
                        viewModel = homeViewModel
                    )
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(contentPadding = innerPadding)
                }
            }
        }
    }
}

@Composable
private fun AppDrawer(
    currentRoute: String?,
    onScreenSelected: (Screen) -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(250.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Todo App",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            drawerScreens.forEach { screen ->
                NavigationDrawerItem(
                    icon = {
                        Icon(
                            imageVector = screen.icon,
                            contentDescription = screen.title,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    label = { Text(screen.title) },
                    colors = NavigationDrawerItemDefaults.colors(
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedTextColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    selected = currentRoute == screen.route,
                    onClick = { onScreenSelected(screen) }
                )
            }
        }
    }
}
