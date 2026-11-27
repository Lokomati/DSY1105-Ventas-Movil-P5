package com.example.dsy1105_004v2026.ui.venta

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dsy1105_004v2026.AppContainer
import com.example.dsy1105_004v2026.data.local.VentaEntity
import com.example.dsy1105_004v2026.data.repository.ResultadoGuardado
import com.example.dsy1105_004v2026.data.repository.VentaRepository
import com.example.dsy1105_004v2026.data.session.AppMessenger
import com.example.dsy1105_004v2026.data.session.SessionManager
import com.example.dsy1105_004v2026.domain.model.EstadoVenta
import com.example.dsy1105_004v2026.domain.model.TiposServicio
import com.example.dsy1105_004v2026.domain.validation.AuthCodeParser
import com.example.dsy1105_004v2026.domain.validation.VentaValidator
import com.example.dsy1105_004v2026.util.DateUtils
import com.example.dsy1105_004v2026.util.ImageResult
import com.example.dsy1105_004v2026.util.ImageStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


data class VentaUiState(
    val tipoServicio: String = "",
    val fechaOperacion: String = "",
    val cliente: String = "",
    val monto: String = "",
    val codigoAutorizacion: String = "",
    val respaldoUri: String? = null,
    val estado: String = EstadoVenta.BORRADOR,
    val observaciones: String = "",
    val observacionAdmin: String = "",
    val vendedorNombre: String = "",
    val historialCambios: String = "",
    val tipoServicioError: String? = null,
    val fechaError: String? = null,
    val clienteError: String? = null,
    val montoError: String? = null,
    val codigoError: String? = null,
    val respaldoError: String? = null,
    val observacionesError: String? = null,
    val observacionAdminError: String? = null,
    val cargando: Boolean = false,
    val procesandoImagen: Boolean = false,
    val guardando: Boolean = false,
    val guardadoExitosamente: Boolean = false,
    val esEdicion: Boolean = false,
    val esEncargado: Boolean = false,
    val soloLectura: Boolean = false,
    val noDisponible: Boolean = false
) {
    val comisionSimulada: Long
        get() {
            val m = monto.trim().toLongOrNull() ?: 0L
            return if (m > 0L) (m * 5L) / 100L else 0L
        }

    val codigoFormatoValido: Boolean
        get() = VentaValidator.codigo(codigoAutorizacion) == null
}

class VentaViewModel(
    private val ventaId: Long?,
    private val tipoInicial: String?,
    private val appContext: Context,
    private val repository: VentaRepository,
    private val session: SessionManager,
    private val messenger: AppMessenger
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        VentaUiState(
            tipoServicio = tipoInicial?.takeIf { it in TiposServicio.lista }.orEmpty(),
            fechaOperacion = DateUtils.formatDate(System.currentTimeMillis()),
            esEdicion = ventaId != null,
            esEncargado = session.currentUser.value?.esEncargado == true,
            cargando = ventaId != null
        )
    )
    val uiState: StateFlow<VentaUiState> = _uiState.asStateFlow()

    private var creadaEn = 0L

    private val archivosNuevos = mutableSetOf<String>()
    private var terminado = false

    init {
        if (ventaId != null) cargarVenta(ventaId)
    }

    private fun cargarVenta(id: Long) {
        viewModelScope.launch {
            val usuario = session.currentUser.value
            val venta = repository.obtener(id)
            val permitido = usuario != null && venta != null &&
                (usuario.esEncargado || venta.vendedorId == usuario.id)
            if (!permitido) {
                _uiState.update { it.copy(cargando = false, noDisponible = true) }
                return@launch
            }
            creadaEn = venta!!.createdAt
            val bloqueadoVendedor = !usuario!!.esEncargado &&
                (venta.estado == EstadoVenta.VALIDADA || venta.estado == EstadoVenta.RECHAZADA)
            _uiState.update {
                it.copy(
                    cargando = false,
                    tipoServicio = venta.tipoServicio,
                    fechaOperacion = DateUtils.formatDate(venta.fechaOperacion),
                    cliente = venta.cliente,
                    monto = venta.monto.toString(),
                    codigoAutorizacion = venta.codigoAutorizacion,
                    respaldoUri = venta.respaldoUri,
                    estado = venta.estado,
                    observaciones = venta.observaciones,
                    observacionAdmin = if (usuario.esEncargado) venta.observaciones else "",
                    vendedorNombre = venta.vendedorNombre,
                    historialCambios = venta.historialCambios,
                    esEncargado = usuario.esEncargado,
                    soloLectura = usuario.esEncargado || bloqueadoVendedor
                )
            }
        }
    }

    fun onTipoChange(valor: String) =
        _uiState.update { it.copy(tipoServicio = valor, tipoServicioError = VentaValidator.tipoServicio(valor)) }

    fun onFechaChange(valor: String) =
        _uiState.update { it.copy(fechaOperacion = valor, fechaError = VentaValidator.fecha(valor)) }

    fun onClienteChange(valor: String) =
        _uiState.update { it.copy(cliente = valor, clienteError = VentaValidator.cliente(valor)) }

    fun onMontoChange(valor: String) =
        _uiState.update { it.copy(monto = valor.trim(), montoError = VentaValidator.monto(valor)) }

    fun onCodigoChange(valor: String) {
        val codigo = valor.uppercase().trim()
        _uiState.update { it.copy(codigoAutorizacion = codigo, codigoError = VentaValidator.codigo(codigo)) }
    }

    fun onObservacionesChange(valor: String) =
        _uiState.update { it.copy(observaciones = valor, observacionesError = VentaValidator.observaciones(valor)) }

    fun onObservacionAdminChange(valor: String) =
        _uiState.update { it.copy(observacionAdmin = valor, observacionAdminError = VentaValidator.observaciones(valor)) }

    fun onImagenSeleccionada(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(procesandoImagen = true) }
            val resultado = withContext(Dispatchers.IO) { ImageStorage.saveRespaldo(appContext, uri) }
            _uiState.update { it.copy(procesandoImagen = false) }
            when (resultado) {
                is ImageResult.Saved -> reemplazarRespaldo(resultado.path)
                is ImageResult.Rejected -> {
                    _uiState.update { it.copy(respaldoError = resultado.reason) }
                    messenger.show(resultado.reason)
                }
            }
        }
    }

    fun onQuitarImagen() = reemplazarRespaldo(null)

    private fun reemplazarRespaldo(nuevaRuta: String?) {
        val anterior = _uiState.value.respaldoUri
        if (anterior != null && anterior in archivosNuevos) {
            ImageStorage.deleteFile(anterior)
            archivosNuevos.remove(anterior)
        }
        if (nuevaRuta != null) archivosNuevos.add(nuevaRuta)
        _uiState.update { it.copy(respaldoUri = nuevaRuta, respaldoError = null) }
    }

    fun onPermisoCamaraDenegado() {
        messenger.show("Permiso de cámara denegado. Actívalo en Ajustes del teléfono para usar esta función")
    }

    fun onQrLeido(texto: String) {
        val codigo = AuthCodeParser.parse(texto)
        if (codigo == null) {
            _uiState.update { it.copy(codigoError = "El QR leído no contiene un código de autorización") }
            messenger.show("El QR no contiene un código válido")
            return
        }
        onCodigoChange(codigo)
        messenger.show("Código escaneado: $codigo")
        viewModelScope.launch {
            if (repository.codigoRepetido(codigo, ventaId ?: 0L)) {
                _uiState.update { it.copy(codigoError = "Este código ya está registrado en otra venta") }
            }
        }
    }

    fun guardarBorrador() = guardar(EstadoVenta.BORRADOR)

    fun registrar() = guardar(EstadoVenta.RECIBIDA)

    // Acciones del Encargado de Digitación (Admin)
    fun aprobarVenta() = validarComoEncargado(EstadoVenta.VALIDADA)
    fun observarVenta() = validarComoEncargado(EstadoVenta.OBSERVADA)
    fun rechazarVenta() = validarComoEncargado(EstadoVenta.RECHAZADA)

    private fun validarComoEncargado(nuevoEstado: String) {
        val id = ventaId ?: return
        val usuario = session.currentUser.value ?: return
        if (!usuario.esEncargado || _uiState.value.guardando) return

        val obs = _uiState.value.observacionAdmin.trim()
        if ((nuevoEstado == EstadoVenta.OBSERVADA || nuevoEstado == EstadoVenta.RECHAZADA) && obs.isBlank()) {
            _uiState.update {
                it.copy(observacionAdminError = "Ingresa una observación explicando el motivo")
            }
            messenger.show("Debes registrar una observación para observar o rechazar")
            return
        }
        if (obs.length > VentaValidator.OBSERVACIONES_MAXIMO) {
            _uiState.update {
                it.copy(observacionAdminError = "Máximo ${VentaValidator.OBSERVACIONES_MAXIMO} caracteres")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, observacionAdminError = null) }
            when (val res = repository.validarOperacion(id, nuevoEstado, obs, usuario.nombre)) {
                is ResultadoGuardado.Ok -> {
                    terminado = true
                    _uiState.update { it.copy(guardando = false, guardadoExitosamente = true) }
                    messenger.show("Operación actualizada a: $nuevoEstado")
                }
                is ResultadoGuardado.Rechazado -> {
                    _uiState.update { it.copy(guardando = false, observacionAdminError = res.mensaje) }
                    messenger.show(res.mensaje)
                }
                ResultadoGuardado.CodigoDuplicado -> {
                    _uiState.update { it.copy(guardando = false) }
                }
            }
        }
    }

    private fun guardar(estadoDestino: String) {
        val usuario = session.currentUser.value ?: return
        val actual = _uiState.value
        if (actual.guardando || actual.soloLectura) return

        val validado = validarTodo(actual, exigirRespaldo = estadoDestino == EstadoVenta.RECIBIDA)
        if (validado.hayErrores()) {
            _uiState.value = validado
            messenger.show("Revisa los campos marcados")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            val ahora = System.currentTimeMillis()
            val venta = VentaEntity(
                id = ventaId ?: 0L,
                codigoAutorizacion = actual.codigoAutorizacion.trim(),
                vendedorId = usuario.id,
                vendedorNombre = usuario.nombre,
                tipoServicio = actual.tipoServicio,
                fechaOperacion = DateUtils.parseDate(actual.fechaOperacion) ?: ahora,
                cliente = actual.cliente.trim(),
                monto = actual.monto.trim().toLongOrNull() ?: 0L,
                respaldoUri = actual.respaldoUri,
                estado = estadoDestino,
                observaciones = actual.observaciones.trim(),
                historialCambios = actual.historialCambios,
                createdAt = if (creadaEn != 0L) creadaEn else ahora,
                updatedAt = ahora
            )
            when (val resultado = repository.guardar(venta)) {
                is ResultadoGuardado.Ok -> {
                    terminado = true
                    _uiState.update { it.copy(guardando = false, guardadoExitosamente = true) }
                    messenger.show(
                        if (estadoDestino == EstadoVenta.RECIBIDA) "Venta enviada a revisión" else "Borrador guardado"
                    )
                }
                ResultadoGuardado.CodigoDuplicado -> {
                    _uiState.update {
                        it.copy(guardando = false, codigoError = "Este código ya está registrado en otra venta")
                    }
                    messenger.show("Código de autorización duplicado")
                }
                is ResultadoGuardado.Rechazado -> {
                    _uiState.update { it.copy(guardando = false) }
                    messenger.show(resultado.mensaje)
                }
            }
        }
    }

    private fun validarTodo(s: VentaUiState, exigirRespaldo: Boolean): VentaUiState = s.copy(
        tipoServicioError = VentaValidator.tipoServicio(s.tipoServicio),
        fechaError = VentaValidator.fecha(s.fechaOperacion),
        clienteError = VentaValidator.cliente(s.cliente),
        montoError = VentaValidator.monto(s.monto),
        codigoError = VentaValidator.codigo(s.codigoAutorizacion),
        observacionesError = VentaValidator.observaciones(s.observaciones),
        respaldoError = if (exigirRespaldo) VentaValidator.respaldo(s.respaldoUri) else null
    )

    private fun VentaUiState.hayErrores(): Boolean = listOf(
        tipoServicioError, fechaError, clienteError, montoError,
        codigoError, respaldoError, observacionesError
    ).any { it != null }

    override fun onCleared() {
        if (!terminado) archivosNuevos.forEach { ImageStorage.deleteFile(it) }
        super.onCleared()
    }

    companion object {
        fun factory(container: AppContainer, ventaId: Long?, tipoInicial: String? = null) = viewModelFactory {
            initializer {
                VentaViewModel(
                    ventaId,
                    tipoInicial,
                    container.appContext,
                    container.ventaRepository,
                    container.session,
                    container.messenger
                )
            }
        }
    }
}
