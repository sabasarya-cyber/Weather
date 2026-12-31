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
import androidx.compose.material.icons.rounded.Explore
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
import com.example.data.model.KurdistanRegion
import com.example.data.model.LandmarkCategory
import com.example.ui.components.LandmarkCard
import com.example.ui.components.RegionArtworkImage
import com.example.ui.components.categoryVisual
import com.example.viewmodel.KurdistanUiState

@Composable
fun TourismScreen(
  uiState: KurdistanUiState,
  onSearchChange: (String) -> Unit,
  onSelectRegion: (KurdistanRegion?) -> Unit,
  onSelectCategory: (LandmarkCategory?) -> Unit,
  onOpenCityTourism: (String, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val query = uiState.tourismSearchQuery.trim()
  val filteredLandmarks = KurdistanCityCatalog.allLandmarks.filter { item ->
    val matchRegion = uiState.selectedTourismRegion == null || item.city.region == uiState.selectedTourismRegion
    val matchCategory = uiState.selectedLandmarkCategory == null || item.landmark.category == uiState.selectedLandmarkCategory
    val matchQuery = query.isEmpty() ||
      item.landmark.nameKu.contains(query, ignoreCase = true) ||
      item.landmark.descriptionKu.contains(query, ignoreCase = true) ||
      item.city.nameKu.contains(query, ignoreCase = true) ||
      item.city.nameLatin.contains(query, ignoreCase = true)
    matchRegion && matchCategory && matchQuery
  }

  val featuredRegion = uiState.selectedTourismRegion ?: KurdistanRegion.ROJHELAT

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
      // Title
      item {
        Column {
          Text(
            text = "ڕێبەری گەشتیاری و شوێنە دیارەکان",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "گەڕان بە ناو ${KurdistanCityCatalog.allLandmarks.size} شوێنەوار، سروشت و ناوەندی فەرهەنگی لە سەرانسەری کوردستان",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Hero Featured Tourism Banner
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable {
              val featuredCity = KurdistanCityCatalog.citiesIn(featuredRegion).first()
              onOpenCityTourism(featuredCity.id, 1)
            },
        ) {
          RegionArtworkImage(
            resId = featuredRegion.bannerRes,
            contentDescription = featuredRegion.nameKu,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Black.copy(alpha = 0.12f), Color.Black.copy(alpha = 0.78f)),
                ),
              ),
          )
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.22f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Explore,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "پێشنیاری گەشتیاری • ${featuredRegion.nameKu}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
            }

            Column {
              Text(
                text = when (featuredRegion) {
                  KurdistanRegion.BASHUR -> "قەڵای هەولێر، تاڤگەکانی ئەحمەدئاوا و بادینان"
                  KurdistanRegion.ROJHELAT -> "هەورامان، تاقوەسان و ئەشکەوتی سەهۆڵان"
                  KurdistanRegion.BAKUR -> "دەریاچەی وان، شوورەکانی ئامەد و گۆبەکلیتەپێ"
                  KurdistanRegion.ROJAVA -> "باخچەکانی زەیتوونی عەفرین و دەشتی جزیرە"
                },
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "کلیک بکە بۆ بینینی ڕێبەری تەواو، خواردنی خۆماڵی و باشترین کاتی سەردان",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
              )
            }
          }
        }
      }

      // Search Field
      item {
        OutlinedTextField(
          value = uiState.tourismSearchQuery,
          onValueChange = onSearchChange,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("tourism_search_input"),
          placeholder = {
            Text(
              text = "گەڕان بە ناوی شوێن یان شار (بۆ نموونە: وان، هەورامان، قەڵا)...",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "گەڕان") },
          trailingIcon = {
            if (uiState.tourismSearchQuery.isNotEmpty()) {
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

      // Landmark Category Filter Chips
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = uiState.selectedLandmarkCategory == null,
            onClick = { onSelectCategory(null) },
            label = { Text("هەموو جۆرەکان") },
            modifier = Modifier.testTag("landmark_cat_all"),
          )
          LandmarkCategory.entries.forEach { category ->
            val visual = categoryVisual(category)
            FilterChip(
              selected = uiState.selectedLandmarkCategory == category,
              onClick = {
                onSelectCategory(if (uiState.selectedLandmarkCategory == category) null else category)
              },
              label = { Text(category.labelKu) },
              leadingIcon = {
                Icon(
                  imageVector = visual.icon,
                  contentDescription = null,
                  tint = visual.color,
                  modifier = Modifier.size(16.dp),
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = visual.color.copy(alpha = 0.16f),
              ),
              modifier = Modifier.testTag("landmark_cat_${category.id}"),
            )
          }
        }
      }

      // Region Filter Row + Count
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            FilterChip(
              selected = uiState.selectedTourismRegion == null,
              onClick = { onSelectRegion(null) },
              label = { Text("هەموو پارچەکان") },
            )
            KurdistanRegion.entries.forEach { region ->
              FilterChip(
                selected = uiState.selectedTourismRegion == region,
                onClick = {
                  onSelectRegion(if (uiState.selectedTourismRegion == region) null else region)
                },
                label = { Text(region.shortNameKu) },
                leadingIcon = {
                  Box(
                    modifier = Modifier
                      .size(7.dp)
                      .clip(CircleShape)
                      .background(region.accentColor),
                  )
                },
              )
            }
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "${filteredLandmarks.size} شوێن",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (filteredLandmarks.isEmpty()) {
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
                text = "هیچ شوێنێکی گەشتیاری نەدۆزرایەوە",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      } else {
        items(filteredLandmarks, key = { it.landmark.id }) { item ->
          LandmarkCard(
            landmark = item.landmark,
            hostCity = item.city,
            onOpenHostCity = { onOpenCityTourism(item.city.id, 1) },
          )
        }
      }
    }
  }
}
