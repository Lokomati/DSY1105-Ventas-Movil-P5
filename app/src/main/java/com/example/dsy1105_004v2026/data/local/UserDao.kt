package com.example.dsy1105_004v2026.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UserDao {
    @Insert
    suspend fun insertar(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun buscarPorUsername(username: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun contar(): Int
}
