package com.example.dsy1105_004v2026.data.repository

import com.example.dsy1105_004v2026.data.local.VentaDao
import com.example.dsy1105_004v2026.data.local.VentaEntity
import com.example.dsy1105_004v2026.domain.model.EstadoVenta
import com.example.dsy1105_004v2026.util.DateUtils
import kotlinx.coroutines.flow.Flow

sealed interface ResultadoGuardado {
    data class Ok(val id: Long) : ResultadoGuardado
    data object CodigoDuplicado : ResultadoGuardado
    data class Rechazado(val mensaje: String) : ResultadoGuardado
}

class VentaRepository(private val ventaDao: VentaDao) {

    fun observarVentas(vendedorId: Long): Flow<List<VentaEntity>> =
        ventaDao.observarPorVendedor(vendedorId)

    fun observarTodasParaEncargado(): Flow<List<VentaEntity>> =
        ventaDao.observarTodasParaEncargado()

    suspend fun obtener(id: Long): VentaEntity? = ventaDao.buscarPorId(id)

    suspend fun codigoRepetido(codigo: String, excluirId: Long = 0L): Boolean =
        codigo.isNotBlank() && ventaDao.contarPorCodigo(codigo.trim(), excluirId) > 0

    suspend fun guardar(venta: VentaEntity): ResultadoGuardado {
        var historialPrevio = ""
        if (venta.id != 0L) {
            val existente = ventaDao.buscarPorId(venta.id)
                ?: return ResultadoGuardado.Rechazado("La venta no existe")
            if (existente.vendedorId != venta.vendedorId) {
                return ResultadoGuardado.Rechazado("No puedes modificar ventas de otro vendedor")
            }
            if (existente.estado == EstadoVenta.VALIDADA || existente.estado == EstadoVenta.RECHAZADA) {
                return ResultadoGuardado.Rechazado("Una venta ${existente.estado.lowercase()} no se puede modificar")
            }
            historialPrevio = existente.historialCambios
        }
        if (codigoRepetido(venta.codigoAutorizacion, venta.id)) {
            return ResultadoGuardado.CodigoDuplicado
        }

        val ahora = System.currentTimeMillis()
        val autor = venta.vendedorNombre.ifBlank { "Vendedor" }
        val accion = if (venta.id == 0L) "Creada (${venta.estado})" else "Actualizada (${venta.estado})"
        val entradaHistorial = "${DateUtils.formatDateTime(ahora)} · $autor: $accion"
        val nuevoHistorial = listOf(historialPrevio, entradaHistorial)
            .filter { it.isNotBlank() }
            .joinToString("\n")

        val aGuardar = venta.copy(
            codigoAutorizacion = venta.codigoAutorizacion.trim(),
            historialCambios = nuevoHistorial,
            updatedAt = ahora
        )
        return if (venta.id == 0L) {
            ResultadoGuardado.Ok(ventaDao.insertar(aGuardar.copy(createdAt = ahora)))
        } else {
            ventaDao.actualizar(aGuardar)
            ResultadoGuardado.Ok(venta.id)
        }
    }

    suspend fun validarOperacion(
        ventaId: Long,
        nuevoEstado: String,
        observacion: String,
        nombreEncargado: String
    ): ResultadoGuardado {
        if (nuevoEstado !in listOf(EstadoVenta.VALIDADA, EstadoVenta.OBSERVADA, EstadoVenta.RECHAZADA)) {
            return ResultadoGuardado.Rechazado("Estado de validación no permitido")
        }
        val obsLimpia = observacion.trim()
        if ((nuevoEstado == EstadoVenta.OBSERVADA || nuevoEstado == EstadoVenta.RECHAZADA) && obsLimpia.isBlank()) {
            return ResultadoGuardado.Rechazado("Debes registrar una observación al observar o rechazar")
        }
        if (obsLimpia.length > 200) {
            return ResultadoGuardado.Rechazado("La observación no puede superar 200 caracteres")
        }

        val existente = ventaDao.buscarPorId(ventaId)
            ?: return ResultadoGuardado.Rechazado("La venta no existe")

        if (existente.estado == EstadoVenta.VALIDADA || existente.estado == EstadoVenta.RECHAZADA) {
            return ResultadoGuardado.Rechazado("Una venta ${existente.estado.lowercase()} no se puede volver a validar")
        }

        val ahora = System.currentTimeMillis()
        val detalleObs = if (obsLimpia.isNotBlank()) " · $obsLimpia" else ""
        val entrada = "${DateUtils.formatDateTime(ahora)} · $nombreEncargado (Admin): $nuevoEstado$detalleObs"
        val nuevoHistorial = listOf(existente.historialCambios, entrada)
            .filter { it.isNotBlank() }
            .joinToString("\n")

        val actualizada = existente.copy(
            estado = nuevoEstado,
            observaciones = obsLimpia.ifBlank { existente.observaciones },
            historialCambios = nuevoHistorial,
            updatedAt = ahora
        )
        ventaDao.actualizar(actualizada)
        return ResultadoGuardado.Ok(ventaId)
        }
    }