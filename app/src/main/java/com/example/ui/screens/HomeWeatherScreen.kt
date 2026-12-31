package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.KurdistanCityCatalog
import com.example.data.model.CityWeather
import com.example.data.model.KurdistanCity
import com.example.data.model.WeatherFormatter
import com.example.ui.components.DailyForecastCard
import com.example.ui.components.HourlyTemperatureCard
import com.example.ui.components.LandmarkCard
import com.example.ui.components.RegionArtworkImage
import com.example.ui.components.SunArcCard
import com.example.ui.components.WeatherMetricsGrid
import com.example.viewmodel.KurdistanUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeWeatherScreen(
  uiState: KurdistanUiState,
  onSelectHomeCity: (String) -> Unit,
  onOpenCityDetail: (String, Int) -> Unit,
  onRefresh: () -> Unit,
  onOpenSettings: () -> Unit,
  onDismissError: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val homeCity = KurdistanCityCatalog.findById(uiState.preferences.homeCityId)
  val homeWeather = uiState.weatherByCity[homeCity.id]
  val useF = uiState.preferences.useFahrenheit
  val useMps = uiState.preferences.useMetersPerSecond
  val condition = if (homeWeather != null) {
    WeatherFormatter.conditionFor(homeWeather.current.weatherCode, homeWeather.current.isDay)
  } else {
    WeatherFormatter.conditionFor(0, true)
  }

  val quickCities = uiState.preferences.favoriteCityIds
    .mapNotNull { id -> KurdistanCityCatalog.allCities.find { it.id == id } }
    .ifEmpty { KurdistanCityCatalog.allCities.take(5) }

  PullToRefreshBox(
    isRefreshing = uiState.isRefreshingAll,
    onRefresh = onRefresh,
    modifier = modifier.fillMaxSize(),
  ) {
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 700.dp),
        contentPadding = PaddingValues(bottom = 28.dp),
      ) {
        // Full-bleed Atmospheric Sky Hero Header
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)),
          ) {
            RegionArtworkImage(
              resId = homeCity.region.bannerRes,
              contentDescription = homeCity.region.nameKu,
              modifier = Modifier.matchParentSize(),
            )
            // Dynamic weather sky scrim layered over photography
            Box(
              modifier = Modifier
                .matchParentSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      condition.skyColors.first().copy(alpha = 0.78f),
                      condition.skyColors[1].copy(alpha = 0.62f),
                      condition.skyColors.last().copy(alpha = 0.88f),
                    ),
                  ),
                ),
            )

            Column(
              modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
              // Top bar controls
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = homeCity.region.nameKu,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.92f),
                  )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                  IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("home_refresh_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Refresh,
                      contentDescription = "نوێکردنەوە",
                      tint = Color.White,
                    )
                  }
                  IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("home_settings_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Settings,
                      contentDescription = "ڕێکخستنەکان",
                      tint = Color.White,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(6.dp))

              // City Name & Nickname
              Text(
                text = homeCity.nameKu,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
              Text(
                text = "${homeCity.nameLatin} • ${homeCity.nicknameKu}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.86f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )

              Spacer(modifier = Modifier.height(18.dp))

              // Primary Live Temperature Row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (homeWeather != null) {
                  Column {
                    Text(
                      text = WeatherFormatter.formatTemp(homeWeather.current.temperatureC, useF),
                      style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Light),
                      color = Color.White,
                    )
                    Text(
                      text = condition.labelKu,
                      style = MaterialTheme.typography.titleMedium,
                      color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val today = homeWeather.daily.firstOrNull()
                    val highLow = if (today != null) {
                      "بەرز ${WeatherFormatter.formatTemp(today.maxTempC, useF)} • نزم ${WeatherFormatter.formatTemp(today.minTempC, useF)}"
                    } else {
                      "هەستپێکردن ${WeatherFormatter.formatTemp(homeWeather.current.feelsLikeC, useF)}"
                    }
                    Text(
                      text = highLow,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color.White.copy(alpha = 0.88f),
                    )
                  }

                  Box(
                    modifier = Modifier
                      .size(92.dp)
                      .clip(CircleShape)
                      .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = condition.icon,
                      contentDescription = condition.labelKu,
                      tint = condition.accentTint,
                      modifier = Modifier.size(56.dp),
                    )
                  }
                } else {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                  ) {
                    CircularProgressIndicator(
                      color = Color.White,
                      strokeWidth = 3.dp,
                      modifier = Modifier.size(28.dp),
                    )
                    Text(
                      text = "هێنانی کەشوهەوای ڕاستەوخۆ...",
                      style = MaterialTheme.typography.titleMedium,
                      color = Color.White,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              // Bottom Hero Meta Strip
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = Color.White.copy(alpha = 0.18f),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Terrain,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "${homeCity.elevationMeters} مەتر بەرز",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White,
                    )
                  }
                }

                if (homeWeather != null) {
                  Text(
                    text = WeatherFormatter.formatTimeAgoKu(homeWeather.updatedAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Hero action pill button to open full city guide
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { onOpenCityDetail(homeCity.id, 1) }
                  .testTag("home_open_tourism_button"),
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.22f),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Rounded.Explore,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "ڕێبەری گەشتیاری و شوێنە دیارەکانی ${homeCity.nameKu}",
                      style = MaterialTheme.typography.labelLarge,
                      color = Color.White,
                    )
                  }
                  Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }

        // Offline/Error Notice Banner
        if (uiState.errorMessageKu != null) {
          item {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.errorContainer,
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onErrorContainer,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = uiState.errorMessageKu,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onDismissError) {
                  Text("باشە")
                }
              }
            }
          }
        }

        // Quick Favorite Cities Switcher Strip
        item {
          Column(modifier = Modifier.padding(top = 18.dp)) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "شارە دڵخوازەکانت",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "گۆڕینی خێرا",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              quickCities.forEach { city ->
                QuickCityPillCard(
                  city = city,
                  weather = uiState.weatherByCity[city.id],
                  selected = city.id == homeCity.id,
                  useFahrenheit = useF,
                  onClick = { onSelectHomeCity(city.id) },
                )
              }
            }
          }
        }

        // Hourly Temperature Curve
        if (homeWeather != null && homeWeather.hourly.isNotEmpty()) {
          item {
            HourlyTemperatureCard(
              hourly = homeWeather.hourly,
              useFahrenheit = useF,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
          }
        }

        // 7-Day Forecast Bars
        if (homeWeather != null && homeWeather.daily.isNotEmpty()) {
          item {
            DailyForecastCard(
              daily = homeWeather.daily,
              useFahrenheit = useF,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }

        // Current Atmospheric Metrics Grid
        if (homeWeather != null) {
          item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
              Text(
                text = "وردەکاریی کەشوهەوا",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(10.dp))
              WeatherMetricsGrid(
                current = homeWeather.current,
                useFahrenheit = useF,
                useMps = useMps,
              )
            }
          }
        }

        // Sun Arc Card
        val todayForecast = homeWeather?.daily?.firstOrNull()
        if (todayForecast != null) {
          item {
            SunArcCard(
              sunriseIso = todayForecast.sunriseIso,
              sunsetIso = todayForecast.sunsetIso,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }

        // Featured Tourism Highlights of the Current City
        item {
          Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "شوێنە گەشتیارییەکانی ${homeCity.nameKu}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              TextButton(onClick = { onOpenCityDetail(homeCity.id, 1) }) {
                Text("هەمووی")
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            homeCity.tourism.landmarks.take(2).forEachIndexed { idx, landmark ->
              LandmarkCard(
                landmark = landmark,
                initiallyExpanded = idx == 0,
              )
              Spacer(modifier = Modifier.height(10.dp))
            }
            Button(
              onClick = { onOpenCityDetail(homeCity.id, 2) },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("home_city_info_button"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Text("ناساندن و مێژووی تەواوی ${homeCity.nameKu}")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QuickCityPillCard(
  city: KurdistanCity,
  weather: CityWeather?,
  selected: Boolean,
  useFahrenheit: Boolean,
  onClick: () -> Unit,
) {
  val bg = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
  val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
  val subFg = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant

  Surface(
    modifier = Modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("quick_city_${city.id}"),
    shape = RoundedCornerShape(18.dp),
    color = bg,
    tonalElevation = if (selected) 3.dp else 1.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Column {
        Text(
          text = city.nameKu,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = fg,
        )
        Text(
          text = city.region.shortNameKu,
          style = MaterialTheme.typography.labelSmall,
          color = subFg,
        )
      }
      if (weather != null) {
        val cond = WeatherFormatter.conditionFor(weather.current.weatherCode, weather.current.isDay)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(
            imageVector = cond.icon,
            contentDescription = cond.labelKu,
            tint = if (selected) cond.accentTint else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = WeatherFormatter.formatTemp(weather.current.temperatureC, useFahrenheit),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = fg,
          )
        }
      }
    }
  }
}
