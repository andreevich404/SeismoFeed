package com.example.seismofeed.domain

import kotlinx.coroutines.flow.Flow

data class Earthquake(
    val id: String,
    val place: String?,
    val magnitude: Double?,
    val timeMillis: Long,
    val longitude: Double,
    val latitude: Double,
    val depthKm: Double?,
)

interface EarthquakeRepository {
    fun observeFeed(): Flow<List<Earthquake>>
    fun observeEarthquake(id: String): Flow<Earthquake?>
    suspend fun refresh(): RefreshResult
}

sealed interface RefreshResult {
    data object Success : RefreshResult
    enum class Failure : RefreshResult { Network, Server, Storage }
}
