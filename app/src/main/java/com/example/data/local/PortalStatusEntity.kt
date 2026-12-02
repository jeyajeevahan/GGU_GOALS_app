package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.CountryFocus
import com.example.domain.model.SyncPortalStatus

@Entity(tableName = "portal_sync_status")
data class PortalStatusEntity(
    @PrimaryKey val portalId: String,
    val name: String,
    val countryCode: String,
    val url: String,
    val httpStatus: Int,
    val isReachable: Boolean,
    val lastCheckedMillis: Long,
    val statusNote: String
) {
    fun toDomain(): SyncPortalStatus {
        val country = CountryFocus.entries.firstOrNull { it.name == countryCode } ?: CountryFocus.USA
        return SyncPortalStatus(
            portalId = portalId,
            name = name,
            country = country,
            url = url,
            httpStatus = httpStatus,
            isReachable = isReachable,
            lastCheckedMillis = lastCheckedMillis,
            statusNote = statusNote
        )
    }

    companion object {
        fun fromDomain(status: SyncPortalStatus): PortalStatusEntity {
            return PortalStatusEntity(
                portalId = status.portalId,
                name = status.name,
                countryCode = status.country.name,
                url = status.url,
                httpStatus = status.httpStatus,
                isReachable = status.isReachable,
                lastCheckedMillis = status.lastCheckedMillis,
                statusNote = status.statusNote
            )
        }
    }
}
