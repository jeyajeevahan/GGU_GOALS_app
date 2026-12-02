package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AcademicLevel
import com.example.domain.model.CountryFocus
import com.example.domain.model.DeadlineBucket
import com.example.domain.model.FieldOfInterest
import com.example.domain.model.Opportunity
import com.example.ui.components.OpportunityCard
import com.example.ui.theme.LocalScholarColors
import com.example.ui.viewmodel.DashboardUiState
import com.example.util.DateUtils

@Composable
fun PulseDashboardScreen(
    uiState: DashboardUiState.Success,
    hasNotificationPermission: Boolean,
    onOpenFilters: () -> Unit,
    onSelectCountry: (CountryFocus?) -> Unit,
    onSelectField: (FieldOfInterest?) -> Unit,
    onSelectAcademicLevel: (AcademicLevel?) -> Unit,
    onClearFilters: () -> Unit,
    onOpportunityClick: (String) -> Unit,
    onToggleSaved: (Opportunity) -> Unit,
    onToggleAlert: (Opportunity) -> Unit,
    onTriggerSync: () -> Unit,
    onDismissSyncBanner: () -> Unit,
    onOpenRadarTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scholarColors = LocalScholarColors.current
    val nextUrgent = uiState.closingSoon.firstOrNull() ?: uiState.filteredOpportunities.firstOrNull()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Editorial Top Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "🇮🇳 India Edition",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "Updated daily • ${DateUtils.formatTimestamp(uiState.alertSettings.lastSyncMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onTriggerSync)
                                .testTag("sync_now_pill"),
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, scholarColors.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (uiState.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "Syncing",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Sync,
                                        contentDescription = "Sync official portals",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Sync",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onOpenRadarTab,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("header_alert_button")
                        ) {
                            Icon(
                                imageVector = if (hasNotificationPermission) {
                                    Icons.Filled.NotificationsActive
                                } else {
                                    Icons.Outlined.NotificationsNone
                                },
                                contentDescription = "Deadline notifications radar",
                                tint = if (hasNotificationPermission) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.tertiary
                                }
                            )
                        }
                    }
                }
            }

            // Sync Status Feedback Banner
            item {
                AnimatedVisibility(visible = uiState.syncBannerMessage != null) {
                    uiState.syncBannerMessage?.let { msg ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = MaterialTheme.shapes.medium,
                            color = scholarColors.fundedBg
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = scholarColors.fundedText,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onDismissSyncBanner,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Dismiss sync message",
                                        tint = scholarColors.fundedText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hero Spotlight Banner with Generated Artwork
            item {
                HeroSpotlightBanner(
                    totalActive = uiState.allOpportunities.count { it.daysRemaining() >= 0L },
                    closingSoonCount = uiState.closingSoon.size,
                    nextUrgent = nextUrgent,
                    onClickNextUrgent = { nextUrgent?.let { onOpportunityClick(it.id) } },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Country Focus Cards (USA, Taiwan, South Korea)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        CountryPillCard(
                            label = "All Hubs",
                            flag = "🌏",
                            count = uiState.allOpportunities.count { it.daysRemaining() >= 0L },
                            selected = uiState.filter.country == null,
                            onClick = { onSelectCountry(null) },
                            testTag = "country_pill_ALL"
                        )
                    }
                    items(CountryFocus.entries) { country ->
                        CountryPillCard(
                            label = country.displayName,
                            flag = country.flagEmoji,
                            count = uiState.countryCounts[country] ?: 0,
                            selected = uiState.filter.country == country,
                            onClick = { onSelectCountry(country) },
                            testTag = "country_pill_${country.name}"
                        )
                    }
                }
            }

            // Quick Filter Chips (Academic Level + Field of Interest + All Filters Sheet)
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        val activeCount = uiState.filter.activeFilterCount()
                        FilterChip(
                            selected = activeCount > 0,
                            onClick = onOpenFilters,
                            label = {
                                Text(if (activeCount > 0) "Filters ($activeCount)" else "All Filters")
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("open_filter_sheet_button")
                        )
                    }

                    items(
                        listOf(
                            AcademicLevel.UNDERGRADUATE,
                            AcademicLevel.MASTERS,
                            AcademicLevel.PHD
                        )
                    ) { level ->
                        FilterChip(
                            selected = uiState.filter.academicLevel == level,
                            onClick = { onSelectAcademicLevel(level) },
                            label = { Text(level.label) },
                            modifier = Modifier.testTag("quick_level_${level.name}")
                        )
                    }

                    items(
                        listOf(
                            FieldOfInterest.STEM_AI,
                            FieldOfInterest.SEMICONDUCTORS_ENG,
                            FieldOfInterest.BIOTECH_HEALTH,
                            FieldOfInterest.POLICY_SOCIAL
                        )
                    ) { field ->
                        FilterChip(
                            selected = uiState.filter.field == field,
                            onClick = { onSelectField(field) },
                            label = { Text(field.label) },
                            modifier = Modifier.testTag("quick_field_${field.name}")
                        )
                    }
                }
            }

            // Empty State if filters match nothing
            if (uiState.filteredOpportunities.isEmpty()) {
                item {
                    EmptyFilterState(
                        onResetFilters = onClearFilters,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            } else {
                // Proximity Bucket 1: Closing Soon (<= 14 Days)
                if (uiState.closingSoon.isNotEmpty()) {
                    item {
                        ProximitySectionHeader(
                            bucket = DeadlineBucket.CLOSING_SOON,
                            count = uiState.closingSoon.size,
                            icon = Icons.Filled.Bolt,
                            accentColor = scholarColors.urgentText,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    items(uiState.closingSoon, key = { it.id }) { opportunity ->
                        OpportunityCard(
                            opportunity = opportunity,
                            onCardClick = { onOpportunityClick(opportunity.id) },
                            onToggleSaved = { onToggleSaved(opportunity) },
                            onToggleAlert = { onToggleAlert(opportunity) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Proximity Bucket 2: This Month (15 - 30 Days)
                if (uiState.thisMonth.isNotEmpty()) {
                    item {
                        ProximitySectionHeader(
                            bucket = DeadlineBucket.THIS_MONTH,
                            count = uiState.thisMonth.size,
                            icon = Icons.Filled.Schedule,
                            accentColor = scholarColors.soonText,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    items(uiState.thisMonth, key = { it.id }) { opportunity ->
                        OpportunityCard(
                            opportunity = opportunity,
                            onCardClick = { onOpportunityClick(opportunity.id) },
                            onToggleSaved = { onToggleSaved(opportunity) },
                            onToggleAlert = { onToggleAlert(opportunity) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Proximity Bucket 3: Open & Upcoming (31+ Days)
                if (uiState.upcoming.isNotEmpty()) {
                    item {
                        ProximitySectionHeader(
                            bucket = DeadlineBucket.UPCOMING,
                            count = uiState.upcoming.size,
                            icon = Icons.Filled.RocketLaunch,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    items(uiState.upcoming, key = { it.id }) { opportunity ->
                        OpportunityCard(
                            opportunity = opportunity,
                            onCardClick = { onOpportunityClick(opportunity.id) },
                            onToggleSaved = { onToggleSaved(opportunity) },
                            onToggleAlert = { onToggleAlert(opportunity) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSpotlightBanner(
    totalActive: Int,
    closingSoonCount: Int,
    nextUrgent: Opportunity?,
    onClickNextUrgent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scholarColors = LocalScholarColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .clickable(enabled = nextUrgent != null, onClick = onClickNextUrgent)
            .testTag("hero_spotlight_banner"),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(196.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_global_campus),
                contentDescription = stringResource(R.string.hero_banner_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                scholarColors.heroScrimStart,
                                scholarColors.heroScrimEnd
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "$totalActive OPEN • US • TAIWAN • KOREA",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    if (closingSoonCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = scholarColors.urgentText
                        ) {
                            Text(
                                text = "$closingSoonCount Urgent",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (nextUrgent != null) {
                            "Next Closing: ${nextUrgent.countdownBadgeText()}"
                        } else {
                            "Global Grants & Labs"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF6EE7B7)
                    )
                    Text(
                        text = nextUrgent?.title ?: "Verified Embassy & University Portals",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (nextUrgent != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${nextUrgent.country.flagEmoji} ${nextUrgent.stipendSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "View urgent opportunity",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountryPillCard(
    label: String,
    flag: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else LocalScholarColors.current.cardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = flag, style = MaterialTheme.typography.titleMedium)
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$count active",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun ProximitySectionHeader(
    bucket: DeadlineBucket,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = bucket.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = bucket.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = accentColor.copy(alpha = 0.12f)
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun EmptyFilterState(
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "No matching opportunities",
    subtitle: String = "Try clearing a field or academic level filter to see more scholarships and internships."
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalScholarColors.current.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_saved),
                contentDescription = stringResource(R.string.empty_saved_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(140.dp)
                    .clip(MaterialTheme.shapes.medium)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onResetFilters,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_reset_filters_button")
            ) {
                Text("Reset Filters")
            }
        }
    }
}
