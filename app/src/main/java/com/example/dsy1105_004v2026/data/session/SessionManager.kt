package com.example.dsy1105_004v2026.data.session

import com.example.dsy1105_004v2026.domain.model.SessionUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager {
    private val _currentUser = MutableStateFlow<SessionUser?>(null)
    val currentUser: StateFlow<SessionUser?> = _currentUser.asStateFlow()

    fun login(user: SessionUser) {
        _currentUser.value = user
    }

    fun logout() {
        _currentUser.value = null
    }
}
