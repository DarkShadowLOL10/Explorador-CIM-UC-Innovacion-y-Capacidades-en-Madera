package com.example.innovamadera_grupo2.data.remote

import com.example.innovamadera_grupo2.data.model.IndicadoresRespuestaDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

interface ExternalApiService {

    @GET("api")
    suspend fun obtenerIndicadores(): IndicadoresRespuestaDto

    companion object {
        private const val BASE_URL = "https://mindicador.cl/"

        fun crear(): ExternalApiService {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ExternalApiService::class.java)
        }
    }
}
