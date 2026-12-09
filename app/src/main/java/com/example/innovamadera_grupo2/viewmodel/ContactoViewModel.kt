package com.example.innovamadera_grupo2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.innovamadera_grupo2.data.model.ContactoBackendDto
import com.example.innovamadera_grupo2.model.ContactoErrores
import com.example.innovamadera_grupo2.model.ContactoUiState
import com.example.innovamadera_grupo2.repository.BackendRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactoViewModel(
    private val backendRepository: BackendRepository = BackendRepository()
) : ViewModel() {

    // Estado interno mutable del formulario
    private val _estado = MutableStateFlow(ContactoUiState())
    val estado: StateFlow<ContactoUiState> = _estado.asStateFlow()

    // Registros recibidos desde el microservicio Spring Boot (GET)
    private val _contactosBackend = MutableStateFlow<List<ContactoBackendDto>>(emptyList())
    val contactosBackend: StateFlow<List<ContactoBackendDto>> = _contactosBackend.asStateFlow()

    private val _cargandoBackend = MutableStateFlow(false)
    val cargandoBackend: StateFlow<Boolean> = _cargandoBackend.asStateFlow()

    // Mensaje de resultado de la última operación contra el microservicio
    private val _mensajeBackend = MutableStateFlow<String?>(null)
    val mensajeBackend: StateFlow<String?> = _mensajeBackend.asStateFlow()

    // true cuando el último mensaje corresponde a un error (para pintarlo en rojo)
    private val _mensajeEsError = MutableStateFlow(false)
    val mensajeEsError: StateFlow<Boolean> = _mensajeEsError.asStateFlow()

    init {
        cargarContactosDesdeBackend()
    }

    // ---------- Recepción de datos (GET) ----------
    fun cargarContactosDesdeBackend() {
        viewModelScope.launch {
            _cargandoBackend.value = true
            backendRepository.obtenerContactos()
                .onSuccess { lista -> _contactosBackend.value = lista }
                .onFailure { err ->
                    publicarMensaje("No se pudieron cargar los registros: ${err.localizedMessage}", esError = true)
                }
            _cargandoBackend.value = false
        }
    }

    // ---------- Envío de datos (POST) ----------
    fun enviarFormularioABackend(onExito: () -> Unit) {
        if (!validarFormulario()) return

        val actual = _estado.value
        val dto = ContactoBackendDto(
            nombre = actual.nombre.trim(),
            email = actual.correo.trim(),
            telefono = actual.telefono.trim().ifBlank { null },
            empresa = actual.empresa.trim().ifBlank { null },
            interes = actual.interes.ifBlank { "Consulta General" },
            mensaje = actual.mensaje.trim()
        )

        viewModelScope.launch {
            _cargandoBackend.value = true
            _mensajeBackend.value = null
            backendRepository.enviarContacto(dto)
                .onSuccess {
                    publicarMensaje("¡Solicitud registrada con éxito en el microservicio Spring Boot!", esError = false)
                    _cargandoBackend.value = false
                    cargarContactosDesdeBackend()
                    onExito()
                }
                .onFailure { err ->
                    // No se navega: la solicitud NO quedó registrada y la persona debe saberlo
                    publicarMensaje(
                        "No se pudo enviar la solicitud: ${err.localizedMessage}. " +
                            "Verifica que el microservicio Spring Boot esté activo.",
                        esError = true
                    )
                    _cargandoBackend.value = false
                }
        }
    }

    // ---------- Actualización de datos (PUT) ----------
    // Devuelve el mensaje de error de validación o null si el contacto es válido
    fun validarContactoBackend(contacto: ContactoBackendDto): String? = when {
        contacto.nombre.isBlank() -> "El nombre es obligatorio"
        !CORREO_REGEX.matches(contacto.email.trim()) -> "Correo inválido"
        contacto.mensaje.trim().length < 10 -> "El mensaje debe tener al menos 10 caracteres"
        else -> null
    }

    fun actualizarContactoBackend(contacto: ContactoBackendDto, onResultado: (Boolean) -> Unit = {}) {
        val id = contacto.id
        if (id == null) {
            publicarMensaje("El registro no tiene identificador en el servidor", esError = true)
            onResultado(false)
            return
        }
        val errorValidacion = validarContactoBackend(contacto)
        if (errorValidacion != null) {
            publicarMensaje(errorValidacion, esError = true)
            onResultado(false)
            return
        }

        viewModelScope.launch {
            _cargandoBackend.value = true
            backendRepository.actualizarContacto(id, contacto)
                .onSuccess {
                    publicarMensaje("Solicitud #$id actualizada correctamente en el microservicio.", esError = false)
                    _cargandoBackend.value = false
                    cargarContactosDesdeBackend()
                    onResultado(true)
                }
                .onFailure { err ->
                    publicarMensaje("No se pudo actualizar la solicitud: ${err.localizedMessage}", esError = true)
                    _cargandoBackend.value = false
                    onResultado(false)
                }
        }
    }

    // ---------- Eliminación de datos (DELETE) ----------
    fun eliminarContactoBackend(id: Long) {
        viewModelScope.launch {
            backendRepository.eliminarContacto(id)
                .onSuccess { publicarMensaje("Solicitud #$id eliminada del microservicio.", esError = false) }
                .onFailure { err ->
                    publicarMensaje("No se pudo eliminar la solicitud: ${err.localizedMessage}", esError = true)
                }
            cargarContactosDesdeBackend()
        }
    }

    private fun publicarMensaje(texto: String, esError: Boolean) {
        _mensajeBackend.value = texto
        _mensajeEsError.value = esError
    }

    // ---------- Formulario de contacto ----------
    // Guarda el contenido por el que la persona quiere ser contactada
    fun onInteresChange(valor: String) {
        _estado.update { it.copy(interes = valor) }
    }

    // Actualiza el campo nombre y limpia su error
    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    // Actualiza el campo correo
    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null)) }
    }

    fun onTelefonoChange(valor: String) {
        _estado.update { it.copy(telefono = valor) }
    }

    fun onEmpresaChange(valor: String) {
        _estado.update { it.copy(empresa = valor) }
    }

    // Actualiza el campo mensaje
    fun onMensajeChange(valor: String) {
        _estado.update { it.copy(mensaje = valor, errores = it.errores.copy(mensaje = null)) }
    }

    // Actualiza checkbox de aceptación
    fun onAceptarTerminosChange(valor: Boolean) {
        _estado.update { it.copy(aceptaTerminos = valor, errores = it.errores.copy(terminos = null)) }
    }

    // Validación global del formulario: retorna true si no hay errores
    fun validarFormulario(): Boolean {
        val estadoActual = _estado.value
        val errores = ContactoErrores(
            nombre = if (estadoActual.nombre.isBlank()) "Campo obligatorio" else null,
            correo = if (!CORREO_REGEX.matches(estadoActual.correo.trim())) "Correo inválido" else null,
            mensaje = if (estadoActual.mensaje.trim().length < 10) "Escribe al menos 10 caracteres" else null,
            terminos = if (!estadoActual.aceptaTerminos) "Debes aceptar los términos" else null
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.correo,
            errores.mensaje,
            errores.terminos
        ).isNotEmpty()

        _estado.update { it.copy(errores = errores) }

        return !hayErrores
    }

    // Deja el formulario vacío (después de enviar)
    fun limpiarFormulario() {
        _estado.value = ContactoUiState()
        _mensajeBackend.value = null
        _mensajeEsError.value = false
    }

    private companion object {
        val CORREO_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
