package com.shubxfocus.app.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shubxfocus.app.R
import com.shubxfocus.app.ui.navigation.AppNavHost
import com.shubxfocus.app.ui.navigation.Dest
import com.shubxfocus.app.ui.theme.AppThemeType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(selectedTheme: AppThemeType, onThemeSelected: (AppThemeType) -> Unit) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination

    fun go(dest: Dest) {
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val currentDest = Dest.entries.firstOrNull { d -> current?.hierarchy?.any { it.route == d.route } == true }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column {
                    Spacer(Modifier.height(24.dp))
                    Text(
                        stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 28.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Dest.drawer.forEach { d ->
                        NavigationDrawerItem(
                            label = { Text(stringResource(d.title)) },
                            icon = { Icon(d.icon, contentDescription = null) },
                            selected = currentDest == d,
                            onClick = { scope.launch { drawerState.close() }; go(d) },
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(currentDest?.title ?: R.string.app_name)) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = stringResource(R.string.open_menu))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                )
            },
            bottomBar = {
                NavigationBar {
                    Dest.bottomBar.forEach { d ->
                        NavigationBarItem(
                            selected = currentDest == d,
                            onClick = { go(d) },
                            icon = { Icon(d.icon, contentDescription = null) },
                            label = { Text(stringResource(d.title)) },
                        )
                    }
                    NavigationBarItem(
                        selected = false,
                        onClick = { scope.launch { drawerState.open() } },
                        icon = { Icon(Icons.Filled.Menu, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_more)) },
                    )
                }
            },
        ) { padding ->
            AppNavHost(
                navController = navController,
                selectedTheme = selectedTheme,
                onThemeSelected = onThemeSelected,
                modifier = Modifier.padding(padding),
            )
        }
    }
}
