package com.example.maquis.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.maquis.data.database.AppDatabase
import com.example.maquis.data.database.User
import com.example.maquis.data.repository.MaquisRepository
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MaquisRepository

    // ✅ Correction : rendre le type nullable pour pouvoir réinitialiser à null
    private val _loginResult = MutableLiveData<Result<User>?>()
    val loginResult: LiveData<Result<User>?> = _loginResult

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MaquisRepository(database)
    }

    fun loginUser(email: String, password: String) {
        // Validation des entrées
        if (email.isBlank() || password.isBlank()) {
            _loginResult.value = Result.failure(Exception("Veuillez remplir tous les champs"))
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _loginResult.value = Result.failure(Exception("Email invalide"))
            return
        }

        _isLoading.value = true

        viewModelScope.launch {
            try {
                val result = repository.loginUser(email, password)
                _loginResult.value = result
            } catch (e: Exception) {
                _loginResult.value = Result.failure(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetLoginResult() {
        // ✅ Maintenant c’est permis car Result<User>? est nullable
        _loginResult.value = null
    }
}
