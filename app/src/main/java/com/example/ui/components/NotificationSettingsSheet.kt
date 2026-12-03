package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.NotificationPreferences
import com.example.notifications.MatchNotificationHelper
import com.example.ui.theme.*

@Composable
fun NotificationPreferencesContent(
    prefs: NotificationPreferences,
    onUpdatePrefs: ((NotificationPreferences) -> NotificationPreferences) -> Unit,
    onToggleTeam: (String) -> Unit,
    onSendTestAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(MatchNotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            onUpdatePrefs { it.copy(pushEnabled = true) }
        }
    }

    val allTeams = listOf("IND", "AUS", "ENG", "PAK", "SA", "NZ", "WI", "SL", "AFG", "BAN")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Surface(
                color = DeepGoldContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BroadcastGold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Allow System Match Alerts",
                            style = MaterialTheme.typography.titleSmall,
                            color = BroadcastGold
                        )
                        Text(
                            text = "Grant notification access for wickets & live updates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrispWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        colors = ButtonDefaults.buttonColors(containerColor = BroadcastGold, contentColor = ObsidianBg)
                    ) {
                        Text("Allow", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Master Switch
        Surface(
            color = SlateSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                AlertSwitchRow(
                    title = "Live Push Notifications",
                    subtitle = "Master toggle for match events",
                    checked = prefs.pushEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled && !hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onUpdatePrefs { it.copy(pushEnabled = enabled) }
                    }
                )
                HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 6.dp))
                AlertSwitchRow(
                    title = "Wickets & Breakthroughs",
                    subtitle = "Instant alert on every dismissal",
                    checked = prefs.wickets,
                    enabled = prefs.pushEnabled,
                    onCheckedChange = { v -> onUpdatePrefs { it.copy(wickets = v) } }
                )
                AlertSwitchRow(
                    title = "Boundaries (4s & 6s)",
                    subtitle = "High-frequency boundary pings",
                    checked = prefs.boundaries,
                    enabled = prefs.pushEnabled,
                    onCheckedChange = { v -> onUpdatePrefs { it.copy(boundaries = v) } }
                )
                AlertSwitchRow(
                    title = "50s, 100s & Milestones",
                    subtitle = "Major batter & bowler landmarks",
                    checked = prefs.milestones,
                    enabled = prefs.pushEnabled,
                    onCheckedChange = { v -> onUpdatePrefs { it.copy(milestones = v) } }
                )
                AlertSwitchRow(
                    title = "Toss & Match Start",
                    subtitle = "Playing XIs and toss decisions",
                    checked = prefs.tossAndStart,
                    enabled = prefs.pushEnabled,
                    onCheckedChange = { v -> onUpdatePrefs { it.copy(tossAndStart = v) } }
                )
                AlertSwitchRow(
                    title = "World Cup Priority Alerts",
                    subtitle = "Knockouts, Super Overs & standings",
                    checked = prefs.worldCupAlerts,
                    enabled = prefs.pushEnabled,
                    onCheckedChange = { v -> onUpdatePrefs { it.copy(worldCupAlerts = v) } }
                )
            }
        }

        // Team Subscriptions
        Surface(
            color = SlateSurface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Followed National Teams",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrispWhite
                )
                Text(
                    text = "Receive alerts only for matches featuring selected squads",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allTeams) { code ->
                        val followed = code in prefs.followedTeams
                        FilterChip(
                            selected = followed,
                            onClick = { onToggleTeam(code) },
                            label = { Text(code) },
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

        Button(
            onClick = {
                if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                onSendTestAlert()
            },
            colors = ButtonDefaults.buttonColors(containerColor = PitchEmerald, contentColor = OnEmerald),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("send_test_alert_btn")
        ) {
            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Send Test Match Alert", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AlertSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) CrispWhite else SubtleSlate
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = CoolMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnEmerald,
                checkedTrackColor = PitchEmerald,
                uncheckedThumbColor = CoolMuted,
                uncheckedTrackColor = ElevatedSlate
            )
        )
    }
}
