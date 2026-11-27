package com.example.dsy1105_004v2026.viewmodel

import android.content.Context
import com.example.dsy1105_004v2026.data.local.VentaEntity
import com.example.dsy1105_004v2026.data.repository.ResultadoGuardado
import com.example.dsy1105_004v2026.data.repository.VentaRepository
import com.example.dsy1105_004v2026.data.session.AppMessenger
import com.example.dsy1105_004v2026.data.session.SessionManager
import com.example.dsy1105_004v2026.domain.model.EstadoVenta
import com.example.dsy1105_004v2026.domain.model.RolUsuario
import com.example.dsy1105_004v2026.domain.model.SessionUser
import com.example.dsy1105_004v2026.ui.venta.VentaViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AdminValidacionViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(dispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    val ventaEjemplo = VentaEntity(
        id = 10L,
        codigoAutorizacion = "AUT900100",
        vendedorId = 1L,
        vendedorNombre = "Camila Rojas",
        tipoServicio = "Convenio dental",
        fechaOperacion = System.currentTimeMillis(),
        cliente = "Carlos Muñoz",
        monto = 60000L,
        respaldoUri = "/tmp/comprobante.jpg",
        estado = EstadoVenta.RECIBIDA,
        observaciones = "",
        createdAt = System.currentTimeMillis(),
        updatedAt = System.currentTimeMillis()
    )

    "Encargado de digitación puede aprobar una venta recibida" {
        runTest(dispatcher) {
            val fakeRepo = mockk<VentaRepository>()
            val session = SessionManager().apply {
                login(SessionUser(3L, "Roberto Méndez", "admin1", RolUsuario.ENCARGADO))
            }
            val messenger = AppMessenger()
            val fakeContext = mockk<Context>(relaxed = true)

            coEvery { fakeRepo.obtener(10L) } returns ventaEjemplo
            coEvery {
                fakeRepo.validarOperacion(10L, EstadoVenta.VALIDADA, "Todo correcto", "Roberto Méndez")
            } returns ResultadoGuardado.Ok(10L)

            val vm = VentaViewModel(10L, null, fakeContext, fakeRepo, session, messenger)
            advanceUntilIdle()

            vm.onObservacionAdminChange("Todo correcto")
            vm.aprobarVenta()
            advanceUntilIdle()

            vm.uiState.value.guardadoExitosamente shouldBe true
            coVerify {
                fakeRepo.validarOperacion(10L, EstadoVenta.VALIDADA, "Todo correcto", "Roberto Méndez")
            }
        }
    }

    "Encargado no puede rechazar sin ingresar observación" {
        runTest(dispatcher) {
            val fakeRepo = mockk<VentaRepository>()
            val session = SessionManager().apply {
                login(SessionUser(3L, "Roberto Méndez", "admin1", RolUsuario.ENCARGADO))
            }
            val messenger = AppMessenger()
            val fakeContext = mockk<Context>(relaxed = true)

            coEvery { fakeRepo.obtener(10L) } returns ventaEjemplo

            val vm = VentaViewModel(10L, null, fakeContext, fakeRepo, session, messenger)
            advanceUntilIdle()

            vm.onObservacionAdminChange("")
            vm.rechazarVenta()
            advanceUntilIdle()

            vm.uiState.value.observacionAdminError shouldNotBe null
            vm.uiState.value.guardadoExitosamente shouldBe false
        }
    }
})
