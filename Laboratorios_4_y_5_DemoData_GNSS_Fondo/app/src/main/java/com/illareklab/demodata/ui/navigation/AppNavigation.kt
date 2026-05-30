package com.illareklab.demodata.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.*
import com.illareklab.demodata.ui.screens.*
import com.illareklab.demodata.ui.viewmodel.AudioViewModel
import com.illareklab.demodata.ui.viewmodel.GpsViewModel
import com.illareklab.demodata.ui.viewmodel.MediaViewModel
import com.illareklab.demodata.ui.viewmodel.SessionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    gpsViewModel: GpsViewModel,
    sessionViewModel: SessionViewModel,
    mediaViewModel: MediaViewModel,
    audioViewModel: AudioViewModel
) {
    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStack?.destination

    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle(false)

    if (!isLoggedIn) {
        LoginScreen(sessionViewModel)
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Demo Data") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    val tabs = listOf(
                        "gps" to Icons.Default.LocationOn,
                        "media" to Icons.Default.CameraAlt,
                        "audio" to Icons.Default.Mic,
                        "notif" to Icons.Default.Notifications,
                        "profile" to Icons.Default.Person
                    )
                    
                    tabs.forEach { (route, icon) ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy?.any { it.route == route } == true,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = null) }
                        )
                    }
                }
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "gps",
                modifier = Modifier.padding(padding)
            ) {
                composable("gps") { GpsScreen(viewModel = gpsViewModel) }
                composable("media") { MediaScreen(vm = mediaViewModel) }
                composable("audio") { AudioScreen(vm = audioViewModel) }
                composable("notif") { NotificationsScreen() }
                composable("profile") { 
                    ProfileScreen(
                        sessionVm = sessionViewModel,
                        onLogout = { sessionViewModel.logout() }
                    ) 
                }
            }
        }
    }
}
