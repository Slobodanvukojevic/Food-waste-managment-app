package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.User
import com.example.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(private val userRepository: UserRepository) : ViewModel() {

    val currentUser: StateFlow<User?> = userRepository.currentUser

    private val _authState = MutableStateFlow<AuthState>(AuthState.LoggedOut)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _messageFlow = MutableSharedFlow<String>()
    val messageFlow: SharedFlow<String> = _messageFlow.asSharedFlow()

    sealed class AuthState {
        object LoggedOut : AuthState()
        object Loading : AuthState()
        data class LoggedIn(val user: User) : AuthState()
    }

    init {
        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null) {
                    _authState.value = AuthState.LoggedIn(user)
                } else {
                    _authState.value = AuthState.LoggedOut
                }
            }
        }
    }

    fun login(email: String, passwordHash: String) {
        if (email.isBlank() || passwordHash.isBlank()) {
            viewModelScope.launch { _messageFlow.emit("Sva polja su obavezna!") }
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = userRepository.loginUser(email, passwordHash)
            result.onSuccess { user ->
                _authState.value = AuthState.LoggedIn(user)
                _messageFlow.emit("Uspešno ste se prijavili!")
            }.onFailure { exception ->
                _authState.value = AuthState.LoggedOut
                _messageFlow.emit(exception.message ?: "Greška pri prijavi.")
            }
        }
    }

    fun register(fullName: String, email: String, passwordHash: String, phone: String, address: String) {
        if (fullName.isBlank() || email.isBlank() || passwordHash.isBlank()) {
            viewModelScope.launch { _messageFlow.emit("Ime, email i lozinka su obavezni!") }
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val newUser = User(
                email = email,
                passwordHash = passwordHash,
                fullName = fullName,
                phone = phone,
                address = address
            )
            val result = userRepository.registerUser(newUser)
            result.onSuccess {
                _messageFlow.emit("Nalog je uspešno kreiran! Prijavite se.")
                login(email, passwordHash) // auto-login after register
            }.onFailure { exception ->
                _authState.value = AuthState.LoggedOut
                _messageFlow.emit(exception.message ?: "Greška pri kreiranju naloga.")
            }
        }
    }

    fun updateProfile(fullName: String, phone: String, address: String) {
        val user = currentUser.value ?: return
        if (fullName.isBlank()) {
            viewModelScope.launch { _messageFlow.emit("Ime ne može biti prazno!") }
            return
        }

        viewModelScope.launch {
            val updatedUser = user.copy(
                fullName = fullName,
                phone = phone,
                address = address
            )
            userRepository.updateUser(updatedUser)
            _messageFlow.emit("Profil je uspešno ažuriran!")
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
            _messageFlow.emit("Odjavili ste se.")
        }
    }
}
