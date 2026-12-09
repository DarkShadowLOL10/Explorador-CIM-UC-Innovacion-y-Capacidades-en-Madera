package com.example.innovamadera_grupo2.data.remote

import com.example.innovamadera_grupo2.data.model.ContactoBackendDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface BackendApiService {

    @GET("contactos")
    suspend fun listarContactos(): List<ContactoBackendDto>

    @POST("contactos")
    suspend fun crearContacto(@Body contacto: ContactoBackendDto): ContactoBackendDto

    // Actualización de un contacto existente (HTTP PUT)
    @PUT("contactos/{id}")
    suspend fun actualizarContacto(
        @Path("id") id: Long,
        @Body contacto: ContactoBackendDto
    ): ContactoBackendDto

    @DELETE("contactos/{id}")
    suspend fun eliminarContacto(@Path("id") id: Long): Response<Unit>

    companion object {
        // 10.0.2.2 es la IP especial del emulador Android para referenciar al localhost de la PC
        private const val BASE_URL = "http://10.0.2.2:8080/api/"

        fun crear(): BackendApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(BackendApiService::class.java)
        }
    }
}
