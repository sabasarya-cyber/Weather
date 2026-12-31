package com.example.data

import com.example.data.local.CachedWeatherEntity
import com.example.data.local.WeatherCacheDao
import com.example.data.model.CityWeather
import com.example.data.model.CurrentWeather
import com.example.data.model.DailyForecastPoint
import com.example.data.model.HourlyForecastPoint
import com.example.data.remote.OpenMeteoApi
import com.example.data.remote.OpenMeteoClient
import com.example.data.remote.OpenMeteoResponse
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class WeatherRepository(
  private val cacheDao: WeatherCacheDao,
  private val api: OpenMeteoApi = OpenMeteoClient.api,
) {
  private val moshi: Moshi = Moshi.Builder().build()
  private val adapter = moshi.adapter(CityWeather::class.java)

  val cachedWeatherMap: Flow<Map<String, CityWeather>> = cacheDao.observeAll().map { entities ->
    entities.mapNotNull { entity ->
      runCatching { adapter.fromJson(entity.weatherJson) }.getOrNull()?.let { entity.cityId to it }
    }.toMap()
  }

  suspend fun refreshAllCitiesCurrentWeather(): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      val cities = KurdistanCityCatalog.allCities
      val latitudes = cities.joinToString(",") { it.latitude.toString() }
      val longitudes = cities.joinToString(",") { it.longitude.toString() }
      val responses = api.getBatchCurrentWeather(latitudes = latitudes, longitudes = longitudes)
      val now = System.currentTimeMillis()
      val entities = mutableListOf<CachedWeatherEntity>()

      cities.forEachIndexed { index, city ->
        val response = responses.getOrNull(index) ?: return@forEachIndexed
        val current = response.current ?: return@forEachIndexed
        val existing = cacheDao.getByCityId(city.id)?.let { cached ->
          runCatching { adapter.fromJson(cached.weatherJson) }.getOrNull()
        }
        val mapped = CityWeather(
          cityId = city.id,
          current = CurrentWeather(
            temperatureC = current.temperature2m ?: 0.0,
            feelsLikeC = current.apparentTemperature ?: current.temperature2m ?: 0.0,
            humidityPercent = current.relativeHumidity2m ?: 0,
            windSpeedKmh = current.windSpeed10m ?: 0.0,
            windDirectionDeg = current.windDirection10m ?: 0,
            pressureHpa = current.surfacePressure ?: 1013.0,
            cloudCoverPercent = current.cloudCover ?: 0,
            precipitationMm = current.precipitation ?: 0.0,
            weatherCode = current.weatherCode ?: 0,
            isDay = (current.isDay ?: 1) == 1,
            uvIndex = response.daily?.uvIndexMax?.firstOrNull() ?: existing?.current?.uvIndex ?: 0.0,
          ),
          hourly = existing?.hourly ?: emptyList(),
          daily = existing?.daily ?: emptyList(),
          updatedAtMillis = now,
        )
        entities.add(
          CachedWeatherEntity(
            cityId = city.id,
            weatherJson = adapter.toJson(mapped),
            updatedAtMillis = now,
          )
        )
      }
      if (entities.isNotEmpty()) {
        cacheDao.upsertAll(entities)
      }
    }
  }

  suspend fun refreshCityDetailWeather(cityId: String): Result<CityWeather> = withContext(Dispatchers.IO) {
    runCatching {
      val city = KurdistanCityCatalog.findById(cityId)
      val response = api.getCityDetailedWeather(
        latitude = city.latitude,
        longitude = city.longitude,
      )
      val weather = mapDetailedResponse(cityId, response)
      cacheDao.upsert(
        CachedWeatherEntity(
          cityId = cityId,
          weatherJson = adapter.toJson(weather),
          updatedAtMillis = weather.updatedAtMillis,
        )
      )
      weather
    }
  }

  private fun mapDetailedResponse(cityId: String, response: OpenMeteoResponse): CityWeather {
    val now = System.currentTimeMillis()
    val currentRaw = response.current
    val currentTimePrefix = currentRaw?.time?.take(13) // YYYY-MM-DDTHH

    val hourlyRaw = response.hourly
    val hourlyTimes = hourlyRaw?.time.orEmpty()
    val startIdx = if (!currentTimePrefix.isNullOrBlank()) {
      hourlyTimes.indexOfFirst { it.startsWith(currentTimePrefix) }.coerceAtLeast(0)
    } else {
      0
    }
    val hourlyList = hourlyTimes.drop(startIdx).take(24).mapIndexed { offset, isoTime ->
      val idx = startIdx + offset
      HourlyForecastPoint(
        isoTime = isoTime,
        temperatureC = hourlyRaw?.temperature2m?.getOrNull(idx) ?: currentRaw?.temperature2m ?: 0.0,
        precipitationProbability = hourlyRaw?.precipitationProbability?.getOrNull(idx) ?: 0,
        weatherCode = hourlyRaw?.weatherCode?.getOrNull(idx) ?: currentRaw?.weatherCode ?: 0,
        isDay = (hourlyRaw?.isDay?.getOrNull(idx) ?: currentRaw?.isDay ?: 1) == 1,
      )
    }

    val currentUv = hourlyRaw?.uvIndex?.getOrNull(startIdx)
      ?: response.daily?.uvIndexMax?.firstOrNull()
      ?: 0.0

    val dailyRaw = response.daily
    val dailyTimes = dailyRaw?.time.orEmpty()
    val dailyList = dailyTimes.mapIndexed { idx, isoDate ->
      DailyForecastPoint(
        isoDate = isoDate,
        weatherCode = dailyRaw?.weatherCode?.getOrNull(idx) ?: 0,
        maxTempC = dailyRaw?.temperature2mMax?.getOrNull(idx) ?: 0.0,
        minTempC = dailyRaw?.temperature2mMin?.getOrNull(idx) ?: 0.0,
        precipitationProbabilityMax = dailyRaw?.precipitationProbabilityMax?.getOrNull(idx) ?: 0,
        sunriseIso = dailyRaw?.sunrise?.getOrNull(idx).orEmpty(),
        sunsetIso = dailyRaw?.sunset?.getOrNull(idx).orEmpty(),
        uvIndexMax = dailyRaw?.uvIndexMax?.getOrNull(idx) ?: 0.0,
      )
    }

    return CityWeather(
      cityId = cityId,
      current = CurrentWeather(
        temperatureC = currentRaw?.temperature2m ?: 0.0,
        feelsLikeC = currentRaw?.apparentTemperature ?: currentRaw?.temperature2m ?: 0.0,
        humidityPercent = currentRaw?.relativeHumidity2m ?: 0,
        windSpeedKmh = currentRaw?.windSpeed10m ?: 0.0,
        windDirectionDeg = currentRaw?.windDirection10m ?: 0,
        pressureHpa = currentRaw?.surfacePressure ?: 1013.0,
        cloudCoverPercent = currentRaw?.cloudCover ?: 0,
        precipitationMm = currentRaw?.precipitation ?: 0.0,
        weatherCode = currentRaw?.weatherCode ?: 0,
        isDay = (currentRaw?.isDay ?: 1) == 1,
        uvIndex = currentUv,
      ),
      hourly = hourlyList,
      daily = dailyList,
      updatedAtMillis = now,
    )
  }
}
