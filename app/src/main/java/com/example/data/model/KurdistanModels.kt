package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Dehaze
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.RegionBakurColor
import com.example.ui.theme.RegionBashurColor
import com.example.ui.theme.RegionRojavaColor
import com.example.ui.theme.RegionRojhelatColor
import com.example.ui.theme.SkyClearNightBottom
import com.example.ui.theme.SkyClearNightMid
import com.example.ui.theme.SkyClearNightTop
import com.example.ui.theme.SkyCloudyBottom
import com.example.ui.theme.SkyCloudyMid
import com.example.ui.theme.SkyCloudyTop
import com.example.ui.theme.SkyFogBottom
import com.example.ui.theme.SkyFogMid
import com.example.ui.theme.SkyFogTop
import com.example.ui.theme.SkyRainBottom
import com.example.ui.theme.SkyRainMid
import com.example.ui.theme.SkyRainTop
import com.example.ui.theme.SkySnowBottom
import com.example.ui.theme.SkySnowMid
import com.example.ui.theme.SkySnowTop
import com.example.ui.theme.SkyStormBottom
import com.example.ui.theme.SkyStormMid
import com.example.ui.theme.SkyStormTop
import com.example.ui.theme.SkySunnyBottom
import com.example.ui.theme.SkySunnyMid
import com.example.ui.theme.SkySunnyTop
import com.squareup.moshi.JsonClass
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

enum class KurdistanRegion(
  val id: String,
  val nameKu: String,
  val shortNameKu: String,
  val subtitleKu: String,
  val descriptionKu: String,
  val accentColor: Color,
  @param:DrawableRes val bannerRes: Int,
) {
  BASHUR(
    id = "bashur",
    nameKu = "باشووری کوردستان",
    shortNameKu = "باشوور",
    subtitleKu = "هەرێمی کوردستان و ناوچە دێرینەکان",
    descriptionKu = "بەشە گەشتیاری و کەلتوورییەکەی دەوڵەمەندە بە قەڵای هەولێر، شاخەکانی زاگرۆس، سەیرانگا سەرنجڕاکێشەکان و هەورامان.",
    accentColor = RegionBashurColor,
    bannerRes = R.drawable.img_region_bashur_1798699916522,
  ),
  ROJHELAT(
    id = "rojhelat",
    nameKu = "ڕۆژهەڵاتی کوردستان",
    shortNameKu = "ڕۆژهەڵات",
    subtitleKu = "ناوچە شاخاوی و دەوڵەمەندە فەرهەنگییەکان",
    descriptionKu = "بە گوندە پلەدارەکانی هەورامان، ئاسەوارە مێژووییەکانی کرماشان، دەریاچەی ورمێ و مۆسیقا و هونەری سنە ناسراوە.",
    accentColor = RegionRojhelatColor,
    bannerRes = R.drawable.img_region_rojhelat_1798699916057,
  ),
  BAKUR(
    id = "bakur",
    nameKu = "باکووری کوردستان",
    shortNameKu = "باکوور",
    subtitleKu = "دەریاچەی وان و شارە بەردینە مێژووییەکان",
    descriptionKu = "لە دیوارە ڕەشەکانی ئامەد و دەریاچەی وانەوە تا شوورەکانی ماردین و سەهۆڵبەندانەکانی جۆلەمێرگ.",
    accentColor = RegionBakurColor,
    bannerRes = R.drawable.img_region_bakur_1798699916790,
  ),
  ROJAVA(
    id = "rojava",
    nameKu = "ڕۆژئاوای کوردستان",
    shortNameKu = "ڕۆژئاوا",
    subtitleKu = "دەشتە زێڕینەکان و باخچەکانی زەیتوون",
    descriptionKu = "بە خاکە بەپیتەکەی جزیرە، ڕووباری فورات و خابوور و باخچە هەزارساڵەکانی زەیتوونی عەفرین دەناسرێتەوە.",
    accentColor = RegionRojavaColor,
    bannerRes = R.drawable.img_region_rojava_1798699917676,
  ),
}

enum class LandmarkCategory(
  val id: String,
  val labelKu: String,
) {
  HISTORICAL("historical", "مێژوویی"),
  NATURAL("natural", "سروشتی"),
  CULTURAL("cultural", "فەرهەنگی"),
  RELIGIOUS("religious", "ئایینی"),
  BAZAAR("bazaar", "بازاڕ و ژیان"),
}

data class TourismLandmark(
  val id: String,
  val cityId: String,
  val nameKu: String,
  val category: LandmarkCategory,
  val descriptionKu: String,
  val bestTimeKu: String,
  val visitorTipKu: String,
)

data class CityTourismInfo(
  val bestSeasonKu: String,
  val localFoodsKu: List<String>,
  val craftsAndSouvenirsKu: List<String>,
  val travelTipsKu: String,
  val landmarks: List<TourismLandmark>,
)

data class KurdistanCity(
  val id: String,
  val nameKu: String,
  val nameLatin: String,
  val region: KurdistanRegion,
  val latitude: Double,
  val longitude: Double,
  val elevationMeters: Int,
  val populationApprox: String,
  val nicknameKu: String,
  val summaryKu: String,
  val historyKu: String,
  val climateKu: String,
  val tourism: CityTourismInfo,
)

@JsonClass(generateAdapter = true)
data class CurrentWeather(
  val temperatureC: Double,
  val feelsLikeC: Double,
  val humidityPercent: Int,
  val windSpeedKmh: Double,
  val windDirectionDeg: Int,
  val pressureHpa: Double,
  val cloudCoverPercent: Int,
  val precipitationMm: Double,
  val weatherCode: Int,
  val isDay: Boolean,
  val uvIndex: Double,
)

@JsonClass(generateAdapter = true)
data class HourlyForecastPoint(
  val isoTime: String,
  val temperatureC: Double,
  val precipitationProbability: Int,
  val weatherCode: Int,
  val isDay: Boolean,
)

@JsonClass(generateAdapter = true)
data class DailyForecastPoint(
  val isoDate: String,
  val weatherCode: Int,
  val maxTempC: Double,
  val minTempC: Double,
  val precipitationProbabilityMax: Int,
  val sunriseIso: String,
  val sunsetIso: String,
  val uvIndexMax: Double,
)

@JsonClass(generateAdapter = true)
data class CityWeather(
  val cityId: String,
  val current: CurrentWeather,
  val hourly: List<HourlyForecastPoint> = emptyList(),
  val daily: List<DailyForecastPoint> = emptyList(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

enum class ThemePreference(val id: String, val labelKu: String) {
  SYSTEM("system", "سیستەم"),
  LIGHT("light", "ڕووناک"),
  DARK("dark", "تاریک"),
}

data class WeatherUiCondition(
  val labelKu: String,
  val icon: ImageVector,
  val skyColors: List<Color>,
  val accentTint: Color,
)

object WeatherFormatter {

  fun conditionFor(code: Int, isDay: Boolean): WeatherUiCondition {
    return when (code) {
      0 -> WeatherUiCondition(
        labelKu = if (isDay) "ساماڵ و هەتاو" else "شەوێکی ساماڵ",
        icon = if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay,
        skyColors = if (isDay) listOf(SkySunnyTop, SkySunnyMid, SkySunnyBottom)
        else listOf(SkyClearNightTop, SkyClearNightMid, SkyClearNightBottom),
        accentTint = if (isDay) Color(0xFFFFD166) else Color(0xFFA8C7FA),
      )

      1, 2 -> WeatherUiCondition(
        labelKu = if (isDay) "کەمێک هەور" else "ئاسمان بەشێکی هەوراوی",
        icon = if (isDay) Icons.Rounded.WbCloudy else Icons.Rounded.Cloud,
        skyColors = if (isDay) listOf(SkySunnyTop, SkyCloudyMid, SkySunnyBottom)
        else listOf(SkyClearNightTop, SkyCloudyTop, SkyClearNightBottom),
        accentTint = Color(0xFFE3EDF7),
      )

      3 -> WeatherUiCondition(
        labelKu = "هەوراوی تەواو",
        icon = Icons.Rounded.Cloud,
        skyColors = listOf(SkyCloudyTop, SkyCloudyMid, SkyCloudyBottom),
        accentTint = Color(0xFFD5E1EB),
      )

      45, 48 -> WeatherUiCondition(
        labelKu = "مژ و تەم",
        icon = Icons.Rounded.Dehaze,
        skyColors = listOf(SkyFogTop, SkyFogMid, SkyFogBottom),
        accentTint = Color(0xFFE2E8EC),
      )

      51, 53, 55, 56, 57 -> WeatherUiCondition(
        labelKu = "بارانی ورد (نزم)",
        icon = Icons.Rounded.Grain,
        skyColors = listOf(SkyRainTop, SkyRainMid, SkyRainBottom),
        accentTint = Color(0xFF9CD4F7),
      )

      61, 63, 65, 66, 67, 80, 81, 82 -> WeatherUiCondition(
        labelKu = if (code >= 65 || code == 82) "بارانی بەخوڕ" else "باراناوی",
        icon = Icons.Rounded.Grain,
        skyColors = listOf(SkyRainTop, SkyRainMid, SkyRainBottom),
        accentTint = Color(0xFF83CAF6),
      )

      71, 73, 75, 77, 85, 86 -> WeatherUiCondition(
        labelKu = if (code == 75 || code == 86) "بەفری چڕ" else "بەفراوی",
        icon = Icons.Rounded.AcUnit,
        skyColors = listOf(SkySnowTop, SkySnowMid, SkySnowBottom),
        accentTint = Color(0xFFE4F2FF),
      )

      95, 96, 99 -> WeatherUiCondition(
        labelKu = "بروسکە و تۆفان",
        icon = Icons.Rounded.Thunderstorm,
        skyColors = listOf(SkyStormTop, SkyStormMid, SkyStormBottom),
        accentTint = Color(0xFFFFCA6B),
      )

      else -> WeatherUiCondition(
        labelKu = "گۆڕاو",
        icon = Icons.Rounded.Cloud,
        skyColors = listOf(SkyCloudyTop, SkyCloudyMid, SkyCloudyBottom),
        accentTint = Color(0xFFD5E1EB),
      )
    }
  }

  fun formatTemp(tempC: Double, useFahrenheit: Boolean, includeSymbol: Boolean = true): String {
    val value = if (useFahrenheit) tempC * 9.0 / 5.0 + 32.0 else tempC
    val rounded = value.roundToInt()
    return if (includeSymbol) "$rounded°" else "$rounded"
  }

  fun formatTempWithUnit(tempC: Double, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) tempC * 9.0 / 5.0 + 32.0 else tempC
    val unit = if (useFahrenheit) "°F" else "°C"
    return "${value.roundToInt()}$unit"
  }

  fun formatWind(speedKmh: Double, useMps: Boolean): String {
    return if (useMps) {
      val mps = speedKmh / 3.6
      String.format(Locale.US, "%.1f م/چ", mps)
    } else {
      "${speedKmh.roundToInt()} کم/کاتژمێر"
    }
  }

  fun windDirectionKu(degrees: Int): String {
    val normalized = ((degrees % 360) + 360) % 360
    return when {
      normalized < 23 || normalized >= 338 -> "باکوور"
      normalized < 68 -> "باکووری ڕۆژهەڵات"
      normalized < 113 -> "ڕۆژهەڵات"
      normalized < 158 -> "باشووری ڕۆژهەڵات"
      normalized < 203 -> "باشوور"
      normalized < 248 -> "باشووری ڕۆژئاوا"
      normalized < 293 -> "ڕۆژئاوا"
      else -> "باکووری ڕۆژئاوا"
    }
  }

  fun uvLabelKu(uv: Double): String {
    return when {
      uv < 3.0 -> "نزم"
      uv < 6.0 -> "مامناوەند"
      uv < 8.0 -> "بەرز"
      uv < 11.0 -> "زۆر بەرز"
      else -> "ئێجگار بەرز"
    }
  }

  fun formatHour(isoTime: String): String {
    return if (isoTime.contains("T") && isoTime.length >= 16) {
      isoTime.substringAfter("T").take(5)
    } else {
      isoTime
    }
  }

  fun formatDayNameKu(isoDate: String, index: Int): String {
    if (index == 0) return "ئەمڕۆ"
    if (index == 1) return "سبەی"
    return try {
      val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
      val date = sdf.parse(isoDate) ?: return isoDate
      val cal = Calendar.getInstance().apply { time = date }
      when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SATURDAY -> "شەممە"
        Calendar.SUNDAY -> "یەکشەممە"
        Calendar.MONDAY -> "دووشەممە"
        Calendar.TUESDAY -> "سێشەممە"
        Calendar.WEDNESDAY -> "چوارشەممە"
        Calendar.THURSDAY -> "پێنجشەممە"
        Calendar.FRIDAY -> "هەینی"
        else -> isoDate
      }
    } catch (_: Exception) {
      isoDate
    }
  }

  fun formatTimeAgoKu(timestampMillis: Long): String {
    val diffSec = ((System.currentTimeMillis() - timestampMillis) / 1000L).coerceAtLeast(0L)
    return when {
      diffSec < 60 -> "ئێستا نوێ کرایەوە"
      diffSec < 3600 -> "${diffSec / 60} خولەک پێش ئێستا"
      diffSec < 86400 -> "${diffSec / 3600} کاتژمێر پێش ئێستا"
      else -> "${diffSec / 86400} ڕۆژ پێش ئێستا"
    }
  }

  fun formatCoords(lat: Double, lon: Double): String {
    return String.format(Locale.US, "%.2f° N, %.2f° E", lat, lon)
  }

  fun formatSunTime(isoTime: String): String {
    return if (isoTime.contains("T")) isoTime.substringAfter("T").take(5) else isoTime
  }

  fun sunProgress(sunriseIso: String, sunsetIso: String): Float {
    return try {
      val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
      val rise = format.parse(sunriseIso.take(16))?.time ?: return 0.5f
      val set = format.parse(sunsetIso.take(16))?.time ?: return 0.5f
      if (set <= rise) return 0.5f
      val nowCal = Calendar.getInstance()
      val riseCal = Calendar.getInstance().apply { timeInMillis = rise }
      val setCal = Calendar.getInstance().apply { timeInMillis = set }
      val nowMinutes = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
      val riseMinutes = riseCal.get(Calendar.HOUR_OF_DAY) * 60 + riseCal.get(Calendar.MINUTE)
      val setMinutes = setCal.get(Calendar.HOUR_OF_DAY) * 60 + setCal.get(Calendar.MINUTE)
      ((nowMinutes - riseMinutes).toFloat() / (setMinutes - riseMinutes).toFloat()).coerceIn(0f, 1f)
    } catch (_: Exception) {
      0.5f
    }
  }
}
