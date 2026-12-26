package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.Routes
import com.example.ui.screens.ChapterReaderScreen
import com.example.ui.screens.CloudSyncScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LookupScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SoapScreen
import com.example.ui.screens.VerseDisplayScreen
import com.example.ui.theme.BibleScanTheme
import com.example.ui.viewmodel.MainViewModel

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val hubTabs = listOf(
    BottomNavTab(Routes.HOME, "Today", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavTab(Routes.SCANNER, "Scan", Icons.Rounded.CameraAlt, Icons.Rounded.CameraAlt, "nav_scan"),
    BottomNavTab(Routes.JOURNAL, "Journal", Icons.Rounded.Book, Icons.Outlined.Book, "nav_journal"),
    BottomNavTab(Routes.HISTORY, "History", Icons.Rounded.History, Icons.Outlined.History, "nav_history")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BibleScanTheme {
                BibleScanApp()
            }
        }
    }
}

@Composable
fun BibleScanApp(viewModel: MainViewModel = viewModel()) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route

    val showHubChrome = currentRoute in setOf(Routes.HOME, Routes.JOURNAL, Routes.HISTORY)

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isExpanded && showHubChrome) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    hubTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (tab.route == Routes.SCANNER) {
                                    navController.navigate(Routes.SCANNER)
                                } else {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!isExpanded && showHubChrome) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            hubTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        if (tab.route == Routes.SCANNER) {
                                            navController.navigate(Routes.SCANNER)
                                        } else {
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                viewModel = viewModel,
                                onScanClick = { navController.navigate(Routes.SCANNER) },
                                onLookupClick = { navController.navigate(Routes.LOOKUP) },
                                onJournalClick = {
                                    navController.navigate(Routes.JOURNAL) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onHistoryClick = {
                                    navController.navigate(Routes.HISTORY) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onOpenVerse = { navController.navigate(Routes.VERSE) },
                                onOpenSoap = { navController.navigate(Routes.SOAP) },
                                onCloudSyncClick = { navController.navigate(Routes.CLOUD_SYNC) }
                            )
                        }

                        composable(Routes.SCANNER) {
                            ScannerScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenLookup = { navController.navigate(Routes.LOOKUP) },
                                onVerseSelected = {
                                    navController.navigate(Routes.VERSE) {
                                        popUpTo(Routes.SCANNER) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.LOOKUP) {
                            LookupScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onVerseOpened = { navController.navigate(Routes.VERSE) }
                            )
                        }

                        composable(Routes.VERSE) {
                            VerseDisplayScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onReadFullChapter = { navController.navigate(Routes.CHAPTER) },
                                onStartSoap = { navController.navigate(Routes.SOAP) }
                            )
                        }

                        composable(Routes.CHAPTER) {
                            ChapterReaderScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onVerseSelected = {
                                    navController.navigate(Routes.VERSE) {
                                        popUpTo(Routes.VERSE) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.SOAP) {
                            SoapScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onSavedAndViewJournal = {
                                    navController.navigate(Routes.JOURNAL) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(Routes.JOURNAL) {
                            JournalScreen(
                                viewModel = viewModel,
                                onOpenSoapEntry = { navController.navigate(Routes.SOAP) },
                                onOpenFavoriteVerse = { navController.navigate(Routes.VERSE) },
                                onStartNewStudy = {
                                    viewModel.openDailyVerse {
                                        viewModel.prepareSoapForActiveVerse {
                                            navController.navigate(Routes.SOAP)
                                        }
                                    }
                                }
                            )
                        }

                        composable(Routes.HISTORY) {
                            HistoryScreen(
                                viewModel = viewModel,
                                onOpenVerse = { navController.navigate(Routes.VERSE) },
                                onOpenSoap = { navController.navigate(Routes.SOAP) },
                                onScanClick = { navController.navigate(Routes.SCANNER) }
                            )
                        }

                        composable(Routes.CLOUD_SYNC) {
                            CloudSyncScreen(
                                mainViewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
