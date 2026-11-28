package com.auraplayer.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.auraplayer.presentation.ui.screen.downloads.DownloadsScreen
import com.auraplayer.presentation.ui.screen.home.HomeScreen
import com.auraplayer.presentation.ui.screen.library.LibraryScreen
import com.auraplayer.presentation.ui.screen.podcasts.PodcastsScreen
import com.auraplayer.presentation.ui.screen.search.SearchScreen
import com.auraplayer.presentation.ui.screen.settings.SettingsScreen
import com.auraplayer.presentation.ui.theme.AuraPlayerTheme

// =============================================================================
// Navigation Graph
// =============================================================================
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val scaffoldState = remember { BottomNavScaffoldState() }

    AuraPlayerTheme {
        BottomNavScaffold(
            scaffoldState = scaffoldState,
            navController = navController
        ) { innerPadding ->
            androidx.navigation.compose.NavHost(navController, "home") {
                composable("home") {
                    HomeScreen(onNavigateToSearch = { navController.navigate("search") })
                }
                composable("search") {
                    SearchScreen(onNavigateToLibrary = { navController.navigate("library/music") })
                }
                composable(
                    route = "library/{tab}",
                    arguments = listOf(androidx.navigation.navArgument("tab") { type = androidx.navigation.NavType.StringType })
                ) { backStackEntry ->
                    val tab = backStackEntry.getString() ?: "music"
                    LibraryScreen(currentTab = tab)
                }
                composable("podcasts") {
                    PodcastsScreen()
                }
                composable("downloads") {
                    DownloadsScreen()
                }
                composable("settings") {
                    SettingsScreen()
                }
            }
        }
    }
}

// =============================================================================
// Bottom Navigation Scaffold
// =============================================================================
@Composable
fun BottomNavScaffold(
    scaffoldState: BottomNavScaffoldState,
    navController: androidx.navigation.NavController,
    content: @Composable (androidx.compose.foundation.layout.WindowInsets) -> Unit
) {
    val items = BottomNavItem.values()
    val selectedItem by remember {
        mutableStateOf(BottomNavItem.HOME)
    }

    androidx.compose.material3.Scaffold(
        bottomBar = {
            BottomNavBar(
                items = items,
                selectedItem = selectedItem,
                onItemClick = { item ->
                    selectedItem = item
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        },
        content = { padding ->
            content(padding)
        }
    )
}

// =============================================================================
// Bottom Nav Item
// =============================================================================
enum class BottomNavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val contentDescription: String
) {
    HOME("home", "Inicio", androidx.compose.material.icons.Icons.Filled.Home, "Pantalla de inicio"),
    SEARCH("search", "Buscar", androidx.compose.material.icons.Icons.Filled.Search, "Buscar música y podcasts"),
    LIBRARY("library/music", "Biblioteca", androidx.compose.material.icons.Icons.Filled.LibraryMusic, "Tu biblioteca"),
    DOWNLOADS("downloads", "Descargas", androidx.compose.material.icons.Icons.Filled.Download, "Descargas offline"),
    SETTINGS("settings", "Ajustes", androidx.compose.material.icons.Icons.Filled.Settings, "Configuración");
}

// =============================================================================
// Bottom Navigation Bar
// =============================================================================
@Composable
fun BottomNavBar(
    items: Array<BottomNavItem>,
    selectedItem: BottomNavItem,
    onItemClick: (BottomNavItem) -> Unit
) {
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.size
    import androidx.compose.material3.Icon
    import androidx.compose.material3.NavigationBar
    import androidx.compose.material3.NavigationBarItem
    import androidx.compose.material3.Text
    import androidx.compose.runtime.Composable
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.text.style.TextAlign
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            items.forEach { item ->
                NavigationBarItem(
                    selected = (selectedItem == item),
                    onClick = { onItemClick(item) },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.contentDescription,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center
                        )
                    },
                    alwaysShowLabel = true
                )
            }
        }
    }
}

// =============================================================================
// Scaffold State Holder
// =============================================================================
class BottomNavScaffoldState {
    // Could hold scroll state, fab visibility, etc.
}