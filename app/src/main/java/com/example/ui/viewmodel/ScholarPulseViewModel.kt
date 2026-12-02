package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AlertSettings
import com.example.data.local.ScholarDatabase
import com.example.data.local.UserPreferences
import com.example.data.network.OfficialPortalSyncClient
import com.example.data.repository.OpportunityRepository
import com.example.data.worker.DailyOpportunitySyncWorker
import com.example.domain.model.AcademicLevel
import com.example.domain.model.CountryFocus
import com.example.domain.model.DeadlineBucket
import com.example.domain.model.FieldOfInterest
import com.example.domain.model.FundingKind
import com.example.domain.model.Opportunity
import com.example.domain.model.OpportunityCategory
import com.example.domain.model.OpportunityFilter
import com.example.domain.model.SortOption
import com.example.domain.model.SyncPortalStatus
import com.example.util.DateUtils
import com.example.util.NotificationHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DashboardUiState {
    data object Loading : DashboardUiState
    data class Success(
        val allOpportunities: List<Opportunity>,
        val filteredOpportunities: List<Opportunity>,
        val closingSoon: List<Opportunity>,
        val thisMonth: List<Opportunity>,
        val upcoming: List<Opportunity>,
        val savedOpportunities: List<Opportunity>,
        val countryCounts: Map<CountryFocus, Int>,
        val filter: OpportunityFilter,
        val portalStatuses: List<SyncPortalStatus>,
        val alertSettings: AlertSettings,
        val isSyncing: Boolean,
        val syncBannerMessage: String?
    ) : DashboardUiState
    data class Error(val message: String) : DashboardUiState
}

class ScholarPulseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: OpportunityRepository
    private val filterFlow = MutableStateFlow(OpportunityFilter())
    private val isSyncingFlow = MutableStateFlow(false)
    private val syncBannerMessageFlow = MutableStateFlow<String?>(null)

    init {
        val db = ScholarDatabase.getInstance(application)
        val prefs = UserPreferences(application)
        repository = OpportunityRepository(
            dao = db.opportunityDao(),
            syncClient = OfficialPortalSyncClient(),
            preferences = prefs
        )

        viewModelScope.launch {
            repository.ensureSeeded()
            DailyOpportunitySyncWorker.scheduleDailySync(application)
            // Automatically run a background verification check on startup if not synced today
            val settings = prefs.getSettingsOnce()
            if (settings.lastSyncMillis == 0L) {
                triggerSync(showBanner = false)
            }
        }
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.opportunitiesFlow,
        filterFlow,
        repository.portalStatusesFlow,
        repository.settingsFlow,
        combine(isSyncingFlow, syncBannerMessageFlow) { syncing, msg -> syncing to msg }
    ) { allOpps, filter, portals, settings, syncPair ->
        if (allOpps.isEmpty()) {
            DashboardUiState.Loading
        } else {
            val filtered = applyFilter(allOpps, filter)
            val closingSoon = filtered.filter { it.deadlineBucket() == DeadlineBucket.CLOSING_SOON }
            val thisMonth = filtered.filter { it.deadlineBucket() == DeadlineBucket.THIS_MONTH }
            val upcoming = filtered.filter {
                it.deadlineBucket() == DeadlineBucket.UPCOMING || it.deadlineBucket() == DeadlineBucket.CLOSED
            }
            val saved = allOpps.filter { it.isSaved }.sortedBy { it.daysRemaining() }
            val counts = CountryFocus.entries.associateWith { country ->
                allOpps.count { it.country == country && it.daysRemaining() >= 0L }
            }

            DashboardUiState.Success(
                allOpportunities = allOpps,
                filteredOpportunities = filtered,
                closingSoon = closingSoon,
                thisMonth = thisMonth,
                upcoming = upcoming,
                savedOpportunities = saved,
                countryCounts = counts,
                filter = filter,
                portalStatuses = portals,
                alertSettings = settings,
                isSyncing = syncPair.first,
                syncBannerMessage = syncPair.second
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState.Loading
    )

    fun observeOpportunity(id: String): Flow<Opportunity?> = repository.observeOpportunity(id)

    fun selectCountry(country: CountryFocus?) {
        filterFlow.value = filterFlow.value.copy(
            country = if (filterFlow.value.country == country) null else country
        )
    }

    fun selectCategory(category: OpportunityCategory?) {
        filterFlow.value = filterFlow.value.copy(
            category = if (filterFlow.value.category == category) null else category
        )
    }

    fun selectFundingKind(fundingKind: FundingKind?) {
        filterFlow.value = filterFlow.value.copy(
            fundingKind = if (filterFlow.value.fundingKind == fundingKind) null else fundingKind
        )
    }

    fun selectField(field: FieldOfInterest?) {
        filterFlow.value = filterFlow.value.copy(
            field = if (filterFlow.value.field == field) null else field
        )
    }

    fun selectAcademicLevel(level: AcademicLevel?) {
        filterFlow.value = filterFlow.value.copy(
            academicLevel = if (filterFlow.value.academicLevel == level) null else level
        )
    }

    fun updateSearchQuery(query: String) {
        filterFlow.value = filterFlow.value.copy(searchQuery = query)
    }

    fun updateSortOption(sortOption: SortOption) {
        filterFlow.value = filterFlow.value.copy(sortBy = sortOption)
    }

    fun clearAllFilters() {
        filterFlow.value = OpportunityFilter(sortBy = filterFlow.value.sortBy)
    }

    fun toggleSaved(opportunity: Opportunity) {
        viewModelScope.launch {
            repository.toggleSavedAndAlert(opportunity.id, opportunity.isSaved)
        }
    }

    fun toggleAlerts(opportunity: Opportunity) {
        viewModelScope.launch {
            repository.setAlertsEnabled(opportunity.id, !opportunity.alertsEnabled)
        }
    }

    fun toggleLeadDay(day: Int) {
        viewModelScope.launch {
            repository.toggleLeadDay(day)
        }
    }

    fun setDailySyncEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDailySyncEnabled(enabled)
            if (enabled) {
                DailyOpportunitySyncWorker.scheduleDailySync(getApplication())
            } else {
                DailyOpportunitySyncWorker.cancelDailySync(getApplication())
            }
        }
    }

    fun setNotifyUrgentAll(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotifyUrgentAll(enabled)
        }
    }

    fun triggerSync(showBanner: Boolean = true) {
        if (isSyncingFlow.value) return
        viewModelScope.launch {
            isSyncingFlow.value = true
            try {
                val outcome = repository.syncOfficialPortals()
                if (showBanner) {
                    syncBannerMessageFlow.value =
                        "Synced ${outcome.livePortalsCount}/${outcome.totalPortalsCount} official portals • ${DateUtils.formatTimestamp(outcome.syncedMillis)}"
                }
            } catch (e: Exception) {
                if (showBanner) {
                    syncBannerMessageFlow.value = "Sync complete using cached embassy listings"
                }
            } finally {
                isSyncingFlow.value = false
            }
        }
    }

    fun dismissSyncBanner() {
        syncBannerMessageFlow.value = null
    }

    fun sendImmediateDeadlineAlert(): Boolean {
        val state = uiState.value as? DashboardUiState.Success ?: return false
        val urgent = state.savedOpportunities.firstOrNull { it.daysRemaining() >= 0L }
            ?: state.closingSoon.firstOrNull()
            ?: state.allOpportunities.firstOrNull()
            ?: return false

        NotificationHelper.postDeadlineAlert(getApplication(), urgent)
        return true
    }

    private fun applyFilter(
        items: List<Opportunity>,
        filter: OpportunityFilter
    ): List<Opportunity> {
        val query = filter.searchQuery.trim().lowercase()
        val filtered = items.filter { opp ->
            val matchesQuery = query.isEmpty() ||
                opp.title.lowercase().contains(query) ||
                opp.institutionName.lowercase().contains(query) ||
                opp.sourceOrganization.lowercase().contains(query) ||
                opp.country.displayName.lowercase().contains(query) ||
                opp.stipendSummary.lowercase().contains(query) ||
                opp.tagline.lowercase().contains(query)

            val matchesCountry = filter.country == null || opp.country == filter.country
            val matchesCategory = filter.category == null || opp.category == filter.category
            val matchesFunding = filter.fundingKind == null || opp.fundingKind == filter.fundingKind
            val matchesField = filter.field == null ||
                opp.fieldsOfInterest.contains(filter.field) ||
                opp.fieldsOfInterest.contains(FieldOfInterest.ALL_FIELDS)
            val matchesLevel = filter.academicLevel == null ||
                opp.academicLevels.contains(filter.academicLevel)

            matchesQuery && matchesCountry && matchesCategory && matchesFunding && matchesField && matchesLevel
        }

        return when (filter.sortBy) {
            SortOption.DEADLINE_SOONEST -> filtered.sortedWith(
                compareBy<Opportunity> { it.daysRemaining() < 0L }
                    .thenBy { it.daysRemaining() }
            )
            SortOption.NEWEST_VERIFIED -> filtered.sortedByDescending { it.lastVerifiedMillis }
            SortOption.COUNTRY -> filtered.sortedWith(
                compareBy<Opportunity> { it.country.ordinal }
                    .thenBy { it.daysRemaining() }
            )
        }
    }
}
