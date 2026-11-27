package com.example.dsy1105_004v2026.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.dsy1105_004v2026.domain.model.EstadoVenta
import com.example.dsy1105_004v2026.ui.theme.StatusAmber
import com.example.dsy1105_004v2026.ui.theme.StatusGray
import com.example.dsy1105_004v2026.ui.theme.StatusGreen
import com.example.dsy1105_004v2026.ui.theme.StatusOrange
import com.example.dsy1105_004v2026.ui.theme.StatusRed

fun colorDeEstado(estado: String): Color = when (estado) {
    EstadoVenta.RECIBIDA -> StatusAmber
    EstadoVenta.OBSERVADA -> StatusOrange
    EstadoVenta.VALIDADA -> StatusGreen
    EstadoVenta.RECHAZADA -> StatusRed
    else -> StatusGray
}

fun iconoDeEstado(estado: String): ImageVector = when (estado) {
    EstadoVenta.RECIBIDA -> Icons.Filled.HourglassTop
    EstadoVenta.OBSERVADA -> Icons.Filled.Warning
    EstadoVenta.VALIDADA -> Icons.Filled.CheckCircle
    EstadoVenta.RECHAZADA -> Icons.Filled.Cancel
    else -> Icons.Filled.Edit
}

@Composable
fun EstadoChip(estado: String, modifier: Modifier = Modifier) {
    val color by animateColorAsState(
        targetValue = colorDeEstado(estado),
        animationSpec = tween(durationMillis = 500),
        label = "estadoColor"
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = iconoDeEstado(estado),
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(text = estado, color = color, style = MaterialTheme.typography.labelMedium)
        }
    }
}
