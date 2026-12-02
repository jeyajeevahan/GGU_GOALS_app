package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.FundingKind
import com.example.domain.model.Opportunity
import com.example.domain.model.OpportunityCategory
import com.example.domain.model.SortOption
import com.example.ui.components.OpportunityCard
import com.example.ui.viewmodel.DashboardUiState

@Composable
fun ExploreScreen(
    uiState: DashboardUiState.Success,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (OpportunityCategory?) -> Unit,
    onSelectFunding: (FundingKind?) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onOpenFilters: () -> Unit,
    onClearFilters: () -> Unit,
    onOpportunityClick: (String) -> Unit,
    onToggleSaved: (Opportunity) -> Unit,
    onToggleAlert: (Opportunity) -> Unit,
    modifier: Modifier = Modifier
) {
    var sortMenuExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Explore Portals",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Box {
                        TextButton(
                            onClick = { sortMenuExpanded = true },
                            modifier = Modifier.testTag("sort_dropdown_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sort,
                                contentDescription = "Sort options",
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = " ${uiState.filter.sortBy.label}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.label) },
                                    onClick = {
                                        onSelectSort(option)
                                        sortMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.filter.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text("Search Fulbright, KAIST, Taiwan MOE, AI...")
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (uiState.filter.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("explore_search_input")
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                        modifier = Modifier.testTag("explore_filters_button")
                    )
                }

                items(OpportunityCategory.entries) { cat ->
                    FilterChip(
                        selected = uiState.filter.category == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat.label) },
                        modifier = Modifier.testTag("explore_cat_${cat.name}")
                    )
                }

                items(FundingKind.entries) { funding ->
                    FilterChip(
                        selected = uiState.filter.fundingKind == funding,
                        onClick = { onSelectFunding(funding) },
                        label = { Text(funding.label) },
                        modifier = Modifier.testTag("explore_funding_${funding.name}")
                    )
                }
            }

            Text(
                text = "${uiState.filteredOpportunities.size} verified opportunities",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (uiState.filteredOpportunities.isEmpty()) {
                    item {
                        EmptyFilterState(onResetFilters = onClearFilters)
                    }
                } else {
                    items(uiState.filteredOpportunities, key = { it.id }) { opp ->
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
}
