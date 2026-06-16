# Response to Previous API Project Feedback

The previous feedback said the API project was too base-level because it called only one API and did not use repository pattern, Retrofit, or Moshi. This revised project addresses those concerns directly.

- Multiple APIs are used: geocoding, weather, air quality, and sunrise/sunset.
- Retrofit is used for HTTP services.
- Moshi is used for JSON-to-Kotlin model conversion.
- API configuration is centralized in ApiConfig.
- A repository coordinates API calls and combines the results.
- Domain scoring logic is separated from UI code.
- The app has a practical purpose: helping decide whether outdoor campus activity makes sense.
