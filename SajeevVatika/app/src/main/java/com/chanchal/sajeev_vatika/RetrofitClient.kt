package com.chanchal.sajeev_vatika

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Current IP from your snippet
    private const val BASE_URL = "http://10.243.107.110:8000/api/"

    // 1. Create a Client with longer timeouts for image uploads
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS) // Wait 60 seconds
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val instance: SajeevVatikaApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // 2. Attach the custom client here
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SajeevVatikaApi::class.java)
    }
}