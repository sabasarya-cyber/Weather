package com.example.data

import com.example.data.model.KurdistanCity
import com.example.data.model.KurdistanRegion
import com.example.data.model.TourismLandmark

data class LandmarkWithCity(
  val landmark: TourismLandmark,
  val city: KurdistanCity,
)

object KurdistanCityCatalog {
  val allCities: List<KurdistanCity> =
    KurdistanCitiesBashur.list +
      KurdistanCitiesRojhelat.list +
      KurdistanCitiesBakurRojava.list

  private val citiesById: Map<String, KurdistanCity> = allCities.associateBy { it.id }

  val allLandmarks: List<LandmarkWithCity> = allCities.flatMap { city ->
    city.tourism.landmarks.map { landmark -> LandmarkWithCity(landmark, city) }
  }

  fun findById(id: String): KurdistanCity = citiesById[id] ?: allCities.first()

  fun citiesIn(region: KurdistanRegion): List<KurdistanCity> =
    allCities.filter { it.region == region }
}
