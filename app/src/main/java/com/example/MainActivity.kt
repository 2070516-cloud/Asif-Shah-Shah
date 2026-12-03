package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsCricket
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.LiveAlertFloatingBanner
import com.example.ui.components.NotificationPreferencesContent
import com.example.ui.screens.LiveStreamsScreen
import com.example.ui.screens.MatchCenterScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.ProfileDashboardScreen
import com.example.ui.screens.WorldCupHubScreen
import com.example.ui.theme.*
import com.example.viewmodel.ShahSportsViewModel

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelDestination("live", "Live", Icons.Filled.SportsCricket, Icons.Outlined.SportsCricket),
    TopLevelDestination("streams", "Streams", Icons.Filled.LiveTv, Icons.Outlined.LiveTv),
    TopLevelDestination("worldcup", "World Cup", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    TopLevelDestination("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            ShahSportsTheme {
                ShahSportsApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShahSportsApp(
    viewModel: ShahSportsViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isMatchDetailRoute = currentDestination?.route?.startsWith("match/") == true

    val allMatches by viewModel.matches.collectAsStateWithLifecycle()
    val filteredMatches by viewModel.filteredMatches.collectAsStateWithLifecycle()
    val selectedFilter by viewModel.selectedMatchFilter.collectAsStateWithLifecycle()
    val isLiveTickerRunning by viewModel.isLiveTickerRunning.collectAsStateWithLifecycle()
    val activeAlertBanner by viewModel.activeAlertBanner.collectAsStateWithLifecycle()

    val selectedTournamentId by viewModel.selectedTournamentId.collectAsStateWithLifecycle()
    val selectedWcTeamFilter by viewModel.selectedWcTeamFilter.collectAsStateWithLifecycle()
    val filteredWcMatches by viewModel.filteredWorldCupMatches.collectAsStateWithLifecycle()

    val favoriteFormat by viewModel.favoriteFormat.collectAsStateWithLifecycle()
    val selectedRankingFormat by viewModel.selectedRankingFormat.collectAsStateWithLifecycle()
    val filteredPlayers by viewModel.filteredPlayers.collectAsStateWithLifecycle()
    val playerSearchQuery by viewModel.playerSearchQuery.collectAsStateWithLifecycle()
    val selectedPlayerRole by viewModel.selectedPlayerRole.collectAsStateWithLifecycle()
    val selectedPlayerDetail by viewModel.selectedPlayerDetail.collectAsStateWithLifecycle()
    val notificationPrefs by viewModel.notificationPrefs.collectAsStateWithLifecycle()
    val remindedMatchIds by viewModel.remindedMatchIds.collectAsStateWithLifecycle()

    var showNotificationsSheet by remember { mutableStateOf(false) }

    if (showNotificationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNotificationsSheet = false },
            containerColor = ObsidianBg,
            contentColor = CrispWhite
        ) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text(
                    text = "Customizable Match Alerts",
                    style = MaterialTheme.typography.titleLarge,
                    color = CrispWhite,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                NotificationPreferencesContent(
                    prefs = notificationPrefs,
                    onUpdatePrefs = viewModel::updateNotificationPrefs,
                    onToggleTeam = viewModel::toggleFollowedTeam,
                    onSendTestAlert = viewModel::sendTestNotification
                )
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                if (!useNavigationRail && !isMatchDetailRoute) {
                    NavigationBar(
                        containerColor = SlateSurface,
                        contentColor = CrispWhite,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PitchEmerald,
                                    selectedTextColor = PitchEmerald,
                                    indicatorColor = DeepEmeraldContainer,
                                    unselectedIconColor = CoolMuted,
                                    unselectedTextColor = CoolMuted
                                ),
                                modifier = Modifier.testTag("nav_${dest.route}")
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
                if (useNavigationRail && !isMatchDetailRoute) {
                    NavigationRail(
                        containerColor = SlateSurface,
                        contentColor = CrispWhite
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PitchEmerald,
                                    selectedTextColor = PitchEmerald,
                                    indicatorColor = DeepEmeraldContainer,
                                    unselectedIconColor = CoolMuted,
                                    unselectedTextColor = CoolMuted
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = "live"
                    ) {
                        composable("live") {
                            MatchCenterScreen(
                                matches = filteredMatches,
                                selectedFilter = selectedFilter,
                                isLiveTickerRunning = isLiveTickerRunning,
                                remindedMatchIds = remindedMatchIds,
                                onSelectFilter = viewModel::setMatchFilter,
                                onToggleTicker = viewModel::toggleLiveTicker,
                                onOpenMatchDetail = { matchId -> navController.navigate("match/$matchId") },
                                onOpenStream = { matchId -> navController.navigate("match/$matchId") },
                                onOpenNotificationsSheet = { showNotificationsSheet = true },
                                onToggleReminder = viewModel::toggleMatchReminder
                            )
                        }

                        composable("streams") {
                            LiveStreamsScreen(
                                matches = allMatches,
                                remindedMatchIds = remindedMatchIds,
                                onOpenMatchDetail = { matchId -> navController.navigate("match/$matchId") },
                                onToggleReminder = viewModel::toggleMatchReminder
                            )
                        }

                        composable("worldcup") {
                            WorldCupHubScreen(
                                tournaments = viewModel.tournaments,
                                selectedTournamentId = selectedTournamentId,
                                selectedTeamFilter = selectedWcTeamFilter,
                                matches = filteredWcMatches,
                                trends = viewModel.historicalTrends,
                                teamWinRates = viewModel.teamWinRates,
                                insights = viewModel.expertInsights,
                                onSelectTournament = viewModel::selectTournament,
                                onSelectTeamFilter = viewModel::selectWcTeamFilter
                            )
                        }

                        composable("profile") {
                            ProfileDashboardScreen(
                                favoriteFormat = favoriteFormat,
                                selectedRankingFormat = selectedRankingFormat,
                                teamRankings = viewModel.getTeamRankings(selectedRankingFormat),
                                players = filteredPlayers,
                                playerSearchQuery = playerSearchQuery,
                                selectedPlayerRole = selectedPlayerRole,
                                selectedPlayerDetail = selectedPlayerDetail,
                                notificationPrefs = notificationPrefs,
                                onSelectFavoriteFormat = viewModel::setFavoriteFormat,
                                onSelectRankingFormat = viewModel::selectRankingFormat,
                                onUpdatePlayerSearch = viewModel::updatePlayerSearch,
                                onSelectPlayerRole = viewModel::selectPlayerRole,
                                onOpenPlayerDetail = viewModel::openPlayerDetail,
                                onUpdatePrefs = viewModel::updateNotificationPrefs,
                                onToggleFollowedTeam = viewModel::toggleFollowedTeam,
                                onSendTestAlert = viewModel::sendTestNotification
                            )
                        }

                        composable(
                            route = "match/{matchId}",
                            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val matchId = backStackEntry.arguments?.getString("matchId").orEmpty()
                            val match = allMatches.firstOrNull { it.id == matchId } ?: allMatches.first()
                            MatchDetailScreen(
                                match = match,
                                isLiveTickerRunning = isLiveTickerRunning,
                                onBack = { navController.popBackStack() },
                                onSimulateNextBall = { viewModel.triggerImmediateBall(match.id) },
                                onToggleTicker = viewModel::toggleLiveTicker
                            )
                        }
                    }

                    // Live Match Alert Overlay Banner
                    LiveAlertFloatingBanner(
                        alert = activeAlertBanner,
                        onClick = { matchId ->
                            viewModel.dismissAlertBanner()
                            navController.navigate("match/$matchId")
                        },
                        onDismiss = viewModel::dismissAlertBanner,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}
