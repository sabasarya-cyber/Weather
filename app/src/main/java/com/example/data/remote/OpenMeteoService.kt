package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
  val latitude: Double? = null,
  val longitude: Double? = null,
  val current: OpenMeteoCurrent? = null,
  val hourly: OpenMeteoHourly? = null,
  val daily: OpenMeteoDaily? = null,
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrent(
  val time: String? = null,
  @param:Json(name = "temperature_2m") val temperature2m: Double? = null,
  @param:Json(name = "apparent_temperature") val apparentTemperature: Double? = null,
  @param:Json(name = "relative_humidity_2m") val relativeHumidity2m: Int? = null,
  @param:Json(name = "is_day") val isDay: Int? = null,
  val precipitation: Double? = null,
  @param:Json(name = "weather_code") val weatherCode: Int? = null,
  @param:Json(name = "cloud_cover") val cloudCover: Int? = null,
  @param:Json(name = "surface_pressure") val surfacePressure: Double? = null,
  @param:Json(name = "wind_speed_10m") val windSpeed10m: Double? = null,
  @param:Json(name = "wind_direction_10m") val windDirection10m: Int? = null,
)

@JsonClass(generateAdapter = true)
data class OpenMeteoHourly(
  val time: List<String>? = null,
  @param:Json(name = "temperature_2m") val temperature2m: List<Double?>? = null,
  @param:Json(name = "precipitation_probability") val precipitationProbability: List<Int?>? = null,
  @param:Json(name = "weather_code") val weatherCode: List<Int?>? = null,
  @param:Json(name = "is_day") val isDay: List<Int?>? = null,
  @param:Json(name = "uv_index") val uvIndex: List<Double?>? = null,
)

@JsonClass(generateAdapter = true)
data class OpenMeteoDaily(
  val time: List<String>? = null,
  @param:Json(name = "weather_code") val weatherCode: List<Int?>? = null,
  @param:Json(name = "temperature_2m_max") val temperature2mMax: List<Double?>? = null,
  @param:Json(name = "temperature_2m_min") val temperature2mMin: List<Double?>? = null,
  val sunrise: List<String>? = null,
  val sunset: List<String>? = null,
  @param:Json(name = "uv_index_max") val uvIndexMax: List<Double?>? = null,
  @param:Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int?>? = null,
)

interface OpenMeteoApi {
  @GET("v1/forecast")
  suspend fun getBatchCurrentWeather(
    @Query("latitude") latitudes: String,
    @Query("longitude") longitudes: String,
    @Query("current") current: String =
      "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,cloud_cover,surface_pressure,wind_speed_10m,wind_direction_10m",
    @Query("daily") daily: String = "uv_index_max,temperature_2m_max,temperature_2m_min",
    @Query("forecast_days") forecastDays: Int = 1,
    @Query("timezone") timezone: String = "auto",
  ): List<OpenMeteoResponse>

  @GET("v1/forecast")
  suspend fun getCityDetailedWeather(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current") current: String =
      "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,cloud_cover,surface_pressure,wind_speed_10m,wind_direction_10m",
    @Query("hourly") hourly: String =
      "temperature_2m,precipitation_probability,weather_code,is_day,uv_index",
    @Query("daily") daily: String =
      "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_probability_max",
    @Query("forecast_days") forecastDays: Int = 7,
    @Query("timezone") timezone: String = "auto",
  ): OpenMeteoResponse
}

object OpenMeteoClient {
  private const val BASE_URL = "https://api.open-meteo.com/"

  val api: OpenMeteoApi by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BASIC
    }
    val okHttp = OkHttpClient.Builder()
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .addInterceptor(logging)
      .build()

    Retrofit.Builder()
      .baseUrl(BASE_URL)
      .client(okHttp)
      .addConverterFactory(MoshiConverterFactory.create())
      .build()
      .create(OpenMeteoApi::class.java)
  }
}
