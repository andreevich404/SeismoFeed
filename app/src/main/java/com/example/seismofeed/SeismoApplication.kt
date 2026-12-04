package com.example.seismofeed

import android.app.Application
import androidx.room.Room
import com.example.seismofeed.data.CachedEarthquakeRepository
import com.example.seismofeed.data.SeismoDatabase
import com.example.seismofeed.data.UsgsApi
import com.example.seismofeed.domain.EarthquakeRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class SeismoApplication : Application() {
    val repository: EarthquakeRepository by lazy {
        val database = Room.databaseBuilder(this, SeismoDatabase::class.java, "seismofeed.db").build()
        val json = Json { ignoreUnknownKeys = true }
        val api = Retrofit.Builder()
            .baseUrl("https://earthquake.usgs.gov/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(UsgsApi::class.java)
        CachedEarthquakeRepository(api, database)
    }
}
