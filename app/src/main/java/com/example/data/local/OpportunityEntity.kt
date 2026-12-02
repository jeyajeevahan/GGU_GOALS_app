package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.AcademicLevel
import com.example.domain.model.CountryFocus
import com.example.domain.model.FieldOfInterest
import com.example.domain.model.FundingKind
import com.example.domain.model.Opportunity
import com.example.domain.model.OpportunityCategory

@Entity(tableName = "opportunities")
data class OpportunityEntity(
    @PrimaryKey val id: String,
    val title: String,
    val tagline: String,
    val countryCode: String,
    val institutionName: String,
    val sourceOrganization: String,
    val sourceDomain: String,
    val notificationUrl: String,
    val categoryName: String,
    val fundingKindName: String,
    val stipendSummary: String,
    val benefitsBreakdown: String,
    val startDateIso: String,
    val deadlineIso: String,
    val academicLevelsCsv: String,
    val fieldsOfInterestCsv: String,
    val indianEligibilitySummary: String,
    val requiredDocumentsPipe: String,
    val isSaved: Boolean = false,
    val alertsEnabled: Boolean = false,
    val lastVerifiedMillis: Long = 0L,
    val isSourceLiveVerified: Boolean = true,
    val lastNotifiedDateIso: String = ""
) {
    fun toDomain(): Opportunity {
        val country = CountryFocus.entries.firstOrNull { it.name == countryCode } ?: CountryFocus.USA
        val category = OpportunityCategory.entries.firstOrNull { it.name == categoryName }
            ?: OpportunityCategory.SCHOLARSHIP
        val funding = FundingKind.entries.firstOrNull { it.name == fundingKindName }
            ?: FundingKind.FULLY_FUNDED
        val levels = academicLevelsCsv.split(",")
            .mapNotNull { token -> AcademicLevel.entries.firstOrNull { it.name == token.trim() } }
            .ifEmpty { listOf(AcademicLevel.MASTERS) }
        val fields = fieldsOfInterestCsv.split(",")
            .mapNotNull { token -> FieldOfInterest.entries.firstOrNull { it.name == token.trim() } }
            .ifEmpty { listOf(FieldOfInterest.ALL_FIELDS) }
        val docs = requiredDocumentsPipe.split("|").map { it.trim() }.filter { it.isNotEmpty() }

        return Opportunity(
            id = id,
            title = title,
            tagline = tagline,
            country = country,
            institutionName = institutionName,
            sourceOrganization = sourceOrganization,
            sourceDomain = sourceDomain,
            notificationUrl = notificationUrl,
            category = category,
            fundingKind = funding,
            stipendSummary = stipendSummary,
            benefitsBreakdown = benefitsBreakdown,
            startDateIso = startDateIso,
            deadlineIso = deadlineIso,
            academicLevels = levels,
            fieldsOfInterest = fields,
            indianEligibilitySummary = indianEligibilitySummary,
            requiredDocuments = docs,
            isSaved = isSaved,
            alertsEnabled = alertsEnabled,
            lastVerifiedMillis = lastVerifiedMillis,
            isSourceLiveVerified = isSourceLiveVerified,
            lastNotifiedDateIso = lastNotifiedDateIso
        )
    }

    companion object {
        fun fromDomain(item: Opportunity): OpportunityEntity {
            return OpportunityEntity(
                id = item.id,
                title = item.title,
                tagline = item.tagline,
                countryCode = item.country.name,
                institutionName = item.institutionName,
                sourceOrganization = item.sourceOrganization,
                sourceDomain = item.sourceDomain,
                notificationUrl = item.notificationUrl,
                categoryName = item.category.name,
                fundingKindName = item.fundingKind.name,
                stipendSummary = item.stipendSummary,
                benefitsBreakdown = item.benefitsBreakdown,
                startDateIso = item.startDateIso,
                deadlineIso = item.deadlineIso,
                academicLevelsCsv = item.academicLevels.joinToString(",") { it.name },
                fieldsOfInterestCsv = item.fieldsOfInterest.joinToString(",") { it.name },
                indianEligibilitySummary = item.indianEligibilitySummary,
                requiredDocumentsPipe = item.requiredDocuments.joinToString("|"),
                isSaved = item.isSaved,
                alertsEnabled = item.alertsEnabled,
                lastVerifiedMillis = item.lastVerifiedMillis,
                isSourceLiveVerified = item.isSourceLiveVerified,
                lastNotifiedDateIso = item.lastNotifiedDateIso
            )
        }
    }
}
