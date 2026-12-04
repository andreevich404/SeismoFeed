package com.example.seismofeed.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.example.seismofeed.domain.Earthquake
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "earthquakes", primaryKeys = ["id"])
data class EarthquakeEntity(@Embedded val earthquake: Earthquake)

@Dao
interface EarthquakeDao {
    @Query("SELECT * FROM earthquakes ORDER BY timeMillis DESC, id")
    fun observeAll(): Flow<List<EarthquakeEntity>>

    @Query("SELECT * FROM earthquakes WHERE id = :id")
    fun observeById(id: String): Flow<EarthquakeEntity?>

    @Query("DELETE FROM earthquakes")
    suspend fun clear()

    @Upsert
    suspend fun upsertAll(earthquakes: List<EarthquakeEntity>)
}

@Database(entities = [EarthquakeEntity::class], version = 1, exportSchema = false)
abstract class SeismoDatabase : RoomDatabase() {
    abstract fun earthquakeDao(): EarthquakeDao
}
