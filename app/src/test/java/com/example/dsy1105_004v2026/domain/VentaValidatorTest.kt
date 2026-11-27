package com.example.dsy1105_004v2026.domain

import com.example.dsy1105_004v2026.domain.model.EstadoVenta
import com.example.dsy1105_004v2026.domain.model.RolUsuario
import com.example.dsy1105_004v2026.domain.model.SessionUser
import com.example.dsy1105_004v2026.domain.model.TiposServicio
import com.example.dsy1105_004v2026.domain.validation.AuthCodeParser
import com.example.dsy1105_004v2026.domain.validation.LoginValidator
import com.example.dsy1105_004v2026.domain.validation.VentaValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VentaValidatorTest {

    @Test
    fun tipoDeServicioEsObligatorio() {
        assertNotNull(VentaValidator.tipoServicio(""))
        assertNotNull(VentaValidator.tipoServicio("Inventado"))
        assertNull(VentaValidator.tipoServicio("Convenio dental"))
    }

    @Test
    fun fechaObligatoriaValidaYNoFutura() {
        assertNotNull(VentaValidator.fecha(""))
        assertNotNull(VentaValidator.fecha("31/02/2024"))
        assertNotNull(VentaValidator.fecha("1/1/24"))
        assertNotNull(VentaValidator.fecha("01/01/2999"))
        assertNull(VentaValidator.fecha("01/01/2020"))
    }

    @Test
    fun clienteObligatorioSoloLetras() {
        assertNotNull(VentaValidator.cliente(""))
        assertNotNull(VentaValidator.cliente("Al"))
        assertNotNull(VentaValidator.cliente("Ana123"))
        assertNull(VentaValidator.cliente("Ana Pérez"))
    }

    @Test
    fun montoNumericoYMayorACero() {
        listOf("", "0", "-5", "abc", "12.5", "99999999").forEach { m ->
            assertNotNull("monto '" + m + "' deberia fallar", VentaValidator.monto(m))
        }
        assertNull(VentaValidator.monto("1"))
        assertNull(VentaValidator.monto("45000"))
    }

    @Test
    fun codigoObligatorioConFormato() {
        assertNotNull(VentaValidator.codigo(""))
        assertNotNull(VentaValidator.codigo("abc"))
        assertNotNull(VentaValidator.codigo("aut12345"))
        assertNotNull(VentaValidator.codigo("AUT-123"))
        assertNull(VentaValidator.codigo("AUT12345"))
    }

    @Test
    fun observacionesOpcionalesConLimite() {
        assertNull(VentaValidator.observaciones(""))
        assertNull(VentaValidator.observaciones("Texto corto"))
        assertNotNull(VentaValidator.observaciones("x".repeat(201)))
    }

    @Test
    fun respaldoSoloSeExigeAlRegistrar() {
        assertNotNull(VentaValidator.respaldo(null))
        assertNotNull(VentaValidator.respaldo(""))
        assertNull(VentaValidator.respaldo("/ruta/respaldo.jpg"))
    }

    @Test
    fun loginValidaUsuarioYClave() {
        assertNotNull(LoginValidator.validate("", "").userError)
        assertNotNull(LoginValidator.validate("ab", "123456").userError)
        assertNotNull(LoginValidator.validate("vendedor1", "123").passError)
        assertTrue(!LoginValidator.validate("vendedor1", "Vend123!").hasErrors)
    }

    @Test
    fun lectorQrExtraeElCodigo() {
        assertEquals("ABC12345", AuthCodeParser.parse("ABC12345"))
        assertEquals("ABC12345", AuthCodeParser.parse("  abc12345 "))
        assertEquals("QR100234", AuthCodeParser.parse("AUT-QR100234"))
        assertEquals("QR100234", AuthCodeParser.parse("cod: qr100234"))
        assertNull(AuthCodeParser.parse("https://ejemplo.cl"))
        assertNull(AuthCodeParser.parse("hola"))
    }

    @Test
    fun comisionSimuladaSoloSeCalculaEnVentasValidadas() {
        assertEquals(5000L, TiposServicio.calcularComisionSimulada(100000L, EstadoVenta.VALIDADA))
        assertEquals(0L, TiposServicio.calcularComisionSimulada(100000L, EstadoVenta.RECIBIDA))
        assertEquals(0L, TiposServicio.calcularComisionSimulada(100000L, EstadoVenta.RECHAZADA))
    }

    @Test
    fun rolesDeUsuarioDiferencianVendedorYEncargado() {
        val vendedor = SessionUser(1L, "Camila", "vendedor1", RolUsuario.VENDEDOR)
        val admin = SessionUser(3L, "Roberto", "admin1", RolUsuario.ENCARGADO)
        assertFalse(vendedor.esEncargado)
        assertTrue(admin.esEncargado)
    }
}
