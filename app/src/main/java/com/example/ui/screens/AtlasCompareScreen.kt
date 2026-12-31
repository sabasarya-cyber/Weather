package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.KurdistanCityCatalog
import com.example.data.model.KurdistanCity
import com.example.data.model.KurdistanRegion
import com.example.data.model.WeatherFormatter
import com.example.ui.components.KurdistanInteractiveAtlasMap
import com.example.ui.components.RegionBadgePill
import com.example.ui.theme.CoolFrostAccent
import com.example.ui.theme.HighlandEmerald
import com.example.ui.theme.SunWarmHighlight
import com.example.viewmodel.KurdistanUiState

@Composable
fun AtlasCompareScreen(
  uiState: KurdistanUiState,
  onSelectMapCity: (String) -> Unit,
  onSelectCompareCityA: (String) -> Unit,
  onSelectCompareCityB: (String) -> Unit,
  onOpenCityDetail: (String, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val allCities = KurdistanCityCatalog.allCities
  val selectedMapCity = KurdistanCityCatalog.findById(uiState.selectedMapCityId)
  val selectedMapWeather = uiState.weatherByCity[selectedMapCity.id]
  val useF = uiState.preferences.useFahrenheit
  val useMps = uiState.preferences.useMetersPerSecond

  val citiesWithWeather = allCities.mapNotNull { city ->
    uiState.weatherByCity[city.id]?.let { city to it }
  }
  val warmest = citiesWithWeather.maxByOrNull { it.second.current.temperatureC }
  val coldest = citiesWithWeather.minByOrNull { it.second.current.temperatureC }
  val windiest = citiesWithWeather.maxByOrNull { it.second.current.windSpeedKmh }
  val highest = allCities.maxByOrNull { it.elevationMeters }

  val compareA = KurdistanCityCatalog.findById(uiState.compareCityAId)
  val compareB = KurdistanCityCatalog.findById(uiState.compareCityBId)
  val weatherA = uiState.weatherByCity[compareA.id]
  val weatherB = uiState.weatherByCity[compareB.id]

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp)
        .statusBarsPadding(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Column {
          Text(
            text = "ئەتڵەس و بەراوردی کەشوهەوا",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "کلیک لە هەر شارێک بکە لەسەر نەخشەکە بۆ بینینی دۆخی کەشوهەوا و زانیارییەکەی",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Interactive Kurdistan Canvas Map
      item {
        KurdistanInteractiveAtlasMap(
          cities = allCities,
          weatherByCity = uiState.weatherByCity,
          selectedCityId = uiState.selectedMapCityId,
          useFahrenheit = useF,
          onSelectCity = onSelectMapCity,
        )
      }

      // Legend Row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          KurdistanRegion.entries.forEach { region ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(region.accentColor),
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = region.shortNameKu,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Selected City Preview Card
      item {
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpenCityDetail(selectedMapCity.id, 0) }
            .testTag("map_selected_city_card"),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          tonalElevation = 2.dp,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = selectedMapCity.nameKu,
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                RegionBadgePill(region = selectedMapCity.region)
              }
              Spacer(modifier = Modifier.height(3.dp))
              Text(
                text = "${selectedMapCity.nicknameKu} • ${selectedMapCity.elevationMeters} م",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "${selectedMapCity.tourism.landmarks.size} شوێنی گەشتیاری • دانیشتووان: ${selectedMapCity.populationApprox}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            if (selectedMapWeather != null) {
              val cond = WeatherFormatter.conditionFor(
                selectedMapWeather.current.weatherCode,
                selectedMapWeather.current.isDay,
              )
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                  imageVector = cond.icon,
                  contentDescription = cond.labelKu,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
                Text(
                  text = WeatherFormatter.formatTemp(selectedMapWeather.current.temperatureC, useF),
                  style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
              imageVector = Icons.Rounded.ChevronLeft,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Live Climate Extremes Strip
      if (warmest != null && coldest != null && windiest != null && highest != null) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "ڕیکۆردەکانی ئەم ساتە",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ExtremeTile(
                icon = Icons.Rounded.WbSunny,
                tint = SunWarmHighlight,
                label = "گەرمترین شار",
                cityName = warmest.first.nameKu,
                value = WeatherFormatter.formatTemp(warmest.second.current.temperatureC, useF),
                onClick = { onOpenCityDetail(warmest.first.id, 0) },
                modifier = Modifier.weight(1f),
              )
              ExtremeTile(
                icon = Icons.Rounded.AcUnit,
                tint = CoolFrostAccent,
                label = "ساردترین شار",
                cityName = coldest.first.nameKu,
                value = WeatherFormatter.formatTemp(coldest.second.current.temperatureC, useF),
                onClick = { onOpenCityDetail(coldest.first.id, 0) },
                modifier = Modifier.weight(1f),
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              ExtremeTile(
                icon = Icons.Rounded.Air,
                tint = MaterialTheme.colorScheme.primary,
                label = "بەهێزترین با",
                cityName = windiest.first.nameKu,
                value = WeatherFormatter.formatWind(windiest.second.current.windSpeedKmh, useMps),
                onClick = { onOpenCityDetail(windiest.first.id, 0) },
                modifier = Modifier.weight(1f),
              )
              ExtremeTile(
                icon = Icons.Rounded.Terrain,
                tint = HighlandEmerald,
                label = "بەرزترین شار",
                cityName = highest.nameKu,
                value = "${highest.elevationMeters} م",
                onClick = { onOpenCityDetail(highest.id, 0) },
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Regional Average Temperatures
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "تێکڕای گەرمیی پارچەکانی کوردستان",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          val regions = KurdistanRegion.entries
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            regions.take(2).forEach { region ->
              RegionAvgCard(region, uiState, useF, modifier = Modifier.weight(1f))
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            regions.drop(2).forEach { region ->
              RegionAvgCard(region, uiState, useF, modifier = Modifier.weight(1f))
            }
          }
        }
      }

      // City-to-City Side-by-Side Comparison Card
      item {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          tonalElevation = 1.dp,
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Text(
              text = "بەراوردکردنی دوو شار",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              CityDropdownPicker(
                selectedCity = compareA,
                allCities = allCities,
                onSelect = onSelectCompareCityA,
                modifier = Modifier.weight(1f),
              )
              CityDropdownPicker(
                selectedCity = compareB,
                allCities = allCities,
                onSelect = onSelectCompareCityB,
                modifier = Modifier.weight(1f),
              )
            }

            Spacer(modifier = Modifier.height(14.dp))
            ComparisonMetricRow(
              label = "پلەی گەرمی",
              valueA = weatherA?.let { WeatherFormatter.formatTempWithUnit(it.current.temperatureC, useF) } ?: "--",
              valueB = weatherB?.let { WeatherFormatter.formatTempWithUnit(it.current.temperatureC, useF) } ?: "--",
            )
            ComparisonMetricRow(
              label = "هەستپێکردن",
              valueA = weatherA?.let { WeatherFormatter.formatTempWithUnit(it.current.feelsLikeC, useF) } ?: "--",
              valueB = weatherB?.let { WeatherFormatter.formatTempWithUnit(it.current.feelsLikeC, useF) } ?: "--",
            )
            ComparisonMetricRow(
              label = "شێی هەوا",
              valueA = weatherA?.let { "${it.current.humidityPercent}%" } ?: "--",
              valueB = weatherB?.let { "${it.current.humidityPercent}%" } ?: "--",
            )
            ComparisonMetricRow(
              label = "خێرایی با",
              valueA = weatherA?.let { WeatherFormatter.formatWind(it.current.windSpeedKmh, useMps) } ?: "--",
              valueB = weatherB?.let { WeatherFormatter.formatWind(it.current.windSpeedKmh, useMps) } ?: "--",
            )
            ComparisonMetricRow(
              label = "بەرزی لە دەریا",
              valueA = "${compareA.elevationMeters} م",
              valueB = "${compareB.elevationMeters} م",
            )
            ComparisonMetricRow(
              label = "دانیشتووان",
              valueA = compareA.populationApprox,
              valueB = compareB.populationApprox,
            )
            ComparisonMetricRow(
              label = "شوێنی گەشتیاری",
              valueA = "${compareA.tourism.landmarks.size} شوێن",
              valueB = "${compareB.tourism.landmarks.size} شوێن",
              isLast = true,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExtremeTile(
  icon: ImageVector,
  tint: Color,
  label: String,
  cityName: String,
  value: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = tint,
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
        text = cityName,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
private fun RegionAvgCard(
  region: KurdistanRegion,
  uiState: KurdistanUiState,
  useFahrenheit: Boolean,
  modifier: Modifier = Modifier,
) {
  val regionCities = KurdistanCityCatalog.citiesIn(region)
  val temps = regionCities.mapNotNull { uiState.weatherByCity[it.id]?.current?.temperatureC }
  val avgTemp = if (temps.isNotEmpty()) temps.average() else null
  val landmarksCount = regionCities.sumOf { it.tourism.landmarks.size }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    color = region.accentColor.copy(alpha = 0.12f),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = region.shortNameKu,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = region.accentColor,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = avgTemp?.let { WeatherFormatter.formatTempWithUnit(it, useFahrenheit) } ?: "--",
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "${regionCities.size} شار • $landmarksCount شوێن",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun CityDropdownPicker(
  selectedCity: KurdistanCity,
  allCities: List<KurdistanCity>,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable { expanded = true },
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = selectedCity.nameKu,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Icon(
          imageVector = Icons.Rounded.ArrowDropDown,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    DropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
    ) {
      allCities.forEach { city ->
        DropdownMenuItem(
          text = { Text("${city.nameKu} (${city.region.shortNameKu})") },
          onClick = {
            onSelect(city.id)
            expanded = false
          },
        )
      }
    }
  }
}

@Composable
private fun ComparisonMetricRow(
  label: String,
  valueA: String,
  valueB: String,
  isLast: Boolean = false,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = valueA,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.primary,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f),
    )
    Text(
      text = valueB,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.secondary,
      textAlign = TextAlign.Center,
      modifier = Modifier.weight(1f),
    )
  }
  if (!isLast) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
  }
}
