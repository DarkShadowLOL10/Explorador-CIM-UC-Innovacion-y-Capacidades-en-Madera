package com.example.innovamadera_grupo2.data.model

import com.google.gson.annotations.SerializedName

// DTO para enviar y recibir datos del microservicio Spring Boot
data class ContactoBackendDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("email") val email: String,
    @SerializedName("telefono") val telefono: String? = null,
    @SerializedName("empresa") val empresa: String? = null,
    @SerializedName("interes") val interes: String,
    @SerializedName("mensaje") val mensaje: String,
    @SerializedName("fechaCreacion") val fechaCreacion: String? = null
)
