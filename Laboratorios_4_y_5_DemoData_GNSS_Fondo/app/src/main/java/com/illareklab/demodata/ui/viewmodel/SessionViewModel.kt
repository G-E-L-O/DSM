package com.illareklab.demodata.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.illareklab.demodata.data.session.SessionManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionViewModel(private val sessionManager: SessionManager) : ViewModel() {

    val isLoggedIn = sessionManager.isLoggedIn.stateIn(
        viewModelScope, SharingStarted.Eagerly, false
    )

    val username = sessionManager.currentUsername.stateIn(
        viewModelScope, SharingStarted.Eagerly, null
    )

    val isDarkMode = sessionManager.isDarkMode.stateIn(
        viewModelScope, SharingStarted.Eagerly, null
    )

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { sessionManager.setDarkMode(enabled) }
    }

    fun login(username: String, pass: String, onResult: (Boolean) -> Unit) {
        // TODO: Implementar lógica de autenticación real
        if (username == "jkn" && pass == "jkn") {
            viewModelScope.launch { sessionManager.login(username) }
            onResult(true)
        } else {
            onResult(false)
        }
    }

    fun logout() {
        viewModelScope.launch { sessionManager.logout() }
    }
}
