package com.cpw.webapigrad.data.api

import com.cpw.webapigrad.data.model.SunResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface SunApi {
    @GET("json")
    suspend fun getSunInfo(
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double,
        @Query("formatted") formatted: Int = 0
    ): SunResponse
}
