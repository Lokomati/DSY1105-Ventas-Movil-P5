package com.example.dsy1105_004v2026.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface VentaDao {
    @Insert
    suspend fun insertar(venta: VentaEntity): Long

    @Update
    suspend fun actualizar(venta: VentaEntity)

    @Query("SELECT * FROM ventas WHERE vendedorId = :vendedorId ORDER BY updatedAt DESC")
    fun observarPorVendedor(vendedorId: Long): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE estado != 'Borrador' ORDER BY updatedAt DESC")
    fun observarTodasParaEncargado(): Flow<List<VentaEntity>>

    @Query("SELECT * FROM ventas WHERE id = :id")
    suspend fun buscarPorId(id: Long): VentaEntity?

    @Query("SELECT COUNT(*) FROM ventas WHERE codigoAutorizacion = :codigo AND id != :excluirId")
    suspend fun contarPorCodigo(codigo: String, excluirId: Long): Int
}
