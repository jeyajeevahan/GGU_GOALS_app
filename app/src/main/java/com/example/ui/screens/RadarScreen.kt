package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.Opportunity
import com.example.domain.model.SyncPortalStatus
import com.example.ui.components.IntentActions
import com.example.ui.components.OpportunityCard
import com.example.ui.theme.LocalScholarColors
import com.example.ui.viewmodel.DashboardUiState
import com.example.util.DateUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RadarScreen(
    uiState: DashboardUiState.Success,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onToggleLeadDay: (Int) -> Unit,
    onSetDailySyncEnabled: (Boolean) -> Unit,
    onSetNotifyUrgentAll: (Boolean) -> Unit,
    onTriggerSync: () -> Unit,
    onSendTestAlert: () -> Unit,
    onOpportunityClick: (String) -> Unit,
    onToggleSaved: (Opportunity) -> Unit,
    onToggleAlert: (Opportunity) -> Unit,
    onBrowseExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scholarColors = LocalScholarColors.current
    val context = LocalContext.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Deadline Radar & Sync",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Push alerts and daily checks across US, Taiwan & Korean portals",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Push Notification Control Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, scholarColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (hasNotificationPermission) {
                                                scholarColors.fundedBg
                                            } else {
                                                scholarColors.urgentBg
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (hasNotificationPermission) {
                                            Icons.Filled.NotificationsActive
                                        } else {
                                            Icons.Outlined.NotificationsOff
                                        },
                                        contentDescription = null,
                                        tint = if (hasNotificationPermission) {
                                            scholarColors.fundedText
                                        } else {
                                            scholarColors.urgentText
                                        }
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (hasNotificationPermission) {
                                            "Push Alerts Active"
                                        } else {
                                            "Enable Deadline Push Alerts"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (hasNotificationPermission) {
                                            "You'll receive timely closing alerts."
                                        } else {
                                            "Grant permission so you never miss closing dates."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (!hasNotificationPermission) {
                            Button(
                                onClick = onRequestNotificationPermission,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("enable_notifications_button")
                            ) {
                                Text("Allow Deadline Notifications")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Urgent Radar (All ≤ 7d Deadlines)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Alert even for unsaved opportunities closing within 7 days",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = uiState.alertSettings.notifyUrgentAll,
                                onCheckedChange = onSetNotifyUrgentAll,
                                modifier = Modifier.testTag("urgent_radar_switch")
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Notify me before deadline:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(14, 7, 3, 1).forEach { day ->
                                    val selected = uiState.alertSettings.leadDays.contains(day)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onToggleLeadDay(day) },
                                        label = { Text("${day}d before") },
                                        modifier = Modifier.testTag("lead_day_chip_$day")
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (!hasNotificationPermission) {
                                    onRequestNotificationPermission()
                                } else {
                                    onSendTestAlert()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("send_test_alert_button")
                        ) {
                            Text(
                                if (hasNotificationPermission) {
                                    "Send Deadline Alert Now"
                                } else {
                                    "Grant Permission & Test Alert"
                                }
                            )
                        }
                    }
                }
            }

            // Daily Official Portal Sync Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, scholarColors.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = "Daily Embassy Portal Sync",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Last synced: ${DateUtils.formatTimestamp(uiState.alertSettings.lastSyncMillis)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = uiState.alertSettings.dailySyncEnabled,
                                onCheckedChange = onSetDailySyncEnabled,
                                modifier = Modifier.testTag("daily_sync_switch")
                            )
                        }

                        Button(
                            onClick = onTriggerSync,
                            enabled = !uiState.isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("radar_sync_now_button")
                        ) {
                            if (uiState.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text("Checking Official Portals...")
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text("Sync Official Portals Now")
                            }
                        }

                        if (uiState.portalStatuses.isNotEmpty()) {
                            Text(
                                text = "Monitored Sources (${uiState.portalStatuses.size})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                uiState.portalStatuses.forEach { portal ->
                                    PortalStatusRow(
                                        portal = portal,
                                        onClick = { IntentActions.openOfficialLink(context, portal.url) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Saved & Tracked Opportunities
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Saved & Tracked (${uiState.savedOpportunities.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            if (uiState.savedOpportunities.isEmpty()) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, scholarColors.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_saved),
                                contentDescription = stringResource(R.string.empty_saved_cd),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth(0.68f)
                                    .height(130.dp)
                                    .clip(MaterialTheme.shapes.medium)
                            )
                            Text(
                                text = "No saved deadlines yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Bookmark scholarships or internships to track their closing countdowns here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = onBrowseExplore,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Browse Opportunities")
                            }
                        }
                    }
                }
            } else {
                items(uiState.savedOpportunities, key = { it.id }) { opp ->
                    OpportunityCard(
                        opportunity = opp,
                        onCardClick = { onOpportunityClick(opp.id) },
                        onToggleSaved = { onToggleSaved(opp) },
                        onToggleAlert = { onToggleAlert(opp) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalStatusRow(
    portal: SyncPortalStatus,
    onClick: () -> Unit
) {
    val scholarColors = LocalScholarColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(text = portal.country.flagEmoji, style = MaterialTheme.typography.bodyLarge)
                Column {
                    Text(
                        text = portal.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = portal.statusNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = if (portal.isReachable) Icons.Filled.CheckCircle else Icons.Outlined.Language,
                contentDescription = if (portal.isReachable) "Reachable" else "Cached",
                tint = if (portal.isReachable) scholarColors.fundedText else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
