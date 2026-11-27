package com.example.dsy1105_004v2026.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.dsy1105_004v2026.data.repository.ConvenioRepository
import com.example.dsy1105_004v2026.data.repository.ResultadoConvenios
import com.example.dsy1105_004v2026.domain.model.ConvenioServicio
import com.example.dsy1105_004v2026.ui.convenios.ConveniosScreen
import com.example.dsy1105_004v2026.ui.convenios.ConveniosViewModel
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Rule
import org.junit.Test

class ConveniosScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun el_nombre_del_convenio_debe_aparecer_en_pantalla() {
        val fakeConvenios = listOf(
            ConvenioServicio(
                id = 1,
                nombre = "Plan Dental Preventivo Full",
                categoria = "Convenio dental",
                descripcion = "Evaluación diagnóstica sin copago",
                condiciones = "Válido con comprobante"
            ),
            ConvenioServicio(
                id = 2,
                nombre = "Mantención Automotriz 10.000 km",
                categoria = "Servicio automotriz",
                descripcion = "Cambio de aceite sintético",
                condiciones = "Sujeto a agenda"
            )
        )

        val fakeRepository = mockk<ConvenioRepository>()
        coEvery { fakeRepository.obtenerConvenios() } returns ResultadoConvenios(
            convenios = fakeConvenios,
            desdeApi = true,
            detalleOrigen = "Conectado a API REST"
        )

        val fakeViewModel = ConveniosViewModel(fakeRepository)

        composeRule.setContent {
            ConveniosScreen(
                vm = fakeViewModel,
                esVendedor = true,
                snackbarHostState = SnackbarHostState(),
                onBack = {},
                onSeleccionarConvenioParaVenta = {}
            )
        }

        composeRule.waitUntil(timeoutMillis = 10000) {
            composeRule.onAllNodes(
                hasText("Plan Dental Preventivo Full")
            ).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Plan Dental Preventivo Full").assertIsDisplayed()
        composeRule.onNodeWithText("Mantención Automotriz 10.000 km").assertIsDisplayed()
    }
}
