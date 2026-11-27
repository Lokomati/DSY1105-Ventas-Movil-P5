@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.dsy1105_004v2026.ui.menu

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dsy1105_004v2026.domain.model.RolUsuario
import com.example.dsy1105_004v2026.ui.components.MenuScaffold
import com.example.dsy1105_004v2026.ui.theme.StatusAmber
import com.example.dsy1105_004v2026.ui.theme.StatusBlue
import com.example.dsy1105_004v2026.ui.theme.StatusGray
import com.example.dsy1105_004v2026.ui.theme.StatusGreen
import com.example.dsy1105_004v2026.ui.theme.StatusOrange
import com.example.dsy1105_004v2026.ui.theme.StatusRed
import com.example.dsy1105_004v2026.util.DateUtils

@Composable
fun MenuScreen(
    vm: MenuViewModel,
    snackbarHostState: SnackbarHostState,
    onVerVentas: () -> Unit,
    onNuevaVenta: () -> Unit,
    onVerConvenios: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val state by vm.uiState.collectAsState()

    MenuScaffold(
        title = if (state.esEncargado) "Panel Administración" else "Menú Comercial",
        subtitle = "${state.nombre} · ${RolUsuario.etiqueta(state.rol)}",
        snackbarHostState = snackbarHostState,
        onLogout = onCerrarSesion
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.esEncargado) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Hola, ${state.nombre}", style = MaterialTheme.typography.headlineMedium)
                    }
                    Text(
                        text = if (state.esEncargado)
                            "Perfil Encargado de Digitación: revisa comprobantes, valida códigos y controla estados."
                        else
                            "Perfil Vendedor: registra ventas, adjunta respaldos y consulta tus comisiones.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (state.esEncargado) {
                Button(onClick = onVerVentas, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.FactCheck, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Gestionar y validar ventas (${state.recibidas} pendientes)")
                }
            } else {
                Button(onClick = onNuevaVenta, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar nueva venta")
                }
                OutlinedButton(onClick = onVerVentas, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Receipt, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Ver mis ventas")
                }
            }

            OutlinedButton(onClick = onVerConvenios, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.MenuBook, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Catálogo de convenios y servicios (API)")
            }

            Text(
                text = if (state.esEncargado) "Resumen global de operaciones" else "Resumen de mis ventas",
                style = MaterialTheme.typography.titleMedium
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ContadorCard("Total", state.total, StatusBlue, Modifier.weight(1f))
                if (state.esEncargado) {
                    ContadorCard("En revisión", state.recibidas, StatusAmber, Modifier.weight(1f))
                } else {
                    ContadorCard("Borradores", state.borradores, StatusGray, Modifier.weight(1f))
                }
            }

            if (!state.esEncargado) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    ContadorCard("Recibidas", state.recibidas, StatusAmber, Modifier.weight(1f))
                    ContadorCard("Observadas", state.observadas, StatusOrange, Modifier.weight(1f))
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    ContadorCard("Observadas", state.observadas, StatusOrange, Modifier.weight(1f))
                    ContadorCard("Rechazadas", state.rechazadas, StatusRed, Modifier.weight(1f))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                ContadorCard("Validadas", state.validadas, StatusGreen, Modifier.weight(1f))
                if (!state.esEncargado) {
                    ContadorCard("Rechazadas", state.rechazadas, StatusRed, Modifier.weight(1f))
                }
            }

            // Tarjeta de Comisiones (simulada) según diagrama ROOM
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (state.esEncargado) "Indicadores financieros validados" else "Comisiones simuladas (5%)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Monto ventas validadas: ${DateUtils.formatClp(state.montoValidado)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Comisión simulada acumulada: ${DateUtils.formatClp(state.comisionSimulada)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = StatusGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ContadorCard(titulo: String, valor: Int, color: Color, modifier: Modifier = Modifier) {
    val animado by animateIntAsState(
        targetValue = valor,
        animationSpec = tween(durationMillis = 800),
        label = "contador"
    )
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.10f)),
        modifier = modifier.animateContentSize()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("$animado", style = MaterialTheme.typography.headlineMedium, color = color)
            Text(titulo, style = MaterialTheme.typography.bodySmall)
        }
    }
}
