package com.cpw.webapigrad.data.repository

import com.cpw.webapigrad.data.api.NetworkModule
import com.cpw.webapigrad.data.model.CampusConditionReport
import com.cpw.webapigrad.domain.ConditionScorer
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class CampusConditionRepository(
    private val apis: NetworkModule = NetworkModule
) {
    suspend fun loadReport(cityQuery: String): Result<CampusConditionReport> = runCatching {
        val geo = apis.geocodingApi.searchCity(cityQuery)
        val place = geo.results?.firstOrNull()
            ?: error("No matching city found. Try Columbia, Charleston, Greenville, etc.")

        coroutineScope {
            val weatherDeferred = async { apis.weatherApi.getForecast(place.latitude, place.longitude) }
            val airDeferred = async { apis.airQualityApi.getAirQuality(place.latitude, place.longitude) }
            val sunDeferred = async { apis.sunApi.getSunInfo(place.latitude, place.longitude) }

            val weather = weatherDeferred.await()
            val air = airDeferred.await()
            val sun = sunDeferred.await()
            val daily = weather.daily

            CampusConditionReport(
                placeName = listOfNotNull(place.name, place.state, place.country).joinToString(", "),
                latitude = place.latitude,
                longitude = place.longitude,
                temperature = weather.current?.temperature,
                humidity = weather.current?.humidity,
                windSpeed = weather.current?.windSpeed,
                weatherLabel = ConditionScorer.weatherCodeLabel(weather.current?.weatherCode),
                todayHigh = daily?.high?.firstOrNull(),
                todayLow = daily?.low?.firstOrNull(),
                rainChance = daily?.rainChance?.firstOrNull(),
                aqi = air.current?.usAqi,
                airLabel = ConditionScorer.airLabel(air.current?.usAqi),
                pm25 = air.current?.pm25,
                sunrise = sun.results?.sunrise,
                sunset = sun.results?.sunset,
                recommendation = ConditionScorer.buildRecommendation(weather, air),
                confidenceNotes = ConditionScorer.notes(weather, air, sun)
            )
        }
    }
}
