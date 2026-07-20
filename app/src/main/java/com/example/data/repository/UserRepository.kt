package com.example.data.repository

import android.content.Context
import com.example.data.local.UserDao
import com.example.data.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserRepository(
    private val userDao: UserDao,
    context: Context
) {
    private val prefs = context.getSharedPreferences("savemeal_user_prefs", Context.MODE_PRIVATE)
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        val savedUserId = prefs.getLong("logged_in_user_id", -1L)
        if (savedUserId != -1L) {
            CoroutineScope(Dispatchers.IO).launch {
                val user = userDao.getUserByIdSync(savedUserId)
                _currentUser.value = user
            }
        }
    }

    suspend fun registerUser(user: User): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val existing = userDao.getUserByEmail(user.email)
            if (existing != null) {
                return@withContext Result.failure(Exception("Nalog sa ovim email-om već postoji!"))
            }
            val newId = userDao.insertUser(user)
            Result.success(newId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, passwordHash: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val user = userDao.getUserByEmail(email)
            if (user == null) {
                return@withContext Result.failure(Exception("Nalog sa ovim email-om ne postoji!"))
            }
            if (user.passwordHash != passwordHash) {
                return@withContext Result.failure(Exception("Pogrešna lozinka!"))
            }
            _currentUser.value = user
            prefs.edit().putLong("logged_in_user_id", user.id).apply()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUser(user: User) = withContext(Dispatchers.IO) {
        userDao.updateUser(user)
        if (_currentUser.value?.id == user.id) {
            _currentUser.value = user
        }
    }

    fun logout() {
        _currentUser.value = null
        prefs.edit().remove("logged_in_user_id").apply()
    }
}
