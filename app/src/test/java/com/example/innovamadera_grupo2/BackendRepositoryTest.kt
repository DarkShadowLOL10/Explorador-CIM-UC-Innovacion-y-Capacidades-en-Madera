package com.example.innovamadera_grupo2

import com.example.innovamadera_grupo2.data.model.ContactoBackendDto
import com.example.innovamadera_grupo2.data.remote.BackendApiService
import com.example.innovamadera_grupo2.repository.BackendRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.io.IOException

// Pruebas del repositorio del microservicio con ApiService simulado (MockK)
class BackendRepositoryTest : StringSpec({

    val dto = ContactoBackendDto(
        id = 1, nombre = "Ana", email = "ana@correo.cl", interes = "General",
        mensaje = "Quiero saber más del proyecto"
    )

    "obtenerContactos retorna la lista simulada del servidor" {
        val api = mockk<BackendApiService>()
        coEvery { api.listarContactos() } returns listOf(dto)

        val resultado = BackendRepository(api).obtenerContactos()

        resultado.isSuccess shouldBe true
        resultado.getOrNull() shouldBe listOf(dto)
    }

    "obtenerContactos encapsula la excepción de red en Result.failure" {
        val api = mockk<BackendApiService>()
        coEvery { api.listarContactos() } throws IOException("sin red")

        BackendRepository(api).obtenerContactos().isFailure shouldBe true
    }

    "enviarContacto hace POST y devuelve el registro creado" {
        val api = mockk<BackendApiService>()
        coEvery { api.crearContacto(any()) } returns dto

        val resultado = BackendRepository(api).enviarContacto(dto.copy(id = null))

        resultado.getOrNull() shouldBe dto
    }

    "actualizarContacto hace PUT con el id indicado" {
        val api = mockk<BackendApiService>()
        val editado = dto.copy(nombre = "Ana María")
        coEvery { api.actualizarContacto(1, editado) } returns editado

        val resultado = BackendRepository(api).actualizarContacto(1, editado)

        resultado.getOrNull() shouldBe editado
        coVerify(exactly = 1) { api.actualizarContacto(1, editado) }
    }

    "actualizarContacto devuelve failure si el servidor responde con error" {
        val api = mockk<BackendApiService>()
        coEvery { api.actualizarContacto(any(), any()) } throws IOException("404")

        BackendRepository(api).actualizarContacto(99, dto).isFailure shouldBe true
    }

    "eliminarContacto retorna true cuando el servidor responde 2xx" {
        val api = mockk<BackendApiService>()
        coEvery { api.eliminarContacto(1) } returns Response.success(Unit)

        BackendRepository(api).eliminarContacto(1).getOrNull() shouldBe true
    }

    "eliminarContacto retorna failure cuando el servidor responde 404" {
        val api = mockk<BackendApiService>()
        val cuerpoError = "".toResponseBody("text/plain".toMediaType())
        coEvery { api.eliminarContacto(1) } returns Response.error(404, cuerpoError)

        BackendRepository(api).eliminarContacto(1).isFailure shouldBe true
    }
})
