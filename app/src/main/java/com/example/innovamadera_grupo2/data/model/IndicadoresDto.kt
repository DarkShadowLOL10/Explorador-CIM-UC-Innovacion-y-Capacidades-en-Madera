package com.example.innovamadera_grupo2.data.model

import com.google.gson.annotations.SerializedName

// DTO para el consumo de la API de indicadores económicos de Chile (mindicador.cl)
data class IndicadorValor(
    @SerializedName("codigo") val codigo: String,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("unidad_medida") val unidadMedida: String,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("valor") val valor: Double
)

data class IndicadoresRespuestaDto(
    @SerializedName("version") val version: String,
    @SerializedName("autor") val autor: String,
    @SerializedName("fecha") val fecha: String,
    @SerializedName("uf") val uf: IndicadorValor?,
    @SerializedName("dolar") val dolar: IndicadorValor?,
    @SerializedName("utm") val utm: IndicadorValor?,
    @SerializedName("euro") val euro: IndicadorValor?
)

data class IndicadorResumen(
    val uf: String = "--",
    val dolar: String = "--",
    val utm: String = "--",
    val fecha: String = "",
    val cargando: Boolean = false,
    val error: String? = null
)
