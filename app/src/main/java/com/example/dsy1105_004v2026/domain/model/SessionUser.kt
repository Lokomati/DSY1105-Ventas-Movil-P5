package com.example.dsy1105_004v2026.domain.model

data class SessionUser(
    val id: Long,
    val nombre: String,
    val username: String,
    val rol: String = RolUsuario.VENDEDOR
) {
    val esEncargado: Boolean get() = rol == RolUsuario.ENCARGADO
}
