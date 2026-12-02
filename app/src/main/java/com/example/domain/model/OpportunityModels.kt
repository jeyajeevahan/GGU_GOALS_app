package com.example.domain.model

import com.example.util.DateUtils

enum class CountryFocus(
    val displayName: String,
    val shortCode: String,
    val flagEmoji: String,
    val embassyAuthority: String
) {
    USA("United States", "USA", "🇺🇸", "U.S. Embassy / USIEF"),
    TAIWAN("Taiwan", "TWN", "🇹🇼", "MOE Taiwan / TECC India"),
    SOUTH_KOREA("South Korea", "KOR", "🇰🇷", "NIIED / Embassy of ROK")
}

enum class OpportunityCategory(val label: String) {
    SCHOLARSHIP("Scholarship"),
    INTERNSHIP("Internship"),
    MOBILITY("Mobility Program")
}

enum class FundingKind(val label: String) {
    FULLY_FUNDED("Fully Funded"),
    PARTIALLY_FUNDED("Partially Funded")
}

enum class AcademicLevel(val label: String) {
    UNDERGRADUATE("Undergraduate"),
    MASTERS("Masters"),
    PHD("PhD / Doctoral"),
    RESEARCH("Research / Postdoc"),
    EXCHANGE("Exchange / Short-Term")
}

enum class FieldOfInterest(val label: String) {
    STEM_AI("STEM & AI"),
    SEMICONDUCTORS_ENG("Semiconductors & Eng"),
    BIOTECH_HEALTH("Biotech & Health"),
    POLICY_SOCIAL("Policy & Social"),
    BUSINESS_ECON("Business & Econ"),
    ARTS_DESIGN("Arts & Culture"),
    ALL_FIELDS("All Disciplines")
}

enum class DeadlineBucket(val title: String, val subtitle: String) {
    CLOSING_SOON("Closing Soon", "Next 14 days — apply fast"),
    THIS_MONTH("This Month", "15 to 30 days remaining"),
    UPCOMING("Open & Upcoming", "31+ days — plan ahead"),
    CLOSED("Closed Cycle", "Awaiting next intake")
}

enum class SortOption(val label: String) {
    DEADLINE_SOONEST("Closing Soonest"),
    NEWEST_VERIFIED("Recently Verified"),
    COUNTRY("By Country")
}

data class Opportunity(
    val id: String,
    val title: String,
    val tagline: String,
    val country: CountryFocus,
    val institutionName: String,
    val sourceOrganization: String,
    val sourceDomain: String,
    val notificationUrl: String,
    val category: OpportunityCategory,
    val fundingKind: FundingKind,
    val stipendSummary: String,
    val benefitsBreakdown: String,
    val startDateIso: String,
    val deadlineIso: String,
    val academicLevels: List<AcademicLevel>,
    val fieldsOfInterest: List<FieldOfInterest>,
    val indianEligibilitySummary: String,
    val requiredDocuments: List<String>,
    val isSaved: Boolean = false,
    val alertsEnabled: Boolean = false,
    val lastVerifiedMillis: Long = 0L,
    val isSourceLiveVerified: Boolean = true,
    val lastNotifiedDateIso: String = ""
) {
    fun daysRemaining(): Long = DateUtils.daysUntil(deadlineIso)

    fun deadlineBucket(): DeadlineBucket {
        val days = daysRemaining()
        return when {
            days < 0L -> DeadlineBucket.CLOSED
            days <= 14L -> DeadlineBucket.CLOSING_SOON
            days <= 30L -> DeadlineBucket.THIS_MONTH
            else -> DeadlineBucket.UPCOMING
        }
    }

    fun isOpenNow(): Boolean {
        val startDays = DateUtils.daysUntil(startDateIso)
        return startDays <= 0L && daysRemaining() >= 0L
    }

    fun countdownBadgeText(): String {
        val days = daysRemaining()
        return when {
            days < 0L -> "Closed"
            days == 0L -> "Closes Today"
            days == 1L -> "1d left"
            else -> "${days}d left"
        }
    }

    fun applicationWindowText(): String {
        return "${DateUtils.formatCompactDate(startDateIso)} → ${DateUtils.formatShortDate(deadlineIso)}"
    }
}

data class SyncPortalStatus(
    val portalId: String,
    val name: String,
    val country: CountryFocus,
    val url: String,
    val httpStatus: Int,
    val isReachable: Boolean,
    val lastCheckedMillis: Long,
    val statusNote: String
)

data class OpportunityFilter(
    val searchQuery: String = "",
    val country: CountryFocus? = null,
    val category: OpportunityCategory? = null,
    val fundingKind: FundingKind? = null,
    val field: FieldOfInterest? = null,
    val academicLevel: AcademicLevel? = null,
    val sortBy: SortOption = SortOption.DEADLINE_SOONEST
) {
    fun activeFilterCount(): Int {
        var count = 0
        if (country != null) count++
        if (category != null) count++
        if (fundingKind != null) count++
        if (field != null) count++
        if (academicLevel != null) count++
        return count
    }
}
