package com.example

import com.example.data.local.OpportunityEntity
import com.example.data.seed.OfficialOpportunitiesCatalog
import com.example.domain.model.CountryFocus
import com.example.domain.model.DeadlineBucket
import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpportunityCatalogTest {

    @Test
    fun seededCatalog_coversUsaTaiwanKoreaWithCompleteMetadata() {
        val items = OfficialOpportunitiesCatalog.seedOpportunities(1_700_000_000_000L)
        assertTrue(items.size >= 18)

        val countries = items.map { it.country }.toSet()
        assertEquals(
            setOf(CountryFocus.USA, CountryFocus.TAIWAN, CountryFocus.SOUTH_KOREA),
            countries
        )

        items.forEach { opp ->
            assertTrue("Missing title for ${opp.id}", opp.title.isNotBlank())
            assertTrue("Invalid URL for ${opp.id}", opp.notificationUrl.startsWith("https://"))
            assertTrue("Missing stipend for ${opp.id}", opp.stipendSummary.isNotBlank())
            assertTrue("Missing institution for ${opp.id}", opp.institutionName.isNotBlank())
            assertTrue("Missing eligibility for ${opp.id}", opp.indianEligibilitySummary.isNotBlank())
            assertTrue("Missing start date for ${opp.id}", DateUtils.parseIsoToCalendar(opp.startDateIso) != null)
            assertTrue("Missing deadline for ${opp.id}", DateUtils.parseIsoToCalendar(opp.deadlineIso) != null)
        }
    }

    @Test
    fun deadlineProximityBuckets_classifyAccurately() {
        val sample = OfficialOpportunitiesCatalog.seedOpportunities(0L).first()

        val closingSoon = sample.copy(deadlineIso = DateUtils.addDaysIso(5))
        assertEquals(DeadlineBucket.CLOSING_SOON, closingSoon.deadlineBucket())

        val thisMonth = sample.copy(deadlineIso = DateUtils.addDaysIso(20))
        assertEquals(DeadlineBucket.THIS_MONTH, thisMonth.deadlineBucket())

        val upcoming = sample.copy(deadlineIso = DateUtils.addDaysIso(45))
        assertEquals(DeadlineBucket.UPCOMING, upcoming.deadlineBucket())

        val closed = sample.copy(deadlineIso = DateUtils.addDaysIso(-2))
        assertEquals(DeadlineBucket.CLOSED, closed.deadlineBucket())
    }

    @Test
    fun entityRoundTrip_preservesAllFields() {
        val original = OfficialOpportunitiesCatalog.seedOpportunities(12345L).first()
        val roundTripped = OpportunityEntity.fromDomain(original).toDomain()

        assertEquals(original.id, roundTripped.id)
        assertEquals(original.country, roundTripped.country)
        assertEquals(original.fundingKind, roundTripped.fundingKind)
        assertEquals(original.academicLevels, roundTripped.academicLevels)
        assertEquals(original.fieldsOfInterest, roundTripped.fieldsOfInterest)
        assertEquals(original.requiredDocuments, roundTripped.requiredDocuments)
    }
}
