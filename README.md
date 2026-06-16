# Campus Conditions – CSCE 546 Web API Project

Student: Christopher Wright

## Project Summary
Campus Conditions is a Kotlin Android app that calls multiple live web APIs and combines the responses into one useful recommendation. Instead of being a simple one-button fact generator, the app works like a lightweight outdoor campus planner. A user enters a city/campus area, and the app determines whether it is a good idea to walk across campus or study outside.

## APIs Used
This project intentionally goes beyond one API call.

1. Open-Meteo Geocoding API – converts a city name into latitude/longitude.
2. Open-Meteo Forecast API – retrieves current weather and daily forecast data.
3. Open-Meteo Air Quality API – retrieves AQI, PM10, and PM2.5 values.
4. Sunrise-Sunset API – retrieves daylight information.

## Architecture
The code is organized to address the instructor feedback about base-level API projects.

- `data/api` contains Retrofit service interfaces and centralized API configuration.
- `data/model` contains Moshi-compatible Kotlin data models.
- `data/repository` contains `CampusConditionRepository`, which coordinates multiple API calls.
- `domain` contains `ConditionScorer`, which converts raw API data into user-facing recommendations.
- `MainActivity.kt` contains the Compose UI and ViewModel state handling.

The UI does not manually parse JSON strings. Retrofit handles HTTP calls, and Moshi handles JSON conversion into Kotlin objects.

## Why This Is More Than Base-Level
A base-level project might call one API and display one field. This app combines four API responses, handles loading/error states, centralizes URLs, uses repository architecture, separates scoring logic from the UI, and presents the data as a practical campus decision tool.

## Demo Suggestions
For the demo, show:

1. App launch and default Columbia lookup.
2. Refreshing live API data.
3. Changing the query to Charleston or Greenville.
4. The recommendation changing based on weather/air/daylight.
5. The architecture evidence card listing the APIs and centralized design.
6. Logcat/network proof if desired.
