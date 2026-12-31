package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KurdistanCityCatalog
import com.example.data.WeatherRepository
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserPreferences
import com.example.data.local.WeatherCacheDatabase
import com.example.data.model.CityWeather
import com.example.data.model.KurdistanCity
import com.example.data.model.KurdistanRegion
import com.example.data.model.LandmarkCategory
import com.example.data.model.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CitySortMode(val labelKu: String) {
  DEFAULT("ئاسایی"),
  WARMEST("گەرمترین"),
  COLDEST("ساردترین"),
  ELEVATION("بەرزترین"),
}

data class KurdistanUiState(
  val weatherByCity: Map<String, CityWeather> = emptyMap(),
  val preferences: UserPreferences = UserPreferences(),
  val isRefreshingAll: Boolean = false,
  val loadingCityIds: Set<String> = emptySet(),
  val errorMessageKu: String? = null,
  val searchQuery: String = "",
  val selectedRegion: KurdistanRegion? = null,
  val sortMode: CitySortMode = CitySortMode.DEFAULT,
  val tourismSearchQuery: String = "",
  val selectedTourismRegion: KurdistanRegion? = null,
  val selectedLandmarkCategory: LandmarkCategory? = null,
  val compareCityAId: String = "erbil",
  val compareCityBId: String = "amed",
  val selectedMapCityId: String = "erbil",
)

private data class FilterState(
  val isRefreshingAll: Boolean = false,
  val loadingCityIds: Set<String> = emptySet(),
  val errorMessageKu: String? = null,
  val searchQuery: String = "",
  val selectedRegion: KurdistanRegion? = null,
  val sortMode: CitySortMode = CitySortMode.DEFAULT,
  val tourismSearchQuery: String = "",
  val selectedTourismRegion: KurdistanRegion? = null,
  val selectedLandmarkCategory: LandmarkCategory? = null,
  val compareCityAId: String = "erbil",
  val compareCityBId: String = "amed",
  val selectedMapCityId: String = "erbil",
)

class KurdistanWeatherViewModel(application: Application) : AndroidViewModel(application) {
  private val database = WeatherCacheDatabase.getInstance(application)
  private val weatherRepository = WeatherRepository(database.weatherCacheDao())
  private val preferencesRepository = PreferencesRepository(application)

  private val filterState = MutableStateFlow(FilterState())

  val uiState: StateFlow<KurdistanUiState> = combine(
    weatherRepository.cachedWeatherMap,
    preferencesRepository.preferences,
    filterState,
  ) { weatherMap, prefs, filter ->
    KurdistanUiState(
      weatherByCity = weatherMap,
      preferences = prefs,
      isRefreshingAll = filter.isRefreshingAll,
      loadingCityIds = filter.loadingCityIds,
      errorMessageKu = filter.errorMessageKu,
      searchQuery = filter.searchQuery,
      selectedRegion = filter.selectedRegion,
      sortMode = filter.sortMode,
      tourismSearchQuery = filter.tourismSearchQuery,
      selectedTourismRegion = filter.selectedTourismRegion,
      selectedLandmarkCategory = filter.selectedLandmarkCategory,
      compareCityAId = filter.compareCityAId,
      compareCityBId = filter.compareCityBId,
      selectedMapCityId = filter.selectedMapCityId,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = KurdistanUiState(),
  )

  init {
    refreshAll()
  }

  fun refreshAll() {
    if (filterState.value.isRefreshingAll) return
    viewModelScope.launch {
      filterState.update { it.copy(isRefreshingAll = true, errorMessageKu = null) }
      val homeId = uiState.value.preferences.homeCityId
      val batchResult = weatherRepository.refreshAllCitiesCurrentWeather()
      val detailResult = weatherRepository.refreshCityDetailWeather(homeId)
      val errorMsg = if (batchResult.isFailure && detailResult.isFailure) {
        "هێنانی کەشوهەوای نوێ سەرکەوتوو نەبوو. تکایە دڵنیابەرەوە لە پەیوەندی ئینتەرنێت."
      } else {
        null
      }
      filterState.update { it.copy(isRefreshingAll = false, errorMessageKu = errorMsg) }
    }
  }

  fun loadCityDetailWeather(cityId: String, force: Boolean = false) {
    val cached = uiState.value.weatherByCity[cityId]
    val hasFreshDetail = cached != null &&
      cached.daily.isNotEmpty() &&
      cached.hourly.isNotEmpty() &&
      (System.currentTimeMillis() - cached.updatedAtMillis) < 15 * 60 * 1000L
    if (!force && hasFreshDetail) return
    if (cityId in filterState.value.loadingCityIds) return

    viewModelScope.launch {
      filterState.update { it.copy(loadingCityIds = it.loadingCityIds + cityId, errorMessageKu = null) }
      val result = weatherRepository.refreshCityDetailWeather(cityId)
      filterState.update {
        it.copy(
          loadingCityIds = it.loadingCityIds - cityId,
          errorMessageKu = if (result.isFailure && cached == null) {
            "کەشوهەوای وردی ئەم شارە لە ئێستادا بەردەست نییە."
          } else {
            null
          },
        )
      }
    }
  }

  fun setHomeCity(cityId: String) {
    viewModelScope.launch {
      preferencesRepository.setHomeCity(cityId)
      loadCityDetailWeather(cityId)
    }
  }

  fun toggleFavorite(cityId: String) {
    viewModelScope.launch {
      preferencesRepository.toggleFavoriteCity(cityId)
    }
  }

  fun setUseFahrenheit(useFahrenheit: Boolean) {
    viewModelScope.launch { preferencesRepository.setUseFahrenheit(useFahrenheit) }
  }

  fun setUseMetersPerSecond(useMps: Boolean) {
    viewModelScope.launch { preferencesRepository.setUseMetersPerSecond(useMps) }
  }

  fun setThemePreference(theme: ThemePreference) {
    viewModelScope.launch { preferencesRepository.setThemePreference(theme) }
  }

  fun updateSearchQuery(query: String) {
    filterState.update { it.copy(searchQuery = query) }
  }

  fun selectRegion(region: KurdistanRegion?) {
    filterState.update { it.copy(selectedRegion = region) }
  }

  fun selectSortMode(mode: CitySortMode) {
    filterState.update { it.copy(sortMode = mode) }
  }

  fun updateTourismSearchQuery(query: String) {
    filterState.update { it.copy(tourismSearchQuery = query) }
  }

  fun selectTourismRegion(region: KurdistanRegion?) {
    filterState.update { it.copy(selectedTourismRegion = region) }
  }

  fun selectLandmarkCategory(category: LandmarkCategory?) {
    filterState.update { it.copy(selectedLandmarkCategory = category) }
  }

  fun selectCompareCityA(cityId: String) {
    filterState.update { it.copy(compareCityAId = cityId) }
  }

  fun selectCompareCityB(cityId: String) {
    filterState.update { it.copy(compareCityBId = cityId) }
  }

  fun selectMapCity(cityId: String) {
    filterState.update { it.copy(selectedMapCityId = cityId) }
  }

  fun dismissError() {
    filterState.update { it.copy(errorMessageKu = null) }
  }

  fun filteredCities(state: KurdistanUiState): List<KurdistanCity> {
    val q = state.searchQuery.trim().lowercase()
    val filtered = KurdistanCityCatalog.allCities.filter { city ->
      val matchesRegion = state.selectedRegion == null || city.region == state.selectedRegion
      val matchesQuery = q.isEmpty() ||
        city.nameKu.contains(q, ignoreCase = true) ||
        city.nameLatin.lowercase().contains(q) ||
        city.nicknameKu.contains(q, ignoreCase = true) ||
        city.tourism.landmarks.any { it.nameKu.contains(q, ignoreCase = true) }
      matchesRegion && matchesQuery
    }

    return when (state.sortMode) {
      CitySortMode.DEFAULT -> filtered.sortedWith(
        compareByDescending<KurdistanCity> { it.id in state.preferences.favoriteCityIds }
          .thenBy { it.region.ordinal }
      )
      CitySortMode.WARMEST -> filtered.sortedByDescending {
        state.weatherByCity[it.id]?.current?.temperatureC ?: Double.NEGATIVE_INFINITY
      }
      CitySortMode.COLDEST -> filtered.sortedBy {
        state.weatherByCity[it.id]?.current?.temperatureC ?: Double.POSITIVE_INFINITY
      }
      CitySortMode.ELEVATION -> filtered.sortedByDescending { it.elevationMeters }
    }
  }
}
