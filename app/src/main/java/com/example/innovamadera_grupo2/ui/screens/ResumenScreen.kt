package com.example.innovamadera_grupo2.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.innovamadera_grupo2.data.model.ContactoBackendDto
import com.example.innovamadera_grupo2.navigation.Screen
import com.example.innovamadera_grupo2.ui.components.BarraSuperior
import com.example.innovamadera_grupo2.viewmodel.ContactoViewModel
import com.example.innovamadera_grupo2.viewmodel.MainViewModel

@Composable
fun ResumenScreen(
    mainViewModel: MainViewModel,
    viewModel: ContactoViewModel
) {
    val estado by viewModel.estado.collectAsState()
    val contactosBackend by viewModel.contactosBackend.collectAsState()
    val mensajeBackend by viewModel.mensajeBackend.collectAsState()
    val mensajeEsError by viewModel.mensajeEsError.collectAsState()

    // Registro que se está editando (null = diálogo cerrado)
    var contactoEditando by remember { mutableStateOf<ContactoBackendDto?>(null) }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
        viewModel.cargarContactosDesdeBackend()
    }

    Scaffold(
        topBar = { BarraSuperior(titulo = "Resumen & Microservicio Backend") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(visible = visible, enter = fadeIn() + scaleIn()) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Enviado",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(72.dp)
                )
            }
            Text("¡Solicitud enviada con éxito!", style = MaterialTheme.typography.headlineMedium)

            mensajeBackend?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (mensajeEsError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Último formulario enviado:",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Text("Interés: ${estado.interes.ifBlank { "General" }}")
                    Text("Nombre: ${estado.nombre}")
                    Text("Correo: ${estado.correo}")
                    Text("Mensaje: ${estado.mensaje}")
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(
                text = "🌱 Registros en Microservicio Spring Boot (${contactosBackend.size}):",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.align(Alignment.Start)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(contactosBackend, key = { it.id ?: it.hashCode() }) { contacto ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${contacto.nombre} (${contacto.interes})",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${contacto.email} | ${contacto.mensaje}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            contacto.id?.let { id ->
                                IconButton(onClick = { contactoEditando = contacto }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Editar en Spring Boot",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { viewModel.eliminarContactoBackend(id) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Eliminar de Spring Boot",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    viewModel.limpiarFormulario()
                    mainViewModel.navigateTo(
                        screen = Screen.Explorar,
                        popUpToRoute = Screen.Explorar,
                        singleTop = true
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Volver a explorar")
            }
        }
    }

    // Diálogo de edición: envía un PUT al microservicio
    contactoEditando?.let { contacto ->
        DialogoEditarContacto(
            contacto = contacto,
            error = if (mensajeEsError) mensajeBackend else null,
            onGuardar = { actualizado ->
                viewModel.actualizarContactoBackend(actualizado) { exito ->
                    if (exito) contactoEditando = null
                }
            },
            onCancelar = { contactoEditando = null }
        )
    }
}

// Formulario emergente para editar un registro existente del microservicio
@Composable
private fun DialogoEditarContacto(
    contacto: ContactoBackendDto,
    error: String?,
    onGuardar: (ContactoBackendDto) -> Unit,
    onCancelar: () -> Unit
) {
    var nombre by remember(contacto.id) { mutableStateOf(contacto.nombre) }
    var email by remember(contacto.id) { mutableStateOf(contacto.email) }
    var telefono by remember(contacto.id) { mutableStateOf(contacto.telefono.orEmpty()) }
    var empresa by remember(contacto.id) { mutableStateOf(contacto.empresa.orEmpty()) }
    var mensaje by remember(contacto.id) { mutableStateOf(contacto.mensaje) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Editar solicitud #${contacto.id}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = telefono,
                    onValueChange = { telefono = it },
                    label = { Text("Teléfono (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = empresa,
                    onValueChange = { empresa = it },
                    label = { Text("Empresa (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mensaje,
                    onValueChange = { mensaje = it },
                    label = { Text("Mensaje") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onGuardar(
                        contacto.copy(
                            nombre = nombre.trim(),
                            email = email.trim(),
                            telefono = telefono.trim().ifBlank { null },
                            empresa = empresa.trim().ifBlank { null },
                            mensaje = mensaje.trim()
                        )
                    )
                }
            ) {
                Text("Guardar cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}
