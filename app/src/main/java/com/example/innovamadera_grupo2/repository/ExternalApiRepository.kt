package com.example.innovamadera_grupo2.repository

import com.example.innovamadera_grupo2.data.remote.ExternalApiService
import com.example.innovamadera_grupo2.data.model.IndicadorResumen
import java.text.NumberFormat
import java.util.Locale

class ExternalApiRepository(
    private val apiService: ExternalApiService = ExternalApiService.crear()
) {

    suspend fun obtenerResumenIndicadores(): IndicadorResumen {
        return try {
            val dto = apiService.obtenerIndicadores()
            val formatoClp = NumberFormat.getCurrencyInstance(Locale("es", "CL"))

            val ufStr = dto.uf?.valor?.let { formatoClp.format(it) } ?: "N/D"
            val dolarStr = dto.dolar?.valor?.let { formatoClp.format(it) } ?: "N/D"
            val utmStr = dto.utm?.valor?.let { formatoClp.format(it) } ?: "N/D"
            val fechaCorte = dto.fecha.take(10)

            IndicadorResumen(
                uf = ufStr,
                dolar = dolarStr,
                utm = utmStr,
                fecha = fechaCorte,
                cargando = false,
                error = null
            )
        } catch (e: Exception) {
            IndicadorResumen(
                cargando = false,
                error = "No se pudieron obtener los indicadores de edificación en madera: ${e.localizedMessage}"
            )
        }
    }
}
