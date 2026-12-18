package com.dongian.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dongian.app.di.AppContainer
import com.dongian.app.ui.journal.JournalScreen
import com.dongian.app.ui.journal.JournalViewModel
import com.dongian.app.ui.library.LibraryScreen
import com.dongian.app.ui.library.LibraryViewModel
import com.dongian.app.ui.today.TodayScreen
import com.dongian.app.ui.today.TodayViewModel
import com.dongian.app.ui.unknot.UnknotScreen
import com.dongian.app.ui.unknot.UnknotViewModel

enum class MainDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    TODAY("today", "Hôm nay", Icons.Outlined.WbSunny, Icons.Rounded.WbSunny),
    UNKNOT("unknot", "Gỡ rối", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome),
    LIBRARY("library", "Thư viện", Icons.Outlined.Book, Icons.Rounded.Book),
    JOURNAL("journal", "Của tôi", Icons.Outlined.Person, Icons.Rounded.Person)
}

@Composable
fun DonGianNavHost(
    container: AppContainer,
    requestedRoute: String? = null,
    onRouteConsumed: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val todayViewModel: TodayViewModel = viewModel(
        factory = TodayViewModel.factory(
            container.contentRepository,
            container.journalRepository,
            container.preferencesStore
        )
    )
    val unknotViewModel: UnknotViewModel = viewModel(
        factory = UnknotViewModel.factory(container.journalRepository)
    )
    val libraryViewModel: LibraryViewModel = viewModel(
        factory = LibraryViewModel.factory(
            container.contentRepository,
            container.journalRepository,
            container.preferencesStore
        )
    )
    val journalViewModel: JournalViewModel = viewModel(
        factory = JournalViewModel.factory(
            container.contentRepository,
            container.journalRepository,
            container.preferencesStore
        )
    )

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(requestedRoute) {
        val target = requestedRoute
        if (target != null && MainDestination.entries.any { it.route == target }) {
            navigateTopLevel(target)
            onRouteConsumed()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                MainDestination.entries.forEach { dest ->
                    val selected = currentRoute == dest.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateTopLevel(dest.route) },
                        icon = {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.icon,
                                contentDescription = dest.label
                            )
                        },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MainDestination.TODAY.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(MainDestination.TODAY.route) {
                TodayScreen(
                    viewModel = todayViewModel,
                    onOpenUnknot = { navigateTopLevel(MainDestination.UNKNOT.route) }
                )
            }
            composable(MainDestination.UNKNOT.route) {
                UnknotScreen(
                    viewModel = unknotViewModel,
                    onGoToJournal = { navigateTopLevel(MainDestination.JOURNAL.route) }
                )
            }
            composable(MainDestination.LIBRARY.route) {
                LibraryScreen(viewModel = libraryViewModel)
            }
            composable(MainDestination.JOURNAL.route) {
                JournalScreen(viewModel = journalViewModel)
            }
        }
    }
}
