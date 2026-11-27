@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.dsy1105_004v2026.ui.convenios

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dsy1105_004v2026.domain.model.ConvenioServicio
import com.example.dsy1105_004v2026.domain.model.TiposServicio
import com.example.dsy1105_004v2026.ui.components.DetailScaffold
import com.example.dsy1105_004v2026.ui.theme.StatusGreen
import com.example.dsy1105_004v2026.ui.theme.StatusOrange

@Composable
fun ConveniosScreen(
    vm: ConveniosViewModel,
    esVendedor: Boolean,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onSeleccionarConvenioParaVenta: (String) -> Unit
) {
    val state by vm.uiState.collectAsState()
    val categorias = listOf("Todos") + TiposServicio.lista
    val filtrados = if (state.categoriaSeleccionada == "Todos") {
        state.convenios
    } else {
        state.convenios.filter { it.categoria == state.categoriaSeleccionada }
    }

    DetailScaffold(
        title = "Catálogo de convenios (API)",
        onBack = onBack,
        snackbarHostState = snackbarHostState
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Banner de estado de conexión API REST
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (state.desdeApi) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                            contentDescription = null,
                            tint = if (state.desdeApi) StatusGreen else StatusOrange
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = state.detalleOrigen.ifBlank { "Consultando API REST..." },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedButton(onClick = vm::cargarConvenios, enabled = !state.cargando) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sincronizar")
                    }
                }
            }

            // Filtros por categoría de convenio
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categorias.forEach { cat ->
                    FilterChip(
                        selected = state.categoriaSeleccionada == cat,
                        onClick = { vm.seleccionarCategoria(cat) },
                        label = { Text(cat) }
                    )
                }
            }

            if (state.cargando) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(8.dp))
                    Text("Consultando servicio externo...")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtrados, key = { it.id }) { convenio ->
                        ConvenioCard(
                            convenio = convenio,
                            esVendedor = esVendedor,
                            onSeleccionar = { onSeleccionarConvenioParaVenta(convenio.categoria) }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ConvenioCard(
    convenio: ConvenioServicio,
    esVendedor: Boolean,
    onSeleccionar: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ID #${convenio.id} · ${convenio.categoria}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Comisión: ${(convenio.porcentajeComision * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(convenio.nombre, style = MaterialTheme.typography.titleMedium)
            Text(convenio.descripcion, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "Condiciones: ${convenio.condiciones}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (esVendedor) {
                Spacer(Modifier.height(4.dp))
                Button(onClick = onSeleccionar, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Seleccionar convenio para venta")
                }
            }
        }
    }
}
