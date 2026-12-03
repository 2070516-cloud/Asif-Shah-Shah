package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AlertCategory
import com.example.model.BallOutcome
import com.example.model.LiveAlertBanner
import com.example.model.TeamSummary
import com.example.ui.theme.*

@Composable
fun ShahSportsHeaderLogo(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, PitchEmerald.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_shah_sports_logo),
                contentDescription = "Shah Sports Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "SHAH",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    ),
                    color = CrispWhite
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "SPORTS",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    ),
                    color = PitchEmerald
                )
            }
            Text(
                text = "GLOBAL CRICKET NETWORK",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                color = CoolMuted
            )
        }
    }
}

@Composable
fun LivePulseBadge(
    label: String = "LIVE",
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(DeepCrimsonContainer)
            .border(1.dp, WicketCrimson.copy(alpha = 0.5f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(WicketCrimson.copy(alpha = alpha))
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = WicketCrimson
        )
    }
}

@Composable
fun TeamCrestBadge(
    team: TeamSummary,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val accent = Color(team.primaryColorHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), ElevatedSlate)
                )
            )
            .border(1.5.dp, accent.copy(alpha = 0.75f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = team.code,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 40.dp) 12.sp else 10.sp
            ),
            color = CrispWhite
        )
    }
}

@Composable
fun BallOutcomeChip(
    outcome: BallOutcome,
    modifier: Modifier = Modifier
) {
    val (bg, fg, border) = when (outcome) {
        BallOutcome.WICKET -> Triple(DeepCrimsonContainer, WicketCrimson, WicketCrimson.copy(alpha = 0.6f))
        BallOutcome.SIX -> Triple(DeepGoldContainer, BroadcastGold, BroadcastGold.copy(alpha = 0.6f))
        BallOutcome.FOUR -> Triple(Color(0xFF0A2A3B), BoundarySky, BoundarySky.copy(alpha = 0.55f))
        BallOutcome.DOT -> Triple(ObsidianBg, SubtleSlate, HairlineBorder)
        BallOutcome.WIDE, BallOutcome.NO_BALL -> Triple(ElevatedSlate, CoolMuted, HairlineBorder)
        else -> Triple(ElevatedSlate, CrispWhite, HairlineBorder)
    }

    Box(
        modifier = modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, border, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = outcome.badge,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = fg
        )
    }
}

@Composable
fun WinProbabilityBar(
    teamACode: String,
    teamBCode: String,
    probA: Float,
    modifier: Modifier = Modifier
) {
    val clampedA = probA.coerceIn(0.08f, 0.92f)
    val pctA = (clampedA * 100).toInt()
    val pctB = 100 - pctA

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$teamACode $pctA%",
                style = MaterialTheme.typography.labelSmall,
                color = PitchEmerald
            )
            Text(
                text = "WIN PROBABILITY",
                style = MaterialTheme.typography.labelSmall,
                color = SubtleSlate
            )
            Text(
                text = "$pctB% $teamBCode",
                style = MaterialTheme.typography.labelSmall,
                color = BoundarySky
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        ) {
            val splitX = size.width * clampedA
            drawLine(
                color = PitchEmerald,
                start = Offset(0f, size.height / 2f),
                end = Offset((splitX - 3f).coerceAtLeast(0f), size.height / 2f),
                strokeWidth = size.height,
                cap = StrokeCap.Butt
            )
            drawLine(
                color = BoundarySky,
                start = Offset((splitX + 3f).coerceAtMost(size.width), size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = size.height,
                cap = StrokeCap.Butt
            )
        }
    }
}

@Composable
fun LiveAlertFloatingBanner(
    alert: LiveAlertBanner?,
    onClick: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = alert != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (alert != null) {
            val accent = when (alert.category) {
                AlertCategory.WICKET -> WicketCrimson
                AlertCategory.MILESTONE -> BroadcastGold
                AlertCategory.BOUNDARY -> BoundarySky
                AlertCategory.MATCH_INFO -> PitchEmerald
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { onClick(alert.matchId) },
                shape = RoundedCornerShape(14.dp),
                color = ElevatedSlate,
                tonalElevation = 8.dp,
                shadowElevation = 10.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = "Live Match Alert",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = alert.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss alert",
                            tint = CoolMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
