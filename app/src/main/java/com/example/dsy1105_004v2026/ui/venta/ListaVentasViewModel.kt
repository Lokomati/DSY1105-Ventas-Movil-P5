package com.example.dsy1105_004v2026.ui.venta

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dsy1105_004v2026.AppContainer
import com.example.dsy1105_004v2026.data.local.VentaEntity
import com.example.dsy1105_004v2026.data.repository.VentaRepository
import com.example.dsy1105_004v2026.data.session.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class ListaVentasUiState(
    val ventas: List<VentaEntity> = emptyList(),
    val ventasFiltradas: List<VentaEntity> = emptyList(),
    val busqueda: String = "",
    val filtroEstado: String = "Todos",
    val esEncargado: Boolean = false,
    val cargando: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class ListaVentasViewModel(
    repository: VentaRepository,
    session: SessionManager
) : ViewModel() {

    private val _busqueda = MutableStateFlow("")
    private val _filtroEstado = MutableStateFlow("Todos")

    val uiState: StateFlow<ListaVentasUiState> = session.currentUser
        .filterNotNull()
        .flatMapLatest { usuario ->
            val flujo = if (usuario.esEncargado) {
                repository.observarTodasParaEncargado()
            } else {
                repository.observarVentas(usuario.id)
            }
            combine(flujo, _busqueda, _filtroEstado) { ventas, query, estado ->
                val q = query.trim().lowercase()
                val filtradas = ventas.filter { v ->
                    val cumpleEstado = estado == "Todos" || v.estado == estado
                    val cumpleTexto = q.isEmpty() ||
                        v.codigoAutorizacion.lowercase().contains(q) ||
                        v.cliente.lowercase().contains(q) ||
                        v.tipoServicio.lowercase().contains(q) ||
                        v.vendedorNombre.lowercase().contains(q)
                    cumpleEstado && cumpleTexto
                }
                ListaVentasUiState(
                    ventas = ventas,
                    ventasFiltradas = filtradas,
                    busqueda = query,
                    filtroEstado = estado,
                    esEncargado = usuario.esEncargado,
                    cargando = false
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListaVentasUiState())

    fun onBusquedaChange(valor: String) {
        _busqueda.value = valor
    }

    fun onFiltroEstadoChange(estado: String) {
        _filtroEstado.value = estado
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { ListaVentasViewModel(container.ventaRepository, container.session) }
        }
    }
}
