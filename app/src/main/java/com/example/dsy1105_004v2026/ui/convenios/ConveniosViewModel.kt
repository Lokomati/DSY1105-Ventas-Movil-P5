package com.example.dsy1105_004v2026.ui.convenios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dsy1105_004v2026.AppContainer
import com.example.dsy1105_004v2026.data.repository.ConvenioRepository
import com.example.dsy1105_004v2026.domain.model.ConvenioServicio
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConveniosUiState(
    val convenios: List<ConvenioServicio> = emptyList(),
    val categoriaSeleccionada: String = "Todos",
    val cargando: Boolean = false,
    val desdeApi: Boolean = false,
    val detalleOrigen: String = ""
)

class ConveniosViewModel(
    private val repository: ConvenioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConveniosUiState(cargando = true))
    val uiState: StateFlow<ConveniosUiState> = _uiState.asStateFlow()

    // Flujo directo de convenios (útil también para aserciones en pruebas unitarias)
    private val _convenioList = MutableStateFlow<List<ConvenioServicio>>(emptyList())
    val convenioList: StateFlow<List<ConvenioServicio>> = _convenioList.asStateFlow()

    init {
        cargarConvenios()
    }

    fun cargarConvenios() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            val resultado = repository.obtenerConvenios()
            _convenioList.value = resultado.convenios
            _uiState.update {
                it.copy(
                    convenios = resultado.convenios,
                    cargando = false,
                    desdeApi = resultado.desdeApi,
                    detalleOrigen = resultado.detalleOrigen
                )
            }
        }
    }

    fun seleccionarCategoria(categoria: String) {
        _uiState.update { it.copy(categoriaSeleccionada = categoria) }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { ConveniosViewModel(container.convenioRepository) }
        }
    }
}
