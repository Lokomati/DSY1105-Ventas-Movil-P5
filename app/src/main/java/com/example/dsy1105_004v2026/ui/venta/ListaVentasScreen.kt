@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.dsy1105_004v2026.ui.venta

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dsy1105_004v2026.data.local.VentaEntity
import com.example.dsy1105_004v2026.domain.model.EstadoVenta
import com.example.dsy1105_004v2026.domain.model.TiposServicio
import com.example.dsy1105_004v2026.ui.components.DetailScaffold
import com.example.dsy1105_004v2026.ui.components.EstadoChip
import com.example.dsy1105_004v2026.ui.theme.StatusGreen
import com.example.dsy1105_004v2026.util.DateUtils

@Composable
fun ListaVentasScreen(
    vm: ListaVentasViewModel,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onNuevaVenta: () -> Unit,
    onAbrirVenta: (Long) -> Unit
) {
    val state by vm.uiState.collectAsState()

    val estadosDisponibles = if (state.esEncargado) {
        listOf("Todos") + EstadoVenta.paraEncargado
    } else {
        listOf("Todos") + EstadoVenta.todos
    }

    DetailScaffold(
        title = if (state.esEncargado) "Validación de ventas (Admin)" else "Mis ventas",
        onBack = onBack,
        snackbarHostState = snackbarHostState,
        floatingActionButton = {
            if (!state.esEncargado) {
                ExtendedFloatingActionButton(
                    onClick = onNuevaVenta,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Nueva venta") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Buscador y filtros (Encargado de digitación y Vendedor)
            OutlinedTextField(
                value = state.busqueda,
                onValueChange = vm::onBusquedaChange,
                label = {
                    Text(
                        if (state.esEncargado) "Buscar código, cliente o vendedor"
                        else "Buscar por código o cliente"
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.busqueda.isNotEmpty()) {
                        IconButton(onClick = { vm.onBusquedaChange("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                estadosDisponibles.forEach { est ->
                    FilterChip(
                        selected = state.filtroEstado == est,
                        onClick = { vm.onFiltroEstadoChange(est) },
                        label = { Text(est) }
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            when {
                state.cargando -> Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) { CircularProgressIndicator() }

                state.ventasFiltradas.isEmpty() -> Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Filled.Receipt,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("No se encontraron ventas con ese filtro", style = MaterialTheme.typography.bodyLarge)
                }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { Spacer(Modifier.size(4.dp)) }
                    items(state.ventasFiltradas, key = { it.id }) { venta ->
                        VentaCard(
                            venta = venta,
                            mostrarVendedor = state.esEncargado,
                            onClick = { onAbrirVenta(venta.id) }
                        )
                    }
                    item { Spacer(Modifier.size(88.dp)) }
                }
            }
        }
    }
}

@Composable
private fun VentaCard(
    venta: VentaEntity,
    mostrarVendedor: Boolean,
    onClick: () -> Unit
) {
    val comision = TiposServicio.calcularComisionSimulada(venta.monto, venta.estado)
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(venta.codigoAutorizacion, style = MaterialTheme.typography.titleMedium)
                Text(venta.cliente, style = MaterialTheme.typography.bodyMedium)
                if (mostrarVendedor && venta.vendedorNombre.isNotBlank()) {
                    Text(
                        "Vendedor: ${venta.vendedorNombre}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    "${venta.tipoServicio} · ${DateUtils.formatDate(venta.fechaOperacion)}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (comision > 0L) {
                    Text(
                        "Comisión simulada: ${DateUtils.formatClp(comision)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    DateUtils.formatClp(venta.monto),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                EstadoChip(venta.estado)
            }
        }
    }
}
