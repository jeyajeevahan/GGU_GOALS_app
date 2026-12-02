package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.model.AcademicLevel
import com.example.domain.model.CountryFocus
import com.example.domain.model.FieldOfInterest
import com.example.domain.model.FundingKind
import com.example.domain.model.OpportunityCategory
import com.example.domain.model.OpportunityFilter

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    filter: OpportunityFilter,
    resultCount: Int,
    onSelectCountry: (CountryFocus?) -> Unit,
    onSelectCategory: (OpportunityCategory?) -> Unit,
    onSelectFunding: (FundingKind?) -> Unit,
    onSelectField: (FieldOfInterest?) -> Unit,
    onSelectAcademicLevel: (AcademicLevel?) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter Opportunities",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$resultCount matching",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Country Focus
            FilterSectionTitle("Country Focus")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CountryFocus.entries.forEach { country ->
                    val selected = filter.country == country
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCountry(country) },
                        label = { Text("${country.flagEmoji} ${country.displayName}") },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Filled.Check, contentDescription = null) }
                        } else null,
                        modifier = Modifier.testTag("filter_country_${country.name}")
                    )
                }
            }

            // Academic Level
            FilterSectionTitle("Academic Level")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AcademicLevel.entries.forEach { level ->
                    val selected = filter.academicLevel == level
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectAcademicLevel(level) },
                        label = { Text(level.label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Filled.Check, contentDescription = null) }
                        } else null,
                        modifier = Modifier.testTag("filter_level_${level.name}")
                    )
                }
            }

            // Field of Interest
            FilterSectionTitle("Field of Interest")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FieldOfInterest.entries.filter { it != FieldOfInterest.ALL_FIELDS }.forEach { field ->
                    val selected = filter.field == field
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectField(field) },
                        label = { Text(field.label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Filled.Check, contentDescription = null) }
                        } else null,
                        modifier = Modifier.testTag("filter_field_${field.name}")
                    )
                }
            }

            // Opportunity Category
            FilterSectionTitle("Program Kind")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OpportunityCategory.entries.forEach { category ->
                    val selected = filter.category == category
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(category) },
                        label = { Text(category.label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Filled.Check, contentDescription = null) }
                        } else null,
                        modifier = Modifier.testTag("filter_category_${category.name}")
                    )
                }
            }

            // Funding Kind
            FilterSectionTitle("Funding Support")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FundingKind.entries.forEach { funding ->
                    val selected = filter.fundingKind == funding
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFunding(funding) },
                        label = { Text(funding.label) },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Filled.Check, contentDescription = null) }
                        } else null,
                        modifier = Modifier.testTag("filter_funding_${funding.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onClearAll,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("clear_filters_button")
                ) {
                    Text("Reset All")
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("apply_filters_button")
                ) {
                    Text("Show $resultCount Results")
                }
            }
        }
    }
}

@Composable
private fun FilterSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
}
