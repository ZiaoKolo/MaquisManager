package com.example.maquis.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.maquis.data.database.AppDatabase
import com.example.maquis.data.database.ItemPanierAttente
import com.example.maquis.data.database.PanierEnAttente
import com.example.maquis.data.repository.MaquisRepository
import kotlinx.coroutines.launch

class PaniersAttenteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MaquisRepository

    private val _paniers = MutableLiveData<List<PanierEnAttente>>()
    val paniers: LiveData<List<PanierEnAttente>> = _paniers

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _actionSuccess = MutableLiveData<Boolean>()
    val actionSuccess: LiveData<Boolean> = _actionSuccess

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MaquisRepository(database)
    }

    fun chargerPaniers(userId: Int) {
        repository.getPaniersEnAttente(userId).observeForever { paniersList ->
            _paniers.value = paniersList
        }
    }

    suspend fun getItemsPreview(panierId: Int): List<ItemPanierAttente> {
        return repository.getItemsDuPanier(panierId)
    }

    fun validerPanier(panierId: Int, userId: Int) {
        viewModelScope.launch {
            try {
                val result = repository.validerPanierAttente(panierId, userId)
                if (result.isSuccess) {
                    _actionSuccess.value = true
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "Erreur"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            }
        }
    }

    fun supprimerPanier(panierId: Int) {
        viewModelScope.launch {
            try {
                val result = repository.supprimerPanierAttente(panierId)
                if (result.isSuccess) {
                    _actionSuccess.value = true
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "Erreur"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            }
        }
    }

    fun resetActionSuccess() {
        _actionSuccess.value = false
    }
}