package com.example.innovamadera_grupo2.repository

import com.example.innovamadera_grupo2.data.remote.BackendApiService
import com.example.innovamadera_grupo2.data.model.ContactoBackendDto

class BackendRepository(
    private val apiService: BackendApiService = BackendApiService.crear()
) {

    suspend fun enviarContacto(contacto: ContactoBackendDto): Result<ContactoBackendDto> {
        return try {
            val resultado = apiService.crearContacto(contacto)
            Result.success(resultado)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerContactos(): Result<List<ContactoBackendDto>> {
        return try {
            val lista = apiService.listarContactos()
            Result.success(lista)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun actualizarContacto(id: Long, contacto: ContactoBackendDto): Result<ContactoBackendDto> {
        return try {
            Result.success(apiService.actualizarContacto(id, contacto))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarContacto(id: Long): Result<Boolean> {
        return try {
            val respuesta = apiService.eliminarContacto(id)
            if (respuesta.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error al eliminar contacto del servidor"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
