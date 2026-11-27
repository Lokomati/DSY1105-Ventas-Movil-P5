package com.example.dsy1105_004v2026.domain.validation

import com.example.dsy1105_004v2026.domain.model.TiposServicio
import com.example.dsy1105_004v2026.util.DateUtils

object VentaValidator {

    const val MONTO_MAXIMO = 10_000_000L
    const val OBSERVACIONES_MAXIMO = 200

    private val nombreRegex = Regex("^[\\p{L} .'-]{3,60}$")
    private val codigoRegex = Regex("^[A-Z0-9]{6,12}$")
    private val soloDigitos = Regex("^\\d+$")

    fun tipoServicio(valor: String): String? =
        if (valor !in TiposServicio.lista) "Selecciona un tipo de convenio o servicio" else null

    fun fecha(valor: String, ahora: Long = System.currentTimeMillis()): String? {
        if (valor.isBlank()) return "Ingresa la fecha de la operación"
        val fecha = DateUtils.parseDate(valor) ?: return "Fecha inválida. Usa el formato dd/MM/aaaa"
        return if (fecha > ahora) "La fecha no puede ser futura" else null
    }

    fun cliente(valor: String): String? = when {
        valor.isBlank() -> "Ingresa el nombre del cliente ficticio"
        !nombreRegex.matches(valor.trim()) -> "Solo letras, mínimo 3 caracteres"
        else -> null
    }

    fun monto(valor: String): String? {
        val texto = valor.trim()
        if (texto.isEmpty()) return "Ingresa el monto de la venta"
        if (!soloDigitos.matches(texto)) return "Solo números enteros, sin puntos ni signos"
        val numero = texto.toLongOrNull()
        return when {
            numero == null || numero > MONTO_MAXIMO -> "El monto máximo es $10.000.000"
            numero <= 0L -> "El monto debe ser mayor a 0"
            else -> null
        }
    }

    fun codigo(valor: String): String? = when {
        valor.isBlank() -> "Ingresa o escanea el código de autorización"
        !codigoRegex.matches(valor.trim()) -> "6 a 12 caracteres: mayúsculas y números"
        else -> null
    }

    fun observaciones(valor: String): String? =
        if (valor.trim().length > OBSERVACIONES_MAXIMO) "Máximo $OBSERVACIONES_MAXIMO caracteres" else null

    fun respaldo(ruta: String?): String? =
        if (ruta.isNullOrBlank()) "Adjunta un respaldo fotográfico de prueba" else null
}

data class LoginErrors(val userError: String? = null, val passError: String? = null) {
    val hasErrors: Boolean get() = userError != null || passError != null
}

object LoginValidator {
    fun validate(username: String, password: String): LoginErrors {
        val userError = when {
            username.isBlank() -> "Ingresa tu usuario"
            username.trim().length < 3 -> "El usuario debe tener al menos 3 caracteres"
            else -> null
        }
        val passError = when {
            password.isBlank() -> "Ingresa tu contraseña"
            password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            else -> null
        }
        return LoginErrors(userError, passError)
    }
}

object AuthCodeParser {
    private val exact = Regex("^[A-Z0-9]{6,12}$")
    private val prefixed = Regex("(?:AUT|COD|CODIGO)[-:= ]*([A-Z0-9]{6,12})")

    fun parse(raw: String): String? {
        val text = raw.trim().uppercase()
        if (exact.matches(text)) return text
        return prefixed.find(text)?.groupValues?.get(1)
    }
}
