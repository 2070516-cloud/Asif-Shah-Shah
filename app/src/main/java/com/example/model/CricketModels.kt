package com.example.model

enum class MatchFormat(val label: String) {
    T20("T20"),
    ODI("ODI"),
    TEST("Test")
}

enum class MatchStatus(val label: String) {
    LIVE("LIVE"),
    UPCOMING("UPCOMING"),
    COMPLETED("RESULT")
}

enum class BallOutcome(val badge: String) {
    DOT("•"),
    SINGLE("1"),
    TWO("2"),
    THREE("3"),
    FOUR("4"),
    SIX("6"),
    WICKET("W"),
    WIDE("Wd"),
    NO_BALL("Nb")
}

data class TeamSummary(
    val code: String,
    val name: String,
    val shortName: String,
    val primaryColorHex: Long
)

data class InningsScore(
    val teamCode: String,
    val runs: Int,
    val wickets: Int,
    val completedOvers: Int,
    val ballsInCurrentOver: Int,
    val runRate: Double,
    val inningsLabel: String = ""
) {
    val oversFormatted: String
        get() = "$completedOvers.$ballsInCurrentOver"

    val scoreFormatted: String
        get() = if (wickets >= 10) "$runs" else "$runs/$wickets"
}

data class LiveBatter(
    val name: String,
    val runs: Int,
    val balls: Int,
    val fours: Int,
    val sixes: Int,
    val onStrike: Boolean
) {
    val strikeRate: Double
        get() = if (balls == 0) 0.0 else (runs * 100.0) / balls
}

data class LiveBowler(
    val name: String,
    val completedOvers: Int,
    val ballsInOver: Int,
    val maidens: Int,
    val runsConceded: Int,
    val wickets: Int
) {
    val oversFormatted: String
        get() = "$completedOvers.$ballsInOver"

    val economy: Double
        get() {
            val totalBalls = completedOvers * 6 + ballsInOver
            return if (totalBalls == 0) 0.0 else (runsConceded * 6.0) / totalBalls
        }
}

data class CommentaryBall(
    val id: String,
    val overLabel: String,
    val bowler: String,
    val batter: String,
    val runs: Int,
    val outcome: BallOutcome,
    val text: String,
    val isMilestone: Boolean = false,
    val milestoneNote: String? = null
)

data class BatterScorecardRow(
    val name: String,
    val dismissal: String,
    val runs: Int,
    val balls: Int,
    val fours: Int,
    val sixes: Int,
    val isNotOut: Boolean = false
) {
    val strikeRate: Double
        get() = if (balls == 0) 0.0 else (runs * 100.0) / balls
}

data class BowlerScorecardRow(
    val name: String,
    val overs: String,
    val maidens: Int,
    val runs: Int,
    val wickets: Int,
    val economy: Double
)

data class InningsScorecard(
    val teamCode: String,
    val totalLabel: String,
    val extras: String,
    val batters: List<BatterScorecardRow>,
    val bowlers: List<BowlerScorecardRow>,
    val fallOfWickets: List<String>
)

data class WagonWheelShot(
    val angleDegrees: Float,
    val distanceRatio: Float,
    val runs: Int
)

data class OverRunPoint(
    val over: Int,
    val teamARuns: Int,
    val teamBRuns: Int,
    val wicketInOver: Boolean = false
)

data class CricketMatch(
    val id: String,
    val seriesName: String,
    val matchTitle: String,
    val format: MatchFormat,
    val status: MatchStatus,
    val venue: String,
    val city: String,
    val startTimeLabel: String,
    val teamA: TeamSummary,
    val teamB: TeamSummary,
    val inningsA: InningsScore?,
    val inningsB: InningsScore?,
    val battingTeamCode: String,
    val targetRuns: Int? = null,
    val statusBanner: String,
    val requiredRunRate: Double? = null,
    val winProbTeamA: Float = 0.5f,
    val currentBatters: List<LiveBatter> = emptyList(),
    val currentBowler: LiveBowler? = null,
    val recentBalls: List<BallOutcome> = emptyList(),
    val commentary: List<CommentaryBall> = emptyList(),
    val scorecardA: InningsScorecard? = null,
    val scorecardB: InningsScorecard? = null,
    val overProgression: List<OverRunPoint> = emptyList(),
    val wagonWheel: List<WagonWheelShot> = emptyList(),
    val streamUrl: String,
    val hasLiveStream: Boolean = true,
    val streamViewersLabel: String = "1.4M watching",
    val isWorldCup: Boolean = false,
    val expertTakeaway: String = ""
)

data class WorldCupTournament(
    val id: String,
    val title: String,
    val year: Int,
    val format: MatchFormat,
    val host: String,
    val championCode: String,
    val runnerUpCode: String,
    val playerOfTournament: String,
    val totalMatches: Int,
    val avgRunRate: Double
)

data class WorldCupMatchRecord(
    val id: String,
    val tournamentId: String,
    val stage: String,
    val matchNo: String,
    val date: String,
    val venue: String,
    val teamACode: String,
    val teamBCode: String,
    val scoreA: String,
    val scoreB: String,
    val winnerCode: String,
    val resultSummary: String,
    val playerOfMatch: String,
    val tossDecision: String,
    val keyTurningPoint: String
)

data class HistoricalAnalyticsTrend(
    val edition: String,
    val year: Int,
    val avgPowerplayRr: Double,
    val avgTotalScore: Int,
    val chasingWinPct: Float,
    val spinWicketPct: Float
)

data class ExpertInsight(
    val id: String,
    val title: String,
    val category: String,
    val analyst: String,
    val metricHeadline: String,
    val summary: String,
    val tacticalPoints: List<String>,
    val tournamentId: String
)

data class TeamRankingRow(
    val rank: Int,
    val teamCode: String,
    val teamName: String,
    val matches: Int,
    val points: Int,
    val rating: Int,
    val trend: Int // +1 up, 0 same, -1 down
)

enum class PlayerRole(val label: String) {
    BATTER("Batter"),
    BOWLER("Bowler"),
    ALL_ROUNDER("All-Rounder")
}

data class PlayerFormatStats(
    val matches: Int,
    val innings: Int,
    val runs: Int,
    val highestScore: String,
    val battingAvg: Double,
    val strikeRate: Double,
    val hundreds: Int,
    val fifties: Int,
    val wickets: Int,
    val bowlingAvg: Double,
    val economy: Double,
    val bestBowling: String
)

data class PlayerProfile(
    val id: String,
    val name: String,
    val teamCode: String,
    val countryName: String,
    val role: PlayerRole,
    val battingStyle: String,
    val bowlingStyle: String,
    val iccRankTest: Int?,
    val iccRankOdi: Int?,
    val iccRankT20: Int?,
    val formatStats: Map<MatchFormat, PlayerFormatStats>,
    val recentFormRuns: List<Int>,
    val signatureTag: String
)

data class NotificationPreferences(
    val pushEnabled: Boolean = true,
    val wickets: Boolean = true,
    val boundaries: Boolean = false,
    val milestones: Boolean = true,
    val tossAndStart: Boolean = true,
    val matchResults: Boolean = true,
    val worldCupAlerts: Boolean = true,
    val followedTeams: Set<String> = setOf("IND", "AUS", "ENG", "PAK")
)

data class LiveAlertBanner(
    val id: String,
    val matchId: String,
    val title: String,
    val message: String,
    val category: AlertCategory
)

enum class AlertCategory {
    WICKET,
    BOUNDARY,
    MILESTONE,
    MATCH_INFO
}
