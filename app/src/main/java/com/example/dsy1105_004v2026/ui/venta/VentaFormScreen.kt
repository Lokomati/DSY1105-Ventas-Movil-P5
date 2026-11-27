@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.dsy1105_004v2026.ui.venta

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.dsy1105_004v2026.domain.model.EstadoVenta
import com.example.dsy1105_004v2026.domain.model.TiposServicio
import com.example.dsy1105_004v2026.ui.components.DetailScaffold
import com.example.dsy1105_004v2026.ui.components.DropdownField
import com.example.dsy1105_004v2026.ui.components.ErrorLine
import com.example.dsy1105_004v2026.ui.components.EstadoChip
import com.example.dsy1105_004v2026.ui.components.QrScannerOverlay
import com.example.dsy1105_004v2026.ui.components.ValidatedTextField
import com.example.dsy1105_004v2026.ui.components.rememberCameraAction
import com.example.dsy1105_004v2026.ui.theme.StatusGreen
import com.example.dsy1105_004v2026.ui.theme.StatusOrange
import com.example.dsy1105_004v2026.ui.theme.StatusRed
import com.example.dsy1105_004v2026.util.DateUtils
import com.example.dsy1105_004v2026.util.ImageStorage
import java.io.File

@Composable
fun VentaFormScreen(
    vm: VentaViewModel,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onTerminado: () -> Unit
) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current

    var mostrarLector by remember { mutableStateOf(false) }
    var uriCamaraPendiente by rememberSaveable { mutableStateOf<Uri?>(null) }

    LaunchedEffect(state.guardadoExitosamente) {
        if (state.guardadoExitosamente) onTerminado()
    }

    val tomarFoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val uri = uriCamaraPendiente
        if (exito && uri != null) vm.onImagenSeleccionada(uri)
        uriCamaraPendiente = null
    }
    val pedirFoto = rememberCameraAction(
        onGranted = {
            val uri = ImageStorage.createCameraTempUri(context)
            uriCamaraPendiente = uri
            tomarFoto.launch(uri)
        },
        onDenied = { vm.onPermisoCamaraDenegado() }
    )

    val elegirImagen = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.onImagenSeleccionada(uri)
    }

    val pedirLector = rememberCameraAction(
        onGranted = { mostrarLector = true },
        onDenied = { vm.onPermisoCamaraDenegado() }
    )

    if (mostrarLector) {
        BackHandler { mostrarLector = false }
        QrScannerOverlay(
            onResult = { texto ->
                mostrarLector = false
                vm.onQrLeido(texto)
            },
            onClose = { mostrarLector = false }
        )
        return
    }

    val titulo = when {
        state.esEncargado -> "Validar operación (Admin)"
        state.soloLectura -> "Detalle de venta"
        state.esEdicion -> "Modificar venta"
        else -> "Nueva venta"
    }
    val editable = !state.soloLectura

    DetailScaffold(title = titulo, onBack = onBack, snackbarHostState = snackbarHostState) { padding ->
        when {
            state.cargando -> Box(Modifier.padding(padding).fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }

            state.noDisponible -> Box(Modifier.padding(padding).fillMaxSize(), Alignment.Center) {
                Text(
                    "Esta venta no existe o no tienes acceso a ella",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(24.dp)
                )
            }

            else -> Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Cabecera con estado actual y vendedor
                if (state.esEdicion) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            if (state.vendedorNombre.isNotBlank()) {
                                Text(
                                    "Vendedor: ${state.vendedorNombre}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                "Comisión estimada (5%): ${DateUtils.formatClp(state.comisionSimulada)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        EstadoChip(state.estado)
                    }
                }

                // Aviso para vendedor si la venta fue OBSERVADA por el encargado
                AnimatedVisibility(visible = !state.esEncargado && state.estado == EstadoVenta.OBSERVADA) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = StatusOrange.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = StatusOrange)
                            Spacer(Modifier.width(8.dp))
                            Text("Venta observada por digitación. Corrige los datos y vuelve a enviarla.")
                        }
                    }
                }

                // Aviso solo lectura para vendedor cuando está Validada o Rechazada
                AnimatedVisibility(visible = !state.esEncargado && state.soloLectura) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Info, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Esta venta está en estado ${state.estado} y no se puede modificar.")
                        }
                    }
                }

                Text(
                    "Datos de la operación",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                )

                DropdownField(
                    label = "Tipo de convenio o servicio",
                    selectedText = state.tipoServicio,
                    options = TiposServicio.lista,
                    optionLabel = { it },
                    onSelected = vm::onTipoChange,
                    leadingIcon = Icons.Filled.Category,
                    error = state.tipoServicioError,
                    enabled = editable
                )
                ValidatedTextField(
                    value = state.fechaOperacion,
                    onValueChange = vm::onFechaChange,
                    label = "Fecha de la operación (dd/mm/aaaa)",
                    leadingIcon = Icons.Filled.Event,
                    error = state.fechaError,
                    enabled = editable
                )
                ValidatedTextField(
                    value = state.cliente,
                    onValueChange = vm::onClienteChange,
                    label = "Cliente",
                    leadingIcon = Icons.Filled.Person,
                    error = state.clienteError,
                    enabled = editable
                )
                ValidatedTextField(
                    value = state.monto,
                    onValueChange = vm::onMontoChange,
                    label = "Monto",
                    leadingIcon = Icons.Filled.AttachMoney,
                    error = state.montoError,
                    keyboardType = KeyboardType.Number,
                    helper = if (state.comisionSimulada > 0L)
                        "Comisión simulada (5%): ${DateUtils.formatClp(state.comisionSimulada)}" else null,
                    enabled = editable
                )
                ValidatedTextField(
                    value = state.codigoAutorizacion,
                    onValueChange = vm::onCodigoChange,
                    label = "Código de autorización",
                    leadingIcon = Icons.Filled.ConfirmationNumber,
                    error = state.codigoError,
                    helper = if (editable) "Escríbelo o escanea el QR del comprobante" else null,
                    enabled = editable,
                    trailingContent = if (editable) {
                        {
                            IconButton(onClick = pedirLector) {
                                Icon(Icons.Filled.QrCodeScanner, contentDescription = "Escanear código QR")
                            }
                        }
                    } else null
                )

                // Verificación visual del código de autorización para Encargado de Digitación
                if (state.esEncargado) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = (if (state.codigoFormatoValido) StatusGreen else StatusRed).copy(alpha = 0.12f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.codigoFormatoValido) Icons.Filled.Verified else Icons.Filled.Warning,
                                contentDescription = null,
                                tint = if (state.codigoFormatoValido) StatusGreen else StatusRed
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (state.codigoFormatoValido)
                                    "Código de autorización verificado (formato alfanumérico válido)"
                                else
                                    "Alerta: formato de código de autorización irregular",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                ValidatedTextField(
                    value = state.observaciones,
                    onValueChange = vm::onObservacionesChange,
                    label = "Observaciones de la venta",
                    leadingIcon = Icons.Filled.Edit,
                    error = state.observacionesError,
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                    enabled = editable
                )

                Text(
                    "Respaldo fotográfico",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                )

                RespaldoSection(
                    ruta = state.respaldoUri,
                    procesando = state.procesandoImagen,
                    error = state.respaldoError,
                    editable = editable,
                    onCamara = pedirFoto,
                    onGaleria = {
                        elegirImagen.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onQuitar = vm::onQuitarImagen
                )

                // PANEL DE VALIDACIÓN DEL ENCARGADO DE DIGITACIÓN (ADMIN)
                if (state.esEncargado && state.esEdicion) {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Validar operación (Encargado de Digitación)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            ValidatedTextField(
                                value = state.observacionAdmin,
                                onValueChange = vm::onObservacionAdminChange,
                                label = "Registrar observaciones (obligatorio para observar/rechazar)",
                                leadingIcon = Icons.Filled.Edit,
                                error = state.observacionAdminError,
                                singleLine = false,
                                minLines = 2,
                                maxLines = 4
                            )
                            Button(
                                onClick = vm::aprobarVenta,
                                enabled = !state.guardando,
                                colors = ButtonDefaults.buttonColors(containerColor = StatusGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White)
                                Spacer(Modifier.width(8.dp))
                                Text("Aprobar (Validada)", color = Color.White)
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = vm::observarVenta,
                                    enabled = !state.guardando,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = StatusOrange)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Observar", color = StatusOrange)
                                }
                                OutlinedButton(
                                    onClick = vm::rechazarVenta,
                                    enabled = !state.guardando,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Block, contentDescription = null, tint = StatusRed)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Rechazar", color = StatusRed)
                                }
                            }
                        }
                    }
                }

                // Botones de acción para el Vendedor
                if (editable) {
                    Spacer(Modifier.height(12.dp))
                    if (state.esEdicion && (state.estado == EstadoVenta.RECIBIDA || state.estado == EstadoVenta.OBSERVADA)) {
                        BotonPrincipal(
                            texto = if (state.estado == EstadoVenta.OBSERVADA) "Reenviar venta corregida" else "Guardar cambios",
                            guardando = state.guardando,
                            onClick = vm::registrar,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = vm::guardarBorrador,
                                enabled = !state.guardando,
                                modifier = Modifier.weight(1f)
                            ) { Text("Guardar borrador") }
                            BotonPrincipal("Registrar venta", state.guardando, vm::registrar, Modifier.weight(1f))
                        }
                    }
                }

                // Historial de cambios (trazabilidad ROOM)
                if (state.historialCambios.isNotBlank()) {
                    Spacer(Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Historial de cambios", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Text(state.historialCambios, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun BotonPrincipal(texto: String, guardando: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Button(onClick = onClick, enabled = !guardando, modifier = modifier) {
        if (guardando) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text(texto)
        }
    }
}

@Composable
private fun RespaldoSection(
    ruta: String?,
    procesando: Boolean,
    error: String?,
    editable: Boolean,
    onCamara: () -> Unit,
    onGaleria: () -> Unit,
    onQuitar: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = if (error != null) BorderStroke(1.dp, MaterialTheme.colorScheme.error) else null,
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when {
                procesando -> CircularProgressIndicator()
                ruta != null -> {
                    AsyncImage(
                        model = File(ruta),
                        contentDescription = "Respaldo fotográfico",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (editable) {
                        IconButton(onClick = onQuitar, modifier = Modifier.align(Alignment.TopEnd)) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Quitar imagen",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.Image,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Text("Sin imagen adjunta", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
    ErrorLine(error, Modifier.padding(top = 4.dp))
    if (editable) {
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onCamara, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Tomar foto")
            }
            OutlinedButton(onClick = onGaleria, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Galería")
            }
        }
        Text(
            "Solo imágenes JPG, PNG o WEBP (máx. 10 MB).",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
