package com.example.data

import com.example.model.*

object CricketMatchCatalog {

    val teams: Map<String, TeamSummary> = listOf(
        TeamSummary("IND", "India", "IND", 0xFF2563EB),
        TeamSummary("AUS", "Australia", "AUS", 0xFFF59E0B),
        TeamSummary("ENG", "England", "ENG", 0xFFEF4444),
        TeamSummary("PAK", "Pakistan", "PAK", 0xFF10B981),
        TeamSummary("SA", "South Africa", "RSA", 0xFF059669),
        TeamSummary("NZ", "New Zealand", "NZL", 0xFF94A3B8),
        TeamSummary("WI", "West Indies", "WIN", 0xFF991B1B),
        TeamSummary("SL", "Sri Lanka", "SLK", 0xFF1D4ED8),
        TeamSummary("AFG", "Afghanistan", "AFG", 0xFF0284C7),
        TeamSummary("BAN", "Bangladesh", "BAN", 0xFF047857)
    ).associateBy { it.code }

    fun team(code: String): TeamSummary = teams[code] ?: TeamSummary(code, code, code, 0xFF64748B)

    // Public adaptive HLS test streams supported by ExoPlayer for broadcast preview
    private const val STREAM_HLS_MAIN = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    private const val STREAM_MP4_ALT = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    private const val STREAM_MP4_ALT2 = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"

    fun initialMatches(): List<CricketMatch> = listOf(
        CricketMatch(
            id = "ind_aus_t20_3",
            seriesName = "Border-Gavaskar T20I Series",
            matchTitle = "3rd T20I • Melbourne",
            format = MatchFormat.T20,
            status = MatchStatus.LIVE,
            venue = "Melbourne Cricket Ground",
            city = "Melbourne",
            startTimeLabel = "LIVE • 2nd Innings",
            teamA = team("IND"),
            teamB = team("AUS"),
            inningsA = InningsScore("AUS", 198, 5, 20, 0, 9.90, "1st Inn"),
            inningsB = InningsScore("IND", 164, 3, 16, 4, 9.84, "2nd Inn"),
            battingTeamCode = "IND",
            targetRuns = 199,
            statusBanner = "India need 35 runs in 20 balls",
            requiredRunRate = 10.50,
            winProbTeamA = 0.62f,
            currentBatters = listOf(
                LiveBatter("S. Yadav*", 68, 34, 6, 4, onStrike = true),
                LiveBatter("H. Pandya", 31, 17, 2, 2, onStrike = false)
            ),
            currentBowler = LiveBowler("P. Cummins", 3, 4, 0, 34, 1),
            recentBalls = listOf(
                BallOutcome.FOUR, BallOutcome.SINGLE, BallOutcome.SIX,
                BallOutcome.DOT, BallOutcome.TWO, BallOutcome.FOUR
            ),
            commentary = listOf(
                CommentaryBall(
                    id = "c_16_4",
                    overLabel = "16.4",
                    bowler = "P. Cummins",
                    batter = "S. Yadav",
                    runs = 4,
                    outcome = BallOutcome.FOUR,
                    text = "Whipped off the pads! Cummins goes full on middle-leg and Surya flicks it past deep square leg for four."
                ),
                CommentaryBall(
                    id = "c_16_3",
                    overLabel = "16.3",
                    bowler = "P. Cummins",
                    batter = "H. Pandya",
                    runs = 2,
                    outcome = BallOutcome.TWO,
                    text = "Punched crisply into the gap at wide long-off, rapid running gets them back for two."
                ),
                CommentaryBall(
                    id = "c_16_2",
                    overLabel = "16.2",
                    bowler = "P. Cummins",
                    batter = "H. Pandya",
                    runs = 0,
                    outcome = BallOutcome.DOT,
                    text = "Sharp bouncer clocked at 144 km/h, Pandya sways out of the line just in time."
                ),
                CommentaryBall(
                    id = "c_16_1",
                    overLabel = "16.1",
                    bowler = "P. Cummins",
                    batter = "S. Yadav",
                    runs = 6,
                    outcome = BallOutcome.SIX,
                    text = "INTO THE MCG SECOND TIER! Classic Suryakumar scoop over fine leg—68m of pure wrist timing.",
                    isMilestone = true,
                    milestoneNote = "50-run stand in 24 balls"
                ),
                CommentaryBall(
                    id = "c_15_6",
                    overLabel = "15.6",
                    bowler = "A. Zampa",
                    batter = "S. Yadav",
                    runs = 1,
                    outcome = BallOutcome.SINGLE,
                    text = "Tossed up outside off, eased down to long-off to retain strike."
                )
            ),
            scorecardA = InningsScorecard(
                teamCode = "AUS",
                totalLabel = "198/5 (20.0 Ov)",
                extras = "8 (wd 5, lb 3)",
                batters = listOf(
                    BatterScorecardRow("T. Head", "c Pant b Bumrah", 54, 29, 7, 3),
                    BatterScorecardRow("M. Marsh", "b Kuldeep", 41, 26, 4, 2),
                    BatterScorecardRow("G. Maxwell", "c Pandya b Arshdeep", 47, 22, 3, 4),
                    BatterScorecardRow("T. David", "not out", 33, 18, 2, 3, isNotOut = true),
                    BatterScorecardRow("J. Inglis", "not out", 15, 11, 1, 0, isNotOut = true)
                ),
                bowlers = listOf(
                    BowlerScorecardRow("J. Bumrah", "4.0", 0, 26, 2, 6.50),
                    BowlerScorecardRow("Arshdeep", "4.0", 0, 42, 1, 10.50),
                    BowlerScorecardRow("Kuldeep Y.", "4.0", 0, 35, 1, 8.75),
                    BowlerScorecardRow("H. Pandya", "4.0", 0, 44, 0, 11.00)
                ),
                fallOfWickets = listOf("1-68 (Head, 6.4)", "2-112 (Marsh, 11.2)", "3-164 (Maxwell, 16.5)")
            ),
            scorecardB = InningsScorecard(
                teamCode = "IND",
                totalLabel = "164/3 (16.4 Ov)",
                extras = "6 (wd 4, nb 2)",
                batters = listOf(
                    BatterScorecardRow("Y. Jaiswal", "c Inglis b Hazlewood", 38, 21, 5, 2),
                    BatterScorecardRow("S. Gill", "b Starc", 19, 16, 3, 0),
                    BatterScorecardRow("S. Yadav", "batting", 68, 34, 6, 4, isNotOut = true),
                    BatterScorecardRow("H. Pandya", "batting", 31, 17, 2, 2, isNotOut = true)
                ),
                bowlers = listOf(
                    BowlerScorecardRow("M. Starc", "4.0", 0, 44, 1, 11.00),
                    BowlerScorecardRow("J. Hazlewood", "3.0", 0, 27, 1, 9.00),
                    BowlerScorecardRow("P. Cummins", "3.4", 0, 34, 1, 9.27),
                    BowlerScorecardRow("A. Zampa", "4.0", 0, 38, 0, 9.50)
                ),
                fallOfWickets = listOf("1-52 (Gill, 5.1)", "2-78 (Jaiswal, 8.3)", "3-114 (Pant, 12.1)")
            ),
            overProgression = listOf(
                OverRunPoint(2, 19, 18),
                OverRunPoint(4, 38, 41),
                OverRunPoint(6, 61, 59, wicketInOver = true),
                OverRunPoint(8, 79, 75),
                OverRunPoint(10, 96, 94),
                OverRunPoint(12, 118, 112, wicketInOver = true),
                OverRunPoint(14, 139, 134),
                OverRunPoint(16, 158, 155)
            ),
            wagonWheel = listOf(
                WagonWheelShot(25f, 0.92f, 6),
                WagonWheelShot(68f, 0.85f, 4),
                WagonWheelShot(115f, 0.45f, 1),
                WagonWheelShot(145f, 0.90f, 4),
                WagonWheelShot(210f, 0.96f, 6),
                WagonWheelShot(255f, 0.84f, 4),
                WagonWheelShot(305f, 0.95f, 6),
                WagonWheelShot(340f, 0.62f, 2)
            ),
            streamUrl = STREAM_HLS_MAIN,
            streamViewersLabel = "2.1M watching",
            expertTakeaway = "India's 10.9 RPO against pace in overs 13–16 flips the chase; Australia need Cummins' slower cutters into the pitch."
        ),
        CricketMatch(
            id = "pak_nz_odi_2",
            seriesName = "Champions Tri-Series ODI",
            matchTitle = "2nd ODI • Karachi",
            format = MatchFormat.ODI,
            status = MatchStatus.LIVE,
            venue = "National Bank Stadium",
            city = "Karachi",
            startTimeLabel = "LIVE • 1st Innings",
            teamA = team("PAK"),
            teamB = team("NZ"),
            inningsA = InningsScore("PAK", 248, 4, 41, 3, 5.98, "1st Inn"),
            inningsB = null,
            battingTeamCode = "PAK",
            statusBanner = "Babar Azam (94*) approaches century",
            winProbTeamA = 0.58f,
            currentBatters = listOf(
                LiveBatter("B. Azam*", 94, 89, 9, 2, onStrike = true),
                LiveBatter("S. Agha", 42, 36, 4, 1, onStrike = false)
            ),
            currentBowler = LiveBowler("T. Boult", 7, 3, 0, 44, 2),
            recentBalls = listOf(
                BallOutcome.SINGLE, BallOutcome.FOUR, BallOutcome.DOT,
                BallOutcome.SINGLE, BallOutcome.TWO, BallOutcome.FOUR
            ),
            commentary = listOf(
                CommentaryBall(
                    id = "p_41_3",
                    overLabel = "41.3",
                    bowler = "T. Boult",
                    batter = "B. Azam",
                    runs = 4,
                    outcome = BallOutcome.FOUR,
                    text = "Text-book cover drive! Boult overpitches slightly and Babar leans in with surgical balance to move to 94."
                ),
                CommentaryBall(
                    id = "p_41_2",
                    overLabel = "41.2",
                    bowler = "T. Boult",
                    batter = "S. Agha",
                    runs = 2,
                    outcome = BallOutcome.TWO,
                    text = "Tucked behind square, agile running puts Babar back on strike."
                ),
                CommentaryBall(
                    id = "p_41_1",
                    overLabel = "41.1",
                    bowler = "T. Boult",
                    batter = "S. Agha",
                    runs = 1,
                    outcome = BallOutcome.SINGLE,
                    text = "Angle across off, guided to deep third."
                )
            ),
            overProgression = listOf(
                OverRunPoint(10, 54, 0),
                OverRunPoint(20, 108, 0, wicketInOver = true),
                OverRunPoint(30, 166, 0),
                OverRunPoint(40, 232, 0)
            ),
            wagonWheel = listOf(
                WagonWheelShot(42f, 0.90f, 4),
                WagonWheelShot(88f, 0.85f, 4),
                WagonWheelShot(190f, 0.94f, 6),
                WagonWheelShot(280f, 0.78f, 4)
            ),
            streamUrl = STREAM_MP4_ALT,
            streamViewersLabel = "940K watching",
            expertTakeaway = "Karachi's true bounce rewards square-of-the-wicket strokeplay; 325+ is par with dew expected after 8 PM."
        ),
        CricketMatch(
            id = "eng_sa_test_2",
            seriesName = "Basil D'Oliveira Test Trophy",
            matchTitle = "2nd Test • Day 3, Lord's",
            format = MatchFormat.TEST,
            status = MatchStatus.LIVE,
            venue = "Lord's Cricket Ground",
            city = "London",
            startTimeLabel = "LIVE • Day 3 Session 2",
            teamA = team("ENG"),
            teamB = team("SA"),
            inningsA = InningsScore("ENG", 342, 10, 88, 2, 3.87, "1st Inn"),
            inningsB = InningsScore("SA", 276, 6, 74, 1, 3.72, "1st Inn"),
            battingTeamCode = "SA",
            statusBanner = "South Africa trail by 66 runs",
            winProbTeamA = 0.54f,
            currentBatters = listOf(
                LiveBatter("T. Bavuma*", 78, 129, 10, 0, onStrike = true),
                LiveBatter("K. Verreynne", 34, 58, 5, 0, onStrike = false)
            ),
            currentBowler = LiveBowler("J. Archer", 16, 1, 3, 56, 2),
            recentBalls = listOf(
                BallOutcome.DOT, BallOutcome.DOT, BallOutcome.FOUR,
                BallOutcome.SINGLE, BallOutcome.DOT, BallOutcome.DOT
            ),
            commentary = listOf(
                CommentaryBall(
                    id = "e_74_1",
                    overLabel = "74.1",
                    bowler = "J. Archer",
                    batter = "T. Bavuma",
                    runs = 0,
                    outcome = BallOutcome.DOT,
                    text = "Heavy length ball angling down the Lord's slope, Bavuma defends solidly right under his eyes."
                ),
                CommentaryBall(
                    id = "e_73_6",
                    overLabel = "73.6",
                    bowler = "G. Atkinson",
                    batter = "K. Verreynne",
                    runs = 4,
                    outcome = BallOutcome.FOUR,
                    text = "Driven cleanly past mid-off as England push the field up to save the single."
                )
            ),
            overProgression = listOf(
                OverRunPoint(15, 58, 42),
                OverRunPoint(30, 122, 98, wicketInOver = true),
                OverRunPoint(45, 189, 156),
                OverRunPoint(60, 248, 219),
                OverRunPoint(74, 298, 276)
            ),
            wagonWheel = listOf(
                WagonWheelShot(52f, 0.88f, 4),
                WagonWheelShot(132f, 0.85f, 4),
                WagonWheelShot(240f, 0.87f, 4),
                WagonWheelShot(318f, 0.55f, 2)
            ),
            streamUrl = STREAM_MP4_ALT2,
            streamViewersLabel = "620K watching",
            expertTakeaway = "With the second new ball only 6 overs away, South Africa's 6th-wicket pair holds the Test match balance."
        ),
        CricketMatch(
            id = "wi_sl_wc_t20",
            seriesName = "ICC T20 World Cup Super 8",
            matchTitle = "Super 8 • Barbados",
            format = MatchFormat.T20,
            status = MatchStatus.LIVE,
            venue = "Kensington Oval",
            city = "Bridgetown",
            startTimeLabel = "LIVE • 1st Innings",
            teamA = team("WI"),
            teamB = team("SL"),
            inningsA = InningsScore("WI", 141, 4, 14, 2, 9.83, "1st Inn"),
            inningsB = null,
            battingTeamCode = "WI",
            statusBanner = "Pooran & Powell powering death-over surge",
            winProbTeamA = 0.67f,
            currentBatters = listOf(
                LiveBatter("N. Pooran*", 56, 28, 4, 5, onStrike = true),
                LiveBatter("R. Powell", 24, 13, 1, 2, onStrike = false)
            ),
            currentBowler = LiveBowler("W. Hasaranga", 3, 2, 0, 29, 2),
            recentBalls = listOf(
                BallOutcome.SIX, BallOutcome.DOT, BallOutcome.SIX,
                BallOutcome.SINGLE, BallOutcome.FOUR, BallOutcome.SINGLE
            ),
            commentary = listOf(
                CommentaryBall(
                    id = "w_14_2",
                    overLabel = "14.2",
                    bowler = "W. Hasaranga",
                    batter = "N. Pooran",
                    runs = 6,
                    outcome = BallOutcome.SIX,
                    text = "SLOG SWEPT OVER DEEP MIDWICKET! Pooran picks the googly early and dispatches it onto the roof."
                )
            ),
            streamUrl = STREAM_HLS_MAIN,
            streamViewersLabel = "810K watching",
            isWorldCup = true,
            expertTakeaway = "Windies hit a six every 7.4 balls at Kensington Oval—Sri Lanka must bowl wide yorkers to survive the final 5 overs."
        ),
        // Upcoming & Completed across formats
        CricketMatch(
            id = "ind_eng_test_upcoming",
            seriesName = "Pataudi Test Series 2026",
            matchTitle = "1st Test • Edgbaston",
            format = MatchFormat.TEST,
            status = MatchStatus.UPCOMING,
            venue = "Edgbaston Stadium",
            city = "Birmingham",
            startTimeLabel = "Tomorrow • 15:30 IST",
            teamA = team("ENG"),
            teamB = team("IND"),
            inningsA = null,
            inningsB = null,
            battingTeamCode = "ENG",
            statusBanner = "Starts in 18h 25m • Pitch report at toss",
            streamUrl = STREAM_HLS_MAIN,
            hasLiveStream = false,
            streamViewersLabel = "Pre-show live",
            expertTakeaway = "Pace bowlers with seam movement average 24.8 at Edgbaston across the last 5 Tests."
        ),
        CricketMatch(
            id = "aus_sa_odi_upcoming",
            seriesName = "Southern Cross ODI Cup",
            matchTitle = "1st ODI • Cape Town",
            format = MatchFormat.ODI,
            status = MatchStatus.UPCOMING,
            venue = "Newlands Cricket Ground",
            city = "Cape Town",
            startTimeLabel = "Fri • 17:00 IST",
            teamA = team("SA"),
            teamB = team("AUS"),
            inningsA = null,
            inningsB = null,
            battingTeamCode = "SA",
            statusBanner = "Day-Night ODI • Broadcast starts 30m prior",
            streamUrl = STREAM_MP4_ALT,
            hasLiveStream = false,
            streamViewersLabel = "Scheduled",
            expertTakeaway = "Table Mountain breeze creates sharp late swing under lights during the first 10 overs."
        ),
        CricketMatch(
            id = "ind_sa_wc_final",
            seriesName = "ICC Men's T20 World Cup",
            matchTitle = "Final • Kensington Oval",
            format = MatchFormat.T20,
            status = MatchStatus.COMPLETED,
            venue = "Kensington Oval",
            city = "Bridgetown",
            startTimeLabel = "FINAL • Highlights",
            teamA = team("IND"),
            teamB = team("SA"),
            inningsA = InningsScore("IND", 176, 7, 20, 0, 8.80, "1st Inn"),
            inningsB = InningsScore("SA", 169, 8, 20, 0, 8.45, "2nd Inn"),
            battingTeamCode = "IND",
            statusBanner = "India won by 7 runs • Match Replay",
            winProbTeamA = 1.0f,
            streamUrl = STREAM_HLS_MAIN,
            hasLiveStream = true,
            streamViewersLabel = "Full Replay HD",
            isWorldCup = true,
            expertTakeaway = "Bumrah, Arshdeep & Pandya conceded just 20 runs in the final 4 overs to defend 30 off 30."
        )
    )
}
