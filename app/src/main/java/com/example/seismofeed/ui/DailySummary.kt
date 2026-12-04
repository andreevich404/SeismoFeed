package com.example.seismofeed.ui

import com.example.seismofeed.domain.Earthquake

data class DailySummary(
    val strongest: Earthquake? = null,
    val belowStrong: Int = 0,
    val strong: Int = 0,
    val aboveFive: Int = 0,
    val unknown: Int = 0,
) {
    val total: Int get() = belowStrong + strong + aboveFive + unknown
}

internal fun summarize(events: List<Earthquake>): DailySummary {
    var strongest: Earthquake? = null
    var belowStrong = 0
    var strong = 0
    var aboveFive = 0
    var unknown = 0

    for (event in events) {
        val magnitude = event.magnitude
        when {
            magnitude == null -> unknown++
            magnitude >= 5.0 -> aboveFive++
            magnitude >= STRONG_MAGNITUDE -> strong++
            else -> belowStrong++
        }
        if (magnitude != null && magnitude > (strongest?.magnitude ?: Double.NEGATIVE_INFINITY)) {
            strongest = event
        }
    }
    return DailySummary(strongest, belowStrong, strong, aboveFive, unknown)
}
