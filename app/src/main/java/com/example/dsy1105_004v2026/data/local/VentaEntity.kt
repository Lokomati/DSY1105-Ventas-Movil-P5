package com.example.dsy1105_004v2026.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ventas",
    indices = [Index("codigoAutorizacion"), Index("vendedorId")]
)
data class VentaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigoAutorizacion: String,
    val vendedorId: Long,
    val vendedorNombre: String = "",
    val tipoServicio: String,
    val fechaOperacion: Long,
    val cliente: String,
    val monto: Long,
    val respaldoUri: String?,
    val estado: String,
    val observaciones: String,
    val historialCambios: String = "",
    val createdAt: Long,
    val updatedAt: Long
)
