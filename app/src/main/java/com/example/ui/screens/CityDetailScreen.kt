package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.KurdistanCityCatalog
import com.example.data.model.WeatherFormatter
import com.example.ui.components.DailyForecastCard
import com.example.ui.components.HourlyTemperatureCard
import com.example.ui.components.LandmarkCard
import com.example.ui.components.RegionArtworkImage
import com.example.ui.components.SunArcCard
import com.example.ui.components.WeatherMetricsGrid
import com.example.ui.theme.SunGold
import com.example.viewmodel.KurdistanUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CityDetailScreen(
  cityId: String,
  initialTab: Int,
  uiState: KurdistanUiState,
  onLoadCityDetail: (String) -> Unit,
  onSetHomeCity: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val city = KurdistanCityCatalog.findById(cityId)
  val weather = uiState.weatherByCity[city.id]
  val isLoadingDetail = city.id in uiState.loadingCityIds
  val isFavorite = city.id in uiState.preferences.favoriteCityIds
  val isHome = city.id == uiState.preferences.homeCityId
  val useF = uiState.preferences.useFahrenheit
  val useMps = uiState.preferences.useMetersPerSecond

  var activeTab by rememberSaveable(cityId, initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

  LaunchedEffect(cityId) {
    onLoadCityDetail(cityId)
  }

  val tabs = listOf("کەشوهەوا", "گەشتیاری", "ناساندن")

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp)
        .navigationBarsPadding(),
      contentPadding = PaddingValues(bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Full-bleed Regional Photo Hero
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(268.dp)
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)),
        ) {
          RegionArtworkImage(
            resId = city.region.bannerRes,
            contentDescription = city.nameKu,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(
                    Color.Black.copy(alpha = 0.44f),
                    Color.Black.copy(alpha = 0.20f),
                    Color.Black.copy(alpha = 0.80f),
                  ),
                ),
              ),
          )

          Column(
            modifier = Modifier
              .fillMaxSize()
              .statusBarsPadding()
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              // Back arrow (in RTL layout AutoMirrored.ArrowForward points right, matching natural back direction)
              IconButton(
                onClick = onBack,
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.30f))
                  .testTag("detail_back_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                  contentDescription = "گەڕانەوە",
                  tint = Color.White,
                )
              }

              IconButton(
                onClick = { onToggleFavorite(city.id) },
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.30f))
                  .testTag("detail_favorite_button"),
              ) {
                Icon(
                  imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                  contentDescription = if (isFavorite) "لابردن لە دڵخوازەکان" else "زیادکردن بۆ دڵخوازەکان",
                  tint = if (isFavorite) SunGold else Color.White,
                )
              }
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Bottom,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = city.region.accentColor.copy(alpha = 0.92f),
                ) {
                  Text(
                    text = city.region.nameKu,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = city.nameKu,
                  style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
                Text(
                  text = "${city.nameLatin} • ${city.nicknameKu}",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.90f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              if (weather != null) {
                val cond = WeatherFormatter.conditionFor(weather.current.weatherCode, weather.current.isDay)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Icon(
                    imageVector = cond.icon,
                    contentDescription = cond.labelKu,
                    tint = cond.accentTint,
                    modifier = Modifier.size(30.dp),
                  )
                  Text(
                    text = WeatherFormatter.formatTemp(weather.current.temperatureC, useF),
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                  )
                }
              }
            }
          }
        }
      }

      // Segmented 3-Tab Switcher
      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(4.dp),
          ) {
            tabs.forEachIndexed { idx, label ->
              val selected = activeTab == idx
              Surface(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { activeTab = idx }
                  .testTag("detail_tab_$idx"),
                shape = RoundedCornerShape(14.dp),
                color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
                tonalElevation = if (selected) 2.dp else 0.dp,
              ) {
                Box(
                  modifier = Modifier.padding(vertical = 12.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Set as Home City CTA
      item {
        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
          if (isHome) {
            OutlinedButton(
              onClick = {},
              enabled = false,
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("ئەمە شاری سەرەکیی تۆیە")
            }
          } else {
            Button(
              onClick = { onSetHomeCity(city.id) },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("set_home_city_button"),
              shape = RoundedCornerShape(16.dp),
            ) {
              Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("دیاریکردن وەک شاری سەرەکی")
            }
          }
        }
      }

      // Tab Content
      when (activeTab) {
        0 -> {
          // Full Live Weather Forecast
          if (weather != null && weather.hourly.isNotEmpty()) {
            item {
              HourlyTemperatureCard(
                hourly = weather.hourly,
                useFahrenheit = useF,
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          } else if (isLoadingDetail) {
            item {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 28.dp),
                contentAlignment = Alignment.Center,
              ) {
                CircularProgressIndicator()
              }
            }
          }

          if (weather != null && weather.daily.isNotEmpty()) {
            item {
              DailyForecastCard(
                daily = weather.daily,
                useFahrenheit = useF,
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }

          if (weather != null) {
            item {
              WeatherMetricsGrid(
                current = weather.current,
                useFahrenheit = useF,
                useMps = useMps,
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }

          val today = weather?.daily?.firstOrNull()
          if (today != null) {
            item {
              SunArcCard(
                sunriseIso = today.sunriseIso,
                sunsetIso = today.sunsetIso,
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }
        }

        1 -> {
          // Rich Tourism & Landmarks Guide
          item {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.CalendarMonth,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(26.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "باشترین کات بۆ گەشت و سەردان",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                  Text(
                    text = city.tourism.bestSeasonKu,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }

          item {
            Text(
              text = "شوێنە گەشتیاری و دیارەکان (${city.tourism.landmarks.size})",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 18.dp),
            )
          }

          city.tourism.landmarks.forEachIndexed { idx, landmark ->
            item(key = landmark.id) {
              LandmarkCard(
                landmark = landmark,
                initiallyExpanded = idx == 0,
                modifier = Modifier.padding(horizontal = 16.dp),
              )
            }
          }

          // Local Dishes
          item {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.Restaurant,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "خواردنە خۆماڵییە بەناوبانگەکان",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  city.tourism.localFoodsKu.forEach { food ->
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    ) {
                      Text(
                        text = food,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                      )
                    }
                  }
                }
              }
            }
          }

          // Crafts & Souvenirs
          item {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp),
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "دیاری و کاری دەستکرد",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  city.tourism.craftsAndSouvenirsKu.forEach { craft ->
                    Surface(
                      shape = RoundedCornerShape(50),
                      color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                    ) {
                      Text(
                        text = craft,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                      )
                    }
                  }
                }
              }
            }
          }

          // Travel Tips
          item {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Lightbulb,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "ئامۆژگاریی گەشتیاری",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = city.tourism.travelTipsKu,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }

        else -> {
          // City Info / History / Geography
          item {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              InfoStatPill(
                icon = Icons.Rounded.Terrain,
                label = "بەرزی",
                value = "${city.elevationMeters} مەتر",
                modifier = Modifier.weight(1f),
              )
              InfoStatPill(
                icon = Icons.Rounded.Groups,
                label = "دانیشتووان",
                value = city.populationApprox,
                modifier = Modifier.weight(1f),
              )
            }
          }

          item {
            InfoSectionCard(
              icon = Icons.Rounded.CloudQueue,
              title = "پوختە و ناساندن",
              body = city.summaryKu,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }

          item {
            InfoSectionCard(
              icon = Icons.Rounded.HistoryEdu,
              title = "مێژوو و کەلتوور",
              body = city.historyKu,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }

          item {
            InfoSectionCard(
              icon = Icons.Rounded.Thermostat,
              title = "کەشوهەوا و ئاووهەوای ساڵانە",
              body = city.climateKu,
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }

          item {
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
              Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.MyLocation,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "پۆوتانی جوگرافی (Coordinates)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Text(
                    text = WeatherFormatter.formatCoords(city.latitude, city.longitude),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun InfoStatPill(
  icon: ImageVector,
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun InfoSectionCard(
  icon: ImageVector,
  title: String,
  body: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
