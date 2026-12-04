package com.example.seismofeed.ui

import com.example.seismofeed.domain.Earthquake
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DailySummaryTest {
    @Test
    fun countsMagnitudeRangesAndFindsStrongest() {
        val strongest = event("strongest", 5.1)
        val summary = summarize(
            listOf(event("a", 4.49), event("b", 4.5), event("c", 5.0), strongest, event("d", null)),
        )

        assertEquals(1, summary.belowStrong)
        assertEquals(1, summary.strong)
        assertEquals(2, summary.aboveFive)
        assertEquals(1, summary.unknown)
        assertEquals(5, summary.total)
        assertEquals(strongest, summary.strongest)
    }

    @Test
    fun handlesEmptyFeedOrMissingMagnitudes() {
        assertEquals(0, summarize(emptyList()).total)
        val summary = summarize(listOf(event("unknown", null)))
        assertEquals(1, summary.unknown)
        assertNull(summary.strongest)
    }

    private fun event(id: String, magnitude: Double?) = Earthquake(
        id = id,
        place = null,
        magnitude = magnitude,
        timeMillis = 0L,
        longitude = 0.0,
        latitude = 0.0,
        depthKm = null,
    )
}
