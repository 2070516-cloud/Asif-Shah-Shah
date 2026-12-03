package com.example.ui.components

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.model.CricketMatch
import com.example.ui.theme.*

@OptIn(UnstableApi::class)
@Composable
fun LiveStreamPlayerCard(
    match: CricketMatch,
    modifier: Modifier = Modifier,
    onToggleFullscreen: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isPlaying by remember(match.id) { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(true) }
    var useTacticalMode by remember(match.id) { mutableStateOf(!match.hasLiveStream) }
    var selectedQuality by remember { mutableStateOf("1080p") }
    var audioFeed by remember { mutableStateOf("ENG") }
    var streamError by remember(match.id) { mutableStateOf(false) }

    val exoPlayer = remember(match.id, match.streamUrl) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(match.streamUrl))
            repeatMode = Player.REPEAT_MODE_ALL
            volume = if (isMuted) 0f else 1f
            playWhenReady = match.hasLiveStream && !useTacticalMode
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                streamError = true
            }
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
        }
        exoPlayer.addListener(listener)

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> exoPlayer.pause()
                Lifecycle.Event.ON_RESUME -> if (!useTacticalMode && match.hasLiveStream) exoPlayer.play()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    LaunchedEffect(useTacticalMode) {
        if (useTacticalMode) {
            exoPlayer.pause()
        } else if (match.hasLiveStream) {
            streamError = false
            exoPlayer.play()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SlateSurface)
            .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(ObsidianBg)
        ) {
            if (!useTacticalMode && !streamError && match.hasLiveStream) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        }
                    },
                    update = { view ->
                        view.player = exoPlayer
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Tactical Broadcast Radar / Stadium Fallback View
                TacticalBroadcastStage(match = match, modifier = Modifier.fillMaxSize())
            }

            // Subtle broadcast gradient scrims
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                ObsidianBg.copy(alpha = 0.65f),
                                Color.Transparent,
                                ObsidianBg.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            // Top HUD bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LivePulseBadge(label = if (useTacticalMode) "RADAR" else "LIVE HD")
                    Surface(
                        color = ObsidianBg.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = match.streamViewersLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrispWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Feed Toggle
                    Surface(
                        color = if (useTacticalMode) DeepEmeraldContainer else ObsidianBg.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (useTacticalMode) PitchEmerald else HairlineBorder
                        ),
                        modifier = Modifier.clickable { useTacticalMode = !useTacticalMode }
                    ) {
                        Text(
                            text = if (useTacticalMode) "Video Feed" else "Pitch Radar",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (useTacticalMode) PitchEmerald else CrispWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Bottom Scorebug HUD + Player controls
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Broadcast Scorebug
                val activeInnings = match.inningsB ?: match.inningsA
                Surface(
                    color = ObsidianBg.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = activeInnings?.teamCode ?: match.teamA.code,
                            style = MaterialTheme.typography.labelLarge,
                            color = PitchEmerald
                        )
                        Text(
                            text = activeInnings?.scoreFormatted ?: "VS",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = CrispWhite
                        )
                        if (activeInnings != null) {
                            Text(
                                text = "(${activeInnings.oversFormatted})",
                                style = MaterialTheme.typography.labelSmall,
                                color = CoolMuted
                            )
                        }
                    }
                }

                // Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                            isPlaying = !isPlaying
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ObsidianBg.copy(alpha = 0.78f))
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause stream" else "Play stream",
                            tint = CrispWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { isMuted = !isMuted },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ObsidianBg.copy(alpha = 0.78f))
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isMuted) "Unmute stream" else "Mute stream",
                            tint = CrispWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (onToggleFullscreen != null) {
                        IconButton(
                            onClick = onToggleFullscreen,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ObsidianBg.copy(alpha = 0.78f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Fullscreen,
                                contentDescription = "Fullscreen stream",
                                tint = CrispWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Stream Telemetry & Quality Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${match.teamA.name} vs ${match.teamB.name}",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispWhite
                )
                Text(
                    text = "${match.seriesName} • ${match.venue}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolMuted
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    color = ElevatedSlate,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable {
                        audioFeed = when (audioFeed) {
                            "ENG" -> "HIN"
                            "HIN" -> "URD"
                            else -> "ENG"
                        }
                    }
                ) {
                    Text(
                        text = "Audio: $audioFeed",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoolMuted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    color = DeepEmeraldContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.clickable {
                        selectedQuality = when (selectedQuality) {
                            "1080p" -> "720p"
                            "720p" -> "480p"
                            else -> "1080p"
                        }
                    }
                ) {
                    Text(
                        text = selectedQuality,
                        style = MaterialTheme.typography.labelSmall,
                        color = PitchEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TacticalBroadcastStage(match: CricketMatch, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.img_live_stadium_hero),
            contentDescription = "Cricket stadium broadcast feed",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            drawCircle(
                color = PitchEmerald.copy(alpha = 0.35f),
                radius = size.minDimension * 0.36f,
                center = Offset(cx, cy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
            )
        }
    }
}
