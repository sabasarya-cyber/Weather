package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_weather")
data class CachedWeatherEntity(
  @PrimaryKey val cityId: String,
  val weatherJson: String,
  val updatedAtMillis: Long,
)

@Dao
interface WeatherCacheDao {
  @Query("SELECT * FROM cached_weather")
  fun observeAll(): Flow<List<CachedWeatherEntity>>

  @Query("SELECT * FROM cached_weather WHERE cityId = :cityId LIMIT 1")
  suspend fun getByCityId(cityId: String): CachedWeatherEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: CachedWeatherEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(entities: List<CachedWeatherEntity>)
}

@Database(
  entities = [CachedWeatherEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class WeatherCacheDatabase : RoomDatabase() {
  abstract fun weatherCacheDao(): WeatherCacheDao

  companion object {
    @Volatile
    private var instance: WeatherCacheDatabase? = null

    fun getInstance(context: Context): WeatherCacheDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          WeatherCacheDatabase::class.java,
          "kurdistan_weather_cache.db",
        ).build().also { instance = it }
      }
    }
  }
}
