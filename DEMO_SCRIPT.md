# Demo Script

1. Open the app on the emulator.
2. Show the title: Campus Conditions.
3. Explain that the app is not just calling one fact API. It combines four web services.
4. Press Refresh for Columbia.
5. Point out the recommendation card, weather label, air quality label, temperature, rain, AQI, wind, high/low, and PM2.5.
6. Scroll to the Architecture / API Evidence card and explain the repository pattern, Retrofit, Moshi, and centralized API configuration.
7. Change the city to Charleston and refresh.
8. Explain that the app first geocodes the city, then uses those coordinates to call weather, air quality, and sunrise APIs.
9. Show loading and error handling if the network is off.
