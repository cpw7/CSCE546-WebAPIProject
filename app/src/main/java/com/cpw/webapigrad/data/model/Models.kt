package com.cpw.webapigrad.data.model

import com.squareup.moshi.Json

data class GeocodingResponse(val results: List<GeoResult>? = emptyList())

data class GeoResult(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    @Json(name = "admin1") val state: String? = null,
    val country: String? = null
)

data class WeatherResponse(
    val current: CurrentWeather? = null,
    val daily: DailyWeather? = null
)

data class CurrentWeather(
    @Json(name = "temperature_2m") val temperature: Double? = null,
    @Json(name = "relative_humidity_2m") val humidity: Int? = null,
    @Json(name = "wind_speed_10m") val windSpeed: Double? = null,
    @Json(name = "weather_code") val weatherCode: Int? = null
)

data class DailyWeather(
    val time: List<String>? = emptyList(),
    @Json(name = "temperature_2m_max") val high: List<Double>? = emptyList(),
    @Json(name = "temperature_2m_min") val low: List<Double>? = emptyList(),
    @Json(name = "precipitation_probability_max") val rainChance: List<Int>? = emptyList()
)

data class AirQualityResponse(val current: CurrentAirQuality? = null)

data class CurrentAirQuality(
    @Json(name = "us_aqi") val usAqi: Int? = null,
    val pm10: Double? = null,
    @Json(name = "pm2_5") val pm25: Double? = null
)

data class SunResponse(
    val results: SunResults? = null,
    val status: String? = null
)

data class SunResults(
    val sunrise: String? = null,
    val sunset: String? = null,
    @Json(name = "day_length") val dayLength: Int? = null
)

data class CampusConditionReport(
    val placeName: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double?,
    val humidity: Int?,
    val windSpeed: Double?,
    val weatherLabel: String,
    val todayHigh: Double?,
    val todayLow: Double?,
    val rainChance: Int?,
    val aqi: Int?,
    val airLabel: String,
    val pm25: Double?,
    val sunrise: String?,
    val sunset: String?,
    val recommendation: String,
    val confidenceNotes: List<String>
)
