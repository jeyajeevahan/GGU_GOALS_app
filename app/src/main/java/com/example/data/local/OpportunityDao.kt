package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OpportunityDao {
    @Query("SELECT * FROM opportunities ORDER BY deadlineIso ASC")
    fun observeAllOpportunities(): Flow<List<OpportunityEntity>>

    @Query("SELECT * FROM opportunities WHERE id = :id LIMIT 1")
    fun observeOpportunityById(id: String): Flow<OpportunityEntity?>

    @Query("SELECT * FROM opportunities ORDER BY deadlineIso ASC")
    suspend fun getAllOpportunitiesOnce(): List<OpportunityEntity>

    @Query("SELECT COUNT(*) FROM opportunities")
    suspend fun getOpportunityCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOpportunities(items: List<OpportunityEntity>)

    @Query("UPDATE opportunities SET isSaved = :isSaved, alertsEnabled = :alertsEnabled WHERE id = :id")
    suspend fun updateSaveAndAlert(id: String, isSaved: Boolean, alertsEnabled: Boolean)

    @Query("UPDATE opportunities SET alertsEnabled = :alertsEnabled WHERE id = :id")
    suspend fun updateAlertOnly(id: String, alertsEnabled: Boolean)

    @Query("UPDATE opportunities SET lastVerifiedMillis = :verifiedMillis, isSourceLiveVerified = :liveVerified WHERE sourceDomain = :domain")
    suspend fun updateVerificationByDomain(domain: String, verifiedMillis: Long, liveVerified: Boolean)

    @Query("UPDATE opportunities SET lastNotifiedDateIso = :dateIso WHERE id = :id")
    suspend fun markNotifiedDate(id: String, dateIso: String)

    @Query("SELECT * FROM portal_sync_status ORDER BY countryCode ASC, name ASC")
    fun observePortalStatuses(): Flow<List<PortalStatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPortalStatuses(statuses: List<PortalStatusEntity>)
}
