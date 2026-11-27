package com.example.dsy1105_004v2026.domain.model

object RolUsuario {
    const val VENDEDOR = "VENDEDOR"
    const val ENCARGADO = "ENCARGADO"

    fun etiqueta(rol: String): String = when (rol) {
        ENCARGADO -> "Encargado de Digitación (Admin)"
        else -> "Vendedor (Equipo Comercial)"
    }
}

object EstadoVenta {
    const val BORRADOR = "Borrador"
    const val RECIBIDA = "Recibida"
    const val OBSERVADA = "Observada"
    const val VALIDADA = "Validada"
    const val RECHAZADA = "Rechazada"

    val todos = listOf(BORRADOR, RECIBIDA, OBSERVADA, VALIDADA, RECHAZADA)
    val paraEncargado = listOf(RECIBIDA, OBSERVADA, VALIDADA, RECHAZADA)
}

data class ConvenioServicio(
    val id: Int,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val condiciones: String,
    val porcentajeComision: Double = 0.05
)

object TiposServicio {
    val lista = listOf(
        "Convenio dental",
        "Servicio automotriz",
        "Servicio veterinario",
        "Otros beneficios"
    )

    val conveniosPorDefecto = listOf(
        ConvenioServicio(
            id = 1,
            nombre = "Plan Dental Preventivo Full",
            categoria = "Convenio dental",
            descripcion = "Evaluación diagnóstica, limpieza ultrasónica y radiografía bite-wing sin copago.",
            condiciones = "Válido presentando código de autorización y comprobante de pago.",
            porcentajeComision = 0.05
        ),
        ConvenioServicio(
            id = 2,
            nombre = "Mantención Automotriz 10.000 km",
            categoria = "Servicio automotriz",
            descripcion = "Cambio de aceite sintético, filtro y revisión multipunto en talleres adheridos.",
            condiciones = "Sujeto a disponibilidad de agenda; requiere boleta o vale timbrado.",
            porcentajeComision = 0.05
        ),
        ConvenioServicio(
            id = 3,
            nombre = "Asistencia Veterinaria Integral",
            categoria = "Servicio veterinario",
            descripcion = "Consulta clínica general, desparasitación y vacuna anual para mascotas.",
            condiciones = "Aplica para perros y gatos inscritos; máximo 2 atenciones anuales.",
            porcentajeComision = 0.05
        ),
        ConvenioServicio(
            id = 4,
            nombre = "Pack Bienestar y Telemedicina",
            categoria = "Otros beneficios",
            descripcion = "Consultas médicas remotas 24/7 y descuentos en farmacias asociadas.",
            condiciones = "Activación inmediata tras validación del encargado de digitación.",
            porcentajeComision = 0.05
        )
    )

    fun calcularComisionSimulada(monto: Long, estado: String): Long =
        if (estado == EstadoVenta.VALIDADA && monto > 0L) (monto * 5L) / 100L else 0L
}
