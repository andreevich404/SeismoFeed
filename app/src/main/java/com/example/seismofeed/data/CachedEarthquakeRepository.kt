package com.example.seismofeed.data

import android.database.sqlite.SQLiteException
import androidx.room.withTransaction
import com.example.seismofeed.domain.EarthquakeRepository
import com.example.seismofeed.domain.RefreshResult
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class CachedEarthquakeRepository(
    private val api: UsgsApi,
    private val database: SeismoDatabase,
) : EarthquakeRepository {
    private val dao = database.earthquakeDao()
    private val refreshMutex = Mutex()

    override fun observeFeed() = dao.observeAll().map { entries ->
        entries.map(EarthquakeEntity::earthquake)
    }

    override fun observeEarthquake(id: String) = dao.observeById(id).map { it?.earthquake }

    override suspend fun refresh(): RefreshResult = refreshMutex.withLock {
        try {
            val entries = api.getFeed().features.map { EarthquakeEntity(it.toEarthquake()) }
            // Обновляем суточный снимок целиком, чтобы лента не копила старые события.
            database.withTransaction {
                dao.clear()
                dao.upsertAll(entries)
            }
            RefreshResult.Success
        } catch (_: IOException) {
            RefreshResult.Failure.Network
        } catch (_: HttpException) {
            RefreshResult.Failure.Server
        } catch (_: SerializationException) {
            RefreshResult.Failure.Server
        } catch (_: SQLiteException) {
            RefreshResult.Failure.Storage
        }
    }
}
