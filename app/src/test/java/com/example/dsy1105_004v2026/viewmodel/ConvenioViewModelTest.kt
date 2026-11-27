package com.example.dsy1105_004v2026.viewmodel

import com.example.dsy1105_004v2026.data.repository.ConvenioRepository
import com.example.dsy1105_004v2026.data.repository.ResultadoConvenios
import com.example.dsy1105_004v2026.domain.model.ConvenioServicio
import com.example.dsy1105_004v2026.ui.convenios.ConveniosViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ConvenioViewModelTest : StringSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(dispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    "convenioList debe contener los convenios esperados después de cargarConvenios()" {
        runTest(dispatcher) {
            val fakeConvenios = listOf(
                ConvenioServicio(
                    id = 1,
                    nombre = "Plan Dental Preventivo",
                    categoria = "Convenio dental",
                    descripcion = "Limpieza y evaluación",
                    condiciones = "Con código de autorización"
                ),
                ConvenioServicio(
                    id = 2,
                    nombre = "Mantención Automotriz",
                    categoria = "Servicio automotriz",
                    descripcion = "Cambio de aceite",
                    condiciones = "Requiere comprobante"
                )
            )

            val fakeRepository = mockk<ConvenioRepository>()

            coEvery { fakeRepository.obtenerConvenios() } returns ResultadoConvenios(
                convenios = fakeConvenios,
                desdeApi = true,
                detalleOrigen = "Conectado a API REST"
            )

            val testViewModel = ConveniosViewModel(fakeRepository)

            advanceUntilIdle()

            testViewModel.convenioList.value shouldContainExactly fakeConvenios
            testViewModel.uiState.value.desdeApi shouldBe true
        }
    }
})
