package com.example.seismofeed

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.seismofeed.data.CachedEarthquakeRepository
import com.example.seismofeed.data.FeedDto
import com.example.seismofeed.data.FeatureDto
import com.example.seismofeed.data.GeometryDto
import com.example.seismofeed.data.PropertiesDto
import com.example.seismofeed.data.SeismoDatabase
import com.example.seismofeed.data.UsgsApi
import com.example.seismofeed.domain.RefreshResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class CachedEarthquakeRepositoryTest {
    @Test
    fun servesCacheWhileRefreshingAndReplacesItOnlyOnSuccess() = runBlocking {
        withTimeout(10_000) {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val db = Room.inMemoryDatabaseBuilder(context, SeismoDatabase::class.java).build()
            try {
                val api = ControlledApi()
                val repository = CachedEarthquakeRepository(api, db)

                api.response.complete(FeedDto(listOf(event("earlier"))))
                assertEquals(RefreshResult.Success, repository.refresh())

                api.response = CompletableDeferred()
                val pending = async(start = CoroutineStart.UNDISPATCHED) { repository.refresh() }
                assertEquals("earlier", repository.observeFeed().first().single().id)
                assertEquals("earlier", repository.observeEarthquake("earlier").first()?.id)
                api.response.completeExceptionally(IOException("No connection"))
                assertEquals(RefreshResult.Failure.Network, pending.await())
                assertEquals("earlier", repository.observeFeed().first().single().id)

                api.response = CompletableDeferred(FeedDto(listOf(event("latest"))))
                assertEquals(RefreshResult.Success, repository.refresh())
                assertEquals("latest", repository.observeFeed().first().single().id)
                assertNull(repository.observeEarthquake("earlier").first())

                api.response = CompletableDeferred(FeedDto(emptyList()))
                assertEquals(RefreshResult.Success, repository.refresh())
                assertTrue(repository.observeFeed().first().isEmpty())
            } finally {
                db.close()
            }
        }
    }

    private fun event(id: String) = FeatureDto(
        id = id,
        properties = PropertiesDto(mag = 4.8, time = 1_764_336_100_123L),
        geometry = GeometryDto(listOf(142.37, 36.39, 23.6)),
    )

    private class ControlledApi : UsgsApi {
        var response = CompletableDeferred<FeedDto>()

        override suspend fun getFeed(): FeedDto = response.await()
    }
}
