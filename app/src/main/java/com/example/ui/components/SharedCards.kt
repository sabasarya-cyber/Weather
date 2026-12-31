package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.model.CityWeather
import com.example.data.model.KurdistanCity
import com.example.data.model.KurdistanRegion
import com.example.data.model.LandmarkCategory
import com.example.data.model.ThemePreference
import com.example.data.model.TourismLandmark
import com.example.data.model.WeatherFormatter
import com.example.ui.theme.HighlandEmerald
import com.example.ui.theme.RegionBakurColor
import com.example.ui.theme.RegionBashurColor
import com.example.ui.theme.RegionRojavaColor
import com.example.ui.theme.SunGold

data class LandmarkCategoryVisual(
  val icon: ImageVector,
  val color: Color,
)

fun categoryVisual(category: LandmarkCategory): LandmarkCategoryVisual {
  return when (category) {
    LandmarkCategory.HISTORICAL -> LandmarkCategoryVisual(Icons.Rounded.AccountBalance, RegionRojavaColor)
    LandmarkCategory.NATURAL -> LandmarkCategoryVisual(Icons.Rounded.Forest, HighlandEmerald)
    LandmarkCategory.CULTURAL -> LandmarkCategoryVisual(Icons.Rounded.Palette, RegionBakurColor)
    LandmarkCategory.RELIGIOUS -> LandmarkCategoryVisual(Icons.Rounded.Mosque, Color(0xFF6B539C))
    LandmarkCategory.BAZAAR -> LandmarkCategoryVisual(Icons.Rounded.Storefront, RegionBashurColor)
  }
}

@Composable
fun RegionBadgePill(
  region: KurdistanRegion,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = region.accentColor.copy(alpha = 0.14f),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(region.accentColor),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = region.shortNameKu,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = region.accentColor,
      )
    }
  }
}

@Composable
fun CityListRowCard(
  city: KurdistanCity,
  weather: CityWeather?,
  isFavorite: Boolean,
  isHome: Boolean,
  useFahrenheit: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
      .testTag("city_card_${city.id}"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Region vertical bar accent
      Box(
        modifier = Modifier
          .width(4.dp)
          .height(48.dp)
          .clip(RoundedCornerShape(50))
          .background(city.region.accentColor),
      )
      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = city.nameKu,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          RegionBadgePill(region = city.region)
          if (isHome) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = "سەرەکی",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = "${city.nameLatin} • ${city.elevationMeters} مەتر • ${city.tourism.landmarks.size} شوێنی گەشتیاری",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (weather != null) {
          val cond = WeatherFormatter.conditionFor(weather.current.weatherCode, weather.current.isDay)
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = cond.labelKu,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      // Live temperature column
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (weather != null) {
          val cond = WeatherFormatter.conditionFor(weather.current.weatherCode, weather.current.isDay)
          Icon(
            imageVector = cond.icon,
            contentDescription = cond.labelKu,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
          Text(
            text = WeatherFormatter.formatTemp(weather.current.temperatureC, useFahrenheit),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        } else {
          Text(
            text = "--°",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Guaranteed 48dp touch target favorite icon button
      IconButton(
        onClick = onToggleFavorite,
        modifier = Modifier.testTag("fav_city_${city.id}"),
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
          contentDescription = if (isFavorite) "لابردن لە دڵخوازەکان" else "زیادکردن بۆ دڵخوازەکان",
          tint = if (isFavorite) SunGold else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
fun LandmarkCard(
  landmark: TourismLandmark,
  hostCity: KurdistanCity? = null,
  initiallyExpanded: Boolean = false,
  onOpenHostCity: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(initiallyExpanded) }
  val visual = categoryVisual(landmark.category)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable { expanded = !expanded }
      .testTag("landmark_card_${landmark.id}"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainer,
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(visual.color.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = visual.icon,
            contentDescription = landmark.category.labelKu,
            tint = visual.color,
            modifier = Modifier.size(24.dp),
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = landmark.nameKu,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(50),
              color = visual.color.copy(alpha = 0.12f),
            ) {
              Text(
                text = landmark.category.labelKu,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = visual.color,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
            if (hostCity != null) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.LocationOn,
                  contentDescription = null,
                  tint = hostCity.region.accentColor,
                  modifier = Modifier.size(13.dp),
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                  text = "${hostCity.nameKu} (${hostCity.region.shortNameKu})",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (expanded) "کەمکردنەوە" else "وردەکاری زیاتر",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = landmark.descriptionKu,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(spring()) + expandVertically(spring()),
        exit = fadeOut(spring()) + shrinkVertically(spring()),
      ) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
          Spacer(modifier = Modifier.height(10.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.CalendarMonth,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "باشترین کات: ${landmark.bestTimeKu}",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          Spacer(modifier = Modifier.height(6.dp))

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = landmark.visitorTipKu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          if (onOpenHostCity != null && hostCity != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenHostCity),
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "کردنەوەی کەشوهەوا و گەشتیاریی ${hostCity.nameKu}",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Icon(
                  imageVector = Icons.Rounded.ChevronLeft,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(
  preferences: UserPreferences,
  onToggleFahrenheit: (Boolean) -> Unit,
  onToggleMps: (Boolean) -> Unit,
  onSelectTheme: (ThemePreference) -> Unit,
  onRefreshAll: () -> Unit,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = "ڕێکخستنەکان",
        style = MaterialTheme.typography.headlineSmall,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "یەکەی پلەی گەرمی",
              style = MaterialTheme.typography.titleSmall,
            )
            Text(
              text = if (preferences.useFahrenheit) "فەهرەنهایت (°F)" else "سێلسیۆس (°C)",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = preferences.useFahrenheit,
            onCheckedChange = onToggleFahrenheit,
            modifier = Modifier.testTag("switch_temp_unit"),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "یەکەی خێرایی با",
              style = MaterialTheme.typography.titleSmall,
            )
            Text(
              text = if (preferences.useMetersPerSecond) "مەتر/چرکە (م/چ)" else "کم/کاتژمێر",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Switch(
            checked = preferences.useMetersPerSecond,
            onCheckedChange = onToggleMps,
            modifier = Modifier.testTag("switch_wind_unit"),
          )
        }

        HorizontalDivider()

        Text(
          text = "ڕووکار و شێواز",
          style = MaterialTheme.typography.titleSmall,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ThemePreference.entries.forEach { option ->
            FilterChip(
              selected = preferences.themePreference == option,
              onClick = { onSelectTheme(option) },
              label = { Text(option.labelKu) },
            )
          }
        }

        HorizontalDivider()

        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable {
              onRefreshAll()
              onDismiss()
            },
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
          shape = RoundedCornerShape(12.dp),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "نوێکردنەوەی هەموو کەشوهەواکان",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Terrain,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "داتای کەشوهەوای ڕاستەوخۆ لە Open-Meteo وەردەگیرێت.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("داخستن")
      }
    },
  )
}
