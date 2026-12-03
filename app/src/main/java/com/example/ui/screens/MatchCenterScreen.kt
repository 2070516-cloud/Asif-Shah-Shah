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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MatchFilterOption

@Composable
fun MatchCenterScreen(
    matches: List<CricketMatch>,
    selectedFilter: MatchFilterOption,
    isLiveTickerRunning: Boolean,
    remindedMatchIds: Set<String>,
    onSelectFilter: (MatchFilterOption) -> Unit,
    onToggleTicker: () -> Unit,
    onOpenMatchDetail: (String) -> Unit,
    onOpenStream: (String) -> Unit,
    onOpenNotificationsSheet: () -> Unit,
    onToggleReminder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val liveMatches = matches.filter { it.status == MatchStatus.LIVE }
    val heroMatch = liveMatches.firstOrNull() ?: matches.firstOrNull()
    val secondaryMatches = matches.filter { it.id != heroMatch?.id }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShahSportsHeaderLogo()

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Live Auto-Update Pill
                    Surface(
                        color = if (isLiveTickerRunning) DeepEmeraldContainer else ElevatedSlate,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(
                            1.dp,
                            if (isLiveTickerRunning) PitchEmerald.copy(alpha = 0.5f) else HairlineBorder
                        ),
                        modifier = Modifier
                            .testTag("toggle_live_ticker")
                            .clickable(onClick = onToggleTicker)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isLiveTickerRunning) Icons.Filled.Bolt else Icons.Filled.Pause,
                                contentDescription = "Toggle live ticker",
                                tint = if (isLiveTickerRunning) PitchEmerald else CoolMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isLiveTickerRunning) "LIVE SYNC" else "PAUSED",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLiveTickerRunning) PitchEmerald else CoolMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenNotificationsSheet,
                        modifier = Modifier
                            .testTag("notifications_button")
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(ElevatedSlate)
                            .border(1.dp, HairlineBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Customize match notifications",
                            tint = CrispWhite
                        )
                    }
                }
            }
        }

        // Format Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                items(MatchFilterOption.entries) { option ->
                    val isSelected = selectedFilter == option
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectFilter(option) },
                        label = {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepEmeraldContainer,
                            selectedLabelColor = PitchEmerald,
                            containerColor = SlateSurface,
                            labelColor = CoolMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = HairlineBorder,
                            selectedBorderColor = PitchEmerald
                        ),
                        modifier = Modifier.testTag("filter_${option.name.lowercase()}")
                    )
                }
            }
        }

        // Featured Hero Live Match Card
        if (heroMatch != null) {
            item {
                HeroLiveMatchCard(
                    match = heroMatch,
                    onClickMatch = { onOpenMatchDetail(heroMatch.id) },
                    onWatchLive = { onOpenStream(heroMatch.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Section Header for Remaining Matches
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Global Match Center",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite
                )
                Text(
                    text = "${matches.size} fixtures",
                    style = MaterialTheme.typography.labelMedium,
                    color = CoolMuted
                )
            }
        }

        if (secondaryMatches.isEmpty() && heroMatch == null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matches found for this format filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoolMuted
                    )
                }
            }
        } else {
            items(secondaryMatches, key = { it.id }) { match ->
                MatchSummaryCard(
                    match = match,
                    isReminded = match.id in remindedMatchIds,
                    onClick = { onOpenMatchDetail(match.id) },
                    onToggleReminder = { onToggleReminder(match.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroLiveMatchCard(
    match: CricketMatch,
    onClickMatch: () -> Unit,
    onWatchLive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_match_card_${match.id}")
            .clickable(onClick = onClickMatch),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_live_stadium_hero),
                contentDescription = "Stadium background",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(22.dp)),
                alpha = 0.25f
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                SlateSurface.copy(alpha = 0.65f),
                                ObsidianBg.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            Column(modifier = Modifier.padding(18.dp)) {
                // Series + Live Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = match.seriesName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = PitchEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${match.matchTitle} • ${match.format.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolMuted
                        )
                    }
                    if (match.status == MatchStatus.LIVE) {
                        LivePulseBadge()
                    } else {
                        Surface(
                            color = ElevatedSlate,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = match.status.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = CoolMuted,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scoreboard Rows
                ScoreRowItem(team = match.teamA, innings = match.inningsA, isBatting = match.battingTeamCode == match.teamA.code)
                Spacer(modifier = Modifier.height(10.dp))
                ScoreRowItem(team = match.teamB, innings = match.inningsB, isBatting = match.battingTeamCode == match.teamB.code)

                Spacer(modifier = Modifier.height(12.dp))

                // Match Status Banner + CRR/RRR
                Surface(
                    color = ElevatedSlate.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = match.statusBanner,
                            style = MaterialTheme.typography.labelLarge,
                            color = BroadcastGold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val activeInn = match.inningsB ?: match.inningsA
                        if (activeInn != null) {
                            Text(
                                text = buildString {
                                    append("CRR ${"%.2f".format(activeInn.runRate)}")
                                    match.requiredRunRate?.let { append(" • RRR ${"%.2f".format(it)}") }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CoolMuted
                            )
                        }
                    }
                }

                // Active Batters + Recent Balls
                if (match.currentBatters.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            match.currentBatters.forEach { batter ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = batter.name,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (batter.onStrike) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = if (batter.onStrike) CrispWhite else CoolMuted
                                    )
                                    Text(
                                        text = "${batter.runs} (${batter.balls})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (batter.onStrike) PitchEmerald else CoolMuted
                                    )
                                }
                            }
                        }

                        // Last 6 balls
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            match.recentBalls.take(6).forEach { ball ->
                                BallOutcomeChip(outcome = ball)
                            }
                        }
                    }
                }

                if (match.status == MatchStatus.LIVE) {
                    Spacer(modifier = Modifier.height(12.dp))
                    WinProbabilityBar(
                        teamACode = match.teamA.code,
                        teamBCode = match.teamB.code,
                        probA = match.winProbTeamA
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onWatchLive,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PitchEmerald,
                            contentColor = OnEmerald
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("watch_live_stream_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Watch Live",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    OutlinedButton(
                        onClick = onClickMatch,
                        border = BorderStroke(1.dp, HairlineBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("ball_by_ball_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timeline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = BoundarySky
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Commentary",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreRowItem(
    team: TeamSummary,
    innings: InningsScore?,
    isBatting: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TeamCrestBadge(team = team, size = 34.dp)
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = team.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isBatting) CrispWhite else CoolMuted
                    )
                    if (isBatting && innings != null) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(PitchEmerald)
                        )
                    }
                }
                if (innings != null && innings.inningsLabel.isNotEmpty()) {
                    Text(
                        text = innings.inningsLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = SubtleSlate
                    )
                }
            }
        }

        if (innings != null) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = innings.scoreFormatted,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (isBatting) CrispWhite else CoolMuted
                )
                Text(
                    text = "(${innings.oversFormatted})",
                    style = MaterialTheme.typography.labelMedium,
                    color = CoolMuted,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        } else {
            Text(
                text = "Yet to bat",
                style = MaterialTheme.typography.bodySmall,
                color = SubtleSlate
            )
        }
    }
}

@Composable
private fun MatchSummaryCard(
    match: CricketMatch,
    isReminded: Boolean,
    onClick: () -> Unit,
    onToggleReminder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("match_card_${match.id}")
            .clickable(onClick = onClick),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = ElevatedSlate,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = match.format.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = BoundarySky,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${match.seriesName} • ${match.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoolMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when (match.status) {
                    MatchStatus.LIVE -> LivePulseBadge()
                    MatchStatus.UPCOMING -> {
                        IconButton(
                            onClick = onToggleReminder,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isReminded) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                                contentDescription = "Toggle match reminder",
                                tint = if (isReminded) PitchEmerald else CoolMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    MatchStatus.COMPLETED -> {
                        Surface(
                            color = DeepEmeraldContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "FINAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = PitchEmerald,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            ScoreRowItem(
                team = match.teamA,
                innings = match.inningsA,
                isBatting = match.status == MatchStatus.LIVE && match.battingTeamCode == match.teamA.code
            )
            Spacer(modifier = Modifier.height(6.dp))
            ScoreRowItem(
                team = match.teamB,
                innings = match.inningsB,
                isBatting = match.status == MatchStatus.LIVE && match.battingTeamCode == match.teamB.code
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.statusBanner,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = if (match.status == MatchStatus.LIVE) BroadcastGold else CoolMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (match.hasLiveStream) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LiveTv,
                            contentDescription = "Stream available",
                            tint = PitchEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Stream",
                            style = MaterialTheme.typography.labelSmall,
                            color = PitchEmerald
                        )
                    }
                }
            }
        }
    }
}
