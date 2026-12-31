package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kurdistanPrefsStore: DataStore<Preferences> by preferencesDataStore(
  name = "kurdistan_weather_prefs",
)

data class UserPreferences(
  val homeCityId: String = "erbil",
  val favoriteCityIds: Set<String> = setOf("erbil", "sulaymaniyah", "sanandaj", "amed", "qamishlo"),
  val useFahrenheit: Boolean = false,
  val useMetersPerSecond: Boolean = false,
  val themePreference: ThemePreference = ThemePreference.SYSTEM,
)

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val HOME_CITY_ID = stringPreferencesKey("home_city_id")
    val FAVORITE_CITY_IDS = stringSetPreferencesKey("favorite_city_ids")
    val USE_FAHRENHEIT = booleanPreferencesKey("use_fahrenheit")
    val USE_MPS = booleanPreferencesKey("use_mps")
    val THEME_PREF = stringPreferencesKey("theme_preference")
  }

  val preferences: Flow<UserPreferences> = context.kurdistanPrefsStore.data.map { prefs ->
    val themeId = prefs[Keys.THEME_PREF] ?: ThemePreference.SYSTEM.id
    val theme = ThemePreference.entries.find { it.id == themeId } ?: ThemePreference.SYSTEM
    UserPreferences(
      homeCityId = prefs[Keys.HOME_CITY_ID] ?: "erbil",
      favoriteCityIds = prefs[Keys.FAVORITE_CITY_IDS]
        ?: setOf("erbil", "sulaymaniyah", "sanandaj", "amed", "qamishlo"),
      useFahrenheit = prefs[Keys.USE_FAHRENHEIT] ?: false,
      useMetersPerSecond = prefs[Keys.USE_MPS] ?: false,
      themePreference = theme,
    )
  }

  suspend fun setHomeCity(cityId: String) {
    context.kurdistanPrefsStore.edit { prefs ->
      prefs[Keys.HOME_CITY_ID] = cityId
    }
  }

  suspend fun toggleFavoriteCity(cityId: String) {
    context.kurdistanPrefsStore.edit { prefs ->
      val current = prefs[Keys.FAVORITE_CITY_IDS]
        ?: setOf("erbil", "sulaymaniyah", "sanandaj", "amed", "qamishlo")
      prefs[Keys.FAVORITE_CITY_IDS] = if (cityId in current) {
        current - cityId
      } else {
        current + cityId
      }
    }
  }

  suspend fun setUseFahrenheit(useFahrenheit: Boolean) {
    context.kurdistanPrefsStore.edit { prefs ->
      prefs[Keys.USE_FAHRENHEIT] = useFahrenheit
    }
  }

  suspend fun setUseMetersPerSecond(useMps: Boolean) {
    context.kurdistanPrefsStore.edit { prefs ->
      prefs[Keys.USE_MPS] = useMps
    }
  }

  suspend fun setThemePreference(theme: ThemePreference) {
    context.kurdistanPrefsStore.edit { prefs ->
      prefs[Keys.THEME_PREF] = theme.id
    }
  }
}
