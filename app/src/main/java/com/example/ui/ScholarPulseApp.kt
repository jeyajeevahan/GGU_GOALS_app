package com.example.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.components.FilterBottomSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.OpportunityDetailScreen
import com.example.ui.screens.PulseDashboardScreen
import com.example.ui.screens.RadarScreen
import com.example.ui.viewmodel.DashboardUiState
import com.example.ui.viewmodel.ScholarPulseViewModel
import com.example.util.NotificationHelper

object Routes {
    const val PULSE = "pulse"
    const val EXPLORE = "explore"
    const val RADAR = "radar"
    const val DETAIL = "detail/{opportunityId}"

    fun detail(id: String): String = "detail/$id"
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopDestinations = listOf(
    TopLevelDestination(
        route = Routes.PULSE,
        labelRes = R.string.nav_pulse,
        selectedIcon = Icons.Filled.Bolt,
        unselectedIcon = Icons.Outlined.Bolt,
        testTag = "nav_tab_pulse"
    ),
    TopLevelDestination(
        route = Routes.EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_tab_explore"
    ),
    TopLevelDestination(
        route = Routes.RADAR,
        labelRes = R.string.nav_radar,
        selectedIcon = Icons.Filled.NotificationsActive,
        unselectedIcon = Icons.Outlined.NotificationsNone,
        testTag = "nav_tab_radar"
    )
)

@Composable
fun ScholarPulseApp(
    initialOpportunityId: String? = null,
    viewModel: ScholarPulseViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var hasNotifPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var showFilterSheet by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        val msg = if (granted) {
            "Deadline push alerts enabled!"
        } else {
            "Notifications denied. You can enable them anytime in Settings."
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    val requestNotifPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotifPermission = true
        }
    }

    LaunchedEffect(initialOpportunityId) {
        if (!initialOpportunityId.isNullOrBlank()) {
            navController.navigate(Routes.detail(initialOpportunityId))
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevel = TopDestinations.any { it.route == currentRoute }

    val navigateToTopLevel: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val savedCount = (uiState as? DashboardUiState.Success)?.savedOpportunities?.size ?: 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (isTopLevel && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(dest.route) },
                                icon = {
                                    if (dest.route == Routes.RADAR && savedCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge {
                                                    Text("$savedCount")
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevel && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(dest.route) },
                                icon = {
                                    if (dest.route == Routes.RADAR && savedCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text("$savedCount") }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val state = uiState) {
                        is DashboardUiState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        is DashboardUiState.Error -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = state.message)
                            }
                        }

                        is DashboardUiState.Success -> {
                            NavHost(
                                navController = navController,
                                startDestination = Routes.PULSE,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable(Routes.PULSE) {
                                    PulseDashboardScreen(
                                        uiState = state,
                                        hasNotificationPermission = hasNotifPermission,
                                        onOpenFilters = { showFilterSheet = true },
                                        onSelectCountry = viewModel::selectCountry,
                                        onSelectField = viewModel::selectField,
                                        onSelectAcademicLevel = viewModel::selectAcademicLevel,
                                        onClearFilters = viewModel::clearAllFilters,
                                        onOpportunityClick = { id ->
                                            navController.navigate(Routes.detail(id))
                                        },
                                        onToggleSaved = viewModel::toggleSaved,
                                        onToggleAlert = viewModel::toggleAlerts,
                                        onTriggerSync = { viewModel.triggerSync(showBanner = true) },
                                        onDismissSyncBanner = viewModel::dismissSyncBanner,
                                        onOpenRadarTab = { navigateToTopLevel(Routes.RADAR) }
                                    )
                                }

                                composable(Routes.EXPLORE) {
                                    ExploreScreen(
                                        uiState = state,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectCategory,
                                        onSelectFunding = viewModel::selectFundingKind,
                                        onSelectSort = viewModel::updateSortOption,
                                        onOpenFilters = { showFilterSheet = true },
                                        onClearFilters = viewModel::clearAllFilters,
                                        onOpportunityClick = { id ->
                                            navController.navigate(Routes.detail(id))
                                        },
                                        onToggleSaved = viewModel::toggleSaved,
                                        onToggleAlert = viewModel::toggleAlerts
                                    )
                                }

                                composable(Routes.RADAR) {
                                    RadarScreen(
                                        uiState = state,
                                        hasNotificationPermission = hasNotifPermission,
                                        onRequestNotificationPermission = requestNotifPermission,
                                        onToggleLeadDay = viewModel::toggleLeadDay,
                                        onSetDailySyncEnabled = viewModel::setDailySyncEnabled,
                                        onSetNotifyUrgentAll = viewModel::setNotifyUrgentAll,
                                        onTriggerSync = { viewModel.triggerSync(showBanner = true) },
                                        onSendTestAlert = {
                                            val sent = viewModel.sendImmediateDeadlineAlert()
                                            if (sent) {
                                                Toast.makeText(
                                                    context,
                                                    "Deadline alert sent to notifications",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        onOpportunityClick = { id ->
                                            navController.navigate(Routes.detail(id))
                                        },
                                        onToggleSaved = viewModel::toggleSaved,
                                        onToggleAlert = viewModel::toggleAlerts,
                                        onBrowseExplore = { navigateToTopLevel(Routes.EXPLORE) }
                                    )
                                }

                                composable(
                                    route = Routes.DETAIL,
                                    arguments = listOf(
                                        navArgument("opportunityId") { type = NavType.StringType }
                                    )
                                ) { backStackEntry ->
                                    val oppId = backStackEntry.arguments?.getString("opportunityId").orEmpty()
                                    val opportunity by viewModel.observeOpportunity(oppId)
                                        .collectAsStateWithLifecycle(initialValue = null)

                                    OpportunityDetailScreen(
                                        opportunity = opportunity,
                                        onBack = { navController.popBackStack() },
                                        onToggleSaved = viewModel::toggleSaved,
                                        onToggleAlert = { opp ->
                                            if (!opp.alertsEnabled && !hasNotifPermission) {
                                                requestNotifPermission()
                                            }
                                            viewModel.toggleAlerts(opp)
                                        }
                                    )
                                }
                            }

                            if (showFilterSheet) {
                                FilterBottomSheet(
                                    filter = state.filter,
                                    resultCount = state.filteredOpportunities.size,
                                    onSelectCountry = viewModel::selectCountry,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSelectFunding = viewModel::selectFundingKind,
                                    onSelectField = viewModel::selectField,
                                    onSelectAcademicLevel = viewModel::selectAcademicLevel,
                                    onClearAll = viewModel::clearAllFilters,
                                    onDismiss = { showFilterSheet = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
