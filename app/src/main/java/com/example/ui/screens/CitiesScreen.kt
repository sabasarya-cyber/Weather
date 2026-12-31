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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.model.KurdistanCity
import com.example.data.model.KurdistanRegion
import com.example.ui.components.CityListRowCard
import com.example.ui.components.RegionArtworkImage
import com.example.viewmodel.CitySortMode
import com.example.viewmodel.KurdistanUiState

@Composable
fun CitiesScreen(
  uiState: KurdistanUiState,
  cities: List<KurdistanCity>,
  onSearchChange: (String) -> Unit,
  onSelectRegion: (KurdistanRegion?) -> Unit,
  onSelectSortMode: (CitySortMode) -> Unit,
  onOpenCityDetail: (String, Int) -> Unit,
  onToggleFavorite: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header
      item {
        Column {
          Text(
            text = "شارەکانی کوردستانی گەورە",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "٢٨ شار لە چوار پارچەی کوردستان بە کەشوهەوای ڕاستەوخۆ و ڕێبەری گەشتیاری",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Search Field
      item {
        OutlinedTextField(
          value = uiState.searchQuery,
          onValueChange = onSearchChange,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cities_search_input"),
          placeholder = {
            Text(
              text = "گەڕان بە دوای شار یان شوێنی گەشتیاری...",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = "گەڕان")
          },
          trailingIcon = {
            if (uiState.searchQuery.isNotEmpty()) {
              IconButton(onClick = { onSearchChange("") }) {
                Icon(Icons.Rounded.Clear, contentDescription = "سڕینەوە")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(18.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
          ),
        )
      }

      // Region Filter Chips
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = uiState.selectedRegion == null,
            onClick = { onSelectRegion(null) },
            label = { Text("هەموو (${KurdistanCityCatalog.allCities.size})") },
            modifier = Modifier.testTag("region_chip_all"),
          )
          KurdistanRegion.entries.forEach { region ->
            val count = KurdistanCityCatalog.citiesIn(region).size
            FilterChip(
              selected = uiState.selectedRegion == region,
              onClick = {
                onSelectRegion(if (uiState.selectedRegion == region) null else region)
              },
              label = { Text("${region.shortNameKu} ($count)") },
              leadingIcon = {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(region.accentColor),
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = region.accentColor.copy(alpha = 0.16f),
              ),
              modifier = Modifier.testTag("region_chip_${region.id}"),
            )
          }
        }
      }

      // Regional Photography Banner (either active region or carousel of all 4)
      item {
        val activeRegion = uiState.selectedRegion
        if (activeRegion != null) {
          RegionHeroBannerCard(
            region = activeRegion,
            cityCount = KurdistanCityCatalog.citiesIn(activeRegion).size,
            onClick = null,
          )
        } else if (uiState.searchQuery.isBlank()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            KurdistanRegion.entries.forEach { region ->
              RegionHeroBannerCard(
                region = region,
                cityCount = KurdistanCityCatalog.citiesIn(region).size,
                onClick = { onSelectRegion(region) },
                modifier = Modifier.width(276.dp),
              )
            }
          }
        }
      }

      // Sort Row + Results Count
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CitySortMode.entries.forEach { mode ->
              FilterChip(
                selected = uiState.sortMode == mode,
                onClick = { onSelectSortMode(mode) },
                label = { Text(mode.labelKu, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.testTag("sort_chip_${mode.name.lowercase()}"),
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "${cities.size} شار",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // City List or Empty State
      if (cities.isEmpty()) {
        item {
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 24.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
          ) {
            Column(
              modifier = Modifier.padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Icon(
                imageVector = Icons.Rounded.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(44.dp),
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "هیچ شارێک نەدۆزرایەوە",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "وشەیەکی تر تاقی بکەرەوە یان فلتەری پارچەکان بسڕەوە.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(cities, key = { it.id }) { city ->
          CityListRowCard(
            city = city,
            weather = uiState.weatherByCity[city.id],
            isFavorite = city.id in uiState.preferences.favoriteCityIds,
            isHome = city.id == uiState.preferences.homeCityId,
            useFahrenheit = uiState.preferences.useFahrenheit,
            onClick = { onOpenCityDetail(city.id, 0) },
            onToggleFavorite = { onToggleFavorite(city.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun RegionHeroBannerCard(
  region: KurdistanRegion,
  cityCount: Int,
  onClick: (() -> Unit)?,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(148.dp)
      .clip(RoundedCornerShape(22.dp))
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
  ) {
    RegionArtworkImage(
      resId = region.bannerRes,
      contentDescription = region.nameKu,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(Color.Black.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.72f)),
          ),
        ),
    )
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = region.accentColor.copy(alpha = 0.90f),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.LocationCity,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(13.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "$cityCount شار",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }

      Column {
        Text(
          text = region.nameKu,
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
        )
        Text(
          text = region.descriptionKu,
          style = MaterialTheme.typography.bodySmall,
          color = Color.White.copy(alpha = 0.90f),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
