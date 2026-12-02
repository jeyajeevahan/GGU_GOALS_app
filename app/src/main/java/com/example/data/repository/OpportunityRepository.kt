package com.example.data.repository

import com.example.data.local.AlertSettings
import com.example.data.local.OpportunityDao
import com.example.data.local.OpportunityEntity
import com.example.data.local.PortalStatusEntity
import com.example.data.local.UserPreferences
import com.example.data.network.OfficialPortalSyncClient
import com.example.data.seed.OfficialOpportunitiesCatalog
import com.example.domain.model.Opportunity
import com.example.domain.model.SyncPortalStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class SyncOutcome(
    val syncedMillis: Long,
    val livePortalsCount: Int,
    val totalPortalsCount: Int
)

class OpportunityRepository(
    private val dao: OpportunityDao,
    private val syncClient: OfficialPortalSyncClient,
    private val preferences: UserPreferences
) {
    val opportunitiesFlow: Flow<List<Opportunity>> =
        dao.observeAllOpportunities().map { list -> list.map { it.toDomain() } }

    val portalStatusesFlow: Flow<List<SyncPortalStatus>> =
        dao.observePortalStatuses().map { list -> list.map { it.toDomain() } }

    val settingsFlow: Flow<AlertSettings> = preferences.settingsFlow

    fun observeOpportunity(id: String): Flow<Opportunity?> =
        dao.observeOpportunityById(id).map { it?.toDomain() }

    suspend fun getAllOpportunitiesSnapshot(): List<Opportunity> =
        dao.getAllOpportunitiesOnce().map { it.toDomain() }

    suspend fun ensureSeeded() {
        val count = dao.getOpportunityCount()
        if (count == 0) {
            val now = System.currentTimeMillis()
            val seedItems = OfficialOpportunitiesCatalog.seedOpportunities(now)
                .map { OpportunityEntity.fromDomain(it) }
            val seedPortals = OfficialOpportunitiesCatalog.officialPortals(now)
                .map { PortalStatusEntity.fromDomain(it) }
            dao.upsertOpportunities(seedItems)
            dao.upsertPortalStatuses(seedPortals)
            preferences.setLastSyncMillis(now)
        }
    }

    suspend fun toggleSavedAndAlert(id: String, currentlySaved: Boolean) {
        val nextSaved = !currentlySaved
        dao.updateSaveAndAlert(id = id, isSaved = nextSaved, alertsEnabled = nextSaved)
    }

    suspend fun setAlertsEnabled(id: String, enabled: Boolean) {
        dao.updateAlertOnly(id = id, alertsEnabled = enabled)
    }

    suspend fun markNotifiedToday(id: String, dateIso: String) {
        dao.markNotifiedDate(id = id, dateIso = dateIso)
    }

    suspend fun syncOfficialPortals(): SyncOutcome {
        ensureSeeded()
        val now = System.currentTimeMillis()
        val portals = OfficialOpportunitiesCatalog.officialPortals(now)
        val verified = syncClient.verifyPortals(portals)
        dao.upsertPortalStatuses(verified.map { PortalStatusEntity.fromDomain(it) })

        val existing = dao.getAllOpportunitiesOnce().associateBy { it.id }
        val updatedSeeds = OfficialOpportunitiesCatalog.seedOpportunities(now).map { seed ->
            val savedState = existing[seed.id]
            val portalMatch = verified.firstOrNull {
                it.url.contains(seed.sourceDomain, ignoreCase = true)
            }
            val liveVerified = portalMatch?.isReachable ?: true
            OpportunityEntity.fromDomain(
                seed.copy(
                    isSaved = savedState?.isSaved ?: seed.isSaved,
                    alertsEnabled = savedState?.alertsEnabled ?: seed.alertsEnabled,
                    lastVerifiedMillis = now,
                    isSourceLiveVerified = liveVerified,
                    lastNotifiedDateIso = savedState?.lastNotifiedDateIso ?: ""
                )
            )
        }
        dao.upsertOpportunities(updatedSeeds)
        preferences.setLastSyncMillis(now)

        val liveCount = verified.count { it.isReachable }
        return SyncOutcome(
            syncedMillis = now,
            livePortalsCount = liveCount,
            totalPortalsCount = verified.size
        )
    }

    suspend fun setDailySyncEnabled(enabled: Boolean) = preferences.setDailySyncEnabled(enabled)
    suspend fun setNotifyUrgentAll(enabled: Boolean) = preferences.setNotifyUrgentAll(enabled)
    suspend fun toggleLeadDay(day: Int) = preferences.toggleLeadDay(day)
}
