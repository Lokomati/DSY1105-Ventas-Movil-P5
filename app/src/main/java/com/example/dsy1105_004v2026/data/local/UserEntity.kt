package com.example.dsy1105_004v2026.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.dsy1105_004v2026.domain.model.RolUsuario

@Entity(tableName = "users", indices = [Index(value = ["username"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val username: String,
    val passwordHash: String,
    val salt: String,
    val rol: String = RolUsuario.VENDEDOR
)
