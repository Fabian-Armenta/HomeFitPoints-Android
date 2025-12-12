package com.fabian.homefitpointsandroid.network

import com.fabian.homefitpointsandroid.models.FitnessResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface FitnessApi {
    @GET("obtener_ejercicios")
    suspend fun getFitnessData(): FitnessResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://4564a526-da72-418d-8518-8c7a56c6e82e.mock.pstmn.io/"

    val instance: FitnessApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FitnessApi::class.java)
    }
}