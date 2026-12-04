package com.example.seismofeed.data

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UsgsApiTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun geoJsonCoordinatesMapToTheCorrectFields() {
        val feed = json.decodeFromString<FeedDto>(
            """
            {
              "type": "FeatureCollection",
              "features": [{
                "id": "us123",
                "properties": {"mag": 4.8, "place": "Japan", "time": 1764336100123},
                "geometry": {"type": "Point", "coordinates": [142.37, 36.39, 23.6]}
              }]
            }
            """.trimIndent(),
        )

        val earthquake = feed.features.single().toEarthquake()
        assertEquals("us123", earthquake.id)
        assertEquals("Japan", earthquake.place)
        assertEquals(142.37, earthquake.longitude, 0.0001)
        assertEquals(36.39, earthquake.latitude, 0.0001)
        assertEquals(1764336100123L, earthquake.timeMillis)
        assertEquals(23.6, requireNotNull(earthquake.depthKm), 0.0001)
    }

    @Test
    fun optionalFieldsStayUnknown() {
        val earthquake = FeatureDto(
            "us123",
            PropertiesDto(place = " ", time = 1764336100123L),
            GeometryDto(listOf(142.37, 36.39)),
        ).toEarthquake()

        assertNull(earthquake.place)
        assertNull(earthquake.magnitude)
        assertNull(earthquake.depthKm)
    }

    @Test(expected = SerializationException::class)
    fun invalidCoordinatesRejectTheSnapshot() {
        FeatureDto(
            "us123",
            PropertiesDto(time = 1764336100123L),
            GeometryDto(listOf(142.37, 120.0)),
        ).toEarthquake()
    }
}
