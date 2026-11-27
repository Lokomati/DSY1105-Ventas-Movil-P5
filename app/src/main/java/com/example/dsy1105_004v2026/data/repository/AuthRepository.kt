package com.example.dsy1105_004v2026.data.repository

import com.example.dsy1105_004v2026.data.local.UserDao
import com.example.dsy1105_004v2026.data.session.SessionManager
import com.example.dsy1105_004v2026.domain.model.SessionUser
import com.example.dsy1105_004v2026.util.PasswordHasher

sealed interface LoginResult {
    data class Success(val user: SessionUser) : LoginResult
    data object InvalidCredentials : LoginResult
}

class AuthRepository(
    private val userDao: UserDao,
    private val session: SessionManager,
    private val esperarListo: suspend () -> Unit = {}
) {
    suspend fun login(username: String, password: String): LoginResult {
        esperarListo()
        val user = userDao.buscarPorUsername(username.trim().lowercase())
            ?: return LoginResult.InvalidCredentials
        if (!PasswordHasher.verify(password, user.salt, user.passwordHash)) {
            return LoginResult.InvalidCredentials
        }
        val sessionUser = SessionUser(user.id, user.nombre, user.username, user.rol)
        session.login(sessionUser)
        return LoginResult.Success(sessionUser)
    }

    fun logout() = session.logout()
}
