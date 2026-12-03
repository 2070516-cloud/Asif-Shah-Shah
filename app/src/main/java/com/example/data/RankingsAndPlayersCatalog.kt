package com.example.data

import com.example.model.*

object RankingsAndPlayersCatalog {

    val teamRankings: Map<MatchFormat, List<TeamRankingRow>> = mapOf(
        MatchFormat.TEST to listOf(
            TeamRankingRow(1, "AUS", "Australia", 28, 3512, 125, 0),
            TeamRankingRow(2, "IND", "India", 31, 3698, 119, 0),
            TeamRankingRow(3, "SA", "South Africa", 25, 2825, 113, 1),
            TeamRankingRow(4, "ENG", "England", 35, 3815, 109, -1),
            TeamRankingRow(5, "NZ", "New Zealand", 26, 2652, 102, 0),
            TeamRankingRow(6, "SL", "Sri Lanka", 24, 2112, 88, 1),
            TeamRankingRow(7, "PAK", "Pakistan", 24, 2040, 85, -1),
            TeamRankingRow(8, "WI", "West Indies", 25, 1925, 77, 0)
        ),
        MatchFormat.ODI to listOf(
            TeamRankingRow(1, "IND", "India", 39, 4719, 121, 0),
            TeamRankingRow(2, "AUS", "Australia", 36, 4176, 116, 0),
            TeamRankingRow(3, "PAK", "Pakistan", 32, 3552, 111, 1),
            TeamRankingRow(4, "SA", "South Africa", 34, 3706, 109, -1),
            TeamRankingRow(5, "NZ", "New Zealand", 35, 3640, 104, 0),
            TeamRankingRow(6, "SL", "Sri Lanka", 38, 3762, 99, 1),
            TeamRankingRow(7, "ENG", "England", 33, 3168, 96, -1),
            TeamRankingRow(8, "AFG", "Afghanistan", 30, 2730, 91, 1)
        ),
        MatchFormat.T20 to listOf(
            TeamRankingRow(1, "IND", "India", 58, 15602, 269, 0),
            TeamRankingRow(2, "AUS", "Australia", 44, 11440, 260, 0),
            TeamRankingRow(3, "ENG", "England", 46, 11730, 255, 0),
            TeamRankingRow(4, "WI", "West Indies", 48, 12048, 251, 1),
            TeamRankingRow(5, "NZ", "New Zealand", 51, 12597, 247, -1),
            TeamRankingRow(6, "SA", "South Africa", 45, 11025, 245, 0),
            TeamRankingRow(7, "PAK", "Pakistan", 52, 12376, 238, 0),
            TeamRankingRow(8, "AFG", "Afghanistan", 42, 9450, 225, 1)
        )
    )

    val players: List<PlayerProfile> = listOf(
        PlayerProfile(
            id = "p_kohli",
            name = "Virat Kohli",
            teamCode = "IND",
            countryName = "India",
            role = PlayerRole.BATTER,
            battingStyle = "Right-Handed Bat",
            bowlingStyle = "Right-Arm Medium",
            iccRankTest = 14,
            iccRankOdi = 3,
            iccRankT20 = null,
            formatStats = mapOf(
                MatchFormat.TEST to PlayerFormatStats(123, 210, 9230, "254*", 46.85, 55.58, 30, 31, 0, 0.0, 2.8, "-"),
                MatchFormat.ODI to PlayerFormatStats(295, 283, 13906, "183", 58.18, 93.54, 50, 72, 5, 136.0, 6.1, "1/13"),
                MatchFormat.T20 to PlayerFormatStats(125, 117, 4188, "122*", 48.69, 137.04, 1, 38, 4, 51.0, 8.0, "1/13")
            ),
            recentFormRuns = listOf(76, 54, 100, 48, 82),
            signatureTag = "Chase Master • 50 ODI 100s"
        ),
        PlayerProfile(
            id = "p_bumrah",
            name = "Jasprit Bumrah",
            teamCode = "IND",
            countryName = "India",
            role = PlayerRole.BOWLER,
            battingStyle = "Right-Handed Bat",
            bowlingStyle = "Right-Arm Fast",
            iccRankTest = 1,
            iccRankOdi = 5,
            iccRankT20 = 6,
            formatStats = mapOf(
                MatchFormat.TEST to PlayerFormatStats(45, 86, 332, "34*", 7.21, 46.2, 0, 0, 205, 19.40, 2.75, "6/27"),
                MatchFormat.ODI to PlayerFormatStats(89, 88, 91, "16*", 7.58, 69.4, 0, 0, 149, 23.55, 4.59, "6/19"),
                MatchFormat.T20 to PlayerFormatStats(70, 69, 8, "7", 2.66, 61.5, 0, 0, 89, 17.74, 6.27, "3/7")
            ),
            recentFormRuns = listOf(3, 4, 2, 5, 3),
            signatureTag = "ICC #1 Test Bowler • Yorker Specialist"
        ),
        PlayerProfile(
            id = "p_surya",
            name = "Suryakumar Yadav",
            teamCode = "IND",
            countryName = "India",
            role = PlayerRole.BATTER,
            battingStyle = "Right-Handed Bat",
            bowlingStyle = "Right-Arm Offbreak",
            iccRankTest = null,
            iccRankOdi = 42,
            iccRankT20 = 2,
            formatStats = mapOf(
                MatchFormat.T20 to PlayerFormatStats(78, 74, 2570, "117", 40.79, 168.63, 4, 21, 2, 16.5, 6.6, "2/5"),
                MatchFormat.ODI to PlayerFormatStats(37, 35, 773, "72*", 25.76, 105.02, 0, 4, 0, 0.0, 0.0, "-"),
                MatchFormat.TEST to PlayerFormatStats(1, 1, 8, "8", 8.0, 40.0, 0, 0, 0, 0.0, 0.0, "-")
            ),
            recentFormRuns = listOf(68, 75, 42, 102, 51),
            signatureTag = "360° T20 Strike Force"
        ),
        PlayerProfile(
            id = "p_head",
            name = "Travis Head",
            teamCode = "AUS",
            countryName = "Australia",
            role = PlayerRole.BATTER,
            battingStyle = "Left-Handed Bat",
            bowlingStyle = "Right-Arm Offbreak",
            iccRankTest = 5,
            iccRankOdi = 11,
            iccRankT20 = 1,
            formatStats = mapOf(
                MatchFormat.TEST to PlayerFormatStats(56, 94, 3720, "175", 43.25, 66.8, 9, 18, 14, 29.5, 3.6, "4/10"),
                MatchFormat.ODI to PlayerFormatStats(69, 66, 2645, "154*", 43.36, 104.7, 6, 16, 24, 48.2, 5.4, "2/21"),
                MatchFormat.T20 to PlayerFormatStats(38, 37, 1093, "91", 33.12, 160.49, 0, 5, 1, 35.0, 8.7, "1/16")
            ),
            recentFormRuns = listOf(54, 152, 80, 31, 76),
            signatureTag = "ICC #1 T20I Batter • Big-Game Hitter"
        ),
        PlayerProfile(
            id = "p_cummins",
            name = "Pat Cummins",
            teamCode = "AUS",
            countryName = "Australia",
            role = PlayerRole.BOWLER,
            battingStyle = "Right-Handed Bat",
            bowlingStyle = "Right-Arm Fast",
            iccRankTest = 3,
            iccRankOdi = 12,
            iccRankT20 = 19,
            formatStats = mapOf(
                MatchFormat.TEST to PlayerFormatStats(67, 125, 1430, "64*", 17.02, 47.4, 0, 3, 294, 22.42, 2.91, "6/23"),
                MatchFormat.ODI to PlayerFormatStats(90, 89, 535, "37*", 15.73, 75.8, 0, 0, 143, 28.45, 5.24, "5/70"),
                MatchFormat.T20 to PlayerFormatStats(57, 57, 158, "28", 13.16, 118.8, 0, 0, 66, 24.48, 7.39, "3/15")
            ),
            recentFormRuns = listOf(3, 4, 2, 3, 2),
            signatureTag = "World Cup Winning Captain"
        ),
        PlayerProfile(
            id = "p_babar",
            name = "Babar Azam",
            teamCode = "PAK",
            countryName = "Pakistan",
            role = PlayerRole.BATTER,
            battingStyle = "Right-Handed Bat",
            bowlingStyle = "Right-Arm Offbreak",
            iccRankTest = 12,
            iccRankOdi = 1,
            iccRankT20 = 5,
            formatStats = mapOf(
                MatchFormat.TEST to PlayerFormatStats(58, 104, 4195, "196", 43.24, 54.3, 9, 29, 2, 21.0, 3.5, "1/1"),
                MatchFormat.ODI to PlayerFormatStats(123, 120, 5957, "158", 56.73, 88.91, 19, 34, 0, 0.0, 0.0, "-"),
                MatchFormat.T20 to PlayerFormatStats(128, 121, 4223, "122", 39.83, 129.22, 3, 36, 0, 0.0, 0.0, "-")
            ),
            recentFormRuns = listOf(94, 62, 108, 41, 77),
            signatureTag = "ICC #1 ODI Batter • Classical Elegance"
        ),
        PlayerProfile(
            id = "p_root",
            name = "Joe Root",
            teamCode = "ENG",
            countryName = "England",
            role = PlayerRole.BATTER,
            battingStyle = "Right-Handed Bat",
            bowlingStyle = "Right-Arm Offbreak",
            iccRankTest = 1,
            iccRankOdi = 18,
            iccRankT20 = null,
            formatStats = mapOf(
                MatchFormat.TEST to PlayerFormatStats(152, 278, 12972, "262", 50.87, 57.1, 36, 65, 71, 45.2, 3.2, "5/8"),
                MatchFormat.ODI to PlayerFormatStats(171, 160, 6522, "133*", 47.60, 86.7, 16, 39, 27, 56.8, 5.7, "3/52"),
                MatchFormat.T20 to PlayerFormatStats(32, 30, 893, "90*", 35.72, 126.3, 0, 5, 6, 23.1, 7.5, "2/9")
            ),
            recentFormRuns = listOf(104, 62, 118, 34, 88),
            signatureTag = "ICC #1 Test Batter • 36 Test 100s"
        ),
        PlayerProfile(
            id = "p_rashid",
            name = "Rashid Khan",
            teamCode = "AFG",
            countryName = "Afghanistan",
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Right-Handed Bat",
            bowlingStyle = "Legbreak Googly",
            iccRankTest = null,
            iccRankOdi = 2,
            iccRankT20 = 2,
            formatStats = mapOf(
                MatchFormat.TEST to PlayerFormatStats(6, 11, 161, "51", 16.10, 64.1, 0, 1, 45, 20.44, 3.0, "7/137"),
                MatchFormat.ODI to PlayerFormatStats(111, 104, 1345, "60*", 19.77, 104.2, 0, 5, 198, 19.91, 4.21, "7/18"),
                MatchFormat.T20 to PlayerFormatStats(96, 96, 488, "48*", 15.25, 134.8, 0, 0, 161, 13.80, 6.08, "5/3")
            ),
            recentFormRuns = listOf(28, 19, 34, 14, 23),
            signatureTag = "T20 Strike Bowler • 6.08 Econ"
        ),
        PlayerProfile(
            id = "p_rabada",
            name = "Kagiso Rabada",
            teamCode = "SA",
            countryName = "South Africa",
            role = PlayerRole.BOWLER,
            battingStyle = "Left-Handed Bat",
            bowlingStyle = "Right-Arm Fast",
            iccRankTest = 2,
            iccRankOdi = 8,
            iccRankT20 = 18,
            formatStats = mapOf(
                MatchFormat.TEST to PlayerFormatStats(70, 126, 1004, "47", 12.10, 54.0, 0, 0, 327, 21.74, 3.31, "7/112"),
                MatchFormat.ODI to PlayerFormatStats(101, 99, 360, "31*", 14.4, 72.1, 0, 0, 157, 27.6, 5.01, "6/16"),
                MatchFormat.T20 to PlayerFormatStats(65, 65, 152, "22", 12.6, 112.5, 0, 0, 71, 27.2, 8.2, "3/20")
            ),
            recentFormRuns = listOf(4, 3, 2, 5, 3),
            signatureTag = "Fastest to 300 Test Wickets (Balls)"
        ),
        PlayerProfile(
            id = "p_pandya",
            name = "Hardik Pandya",
            teamCode = "IND",
            countryName = "India",
            role = PlayerRole.ALL_ROUNDER,
            battingStyle = "Right-Handed Bat",
            bowlingStyle = "Right-Arm Fast-Medium",
            iccRankTest = null,
            iccRankOdi = 16,
            iccRankT20 = 1,
            formatStats = mapOf(
                MatchFormat.T20 to PlayerFormatStats(109, 86, 1700, "71*", 28.33, 147.82, 0, 4, 89, 26.25, 8.15, "4/16"),
                MatchFormat.ODI to PlayerFormatStats(89, 64, 1769, "92*", 34.01, 110.35, 0, 11, 87, 35.12, 5.56, "4/24"),
                MatchFormat.TEST to PlayerFormatStats(11, 18, 532, "108", 31.29, 73.8, 1, 4, 17, 31.05, 3.38, "5/28")
            ),
            recentFormRuns = listOf(31, 46, 27, 50, 39),
            signatureTag = "ICC #1 T20I All-Rounder"
        )
    )
}
