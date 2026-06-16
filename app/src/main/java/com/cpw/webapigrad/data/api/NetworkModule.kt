package com.cpw.webapigrad.data.api

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    private val moshi: Moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val geocodingApi: GeocodingApi = retrofit(ApiConfig.GEO_BASE_URL).create(GeocodingApi::class.java)
    val weatherApi: WeatherApi = retrofit(ApiConfig.WEATHER_BASE_URL).create(WeatherApi::class.java)
    val airQualityApi: AirQualityApi = retrofit(ApiConfig.AIR_BASE_URL).create(AirQualityApi::class.java)
    val sunApi: SunApi = retrofit(ApiConfig.SUN_BASE_URL).create(SunApi::class.java)
}
