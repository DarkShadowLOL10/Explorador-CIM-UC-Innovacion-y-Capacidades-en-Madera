package com.example.innovamadera_grupo2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.innovamadera_grupo2.data.model.IndicadorResumen
import com.example.innovamadera_grupo2.model.ExplorarUiState
import com.example.innovamadera_grupo2.model.TipoContenido
import com.example.innovamadera_grupo2.repository.ContenidoRepository
import com.example.innovamadera_grupo2.repository.ExternalApiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExplorarViewModel(
    private val externalRepository: ExternalApiRepository = ExternalApiRepository()
) : ViewModel() {

    // Estado interno mutable
    private val _estado = MutableStateFlow(
        ExplorarUiState(resultados = ContenidoRepository.obtenerTodos())
    )
    val estado: StateFlow<ExplorarUiState> = _estado.asStateFlow()

    private val _indicadores = MutableStateFlow(IndicadorResumen(cargando = true))
    val indicadores: StateFlow<IndicadorResumen> = _indicadores.asStateFlow()

    init {
        cargarIndicadores()
    }

    fun cargarIndicadores() {
        viewModelScope.launch {
            _indicadores.value = IndicadorResumen(cargando = true)
            val resultado = externalRepository.obtenerResumenIndicadores()
            _indicadores.value = resultado
        }
    }

    // Actualiza el texto de búsqueda y recalcula los resultados
    fun onBusquedaChange(valor: String) {
        _estado.update { actualizarResultados(it.copy(busqueda = valor)) }
    }

    // Actualiza el filtro por tipo (null = todos)
    fun onTipoChange(tipo: TipoContenido?) {
        _estado.update { actualizarResultados(it.copy(tipo = tipo)) }
    }

    // Quita búsqueda y filtro
    fun limpiarFiltros() {
        _estado.update { actualizarResultados(it.copy(busqueda = "", tipo = null)) }
    }

    private fun actualizarResultados(estado: ExplorarUiState): ExplorarUiState {
        return estado.copy(resultados = ContenidoRepository.buscar(estado.busqueda, estado.tipo))
    }
}
