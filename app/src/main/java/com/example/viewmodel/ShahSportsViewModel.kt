package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.model.*
import com.example.notifications.MatchNotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MatchFilterOption(val label: String) {
    ALL("All"),
    T20("T20"),
    ODI("ODI"),
    TEST("Test"),
    WORLD_CUP("World Cup")
}

class ShahSportsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsStore = NotificationPreferencesStore(application)

    private val _matches = MutableStateFlow(CricketMatchCatalog.initialMatches())
    val matches: StateFlow<List<CricketMatch>> = _matches.asStateFlow()

    private val _selectedMatchFilter = MutableStateFlow(MatchFilterOption.ALL)
    val selectedMatchFilter: StateFlow<MatchFilterOption> = _selectedMatchFilter.asStateFlow()

    private val _isLiveTickerRunning = MutableStateFlow(true)
    val isLiveTickerRunning: StateFlow<Boolean> = _isLiveTickerRunning.asStateFlow()

    private val _tickerIntervalMs = MutableStateFlow(4500L)
    val tickerIntervalMs: StateFlow<Long> = _tickerIntervalMs.asStateFlow()

    private val _activeAlertBanner = MutableStateFlow<LiveAlertBanner?>(null)
    val activeAlertBanner: StateFlow<LiveAlertBanner?> = _activeAlertBanner.asStateFlow()

    // World Cup state
    val tournaments: List<WorldCupTournament> = WorldCupAnalyticsCatalog.tournaments
    val historicalTrends: List<HistoricalAnalyticsTrend> = WorldCupAnalyticsCatalog.historicalTrends
    val expertInsights: List<ExpertInsight> = WorldCupAnalyticsCatalog.expertInsights
    val teamWinRates: List<Pair<String, Float>> = WorldCupAnalyticsCatalog.teamWorldCupWinRates

    private val _selectedTournamentId = MutableStateFlow(tournaments.first().id)
    val selectedTournamentId: StateFlow<String> = _selectedTournamentId.asStateFlow()

    private val _selectedWcTeamFilter = MutableStateFlow("ALL")
    val selectedWcTeamFilter: StateFlow<String> = _selectedWcTeamFilter.asStateFlow()

    // Profile / Rankings / Players state
    private val _selectedRankingFormat = MutableStateFlow(MatchFormat.T20)
    val selectedRankingFormat: StateFlow<MatchFormat> = _selectedRankingFormat.asStateFlow()

    private val _playerSearchQuery = MutableStateFlow("")
    val playerSearchQuery: StateFlow<String> = _playerSearchQuery.asStateFlow()

    private val _selectedPlayerRole = MutableStateFlow<PlayerRole?>(null)
    val selectedPlayerRole: StateFlow<PlayerRole?> = _selectedPlayerRole.asStateFlow()

    private val _selectedPlayerDetail = MutableStateFlow<PlayerProfile?>(null)
    val selectedPlayerDetail: StateFlow<PlayerProfile?> = _selectedPlayerDetail.asStateFlow()

    val notificationPrefs: StateFlow<NotificationPreferences> = prefsStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NotificationPreferences())

    val favoriteFormat: StateFlow<MatchFormat> = prefsStore.favoriteFormatFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MatchFormat.T20)

    val remindedMatchIds: StateFlow<Set<String>> = prefsStore.remindedMatchIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val filteredMatches: StateFlow<List<CricketMatch>> = combine(
        _matches,
        _selectedMatchFilter
    ) { allMatches, filter ->
        when (filter) {
            MatchFilterOption.ALL -> allMatches
            MatchFilterOption.T20 -> allMatches.filter { it.format == MatchFormat.T20 }
            MatchFilterOption.ODI -> allMatches.filter { it.format == MatchFormat.ODI }
            MatchFilterOption.TEST -> allMatches.filter { it.format == MatchFormat.TEST }
            MatchFilterOption.WORLD_CUP -> allMatches.filter { it.isWorldCup }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), _matches.value)

    val filteredWorldCupMatches: StateFlow<List<WorldCupMatchRecord>> = combine(
        _selectedTournamentId,
        _selectedWcTeamFilter
    ) { tournamentId, teamCode ->
        WorldCupAnalyticsCatalog.matchRecords.filter { record ->
            record.tournamentId == tournamentId &&
                (teamCode == "ALL" || record.teamACode == teamCode || record.teamBCode == teamCode)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        WorldCupAnalyticsCatalog.matchRecords.filter { it.tournamentId == tournaments.first().id }
    )

    val filteredPlayers: StateFlow<List<PlayerProfile>> = combine(
        _playerSearchQuery,
        _selectedPlayerRole
    ) { query, role ->
        RankingsAndPlayersCatalog.players.filter { player ->
            val matchesRole = role == null || player.role == role
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                player.name.lowercase().contains(q) ||
                player.countryName.lowercase().contains(q) ||
                player.teamCode.lowercase().contains(q)
            matchesRole && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RankingsAndPlayersCatalog.players)

    private var tickerJob: Job? = null
    private var notificationCounter = 1001

    init {
        MatchNotificationHelper.ensureChannel(application)
        startLiveTicker()
    }

    private fun startLiveTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            var matchCycleIndex = 0
            while (true) {
                delay(_tickerIntervalMs.value)
                if (!_isLiveTickerRunning.value) continue

                val currentList = _matches.value
                val liveMatches = currentList.filter { it.status == MatchStatus.LIVE }
                if (liveMatches.isEmpty()) continue

                val targetLive = liveMatches[matchCycleIndex % liveMatches.size]
                matchCycleIndex++

                val tickResult = LiveBallEngine.simulateNextBall(targetLive)
                _matches.update { matchesList ->
                    matchesList.map { if (it.id == targetLive.id) tickResult.updatedMatch else it }
                }

                tickResult.alert?.let { alert ->
                    handlePotentialAlert(tickResult.updatedMatch, alert)
                }
            }
        }
    }

    fun triggerImmediateBall(matchId: String) {
        val target = _matches.value.firstOrNull { it.id == matchId } ?: return
        val tickResult = LiveBallEngine.simulateNextBall(target)
        _matches.update { list ->
            list.map { if (it.id == matchId) tickResult.updatedMatch else it }
        }
        tickResult.alert?.let { alert ->
            handlePotentialAlert(tickResult.updatedMatch, alert)
        }
    }

    private fun handlePotentialAlert(match: CricketMatch, alert: LiveAlertBanner) {
        val prefs = notificationPrefs.value
        if (!prefs.pushEnabled) return

        val teamFollowed = match.teamA.code in prefs.followedTeams ||
            match.teamB.code in prefs.followedTeams
        if (!teamFollowed) return

        if (match.isWorldCup && !prefs.worldCupAlerts) return

        val categoryEnabled = when (alert.category) {
            AlertCategory.WICKET -> prefs.wickets
            AlertCategory.BOUNDARY -> prefs.boundaries
            AlertCategory.MILESTONE -> prefs.milestones
            AlertCategory.MATCH_INFO -> prefs.tossAndStart || prefs.matchResults
        }
        if (!categoryEnabled) return

        _activeAlertBanner.value = alert
        MatchNotificationHelper.dispatchMatchAlert(
            context = getApplication(),
            notificationId = notificationCounter++,
            title = alert.title,
            body = alert.message
        )

        viewModelScope.launch {
            val currentId = alert.id
            delay(4000)
            if (_activeAlertBanner.value?.id == currentId) {
                _activeAlertBanner.value = null
            }
        }
    }

    fun sendTestNotification() {
        val alert = LiveAlertBanner(
            id = "test_${System.currentTimeMillis()}",
            matchId = "ind_aus_t20_3",
            title = "Shah Sports Live Alert",
            message = "WICKET! P. Cummins traps S. Yadav LBW at Melbourne (IND 168/4, 17.1 ov).",
            category = AlertCategory.WICKET
        )
        _activeAlertBanner.value = alert
        MatchNotificationHelper.dispatchMatchAlert(
            context = getApplication(),
            notificationId = notificationCounter++,
            title = alert.title,
            body = alert.message
        )
        viewModelScope.launch {
            delay(4200)
            if (_activeAlertBanner.value?.id == alert.id) {
                _activeAlertBanner.value = null
            }
        }
    }

    fun dismissAlertBanner() {
        _activeAlertBanner.value = null
    }

    fun setMatchFilter(option: MatchFilterOption) {
        _selectedMatchFilter.value = option
    }

    fun toggleLiveTicker() {
        _isLiveTickerRunning.value = !_isLiveTickerRunning.value
    }

    fun cycleTickerSpeed() {
        _tickerIntervalMs.value = when (_tickerIntervalMs.value) {
            4500L -> 2000L
            2000L -> 7500L
            else -> 4500L
        }
    }

    fun selectTournament(tournamentId: String) {
        _selectedTournamentId.value = tournamentId
    }

    fun selectWcTeamFilter(teamCode: String) {
        _selectedWcTeamFilter.value = teamCode
    }

    fun selectRankingFormat(format: MatchFormat) {
        _selectedRankingFormat.value = format
    }

    fun updatePlayerSearch(query: String) {
        _playerSearchQuery.value = query
    }

    fun selectPlayerRole(role: PlayerRole?) {
        _selectedPlayerRole.value = if (_selectedPlayerRole.value == role) null else role
    }

    fun openPlayerDetail(player: PlayerProfile?) {
        _selectedPlayerDetail.value = player
    }

    fun toggleMatchReminder(matchId: String) {
        viewModelScope.launch {
            prefsStore.toggleMatchReminder(matchId)
        }
    }

    fun setFavoriteFormat(format: MatchFormat) {
        viewModelScope.launch {
            prefsStore.setFavoriteFormat(format)
        }
    }

    fun updateNotificationPrefs(transform: (NotificationPreferences) -> NotificationPreferences) {
        viewModelScope.launch {
            prefsStore.updatePreferences(transform)
        }
    }

    fun toggleFollowedTeam(teamCode: String) {
        viewModelScope.launch {
            prefsStore.updatePreferences { current ->
                val nextTeams = if (teamCode in current.followedTeams) {
                    current.followedTeams - teamCode
                } else {
                    current.followedTeams + teamCode
                }
                current.copy(followedTeams = nextTeams)
            }
        }
    }

    fun getMatchById(matchId: String): CricketMatch? =
        _matches.value.firstOrNull { it.id == matchId }

    fun getTeamRankings(format: MatchFormat): List<TeamRankingRow> =
        RankingsAndPlayersCatalog.teamRankings[format].orEmpty()
}
