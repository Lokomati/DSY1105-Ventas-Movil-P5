package com.example.dsy1105_004v2026.data.local

import android.content.Context
import com.example.dsy1105_004v2026.domain.model.EstadoVenta
import com.example.dsy1105_004v2026.domain.model.RolUsuario
import com.example.dsy1105_004v2026.util.DateUtils
import com.example.dsy1105_004v2026.util.ImageStorage
import com.example.dsy1105_004v2026.util.PasswordHasher

class DatabaseSeeder(
    private val context: Context,
    private val db: AppDatabase
) {
    private companion object {
        const val DIA = 24L * 60 * 60 * 1000
    }

    suspend fun cargarSiEstaVacia() {
        if (db.userDao().contar() > 0) return
        val ahora = System.currentTimeMillis()

        fun usuario(nombre: String, username: String, clave: String, rol: String): UserEntity {
            val sal = PasswordHasher.newSalt()
            return UserEntity(
                nombre = nombre,
                username = username,
                passwordHash = PasswordHasher.hash(clave, sal),
                salt = sal,
                rol = rol
            )
        }

        val v1 = db.userDao().insertar(usuario("Camila Rojas", "vendedor1", "Vend123!", RolUsuario.VENDEDOR))
        val v2 = db.userDao().insertar(usuario("Diego Fuentes", "vendedor2", "Vend456!", RolUsuario.VENDEDOR))
        db.userDao().insertar(usuario("Roberto Méndez", "admin1", "Admin123!", RolUsuario.ENCARGADO))

        suspend fun venta(
            vendedorId: Long,
            vendedorNombre: String,
            codigo: String,
            tipo: String,
            cliente: String,
            monto: Long,
            hace: Int,
            estado: String,
            obs: String = "",
            historialExtra: String = ""
        ) {
            val fecha = ahora - hace * DIA
            val baseHist = "${DateUtils.formatDateTime(fecha)} · $vendedorNombre: Operación registrada ($estado)"
            val historial = if (historialExtra.isBlank()) baseHist else "$baseHist$historialExtra"
            db.ventaDao().insertar(
                VentaEntity(
                    codigoAutorizacion = codigo,
                    vendedorId = vendedorId,
                    vendedorNombre = vendedorNombre,
                    tipoServicio = tipo,
                    fechaOperacion = fecha,
                    cliente = cliente,
                    monto = monto,
                    respaldoUri = ImageStorage.createFakeVoucher(context, codigo, monto),
                    estado = estado,
                    observaciones = obs,
                    historialCambios = historial,
                    createdAt = fecha,
                    updatedAt = fecha
                )
            )
        }

        venta(
            v1, "Camila Rojas", "AUT100001", "Convenio dental", "Ana Pérez Soto",
            45000, 0, EstadoVenta.BORRADOR, "Falta confirmar la fecha con el cliente"
        )
        venta(
            v1, "Camila Rojas", "AUT100002", "Servicio veterinario", "Luis Mora Díaz",
            32000, 2, EstadoVenta.RECIBIDA, "Comprobante adjunto listo para revisión"
        )
        venta(
            v1, "Camila Rojas", "AUT100003", "Servicio automotriz", "Marta Silva Vera",
            78000, 5, EstadoVenta.VALIDADA, "Documentación conforme",
            "${DateUtils.formatDateTime(ahora - 4 * DIA)} · Roberto Méndez (Admin): Aprobada (Validada)"
        )
        venta(
            v1, "Camila Rojas", "AUT100004", "Otros beneficios", "Pedro Gómez Lira",
            29000, 1, EstadoVenta.OBSERVADA, "Foto de boleta poco legible, favor reenviar respaldo",
            "${DateUtils.formatDateTime(ahora - 12 * 3600 * 1000L)} · Roberto Méndez (Admin): Observada · Foto de boleta poco legible"
        )
        venta(
            v2, "Diego Fuentes", "AUT200001", "Convenio dental", "Carla Núñez Rey",
            52000, 1, EstadoVenta.RECIBIDA, "Venta enviada desde terreno"
        )
    }
}
