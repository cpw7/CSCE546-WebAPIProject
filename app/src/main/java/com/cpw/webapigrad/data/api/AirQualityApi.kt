package com.cpw.webapigrad.data.api

import com.cpw.webapigrad.data.model.AirQualityResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface AirQualityApi {
    @GET("v1/air-quality")
    suspend fun getAirQuality(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "us_aqi,pm10,pm2_5",
        @Query("timezone") timezone: String = "auto"
    ): AirQualityResponse
}
