package com.example.innovamadera_grupo2

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.innovamadera_grupo2.data.model.ContactoBackendDto
import com.example.innovamadera_grupo2.data.remote.BackendApiService
import com.example.innovamadera_grupo2.repository.BackendRepository
import com.example.innovamadera_grupo2.ui.screens.ContactoScreen
import com.example.innovamadera_grupo2.viewmodel.ContactoViewModel
import com.example.innovamadera_grupo2.viewmodel.MainViewModel
import org.junit.Rule
import org.junit.Test
import retrofit2.Response

// Prueba de UI del formulario de contacto con un microservicio falso (sin red)
class ContactoScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private class ApiFalsa : BackendApiService {
        override suspend fun listarContactos(): List<ContactoBackendDto> = emptyList()
        override suspend fun crearContacto(contacto: ContactoBackendDto) = contacto
        override suspend fun actualizarContacto(id: Long, contacto: ContactoBackendDto) = contacto
        override suspend fun eliminarContacto(id: Long): Response<Unit> = Response.success(Unit)
    }

    @Test
    fun enviarFormularioVacioMuestraLosErroresDeValidacion() {
        composeRule.setContent {
            MaterialTheme {
                ContactoScreen(
                    mainViewModel = MainViewModel(),
                    viewModel = ContactoViewModel(BackendRepository(ApiFalsa()))
                )
            }
        }

        composeRule.onNodeWithText("Enviar solicitud a Microservicio").performScrollTo().performClick()

        composeRule.onNodeWithText("Campo obligatorio").assertExists()
        composeRule.onNodeWithText("Correo inválido").assertExists()
        composeRule.onNodeWithText("Debes aceptar los términos").assertExists()
    }
}
