package com.example.seismofeed.data

import com.example.seismofeed.domain.Earthquake
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import retrofit2.http.GET

interface UsgsApi {
    @GET("earthquakes/feed/v1.0/summary/2.5_day.geojson")
    suspend fun getFeed(): FeedDto
}

@Serializable
data class FeedDto(val features: List<FeatureDto>)

@Serializable
data class FeatureDto(val id: String, val properties: PropertiesDto, val geometry: GeometryDto) {
    fun toEarthquake(): Earthquake {
        val coordinates = geometry.coordinates
        // GeoJSON передаёт долготу первой, в отличие от привычной записи координат.
        val longitude = coordinates.getOrNull(0)?.takeIf { it in -180.0..180.0 }
        val latitude = coordinates.getOrNull(1)?.takeIf { it in -90.0..90.0 }
        if (id.isBlank() || longitude == null || latitude == null) {
            throw SerializationException("Invalid USGS feature: $id")
        }
        return Earthquake(
            id = id,
            place = properties.place?.takeIf { it.isNotBlank() },
            magnitude = properties.mag,
            timeMillis = properties.time,
            longitude = longitude,
            latitude = latitude,
            depthKm = coordinates.getOrNull(2),
        )
    }
}

@Serializable
data class PropertiesDto(val place: String? = null, val mag: Double? = null, val time: Long)

@Serializable
data class GeometryDto(val coordinates: List<Double>)
