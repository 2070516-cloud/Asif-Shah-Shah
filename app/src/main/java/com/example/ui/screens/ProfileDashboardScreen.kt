package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CricketMatchCatalog
import com.example.model.*
import com.example.ui.components.NotificationPreferencesContent
import com.example.ui.components.TeamCrestBadge
import com.example.ui.theme.*

private enum class ProfileDashboardTab(val label: String) {
    PLAYERS("Player Stats"),
    RANKINGS("Team Rankings"),
    ALERTS("Match Alerts")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDashboardScreen(
    favoriteFormat: MatchFormat,
    selectedRankingFormat: MatchFormat,
    teamRankings: List<TeamRankingRow>,
    players: List<PlayerProfile>,
    playerSearchQuery: String,
    selectedPlayerRole: PlayerRole?,
    selectedPlayerDetail: PlayerProfile?,
    notificationPrefs: NotificationPreferences,
    onSelectFavoriteFormat: (MatchFormat) -> Unit,
    onSelectRankingFormat: (MatchFormat) -> Unit,
    onUpdatePlayerSearch: (String) -> Unit,
    onSelectPlayerRole: (PlayerRole?) -> Unit,
    onOpenPlayerDetail: (PlayerProfile?) -> Unit,
    onUpdatePrefs: ((NotificationPreferences) -> NotificationPreferences) -> Unit,
    onToggleFollowedTeam: (String) -> Unit,
    onSendTestAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(ProfileDashboardTab.PLAYERS) }

    if (selectedPlayerDetail != null) {
        ModalBottomSheet(
            onDismissRequest = { onOpenPlayerDetail(null) },
            containerColor = SlateSurface,
            contentColor = CrispWhite
        ) {
            PlayerStatsBottomSheetContent(player = selectedPlayerDetail)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Fan Profile Header Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, PitchEmerald, CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_shah_sports_logo),
                                contentDescription = "Shah Sports Fan Emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Shah Sports Profile",
                                style = MaterialTheme.typography.titleLarge,
                                color = CrispWhite
                            )
                            Text(
                                text = "Global Fan Pass • ${notificationPrefs.followedTeams.size} teams followed",
                                style = MaterialTheme.typography.bodySmall,
                                color = PitchEmerald
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "PREFERRED FORMAT",
                        style = MaterialTheme.typography.labelSmall,
                        color = SubtleSlate
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MatchFormat.entries.forEach { fmt ->
                            val selected = favoriteFormat == fmt
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectFavoriteFormat(fmt) },
                                label = { Text(fmt.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepEmeraldContainer,
                                    selectedLabelColor = PitchEmerald,
                                    containerColor = ElevatedSlate,
                                    labelColor = CoolMuted
                                )
                            )
                        }
                    }
                }
            }
        }

        // Dashboard Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateSurface)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ProfileDashboardTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) DeepEmeraldContainer else ObsidianBg.copy(alpha = 0f))
                            .testTag("profile_tab_${tab.name.lowercase()}")
                            .clickable { activeTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PitchEmerald else CoolMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        when (activeTab) {
            ProfileDashboardTab.PLAYERS -> {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = playerSearchQuery,
                            onValueChange = onUpdatePlayerSearch,
                            placeholder = { Text("Search player or country (e.g. Kohli, Bumrah, AUS)") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CoolMuted) },
                            trailingIcon = {
                                if (playerSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onUpdatePlayerSearch("") }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear search", tint = CoolMuted)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PitchEmerald,
                                unfocusedBorderColor = HairlineBorder,
                                focusedContainerColor = SlateSurface,
                                unfocusedContainerColor = SlateSurface,
                                focusedTextColor = CrispWhite,
                                unfocusedTextColor = CrispWhite
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_search_input")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedPlayerRole == null,
                                    onClick = { onSelectPlayerRole(null) },
                                    label = { Text("All Roles") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepEmeraldContainer,
                                        selectedLabelColor = PitchEmerald,
                                        containerColor = SlateSurface,
                                        labelColor = CoolMuted
                                    )
                                )
                            }
                            items(PlayerRole.entries) { role ->
                                FilterChip(
                                    selected = selectedPlayerRole == role,
                                    onClick = { onSelectPlayerRole(role) },
                                    label = { Text(role.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepEmeraldContainer,
                                        selectedLabelColor = PitchEmerald,
                                        containerColor = SlateSurface,
                                        labelColor = CoolMuted
                                    )
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                items(players, key = { it.id }) { player ->
                    PlayerProfileCard(
                        player = player,
                        onClick = { onOpenPlayerDetail(player) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            ProfileDashboardTab.RANKINGS -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MatchFormat.entries.forEach { format ->
                            FilterChip(
                                selected = selectedRankingFormat == format,
                                onClick = { onSelectRankingFormat(format) },
                                label = { Text("${format.label} Rankings") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepGoldContainer,
                                    selectedLabelColor = BroadcastGold,
                                    containerColor = SlateSurface,
                                    labelColor = CoolMuted
                                )
                            )
                        }
                    }
                }

                item {
                    TeamRankingsCard(
                        format = selectedRankingFormat,
                        rows = teamRankings,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            ProfileDashboardTab.ALERTS -> {
                item {
                    NotificationPreferencesContent(
                        prefs = notificationPrefs,
                        onUpdatePrefs = onUpdatePrefs,
                        onToggleTeam = onToggleFollowedTeam,
                        onSendTestAlert = onSendTestAlert
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerProfileCard(
    player: PlayerProfile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val team = CricketMatchCatalog.team(player.teamCode)
    val bestFormat = player.formatStats[MatchFormat.T20] ?: player.formatStats.values.first()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("player_card_${player.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TeamCrestBadge(team = team, size = 44.dp)

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite
                    )
                    Surface(color = ElevatedSlate, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = player.role.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = BoundarySky,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = player.signatureTag,
                    style = MaterialTheme.typography.bodySmall,
                    color = BroadcastGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    player.iccRankTest?.let {
                        Text("TEST #$it", style = MaterialTheme.typography.labelSmall, color = CoolMuted)
                    }
                    player.iccRankOdi?.let {
                        Text("ODI #$it", style = MaterialTheme.typography.labelSmall, color = CoolMuted)
                    }
                    player.iccRankT20?.let {
                        Text("T20 #$it", style = MaterialTheme.typography.labelSmall, color = PitchEmerald)
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (player.role == PlayerRole.BOWLER) "${bestFormat.wickets} wkts" else "${bestFormat.runs} runs",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                    color = PitchEmerald
                )
                Text(
                    text = if (player.role == PlayerRole.BOWLER) "Econ ${bestFormat.economy}" else "SR ${bestFormat.strikeRate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolMuted
                )
            }
        }
    }
}

@Composable
private fun TeamRankingsCard(
    format: MatchFormat,
    rows: List<TeamRankingRow>,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SlateSurface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ICC Men's ${format.label} Standings",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite
                )
                Icon(Icons.Filled.Leaderboard, contentDescription = null, tint = BroadcastGold, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("#", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.width(26.dp))
                Text("TEAM", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(1.5f))
                Text("MAT", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.55f), textAlign = TextAlign.End)
                Text("PTS", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.65f), textAlign = TextAlign.End)
                Text("RTG", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.6f), textAlign = TextAlign.End)
            }
            HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 8.dp))
            rows.forEach { row ->
                val team = CricketMatchCatalog.team(row.teamCode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${row.rank}",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                        color = if (row.rank == 1) BroadcastGold else CoolMuted,
                        modifier = Modifier.width(26.dp)
                    )
                    Row(
                        modifier = Modifier.weight(1.5f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TeamCrestBadge(team = team, size = 28.dp)
                        Text(
                            text = row.teamName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = CrispWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        when {
                            row.trend > 0 -> Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = "Up", tint = PitchEmerald, modifier = Modifier.size(14.dp))
                            row.trend < 0 -> Icon(Icons.AutoMirrored.Filled.TrendingDown, contentDescription = "Down", tint = WicketCrimson, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text("${row.matches}", style = MaterialTheme.typography.labelMedium, color = CoolMuted, modifier = Modifier.weight(0.55f), textAlign = TextAlign.End)
                    Text("${row.points}", style = MaterialTheme.typography.labelMedium, color = CoolMuted, modifier = Modifier.weight(0.65f), textAlign = TextAlign.End)
                    Text(
                        text = "${row.rating}",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                        color = if (row.rank <= 3) PitchEmerald else CrispWhite,
                        modifier = Modifier.weight(0.6f),
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerStatsBottomSheetContent(player: PlayerProfile) {
    var selectedFormat by remember(player.id) { mutableStateOf(MatchFormat.ODI) }
    val stats = player.formatStats[selectedFormat] ?: player.formatStats.values.first()
    val team = CricketMatchCatalog.team(player.teamCode)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TeamCrestBadge(team = team, size = 50.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = player.name, style = MaterialTheme.typography.headlineSmall, color = CrispWhite)
                Text(
                    text = "${player.countryName} • ${player.battingStyle} • ${player.bowlingStyle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolMuted
                )
            }
        }

        // Format switcher
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MatchFormat.entries.forEach { fmt ->
                FilterChip(
                    selected = selectedFormat == fmt,
                    onClick = { selectedFormat = fmt },
                    label = { Text(fmt.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepEmeraldContainer,
                        selectedLabelColor = PitchEmerald,
                        containerColor = ElevatedSlate,
                        labelColor = CoolMuted
                    )
                )
            }
        }

        // Key Stats Grid
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCell("MATCHES", "${stats.matches}", Modifier.weight(1f))
                StatCell("RUNS", "${stats.runs}", Modifier.weight(1f), highlight = true)
                StatCell("HIGH SCORE", stats.highestScore, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCell("BAT AVG", "${stats.battingAvg}", Modifier.weight(1f))
                StatCell("STRIKE RATE", "${stats.strikeRate}", Modifier.weight(1f))
                StatCell("100s / 50s", "${stats.hundreds} / ${stats.fifties}", Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCell("WICKETS", "${stats.wickets}", Modifier.weight(1f), highlight = stats.wickets > 50)
                StatCell("ECONOMY", "${stats.economy}", Modifier.weight(1f))
                StatCell("BEST BOWL", stats.bestBowling, Modifier.weight(1f))
            }
        }

        // Recent Form Sparkline Bars
        Surface(
            color = ElevatedSlate,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (player.role == PlayerRole.BOWLER) "Last 5 Outings (Wickets)" else "Last 5 Outings (Runs)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                val maxVal = (player.recentFormRuns.maxOrNull() ?: 1).coerceAtLeast(1).toFloat()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    player.recentFormRuns.forEach { score ->
                        val ratio = (score / maxVal).coerceIn(0.2f, 1f)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$score", style = MaterialTheme.typography.labelSmall, color = CrispWhite)
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height((30 * ratio).dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PitchEmerald)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        color = ElevatedSlate,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SubtleSlate)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                color = if (highlight) PitchEmerald else CrispWhite
            )
        }
    }
}
