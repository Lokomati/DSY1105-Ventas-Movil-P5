package com.example.dsy1105_004v2026.data.repository

import com.example.dsy1105_004v2026.data.remote.ApiService
import com.example.dsy1105_004v2026.data.remote.RetrofitInstance
import com.example.dsy1105_004v2026.domain.model.ConvenioServicio
import com.example.dsy1105_004v2026.domain.model.TiposServicio

data class ResultadoConvenios(
    val convenios: List<ConvenioServicio>,
    val desdeApi: Boolean,
    val detalleOrigen: String
)

class ConvenioRepository(
    private val apiService: ApiService = RetrofitInstance.api
) {
    suspend fun obtenerConvenios(): ResultadoConvenios {
        return try {
            val remotos = apiService.getConveniosPosts().take(8)
            val baseCatalogo = TiposServicio.conveniosPorDefecto
            val mapeados = if (remotos.isEmpty()) {
                baseCatalogo
            } else {
                remotos.mapIndexed { index, dto ->
                    val plantilla = baseCatalogo[index % baseCatalogo.size]
                    val sufijoPlan = if (index < baseCatalogo.size) "Estándar" else "Plus"
                    ConvenioServicio(
                        id = dto.id,
                        nombre = "${plantilla.nombre} ($sufijoPlan #${dto.id})",
                        categoria = plantilla.categoria,
                        descripcion = "${plantilla.descripcion} [Ref. API: ${dto.title.take(40)}]",
                        condiciones = plantilla.condiciones,
                        porcentajeComision = plantilla.porcentajeComision
                    )
                }
            }
            ResultadoConvenios(
                convenios = mapeados,
                desdeApi = true,
                detalleOrigen = "Conectado a API REST (${mapeados.size} convenios cargados)"
            )
        } catch (e: Exception) {
            ResultadoConvenios(
                convenios = TiposServicio.conveniosPorDefecto,
                desdeApi = false,
                detalleOrigen = "Modo respaldo local (sin conexión a API externa)"
            )
        }
    }
}
