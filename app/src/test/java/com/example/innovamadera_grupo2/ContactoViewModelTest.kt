package com.example.innovamadera_grupo2

import com.example.innovamadera_grupo2.data.model.ContactoBackendDto
import com.example.innovamadera_grupo2.repository.BackendRepository
import com.example.innovamadera_grupo2.viewmodel.ContactoViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

// Pruebas unitarias de ContactoViewModel (Kotest + MockK + kotlinx-coroutines-test)
@OptIn(ExperimentalCoroutinesApi::class)
class ContactoViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val registro = ContactoBackendDto(
        id = 7, nombre = "Ana", email = "ana@correo.cl", telefono = null,
        empresa = null, interes = "General", mensaje = "Quiero saber más del proyecto"
    )

    // Repositorio simulado: nunca toca la red
    fun repoSimulado(): BackendRepository {
        val repo = mockk<BackendRepository>()
        coEvery { repo.obtenerContactos() } returns Result.success(emptyList())
        return repo
    }

    fun ContactoViewModel.completarFormulario() {
        onNombreChange("Ana")
        onCorreoChange("ana@correo.cl")
        onMensajeChange("Quiero saber más del proyecto")
        onAceptarTerminosChange(true)
    }

    "un formulario vacío no es válido y marca todos los errores" {
        val vm = ContactoViewModel(repoSimulado())

        vm.validarFormulario() shouldBe false

        val errores = vm.estado.value.errores
        errores.nombre.shouldNotBeNull()
        errores.correo.shouldNotBeNull()
        errores.mensaje.shouldNotBeNull()
        errores.terminos.shouldNotBeNull()
    }

    "un correo sin arroba es inválido" {
        val vm = ContactoViewModel(repoSimulado())
        vm.completarFormulario()
        vm.onCorreoChange("ana.correo.cl")

        vm.validarFormulario() shouldBe false
        vm.estado.value.errores.correo shouldBe "Correo inválido"
        vm.estado.value.errores.nombre.shouldBeNull()
    }

    "un formulario completo es válido" {
        val vm = ContactoViewModel(repoSimulado())
        vm.completarFormulario()

        vm.validarFormulario() shouldBe true
    }

    "escribir en un campo limpia su error" {
        val vm = ContactoViewModel(repoSimulado())
        vm.validarFormulario()
        vm.estado.value.errores.nombre.shouldNotBeNull()

        vm.onNombreChange("Ana")

        vm.estado.value.errores.nombre.shouldBeNull()
    }

    "al iniciar carga los registros del microservicio (GET)" {
        val repo = mockk<BackendRepository>()
        coEvery { repo.obtenerContactos() } returns Result.success(listOf(registro))

        val vm = ContactoViewModel(repo)

        vm.contactosBackend.value shouldBe listOf(registro)
    }

    "enviar un formulario inválido no llama al microservicio" {
        val repo = repoSimulado()
        val vm = ContactoViewModel(repo)
        var navego = false

        vm.enviarFormularioABackend { navego = true }

        navego shouldBe false
        coVerify(exactly = 0) { repo.enviarContacto(any()) }
    }

    "enviar un formulario válido hace POST y navega (onExito)" {
        val repo = repoSimulado()
        coEvery { repo.enviarContacto(any()) } returns Result.success(registro)
        val vm = ContactoViewModel(repo)
        vm.completarFormulario()
        var navego = false

        vm.enviarFormularioABackend { navego = true }

        navego shouldBe true
        vm.mensajeEsError.value shouldBe false
        coVerify(exactly = 1) { repo.enviarContacto(any()) }
    }

    "si el microservicio falla informa el error y NO navega" {
        val repo = repoSimulado()
        coEvery { repo.enviarContacto(any()) } returns Result.failure(RuntimeException("sin conexión"))
        val vm = ContactoViewModel(repo)
        vm.completarFormulario()
        var navego = false

        vm.enviarFormularioABackend { navego = true }

        navego shouldBe false
        vm.mensajeEsError.value shouldBe true
        vm.mensajeBackend.value.shouldNotBeNull() shouldContain "sin conexión"
    }

    "actualizar un registro válido hace PUT con su id" {
        val repo = repoSimulado()
        val editado = registro.copy(nombre = "Ana María")
        coEvery { repo.actualizarContacto(7, any()) } returns Result.success(editado)
        val vm = ContactoViewModel(repo)
        var resultado: Boolean? = null

        vm.actualizarContactoBackend(editado) { resultado = it }

        resultado shouldBe true
        coVerify(exactly = 1) { repo.actualizarContacto(7, editado) }
    }

    "actualizar con datos inválidos no llama al microservicio" {
        val repo = repoSimulado()
        val vm = ContactoViewModel(repo)
        var resultado: Boolean? = null

        vm.actualizarContactoBackend(registro.copy(email = "no-es-correo")) { resultado = it }

        resultado shouldBe false
        vm.mensajeEsError.value shouldBe true
        coVerify(exactly = 0) { repo.actualizarContacto(any(), any()) }
    }

    "eliminar un registro llama a DELETE y recarga la lista" {
        val repo = repoSimulado()
        coEvery { repo.eliminarContacto(7) } returns Result.success(true)
        val vm = ContactoViewModel(repo)

        vm.eliminarContactoBackend(7)

        coVerify(exactly = 1) { repo.eliminarContacto(7) }
        // 1 carga inicial + 1 recarga tras eliminar
        coVerify(exactly = 2) { repo.obtenerContactos() }
    }
})
