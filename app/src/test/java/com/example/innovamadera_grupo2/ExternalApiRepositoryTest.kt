package com.example.innovamadera_grupo2

import com.example.innovamadera_grupo2.data.model.IndicadorValor
import com.example.innovamadera_grupo2.data.model.IndicadoresRespuestaDto
import com.example.innovamadera_grupo2.data.remote.ExternalApiService
import com.example.innovamadera_grupo2.repository.ExternalApiRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException

// Pruebas del consumo de la API externa (mindicador.cl) con servicio simulado
class ExternalApiRepositoryTest : StringSpec({

    fun indicador(codigo: String, valor: Double) = IndicadorValor(
        codigo = codigo, nombre = codigo, unidadMedida = "Pesos",
        fecha = "2026-12-08T03:00:00.000Z", valor = valor
    )

    "obtenerResumenIndicadores formatea UF, dólar y UTM" {
        val api = mockk<ExternalApiService>()
        coEvery { api.obtenerIndicadores() } returns IndicadoresRespuestaDto(
            version = "1.0", autor = "mindicador.cl", fecha = "2026-12-08T03:00:00.000Z",
            uf = indicador("uf", 39000.0), dolar = indicador("dolar", 950.0),
            utm = indicador("utm", 69000.0), euro = null
        )

        val resumen = ExternalApiRepository(api).obtenerResumenIndicadores()

        resumen.error.shouldBeNull()
        resumen.cargando shouldBe false
        resumen.fecha shouldBe "2026-12-08"
        resumen.uf shouldContain "39"
        resumen.dolar shouldContain "950"
        resumen.utm shouldContain "69"
    }

    "si falta un indicador muestra N/D" {
        val api = mockk<ExternalApiService>()
        coEvery { api.obtenerIndicadores() } returns IndicadoresRespuestaDto(
            version = "1.0", autor = "mindicador.cl", fecha = "2026-12-08T03:00:00.000Z",
            uf = null, dolar = null, utm = null, euro = null
        )

        val resumen = ExternalApiRepository(api).obtenerResumenIndicadores()

        resumen.uf shouldBe "N/D"
        resumen.dolar shouldBe "N/D"
        resumen.utm shouldBe "N/D"
    }

    "si la API falla devuelve un mensaje de error y no lanza excepción" {
        val api = mockk<ExternalApiService>()
        coEvery { api.obtenerIndicadores() } throws IOException("timeout")

        val resumen = ExternalApiRepository(api).obtenerResumenIndicadores()

        resumen.cargando shouldBe false
        resumen.error.shouldNotBeNull() shouldContain "timeout"
    }
})
