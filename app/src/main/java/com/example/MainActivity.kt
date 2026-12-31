package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ThemePreference
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.AtlasCompareScreen
import com.example.ui.screens.CitiesScreen
import com.example.ui.screens.CityDetailScreen
import com.example.ui.screens.HomeWeatherScreen
import com.example.ui.screens.TourismScreen
import com.example.ui.theme.KurdistanWeatherTheme
import com.example.viewmodel.KurdistanWeatherViewModel

private enum class AppTab(
  val index: Int,
  val labelKu: String,
  val iconSelected: ImageVector,
  val iconUnselected: ImageVector,
  val testTag: String,
) {
  WEATHER(0, "کەشوهەوا", Icons.Rounded.WbSunny, Icons.Outlined.WbSunny, "nav_weather"),
  CITIES(1, "شارەکان", Icons.Rounded.LocationCity, Icons.Outlined.LocationCity, "nav_cities"),
  TOURISM(2, "گەشتیاری", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_tourism"),
  ATLAS(3, "ئەتڵەس", Icons.Rounded.Map, Icons.Outlined.Map, "nav_atlas"),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: KurdistanWeatherViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      val darkTheme = when (uiState.preferences.themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
      }

      KurdistanWeatherTheme(darkTheme = darkTheme) {
        KurdistanWeatherApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
private fun KurdistanWeatherApp(viewModel: KurdistanWeatherViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var currentTabIndex by rememberSaveable { mutableIntStateOf(0) }
  var detailCityId by rememberSaveable { mutableStateOf<String?>(null) }
  var detailInitialTab by rememberSaveable { mutableIntStateOf(0) }
  var showSettings by remember { mutableStateOf(false) }

  val openCityDetail: (String, Int) -> Unit = { cityId, tabIdx ->
    detailInitialTab = tabIdx
    detailCityId = cityId
  }

  val activeDetailId = detailCityId
  if (activeDetailId != null) {
    CityDetailScreen(
      cityId = activeDetailId,
      initialTab = detailInitialTab,
      uiState = uiState,
      onLoadCityDetail = viewModel::loadCityDetailWeather,
      onSetHomeCity = viewModel::setHomeCity,
      onToggleFavorite = viewModel::toggleFavorite,
      onBack = { detailCityId = null },
    )
    return
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    if (useRail) {
      Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding),
        ) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            AppTab.entries.forEach { tab ->
              val selected = currentTabIndex == tab.index
              NavigationRailItem(
                selected = selected,
                onClick = { currentTabIndex = tab.index },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                    contentDescription = tab.labelKu,
                  )
                },
                label = { Text(tab.labelKu) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
          Box(modifier = Modifier.weight(1f)) {
            TabContentHost(
              currentTabIndex = currentTabIndex,
              uiState = uiState,
              viewModel = viewModel,
              onOpenCityDetail = openCityDetail,
              onOpenSettings = { showSettings = true },
            )
          }
        }
      }
    } else {
      Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
          NavigationBar {
            AppTab.entries.forEach { tab ->
              val selected = currentTabIndex == tab.index
              NavigationBarItem(
                selected = selected,
                onClick = { currentTabIndex = tab.index },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                    contentDescription = tab.labelKu,
                  )
                },
                label = { Text(tab.labelKu) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding),
        ) {
          TabContentHost(
            currentTabIndex = currentTabIndex,
            uiState = uiState,
            viewModel = viewModel,
            onOpenCityDetail = openCityDetail,
            onOpenSettings = { showSettings = true },
          )
        }
      }
    }
  }

  if (showSettings) {
    SettingsDialog(
      preferences = uiState.preferences,
      onToggleFahrenheit = viewModel::setUseFahrenheit,
      onToggleMps = viewModel::setUseMetersPerSecond,
      onSelectTheme = viewModel::setThemePreference,
      onRefreshAll = viewModel::refreshAll,
      onDismiss = { showSettings = false },
    )
  }
}

@Composable
private fun TabContentHost(
  currentTabIndex: Int,
  uiState: com.example.viewmodel.KurdistanUiState,
  viewModel: KurdistanWeatherViewModel,
  onOpenCityDetail: (String, Int) -> Unit,
  onOpenSettings: () -> Unit,
) {
  Crossfade(targetState = currentTabIndex, label = "tab_crossfade") { tab ->
    when (tab) {
      AppTab.WEATHER.index -> HomeWeatherScreen(
        uiState = uiState,
        onSelectHomeCity = viewModel::setHomeCity,
        onOpenCityDetail = onOpenCityDetail,
        onRefresh = viewModel::refreshAll,
        onOpenSettings = onOpenSettings,
        onDismissError = viewModel::dismissError,
      )

      AppTab.CITIES.index -> CitiesScreen(
        uiState = uiState,
        cities = viewModel.filteredCities(uiState),
        onSearchChange = viewModel::updateSearchQuery,
        onSelectRegion = viewModel::selectRegion,
        onSelectSortMode = viewModel::selectSortMode,
        onOpenCityDetail = onOpenCityDetail,
        onToggleFavorite = viewModel::toggleFavorite,
      )

      AppTab.TOURISM.index -> TourismScreen(
        uiState = uiState,
        onSearchChange = viewModel::updateTourismSearchQuery,
        onSelectRegion = viewModel::selectTourismRegion,
        onSelectCategory = viewModel::selectLandmarkCategory,
        onOpenCityTourism = onOpenCityDetail,
      )

      else -> AtlasCompareScreen(
        uiState = uiState,
        onSelectMapCity = viewModel::selectMapCity,
        onSelectCompareCityA = viewModel::selectCompareCityA,
        onSelectCompareCityB = viewModel::selectCompareCityB,
        onOpenCityDetail = onOpenCityDetail,
      )
    }
  }
}
