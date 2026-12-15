package com.example.innovamadera_grupo2

import com.example.innovamadera_grupo2.data.model.IndicadorResumen
import com.example.innovamadera_grupo2.model.TipoContenido
import com.example.innovamadera_grupo2.repository.ExternalApiRepository
import com.example.innovamadera_grupo2.viewmodel.ExplorarViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ExplorarViewModelTest : StringSpec({

    beforeSpec { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterSpec { Dispatchers.resetMain() }

    val indicadores = IndicadorResumen(uf = "\$39.000", dolar = "\$950", utm = "\$69.000", fecha = "2026-12-08")

    // Repositorio de la API externa simulado: las pruebas no usan internet
    fun crearViewModel(): Pair<ExplorarViewModel, ExternalApiRepository> {
        val repo = mockk<ExternalApiRepository>()
        coEvery { repo.obtenerResumenIndicadores() } returns indicadores
        return ExplorarViewModel(repo) to repo
    }

    "el estado inicial contiene todos los resultados" {
        val (vm, _) = crearViewModel()
        val estado = vm.estado.value

        estado.busqueda shouldBe ""
        estado.tipo shouldBe null
        estado.resultados.shouldNotBeEmpty()
    }

    "al iniciar carga los indicadores de la API externa" {
        val (vm, repo) = crearViewModel()

        vm.indicadores.value shouldBe indicadores
        coVerify(exactly = 1) { repo.obtenerResumenIndicadores() }
    }

    "actualizar indicadores vuelve a consultar la API" {
        val (vm, repo) = crearViewModel()

        vm.cargarIndicadores()

        coVerify(exactly = 2) { repo.obtenerResumenIndicadores() }
    }

    "cambiar la búsqueda filtra los resultados" {
        val (vm, _) = crearViewModel()

        vm.onBusquedaChange("Bosque")
        val estado = vm.estado.value

        estado.busqueda shouldBe "Bosque"
        estado.resultados.shouldNotBeEmpty()
        estado.resultados.all {
            it.titulo.contains("Bosque", ignoreCase = true) ||
                it.descripcion.contains("Bosque", ignoreCase = true)
        } shouldBe true
    }

    "cambiar el tipo filtra por ese tipo" {
        val (vm, _) = crearViewModel()

        vm.onTipoChange(TipoContenido.PROYECTO)
        val estado = vm.estado.value

        estado.tipo shouldBe TipoContenido.PROYECTO
        estado.resultados.all { it.tipo == TipoContenido.PROYECTO } shouldBe true
    }

    "limpiar filtros restablece el estado inicial" {
        val (vm, _) = crearViewModel()
        vm.onBusquedaChange("Bosque")
        vm.onTipoChange(TipoContenido.PROYECTO)

        vm.limpiarFiltros()
        val estado = vm.estado.value

        estado.busqueda shouldBe ""
        estado.tipo shouldBe null
        estado.resultados.shouldNotBeEmpty()
    }
})
