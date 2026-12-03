package com.example.data

import com.example.model.*

object WorldCupAnalyticsCatalog {

    val tournaments: List<WorldCupTournament> = listOf(
        WorldCupTournament(
            id = "t20wc_2024",
            title = "ICC T20 World Cup 2024",
            year = 2024,
            format = MatchFormat.T20,
            host = "West Indies & USA",
            championCode = "IND",
            runnerUpCode = "SA",
            playerOfTournament = "Jasprit Bumrah (15 wkts, 4.17 Econ)",
            totalMatches = 55,
            avgRunRate = 7.72
        ),
        WorldCupTournament(
            id = "odiwc_2023",
            title = "ICC Cricket World Cup 2023",
            year = 2023,
            format = MatchFormat.ODI,
            host = "India",
            championCode = "AUS",
            runnerUpCode = "IND",
            playerOfTournament = "Virat Kohli (765 runs, 95.62 Avg)",
            totalMatches = 48,
            avgRunRate = 5.89
        ),
        WorldCupTournament(
            id = "odiwc_2019",
            title = "ICC Cricket World Cup 2019",
            year = 2019,
            format = MatchFormat.ODI,
            host = "England & Wales",
            championCode = "ENG",
            runnerUpCode = "NZ",
            playerOfTournament = "Kane Williamson (578 runs, 82.57 Avg)",
            totalMatches = 48,
            avgRunRate = 5.56
        ),
        WorldCupTournament(
            id = "t20wc_2022",
            title = "ICC T20 World Cup 2022",
            year = 2022,
            format = MatchFormat.T20,
            host = "Australia",
            championCode = "ENG",
            runnerUpCode = "PAK",
            playerOfTournament = "Sam Curran (13 wkts, 6.52 Econ)",
            totalMatches = 45,
            avgRunRate = 7.58
        )
    )

    val matchRecords: List<WorldCupMatchRecord> = listOf(
        // 2024 T20 WC
        WorldCupMatchRecord(
            id = "wc24_final",
            tournamentId = "t20wc_2024",
            stage = "Final",
            matchNo = "Match 55",
            date = "Jun 29, 2024",
            venue = "Kensington Oval, Barbados",
            teamACode = "IND",
            teamBCode = "SA",
            scoreA = "176/7 (20)",
            scoreB = "169/8 (20)",
            winnerCode = "IND",
            resultSummary = "India won by 7 runs",
            playerOfMatch = "Virat Kohli (76 off 59)",
            tossDecision = "IND won toss, chose to bat",
            keyTurningPoint = "Bumrah dismissed Jansen (17.4) & Surya's boundary catch for Miller (19.1)."
        ),
        WorldCupMatchRecord(
            id = "wc24_sf2",
            tournamentId = "t20wc_2024",
            stage = "Semi-Final 2",
            matchNo = "Match 54",
            date = "Jun 27, 2024",
            venue = "Providence Stadium, Guyana",
            teamACode = "IND",
            teamBCode = "ENG",
            scoreA = "171/7 (20)",
            scoreB = "103 (16.4)",
            winnerCode = "IND",
            resultSummary = "India won by 68 runs",
            playerOfMatch = "Axar Patel (3/23)",
            tossDecision = "ENG won toss, chose to bowl",
            keyTurningPoint = "Axar & Kuldeep claimed 6/42 in 8 overs on a low-bounce surface."
        ),
        WorldCupMatchRecord(
            id = "wc24_sf1",
            tournamentId = "t20wc_2024",
            stage = "Semi-Final 1",
            matchNo = "Match 53",
            date = "Jun 26, 2024",
            venue = "Brian Lara Stadium, Tarouba",
            teamACode = "AFG",
            teamBCode = "SA",
            scoreA = "56 (11.5)",
            scoreB = "60/1 (8.5)",
            winnerCode = "SA",
            resultSummary = "South Africa won by 9 wickets",
            playerOfMatch = "Marco Jansen (3/16)",
            tossDecision = "AFG won toss, chose to bat",
            keyTurningPoint = "Jansen & Rabada dismantled the top order inside the powerplay (28/5)."
        ),
        WorldCupMatchRecord(
            id = "wc24_s8_aus",
            tournamentId = "t20wc_2024",
            stage = "Super 8",
            matchNo = "Match 51",
            date = "Jun 24, 2024",
            venue = "Daren Sammy Stadium, St Lucia",
            teamACode = "IND",
            teamBCode = "AUS",
            scoreA = "205/5 (20)",
            scoreB = "181/7 (20)",
            winnerCode = "IND",
            resultSummary = "India won by 24 runs",
            playerOfMatch = "Rohit Sharma (92 off 41)",
            tossDecision = "AUS won toss, chose to bowl",
            keyTurningPoint = "Rohit's 29-run onslaught off Mitchell Starc in over 3 set the tempo."
        ),
        WorldCupMatchRecord(
            id = "wc24_s8_afg",
            tournamentId = "t20wc_2024",
            stage = "Super 8",
            matchNo = "Match 48",
            date = "Jun 22, 2024",
            venue = "Arnos Vale, St Vincent",
            teamACode = "AFG",
            teamBCode = "AUS",
            scoreA = "148/6 (20)",
            scoreB = "127 (19.2)",
            winnerCode = "AFG",
            resultSummary = "Afghanistan won by 21 runs",
            playerOfMatch = "Gulbadin Naib (4/20)",
            tossDecision = "AUS won toss, chose to bowl",
            keyTurningPoint = "118-run opening stand by Gurbaz & Zadran followed by Naib's middle-overs spell."
        ),
        WorldCupMatchRecord(
            id = "wc24_grp_pak",
            tournamentId = "t20wc_2024",
            stage = "Group A",
            matchNo = "Match 19",
            date = "Jun 9, 2024",
            venue = "Nassau County Stadium, New York",
            teamACode = "IND",
            teamBCode = "PAK",
            scoreA = "119 (19)",
            scoreB = "113/7 (20)",
            winnerCode = "IND",
            resultSummary = "India won by 6 runs",
            playerOfMatch = "Jasprit Bumrah (3/14)",
            tossDecision = "PAK won toss, chose to bowl",
            keyTurningPoint = "Bumrah bowled Rizwan (14.1) and delivered 15 dot balls in 4 overs."
        ),
        WorldCupMatchRecord(
            id = "wc24_s8_wi",
            tournamentId = "t20wc_2024",
            stage = "Super 8",
            matchNo = "Match 50",
            date = "Jun 23, 2024",
            venue = "Sir Vivian Richards Stadium, Antigua",
            teamACode = "WI",
            teamBCode = "SA",
            scoreA = "135/8 (20)",
            scoreB = "124/7 (16.1)",
            winnerCode = "SA",
            resultSummary = "South Africa won by 3 wickets (DLS)",
            playerOfMatch = "Tabraiz Shamsi (3/27)",
            tossDecision = "SA won toss, chose to bowl",
            keyTurningPoint = "Jansen's final-over six sealed a tense DLS chase in Antigua."
        ),
        WorldCupMatchRecord(
            id = "wc24_grp_ban",
            tournamentId = "t20wc_2024",
            stage = "Super 8",
            matchNo = "Match 52",
            date = "Jun 24, 2024",
            venue = "Arnos Vale, St Vincent",
            teamACode = "AFG",
            teamBCode = "BAN",
            scoreA = "115/5 (20)",
            scoreB = "105 (17.5)",
            winnerCode = "AFG",
            resultSummary = "Afghanistan won by 8 runs (DLS)",
            playerOfMatch = "Naveen-ul-Haq (4/26)",
            tossDecision = "AFG won toss, chose to bat",
            keyTurningPoint = "Rashid Khan & Naveen took back-to-back wickets in over 18 to reach maiden SF."
        ),
        // 2023 ODI WC
        WorldCupMatchRecord(
            id = "wc23_final",
            tournamentId = "odiwc_2023",
            stage = "Final",
            matchNo = "Match 48",
            date = "Nov 19, 2023",
            venue = "Narendra Modi Stadium, Ahmedabad",
            teamACode = "IND",
            teamBCode = "AUS",
            scoreA = "240 (50)",
            scoreB = "241/4 (43)",
            winnerCode = "AUS",
            resultSummary = "Australia won by 6 wickets",
            playerOfMatch = "Travis Head (137 off 120)",
            tossDecision = "AUS won toss, chose to bowl",
            keyTurningPoint = "Cummins' disciplined cutters & Head's 192-run stand with Labuschagne."
        ),
        WorldCupMatchRecord(
            id = "wc23_sf1",
            tournamentId = "odiwc_2023",
            stage = "Semi-Final 1",
            matchNo = "Match 46",
            date = "Nov 15, 2023",
            venue = "Wankhede Stadium, Mumbai",
            teamACode = "IND",
            teamBCode = "NZ",
            scoreA = "397/4 (50)",
            scoreB = "327 (48.5)",
            winnerCode = "IND",
            resultSummary = "India won by 70 runs",
            playerOfMatch = "Mohammed Shami (7/57)",
            tossDecision = "IND won toss, chose to bat",
            keyTurningPoint = "Kohli's record 50th ODI century & Shami's 7-wicket haul."
        ),
        WorldCupMatchRecord(
            id = "wc23_sf2",
            tournamentId = "odiwc_2023",
            stage = "Semi-Final 2",
            matchNo = "Match 47",
            date = "Nov 16, 2023",
            venue = "Eden Gardens, Kolkata",
            teamACode = "SA",
            teamBCode = "AUS",
            scoreA = "212 (49.4)",
            scoreB = "215/7 (47.2)",
            winnerCode = "AUS",
            resultSummary = "Australia won by 3 wickets",
            playerOfMatch = "Travis Head (62 & 2/21)",
            tossDecision = "SA won toss, chose to bat",
            keyTurningPoint = "Starc & Hazlewood reduced SA to 24/4 in overcast Kolkata conditions."
        ),
        WorldCupMatchRecord(
            id = "wc23_grp_pak",
            tournamentId = "odiwc_2023",
            stage = "League Stage",
            matchNo = "Match 12",
            date = "Oct 14, 2023",
            venue = "Narendra Modi Stadium, Ahmedabad",
            teamACode = "PAK",
            teamBCode = "IND",
            scoreA = "191 (42.5)",
            scoreB = "192/3 (30.3)",
            winnerCode = "IND",
            resultSummary = "India won by 7 wickets",
            playerOfMatch = "Jasprit Bumrah (2/19)",
            tossDecision = "IND won toss, chose to bowl",
            keyTurningPoint = "Pakistan collapsed from 155/2 to 191 all out as Bumrah & Kuldeep struck."
        ),
        WorldCupMatchRecord(
            id = "wc23_grp_sl",
            tournamentId = "odiwc_2023",
            stage = "League Stage",
            matchNo = "Match 33",
            date = "Nov 2, 2023",
            venue = "Wankhede Stadium, Mumbai",
            teamACode = "IND",
            teamBCode = "SL",
            scoreA = "357/8 (50)",
            scoreB = "55 (19.4)",
            winnerCode = "IND",
            resultSummary = "India won by 302 runs",
            playerOfMatch = "Mohammed Shami (5/18)",
            tossDecision = "SL won toss, chose to bowl",
            keyTurningPoint = "Siraj & Shami bowled an unplayable seam spell under lights."
        ),
        // 2019 ODI WC
        WorldCupMatchRecord(
            id = "wc19_final",
            tournamentId = "odiwc_2019",
            stage = "Final",
            matchNo = "Match 48",
            date = "Jul 14, 2019",
            venue = "Lord's, London",
            teamACode = "NZ",
            teamBCode = "ENG",
            scoreA = "241/8 (50)",
            scoreB = "241 (50)",
            winnerCode = "ENG",
            resultSummary = "Match tied (ENG won Super Over)",
            playerOfMatch = "Ben Stokes (84* & Super Over)",
            tossDecision = "NZ won toss, chose to bat",
            keyTurningPoint = "Stokes' 84* dragged England into a Super Over tied at 15-15."
        ),
        // 2022 T20 WC
        WorldCupMatchRecord(
            id = "wc22_final",
            tournamentId = "t20wc_2022",
            stage = "Final",
            matchNo = "Match 45",
            date = "Nov 13, 2022",
            venue = "Melbourne Cricket Ground",
            teamACode = "PAK",
            teamBCode = "ENG",
            scoreA = "137/8 (20)",
            scoreB = "138/5 (19)",
            winnerCode = "ENG",
            resultSummary = "England won by 5 wickets",
            playerOfMatch = "Sam Curran (3/12)",
            tossDecision = "ENG won toss, chose to bowl",
            keyTurningPoint = "Shaheen Afridi's injury in over 16 opened the door for Stokes' unbeaten 52*."
        )
    )

    val historicalTrends: List<HistoricalAnalyticsTrend> = listOf(
        HistoricalAnalyticsTrend("1999", 1999, 4.10, 232, 0.44f, 0.24f),
        HistoricalAnalyticsTrend("2007", 2007, 4.85, 258, 0.47f, 0.28f),
        HistoricalAnalyticsTrend("2015", 2015, 5.42, 286, 0.51f, 0.31f),
        HistoricalAnalyticsTrend("2019", 2019, 5.65, 294, 0.48f, 0.29f),
        HistoricalAnalyticsTrend("2023", 2023, 6.24, 312, 0.53f, 0.35f),
        HistoricalAnalyticsTrend("2024", 2024, 7.68, 162, 0.56f, 0.39f)
    )

    val expertInsights: List<ExpertInsight> = listOf(
        ExpertInsight(
            id = "exp_1",
            title = "Death-Over Pace Variation Wins Finals",
            category = "TACTICAL ANALYTICS",
            analyst = "Shah Sports Strategy Desk",
            metricHeadline = "6.12 ER vs 10.45 ER",
            summary = "Across the 2023 and 2024 World Cup knockouts, bowlers using >35% hard-length slower cutters in overs 16–20 conceded 4.33 fewer runs per over than full-slot pace.",
            tacticalPoints = listOf(
                "Back-of-the-hand slower balls dropped boundary percentage from 24% to 11%.",
                "Wide yorkers outside off-stump forced mistimed hits toward the longest square boundaries."
            ),
            tournamentId = "t20wc_2024"
        ),
        ExpertInsight(
            id = "exp_2",
            title = "Powerplay Intent Reshaped ODI Totals",
            category = "SCORING EVOLUTION",
            analyst = "Shah Analytics Lab",
            metricHeadline = "+38% Boundary Rate",
            summary = "ODI World Cup powerplay run rates jumped from 4.85 (2007) to 6.24 (2023) as aggressive openers prioritized strike rate over early consolidation.",
            tacticalPoints = listOf(
                "Teams scoring 65+ in overs 1–10 won 74% of league & knockout fixtures.",
                "Left-right opening combinations disrupted new-ball swing bowling lines."
            ),
            tournamentId = "odiwc_2023"
        ),
        ExpertInsight(
            id = "exp_3",
            title = "Wrist-Spin Dominance in Middle Overs",
            category = "SPIN METRICS",
            analyst = "Global Match Telemetry",
            metricHeadline = "39% Spin Wicket Share",
            summary = "In T20 World Cup 2024, wrist-spinners and left-arm orthodox bowlers combined for 39% of all wickets—the highest spin share in tournament history.",
            tacticalPoints = listOf(
                "Attacking stumps at 84–88 km/h forced batters across the line.",
                "Teams with 2 specialist spinners conceded 14 fewer runs per innings."
            ),
            tournamentId = "t20wc_2024"
        )
    )

    val teamWorldCupWinRates: List<Pair<String, Float>> = listOf(
        "AUS" to 0.75f,
        "IND" to 0.69f,
        "SA" to 0.62f,
        "NZ" to 0.59f,
        "ENG" to 0.56f,
        "PAK" to 0.55f,
        "WI" to 0.52f,
        "SL" to 0.49f
    )
}
