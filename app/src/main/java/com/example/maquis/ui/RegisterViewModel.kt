// app/src/main/java/com/example/maquisproject/ui/RegisterViewModel.kt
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

class RegisterViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MaquisRepository

    private val _registerResult = MutableLiveData<Result<User>>()
    val registerResult: LiveData<Result<User>> = _registerResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MaquisRepository(database)
    }

    fun register(username: String, email: String, password: String, confirmPassword: String) {
        val validationError = validateInputs(username, email, password, confirmPassword)
        if (validationError != null) {
            _registerResult.value = Result.failure(Exception(validationError))
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.registerUser(username, email, password)
            _registerResult.value = result
            _isLoading.value = false
        }
    }

    private fun validateInputs(username: String, email: String, password: String, confirmPassword: String): String? {
        return when {
            username.isBlank() -> "Le nom d'utilisateur est requis"
            username.length < 3 -> "Le nom doit contenir au moins 3 caractères"
            email.isBlank() -> "L'email est requis"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Email invalide"
            password.isBlank() -> "Le mot de passe est requis"
            password.length < 6 -> "Le mot de passe doit contenir au moins 6 caractères"
            password != confirmPassword -> "Les mots de passe ne correspondent pas"
            else -> null
        }
    }
}