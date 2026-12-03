package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*

private enum class MatchDetailTab(val label: String) {
    COMMENTARY("Commentary"),
    SCORECARD("Scorecard"),
    ANALYTICS("Analytics")
}

@Composable
fun MatchDetailScreen(
    match: CricketMatch,
    isLiveTickerRunning: Boolean,
    onBack: () -> Unit,
    onSimulateNextBall: () -> Unit,
    onToggleTicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableStateOf(MatchDetailTab.COMMENTARY) }
    var showStreamPlayer by remember { mutableStateOf(match.hasLiveStream) }
    var isFullscreen by remember { mutableStateOf(false) }
    var selectedScorecardInnings by remember { mutableIntStateOf(if (match.scorecardB != null) 1 else 0) }

    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBg)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${match.teamA.code} vs ${match.teamB.code} • Live Broadcast",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite
                        )
                        IconButton(onClick = { isFullscreen = false }) {
                            Icon(Icons.Filled.FullscreenExit, contentDescription = "Exit fullscreen", tint = CrispWhite)
                        }
                    }
                    LiveStreamPlayerCard(
                        match = match,
                        onToggleFullscreen = { isFullscreen = false }
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Top App Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .testTag("match_detail_back")
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to matches",
                            tint = CrispWhite
                        )
                    }
                    Column {
                        Text(
                            text = "${match.teamA.code} vs ${match.teamB.code} • ${match.format.label}",
                            style = MaterialTheme.typography.titleMedium,
                            color = CrispWhite
                        )
                        Text(
                            text = match.seriesName,
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolMuted
                        )
                    }
                }

                if (match.hasLiveStream) {
                    FilterChip(
                        selected = showStreamPlayer,
                        onClick = { showStreamPlayer = !showStreamPlayer },
                        label = {
                            Text(
                                text = if (showStreamPlayer) "Hide Video" else "Watch Live",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.LiveTv,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepEmeraldContainer,
                            selectedLabelColor = PitchEmerald,
                            selectedLeadingIconColor = PitchEmerald,
                            containerColor = SlateSurface,
                            labelColor = CrispWhite
                        )
                    )
                }
            }
        }

        // Live Video Stream Player
        if (showStreamPlayer) {
            item {
                LiveStreamPlayerCard(
                    match = match,
                    onToggleFullscreen = { isFullscreen = true },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        // Compact Live Scorebug Summary
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TeamCrestBadge(match.teamA, size = 30.dp)
                            Text(
                                text = match.inningsA?.let { "${it.teamCode} ${it.scoreFormatted} (${it.oversFormatted})" } ?: match.teamA.code,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                color = CrispWhite
                            )
                        }
                        if (match.status == MatchStatus.LIVE) LivePulseBadge()
                    }
                    if (match.inningsB != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TeamCrestBadge(match.teamB, size = 30.dp)
                            Text(
                                text = "${match.inningsB.teamCode} ${match.inningsB.scoreFormatted} (${match.inningsB.oversFormatted})",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                color = PitchEmerald
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = match.statusBanner,
                        style = MaterialTheme.typography.labelLarge,
                        color = BroadcastGold
                    )

                    if (match.currentBatters.isNotEmpty() || match.currentBowler != null) {
                        HorizontalDivider(
                            color = HairlineBorder,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("BATTERS", style = MaterialTheme.typography.labelSmall, color = SubtleSlate)
                                match.currentBatters.forEach { b ->
                                    Text(
                                        text = "${b.name} ${b.runs} (${b.balls}) • SR ${"%.1f".format(b.strikeRate)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (b.onStrike) CrispWhite else CoolMuted
                                    )
                                }
                            }
                            match.currentBowler?.let { bw ->
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("BOWLER", style = MaterialTheme.typography.labelSmall, color = SubtleSlate)
                                    Text(
                                        text = bw.name,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = CrispWhite
                                    )
                                    Text(
                                        text = "${bw.oversFormatted}-${bw.maidens}-${bw.runsConceded}-${bw.wickets} (Ec ${"%.2f".format(bw.economy)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BoundarySky
                                    )
                                }
                            }
                        }
                    }

                    if (match.status == MatchStatus.LIVE) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onSimulateNextBall,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ElevatedSlate,
                                    contentColor = PitchEmerald
                                ),
                                border = BorderStroke(1.dp, PitchEmerald.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("next_ball_btn")
                            ) {
                                Icon(Icons.Filled.SportsCricket, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Next Ball", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onToggleTicker,
                                border = BorderStroke(1.dp, HairlineBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isLiveTickerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = CrispWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isLiveTickerRunning) "Pause Auto" else "Auto Live",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrispWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        // Segmented Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateSurface)
                    .border(1.dp, HairlineBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MatchDetailTab.entries.forEach { tab ->
                    val selected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) DeepEmeraldContainer else ObsidianBg.copy(alpha = 0f))
                            .clickable { selectedTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PitchEmerald else CoolMuted
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            MatchDetailTab.COMMENTARY -> {
                if (match.commentary.isEmpty()) {
                    item {
                        EmptyMatchSectionCard("Ball-by-ball commentary begins at the first delivery.")
                    }
                } else {
                    items(match.commentary, key = { it.id }) { ball ->
                        CommentaryBallRow(ball = ball)
                    }
                }
            }

            MatchDetailTab.SCORECARD -> {
                val cards = listOfNotNull(match.scorecardA, match.scorecardB)
                if (cards.isEmpty()) {
                    item {
                        EmptyMatchSectionCard("Detailed innings scorecard will populate as innings conclude.")
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            cards.forEachIndexed { index, card ->
                                FilterChip(
                                    selected = selectedScorecardInnings == index,
                                    onClick = { selectedScorecardInnings = index },
                                    label = { Text("${card.teamCode} Innings") },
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
                    val activeCard = cards.getOrElse(selectedScorecardInnings) { cards.first() }
                    item {
                        ScorecardTableCard(scorecard = activeCard)
                    }
                }
            }

            MatchDetailTab.ANALYTICS -> {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (match.expertTakeaway.isNotEmpty()) {
                            Surface(
                                color = DeepGoldContainer.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, BroadcastGold.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoGraph,
                                        contentDescription = null,
                                        tint = BroadcastGold
                                    )
                                    Column {
                                        Text(
                                            text = "EXPERT MATCH INSIGHT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BroadcastGold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = match.expertTakeaway,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CrispWhite
                                        )
                                    }
                                }
                            }
                        }
                        if (match.overProgression.isNotEmpty()) {
                            OverProgressionWormChart(
                                points = match.overProgression,
                                teamACode = match.teamA.code,
                                teamBCode = match.teamB.code
                            )
                        }
                        if (match.wagonWheel.isNotEmpty()) {
                            WagonWheelChart(shots = match.wagonWheel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentaryBallRow(ball: CommentaryBall) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (ball.isMilestone) DeepGoldContainer.copy(alpha = 0.35f) else SlateSurface)
            .border(
                1.dp,
                if (ball.isMilestone) BroadcastGold.copy(alpha = 0.5f) else HairlineBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(12.dp)
    ) {
        if (ball.isMilestone && ball.milestoneNote != null) {
            Text(
                text = ball.milestoneNote,
                style = MaterialTheme.typography.labelSmall,
                color = BroadcastGold,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = ball.overLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = CoolMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                BallOutcomeChip(outcome = ball.outcome)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${ball.bowler} to ${ball.batter}",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrispWhite
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = ball.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoolMuted
                )
            }
        }
    }
}

@Composable
private fun ScorecardTableCard(scorecard: InningsScorecard) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Batting card
        Surface(
            color = SlateSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${scorecard.teamCode} Batting", style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                    Text(scorecard.totalLabel, style = MaterialTheme.typography.labelLarge, color = PitchEmerald)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("BATTER", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(1.8f))
                    Text("R", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.45f), textAlign = TextAlign.End)
                    Text("B", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.45f), textAlign = TextAlign.End)
                    Text("4s", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.4f), textAlign = TextAlign.End)
                    Text("SR", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.65f), textAlign = TextAlign.End)
                }
                HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 6.dp))
                scorecard.batters.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1.8f)) {
                            Text(
                                text = row.name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (row.isNotOut) PitchEmerald else CrispWhite
                            )
                            Text(text = row.dismissal, style = MaterialTheme.typography.bodySmall, color = SubtleSlate)
                        }
                        Text("${row.runs}", style = MaterialTheme.typography.labelLarge, color = CrispWhite, modifier = Modifier.weight(0.45f), textAlign = TextAlign.End)
                        Text("${row.balls}", style = MaterialTheme.typography.labelMedium, color = CoolMuted, modifier = Modifier.weight(0.45f), textAlign = TextAlign.End)
                        Text("${row.fours}", style = MaterialTheme.typography.labelMedium, color = CoolMuted, modifier = Modifier.weight(0.4f), textAlign = TextAlign.End)
                        Text("${"%.1f".format(row.strikeRate)}", style = MaterialTheme.typography.labelMedium, color = CoolMuted, modifier = Modifier.weight(0.65f), textAlign = TextAlign.End)
                    }
                }
                HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 6.dp))
                Text(text = "Extras: ${scorecard.extras}", style = MaterialTheme.typography.bodySmall, color = CoolMuted)
                if (scorecard.fallOfWickets.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "FOW: ${scorecard.fallOfWickets.joinToString(" • ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SubtleSlate
                    )
                }
            }
        }

        // Bowling card
        Surface(
            color = SlateSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Bowling", style = MaterialTheme.typography.titleSmall, color = CrispWhite)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("BOWLER", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(1.7f))
                    Text("O", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.45f), textAlign = TextAlign.End)
                    Text("R", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.45f), textAlign = TextAlign.End)
                    Text("W", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.4f), textAlign = TextAlign.End)
                    Text("ECON", style = MaterialTheme.typography.labelSmall, color = SubtleSlate, modifier = Modifier.weight(0.65f), textAlign = TextAlign.End)
                }
                HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 6.dp))
                scorecard.bowlers.forEach { bw ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(bw.name, style = MaterialTheme.typography.bodyMedium, color = CrispWhite, modifier = Modifier.weight(1.7f))
                        Text(bw.overs, style = MaterialTheme.typography.labelMedium, color = CoolMuted, modifier = Modifier.weight(0.45f), textAlign = TextAlign.End)
                        Text("${bw.runs}", style = MaterialTheme.typography.labelMedium, color = CoolMuted, modifier = Modifier.weight(0.45f), textAlign = TextAlign.End)
                        Text("${bw.wickets}", style = MaterialTheme.typography.labelLarge, color = PitchEmerald, modifier = Modifier.weight(0.4f), textAlign = TextAlign.End)
                        Text("${"%.2f".format(bw.economy)}", style = MaterialTheme.typography.labelMedium, color = BoundarySky, modifier = Modifier.weight(0.65f), textAlign = TextAlign.End)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyMatchSectionCard(message: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        color = SlateSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.SportsCricket, contentDescription = null, tint = CoolMuted, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = CoolMuted, textAlign = TextAlign.Center)
        }
    }
}
