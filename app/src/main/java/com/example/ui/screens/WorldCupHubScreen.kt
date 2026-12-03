package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CricketMatchCatalog
import com.example.model.*
import com.example.ui.components.HistoricalTrendChart
import com.example.ui.components.TeamCrestBadge
import com.example.ui.theme.*

private enum class WorldCupTab(val label: String) {
    MATCHES("Team Matches"),
    ANALYTICS("Analytics"),
    INSIGHTS("Expert Insights")
}

@Composable
fun WorldCupHubScreen(
    tournaments: List<WorldCupTournament>,
    selectedTournamentId: String,
    selectedTeamFilter: String,
    matches: List<WorldCupMatchRecord>,
    trends: List<HistoricalAnalyticsTrend>,
    teamWinRates: List<Pair<String, Float>>,
    insights: List<ExpertInsight>,
    onSelectTournament: (String) -> Unit,
    onSelectTeamFilter: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(WorldCupTab.MATCHES) }
    val activeTournament = tournaments.firstOrNull { it.id == selectedTournamentId } ?: tournaments.first()
    val teamFilterCodes = listOf("ALL", "IND", "AUS", "SA", "ENG", "NZ", "PAK", "AFG", "WI", "SL", "BAN")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Header
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = "World Cup Vault",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite
                )
                Text(
                    text = "Tournament Archive, Historical Telemetry & Expert Insights",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolMuted
                )
            }
        }

        // Tournament Edition Selector
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items(tournaments, key = { it.id }) { tournament ->
                    val isSelected = tournament.id == activeTournament.id
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectTournament(tournament.id) },
                        label = {
                            Text(
                                text = "${tournament.format.label} ${tournament.year}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepGoldContainer,
                            selectedLabelColor = BroadcastGold,
                            containerColor = SlateSurface,
                            labelColor = CoolMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = HairlineBorder,
                            selectedBorderColor = BroadcastGold
                        ),
                        modifier = Modifier.testTag("wc_edition_${tournament.id}")
                    )
                }
            }
        }

        // Tournament Hero Banner Card
        item {
            WorldCupHeroBanner(
                tournament = activeTournament,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Sub-Tabs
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
                WorldCupTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) DeepGoldContainer else ObsidianBg.copy(alpha = 0f))
                            .clickable { activeTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) BroadcastGold else CoolMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        when (activeTab) {
            WorldCupTab.MATCHES -> {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        items(teamFilterCodes) { code ->
                            val selected = selectedTeamFilter == code
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectTeamFilter(code) },
                                label = { Text(if (code == "ALL") "All Teams" else code) },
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

                if (matches.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            color = SlateSurface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = BroadcastGold, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No archived fixtures for $selectedTeamFilter in this edition.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CoolMuted
                                )
                            }
                        }
                    }
                } else {
                    items(matches, key = { it.id }) { record ->
                        WorldCupMatchCard(
                            record = record,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            WorldCupTab.ANALYTICS -> {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HistoricalTrendChart(trends = trends)
                        AllTimeWinRateCard(teamWinRates = teamWinRates)
                        EraTelemetrySummaryCard(trends = trends)
                    }
                }
            }

            WorldCupTab.INSIGHTS -> {
                items(insights, key = { it.id }) { insight ->
                    ExpertInsightCard(
                        insight = insight,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorldCupHeroBanner(
    tournament: WorldCupTournament,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, BroadcastGold.copy(alpha = 0.4f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_worldcup_trophy_banner),
                contentDescription = "World Cup Trophy Banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                alpha = 0.42f
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.94f),
                                ObsidianBg.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = BroadcastGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = tournament.host.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = BroadcastGold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = tournament.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrispWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TournamentMetricPill("CHAMPION", tournament.championCode, PitchEmerald, Modifier.weight(1f))
                    TournamentMetricPill("RUNNER-UP", tournament.runnerUpCode, CoolMuted, Modifier.weight(1f))
                    TournamentMetricPill("AVG RPO", "${tournament.avgRunRate}", BroadcastGold, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Player of the Tournament: ${tournament.playerOfTournament}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrispWhite
                )
            }
        }
    }
}

@Composable
private fun TournamentMetricPill(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = ElevatedSlate.copy(alpha = 0.85f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SubtleSlate)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                color = valueColor
            )
        }
    }
}

@Composable
private fun WorldCupMatchCard(
    record: WorldCupMatchRecord,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val teamA = CricketMatchCatalog.team(record.teamACode)
    val teamB = CricketMatchCatalog.team(record.teamBCode)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (record.stage == "Final") DeepGoldContainer else ElevatedSlate,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = record.stage.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (record.stage == "Final") BroadcastGold else BoundarySky,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${record.matchNo} • ${record.date}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoolMuted
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = "Toggle turning point",
                    tint = CoolMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TeamCrestBadge(teamA, size = 30.dp)
                    Text(
                        text = teamA.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (record.winnerCode == teamA.code) CrispWhite else CoolMuted
                    )
                }
                Text(
                    text = record.scoreA,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                    color = if (record.winnerCode == teamA.code) PitchEmerald else CoolMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TeamCrestBadge(teamB, size = 30.dp)
                    Text(
                        text = teamB.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (record.winnerCode == teamB.code) CrispWhite else CoolMuted
                    )
                }
                Text(
                    text = record.scoreB,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                    color = if (record.winnerCode == teamB.code) PitchEmerald else CoolMuted
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${record.resultSummary} • POTM: ${record.playerOfMatch}",
                style = MaterialTheme.typography.labelLarge,
                color = BroadcastGold
            )

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(bottom = 8.dp))
                    Text(
                        text = "Venue: ${record.venue}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoolMuted
                    )
                    Text(
                        text = "Toss: ${record.tossDecision}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoolMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Key Turning Point: ${record.keyTurningPoint}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrispWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun AllTimeWinRateCard(teamWinRates: List<Pair<String, Float>>) {
    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "All-Time World Cup Win Percentage",
                style = MaterialTheme.typography.titleSmall,
                color = CrispWhite
            )
            Text(
                text = "Combined ICC Men's ODI & T20 World Cup Match Records",
                style = MaterialTheme.typography.bodySmall,
                color = CoolMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            teamWinRates.forEach { (code, pct) ->
                val team = CricketMatchCatalog.team(code)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = team.code,
                        style = MaterialTheme.typography.labelLarge,
                        color = CrispWhite,
                        modifier = Modifier.width(38.dp)
                    )
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (pct >= 0.65f) PitchEmerald else BoundarySky,
                        trackColor = ElevatedSlate
                    )
                    Text(
                        text = "${(pct * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = CrispWhite,
                        modifier = Modifier.width(38.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EraTelemetrySummaryCard(trends: List<HistoricalAnalyticsTrend>) {
    val latest = trends.lastOrNull() ?: return
    Surface(
        color = SlateSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Tactical Benchmark (${latest.edition} Edition)",
                style = MaterialTheme.typography.titleSmall,
                color = CrispWhite
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TournamentMetricPill(
                    label = "CHASING WIN%",
                    value = "${(latest.chasingWinPct * 100).toInt()}%",
                    valueColor = PitchEmerald,
                    modifier = Modifier.weight(1f)
                )
                TournamentMetricPill(
                    label = "SPIN WKT%",
                    value = "${(latest.spinWicketPct * 100).toInt()}%",
                    valueColor = BroadcastGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ExpertInsightCard(
    insight: ExpertInsight,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = DeepEmeraldContainer, shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = insight.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = PitchEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = insight.metricHeadline,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                    color = BroadcastGold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = insight.title,
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = insight.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = CoolMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            insight.tacticalPoints.forEach { pt ->
                Row(
                    modifier = Modifier.padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = PitchEmerald,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(14.dp)
                    )
                    Text(
                        text = pt,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrispWhite
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "By ${insight.analyst}",
                style = MaterialTheme.typography.labelSmall,
                color = SubtleSlate
            )
        }
    }
}
