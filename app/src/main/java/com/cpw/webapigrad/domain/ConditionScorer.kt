package com.cpw.webapigrad.domain

import com.cpw.webapigrad.data.model.*

object ConditionScorer {
    fun weatherCodeLabel(code: Int?): String = when (code) {
        0 -> "Clear"
        1, 2 -> "Mostly clear"
        3 -> "Cloudy"
        45, 48 -> "Foggy"
        51, 53, 55, 61, 63, 65 -> "Rain likely"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm risk"
        else -> "Conditions unavailable"
    }

    fun airLabel(aqi: Int?): String = when (aqi) {
        null -> "Air data unavailable"
        in 0..50 -> "Good"
        in 51..100 -> "Moderate"
        in 101..150 -> "Unhealthy for sensitive groups"
        in 151..200 -> "Unhealthy"
        else -> "Very unhealthy"
    }

    fun buildRecommendation(weather: WeatherResponse, air: AirQualityResponse): String {
        val temp = weather.current?.temperature
        val rain = weather.daily?.rainChance?.firstOrNull()
        val aqi = air.current?.usAqi
        return when {
            temp == null -> "Not enough live data yet. Try refreshing."
            (rain ?: 0) >= 60 -> "Indoor study is safer today. Rain chances are high."
            (aqi ?: 0) > 100 -> "Limit outdoor time. Air quality is not ideal."
            temp < 45 -> "Good for a short walk, but cold for long outdoor study."
            temp > 90 -> "Use shade or stay inside. Heat may be uncomfortable."
            else -> "Good conditions for walking across campus or studying outside."
        }
    }

    fun notes(weather: WeatherResponse, air: AirQualityResponse, sun: SunResponse): List<String> {
        val notes = mutableListOf<String>()
        if (weather.current == null) notes.add("Weather API returned no current object.")
        if (air.current == null) notes.add("Air quality API returned no current object.")
        if (sun.status != null && sun.status != "OK") notes.add("Sun API status: ${sun.status}")
        if (notes.isEmpty()) notes.add("All API layers returned usable live data.")
        return notes
    }
}
