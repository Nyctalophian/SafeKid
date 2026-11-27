package com.example.safekid.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.safekid.Routes
import com.example.safekid.data.repository.RoomSafeKidRepositoryImpl
import com.example.safekid.ui.screen.DetailScreen
import com.example.safekid.ui.detail.DetailViewModel
import com.example.safekid.ui.favorites.FavoritesScreen
import com.example.safekid.ui.favorites.FavoritesViewModel
import com.example.safekid.ui.home.HomeViewModel
import com.example.safekid.ui.screen.ActivityScreen
import com.example.safekid.ui.activity.ActivityViewModel
import com.example.safekid.ui.screen.FilterScreen
import com.example.safekid.ui.filter.FilterViewModel
import com.example.safekid.ui.screen.HomeScreen
import com.example.safekid.ui.screen.ReportScreen
import com.example.safekid.ui.report.ReportViewModel
import com.example.safekid.ui.notification.NotificationViewModel
import com.example.safekid.ui.screen.NotificationScreen
import com.example.safekid.ui.screen.LoginAsParentScreen

@Composable
fun SafeKidNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current.applicationContext
    val repository = remember {
        RoomSafeKidRepositoryImpl.getInstance(context)
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomBarRoutes = listOf(
        Routes.HOME,
        Routes.ACTIVITY,
        Routes.FILTER,
        Routes.REPORT
    )

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomBarRoutes) {
                BottomNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Routes.HOME) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Routes.LOGIN) {
                LoginAsParentScreen(
                    onLoginSuccess = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.HOME) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.factory(repository)
                )
                val homeUiState by homeViewModel.uiState.collectAsState()

                HomeScreen(
                    uiState = homeUiState,
                    onNavigateToDetail = { itemId ->
                        navController.navigate(Routes.detail(itemId))
                    },
                    onNavigateToActivity = {
                        navController.navigate(Routes.ACTIVITY)
                    },
                    onNavigateToFavorites = {
                        navController.navigate(Routes.FAVORITES)
                    },
                    onNavigateToNotifications = {
                        navController.navigate(Routes.NOTIFICATIONS)
                    }
                )
            }

            composable(Routes.ACTIVITY) {
                val activityViewModel: ActivityViewModel = viewModel(
                    factory = ActivityViewModel.factory(repository)
                )
                val activityUiState by activityViewModel.uiState.collectAsState()

                ActivityScreen(
                    uiState = activityUiState,
                    onSearchQueryChange = activityViewModel::onSearchQueryChange,
                    onSelectFilter = activityViewModel::selectFilter,
                    onNavigateToDetail = { itemId ->
                        navController.navigate(Routes.detail(itemId))
                    },
                    onNavigateToFavorites = {
                        navController.navigate(Routes.FAVORITES)
                    }
                )
            }

            composable(Routes.FILTER) {
                val filterViewModel: FilterViewModel = viewModel(
                    factory = FilterViewModel.factory(repository)
                )
                val filterUiState by filterViewModel.uiState.collectAsState()

                FilterScreen(
                    uiState = filterUiState,
                    onSearchQueryChange = filterViewModel::onSearchQueryChange,
                    onNewDomainInputChange = filterViewModel::onNewDomainInputChange,
                    onSelectTab = filterViewModel::selectTab,
                    onAddRule = filterViewModel::addRule,
                    onDomainCheckInputChange = filterViewModel::onDomainCheckInputChange,
                    onCheckDomain = filterViewModel::checkDomain,
                    onNavigateToFavorites = {
                        navController.navigate(Routes.FAVORITES)
                    },
                    onRemoveRule = { item -> filterViewModel.unblockDomain(item.id) }
                )
            }

            composable(Routes.REPORT) {
                val reportViewModel: ReportViewModel = viewModel(
                    factory = ReportViewModel.factory(repository)
                )
                val reportUiState by reportViewModel.uiState.collectAsState()

                ReportScreen(
                    uiState = reportUiState,
                    onNavigateToFavorites = {
                        navController.navigate(Routes.FAVORITES)
                    }
                )
            }

            composable(Routes.NOTIFICATIONS) {
                val notificationViewModel: NotificationViewModel = viewModel(
                    factory = NotificationViewModel.factory(repository)
                )
                val notificationUiState by notificationViewModel.uiState.collectAsState()

                NotificationScreen(
                    uiState = notificationUiState,
                    onSelectTab = notificationViewModel::selectTab,
                    onMarkAsRead = notificationViewModel::markAsRead,
                    onMarkAllAsRead = notificationViewModel::markAllAsRead,
                    onSimulateBlocked = { notificationViewModel.simulateRiskyActivity(isBlocked = true) },
                    onSimulateReview = { notificationViewModel.simulateRiskyActivity(isBlocked = false) },
                    onOpenActivityDetail = { itemId ->
                        navController.navigate(Routes.detail(itemId))
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.FAVORITES) {
                val favoritesViewModel: FavoritesViewModel = viewModel(
                    factory = FavoritesViewModel.factory(repository)
                )
                val favoritesUiState by favoritesViewModel.uiState.collectAsState()

                FavoritesScreen(
                    uiState = favoritesUiState,
                    onNavigateToDetail = { itemId ->
                        navController.navigate(Routes.detail(itemId))
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }



            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("itemId") { type = NavType.StringType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
                val detailViewModel: DetailViewModel = viewModel(
                    factory = DetailViewModel.factory(repository)
                )

                LaunchedEffect(itemId) {
                    detailViewModel.loadActivity(itemId)
                }

                val detailUiState by detailViewModel.uiState.collectAsState()

                DetailScreen(
                    uiState = detailUiState,
                    onToggleFavorite = detailViewModel::toggleFavorite,
                    onBlockDomain = detailViewModel::blockDomain,
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
