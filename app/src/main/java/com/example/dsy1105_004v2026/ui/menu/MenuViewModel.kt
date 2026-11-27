package com.example.dsy1105_004v2026.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dsy1105_004v2026.AppContainer
import com.example.dsy1105_004v2026.data.repository.VentaRepository
import com.example.dsy1105_004v2026.data.session.SessionManager
import com.example.dsy1105_004v2026.domain.model.EstadoVenta
import com.example.dsy1105_004v2026.domain.model.RolUsuario
import com.example.dsy1105_004v2026.domain.model.TiposServicio
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MenuUiState(
    val nombre: String = "",
    val rol: String = RolUsuario.VENDEDOR,
    val esEncargado: Boolean = false,
    val total: Int = 0,
    val borradores: Int = 0,
    val recibidas: Int = 0,
    val observadas: Int = 0,
    val validadas: Int = 0,
    val rechazadas: Int = 0,
    val montoValidado: Long = 0L,
    val comisionSimulada: Long = 0L
)

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModel(
    repository: VentaRepository,
    session: SessionManager
) : ViewModel() {

    val uiState: StateFlow<MenuUiState> = session.currentUser
        .filterNotNull()
        .flatMapLatest { usuario ->
            val flujoVentas = if (usuario.esEncargado) {
                repository.observarTodasParaEncargado()
            } else {
                repository.observarVentas(usuario.id)
            }
            flujoVentas.map { ventas ->
                val validadasList = ventas.filter { it.estado == EstadoVenta.VALIDADA }
                val montoVal = validadasList.sumOf { it.monto }
                val comision = validadasList.sumOf {
                    TiposServicio.calcularComisionSimulada(it.monto, it.estado)
                }
                MenuUiState(
                    nombre = usuario.nombre,
                    rol = usuario.rol,
                    esEncargado = usuario.esEncargado,
                    total = ventas.size,
                    borradores = ventas.count { it.estado == EstadoVenta.BORRADOR },
                    recibidas = ventas.count { it.estado == EstadoVenta.RECIBIDA },
                    observadas = ventas.count { it.estado == EstadoVenta.OBSERVADA },
                    validadas = validadasList.size,
                    rechazadas = ventas.count { it.estado == EstadoVenta.RECHAZADA },
                    montoValidado = montoVal,
                    comisionSimulada = comision
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MenuUiState())

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { MenuViewModel(container.ventaRepository, container.session) }
        }
    }
}
