package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CricketMatch
import com.example.model.MatchFormat
import com.example.model.MatchStatus
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.LiveStreamPlayerCard
import com.example.ui.components.TeamCrestBadge
import com.example.ui.theme.*

@Composable
fun LiveStreamsScreen(
    matches: List<CricketMatch>,
    remindedMatchIds: Set<String>,
    onOpenMatchDetail: (String) -> Unit,
    onToggleReminder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val streamableMatches = matches.filter { it.hasLiveStream }
    var activeStreamMatchId by remember { mutableStateOf(streamableMatches.firstOrNull()?.id ?: matches.first().id) }
    var selectedFormatFilter by remember { mutableStateOf<MatchFormat?>(null) }

    val activeMatch = matches.firstOrNull { it.id == activeStreamMatchId } ?: matches.first()
    val filteredList = matches.filter { selectedFormatFilter == null || it.format == selectedFormatFilter }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Shah Sports Live TV",
                            style = MaterialTheme.typography.headlineSmall,
                            color = CrispWhite
                        )
                        Text(
                            text = "HD Cricket Broadcasts • T20, ODI & Test Series",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolMuted
                        )
                    }
                    LivePulseBadge(label = "${streamableMatches.size} ON AIR")
                }
            }
        }

        // Active Broadcast Player
        item {
            LiveStreamPlayerCard(
                match = activeMatch,
                onToggleFullscreen = { onOpenMatchDetail(activeMatch.id) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        // Format Channel Filter
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedFormatFilter == null,
                        onClick = { selectedFormatFilter = null },
                        label = { Text("All Channels") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepEmeraldContainer,
                            selectedLabelColor = PitchEmerald,
                            containerColor = SlateSurface,
                            labelColor = CoolMuted
                        )
                    )
                }
                items(MatchFormat.entries) { format ->
                    FilterChip(
                        selected = selectedFormatFilter == format,
                        onClick = {
                            selectedFormatFilter = if (selectedFormatFilter == format) null else format
                        },
                        label = { Text("${format.label} Series") },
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

        // Channel Cards
        items(filteredList, key = { it.id }) { match ->
            val isCurrent = match.id == activeMatch.id
            val isReminded = match.id in remindedMatchIds
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("stream_channel_${match.id}")
                    .clickable {
                        if (match.hasLiveStream) {
                            activeStreamMatchId = match.id
                        } else {
                            onOpenMatchDetail(match.id)
                        }
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) ElevatedSlate else SlateSurface
                ),
                border = BorderStroke(
                    1.dp,
                    if (isCurrent) PitchEmerald.copy(alpha = 0.7f) else HairlineBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                            TeamCrestBadge(match.teamA, size = 34.dp)
                            TeamCrestBadge(match.teamB, size = 34.dp)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(color = ObsidianBg, shape = RoundedCornerShape(5.dp)) {
                                Text(
                                    text = match.format.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BoundarySky,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = match.seriesName,
                                style = MaterialTheme.typography.labelSmall,
                                color = CoolMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${match.teamA.name} vs ${match.teamB.name}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CrispWhite
                        )
                        Text(
                            text = if (match.status == MatchStatus.LIVE) {
                                val inn = match.inningsB ?: match.inningsA
                                "${inn?.teamCode ?: ""} ${inn?.scoreFormatted ?: ""} • ${match.streamViewersLabel}"
                            } else {
                                "${match.startTimeLabel} • ${match.venue}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCurrent) PitchEmerald else CoolMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (match.hasLiveStream) {
                        FilledTonalIconButton(
                            onClick = { activeStreamMatchId = match.id },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (isCurrent) PitchEmerald else DeepEmeraldContainer,
                                contentColor = if (isCurrent) OnEmerald else PitchEmerald
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isCurrent) Icons.Filled.LiveTv else Icons.Filled.PlayArrow,
                                contentDescription = "Switch stream"
                            )
                        }
                    } else {
                        IconButton(
                            onClick = { onToggleReminder(match.id) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isReminded) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                                contentDescription = "Remind me when stream starts",
                                tint = if (isReminded) PitchEmerald else CoolMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
