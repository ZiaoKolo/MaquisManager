package com.example.maquis.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.maquis.data.database.AppDatabase
import com.example.maquis.data.database.Boisson
import com.example.maquis.data.database.PanierEnAttente
import com.example.maquis.data.model.ItemPanier
import com.example.maquis.data.repository.MaquisRepository
import kotlinx.coroutines.launch

class VentesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MaquisRepository

    val boissons: LiveData<List<Boisson>>

    private val _panier = MutableLiveData<MutableList<ItemPanier>>(mutableListOf())
    val panier: LiveData<MutableList<ItemPanier>> = _panier

    private val _montantTotal = MutableLiveData<Int>(0)
    val montantTotal: LiveData<Int> = _montantTotal

    private val _venteSuccess = MutableLiveData<Boolean>()
    val venteSuccess: LiveData<Boolean> = _venteSuccess

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _panierMisEnAttente = MutableLiveData<Boolean>()
    val panierMisEnAttente: LiveData<Boolean> = _panierMisEnAttente

    companion object {
        private const val TAG = "VentesViewModel"
    }

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MaquisRepository(database)
        boissons = repository.getAllBoissons()
        Log.d(TAG, "ViewModel initialized")
    }

    fun ajouterAuPanier(boisson: Boisson) {
        Log.d(TAG, "Ajout au panier: ${boisson.nom}, Stock: ${boisson.stockActuel}")

        viewModelScope.launch {
            try {
                val panierActuel = _panier.value ?: mutableListOf()

                val itemExistant = panierActuel.find { it.boisson.boissonId == boisson.boissonId }

                if (itemExistant != null) {
                    if (itemExistant.quantite < boisson.stockActuel) {
                        itemExistant.quantite++
                        repository.reduireStock(boisson.boissonId, 1)
                        Log.d(TAG, "Stock réduit pour ${boisson.nom}")
                    } else {
                        _errorMessage.postValue("Stock insuffisant pour ${boisson.nom}")
                        Log.w(TAG, "Stock insuffisant pour ${boisson.nom}")
                        return@launch
                    }
                } else {
                    if (boisson.stockActuel > 0) {
                        panierActuel.add(ItemPanier(boisson, 1))
                        repository.reduireStock(boisson.boissonId, 1)
                        Log.d(TAG, "Nouvel item ajouté: ${boisson.nom}")
                    } else {
                        _errorMessage.postValue("${boisson.nom} est en rupture de stock")
                        Log.w(TAG, "${boisson.nom} en rupture de stock")
                        return@launch
                    }
                }

                _panier.postValue(panierActuel)
                calculerMontantTotal()
                Log.d(TAG, "Panier mis à jour - Taille: ${panierActuel.size}")

            } catch (e: Exception) {
                Log.e(TAG, "Erreur lors de l'ajout au panier", e)
                _errorMessage.postValue("Erreur: ${e.message}")
            }
        }
    }

    fun retirerDuPanier(itemPanier: ItemPanier) {
        Log.d(TAG, "Retrait du panier: ${itemPanier.boisson.nom}")
        val panierActuel = _panier.value ?: mutableListOf()

        viewModelScope.launch {
            repository.augmenterStock(itemPanier.boisson.boissonId, itemPanier.quantite)
        }

        panierActuel.remove(itemPanier)
        _panier.value = panierActuel
        calculerMontantTotal()
    }

    fun augmenterQuantite(itemPanier: ItemPanier) {
        if (itemPanier.quantite < itemPanier.boisson.stockActuel) {
            itemPanier.quantite++

            viewModelScope.launch {
                repository.reduireStock(itemPanier.boisson.boissonId, 1)
            }

            _panier.value = _panier.value
            calculerMontantTotal()
        } else {
            _errorMessage.value = "Stock insuffisant"
        }
    }

    fun diminuerQuantite(itemPanier: ItemPanier) {
        if (itemPanier.quantite > 1) {
            itemPanier.quantite--

            viewModelScope.launch {
                repository.augmenterStock(itemPanier.boisson.boissonId, 1)
            }

            _panier.value = _panier.value
            calculerMontantTotal()
        } else {
            retirerDuPanier(itemPanier)
        }
    }

    private fun calculerMontantTotal() {
        val total = _panier.value?.sumOf { it.boisson.prixUnitaire * it.quantite } ?: 0
        _montantTotal.value = total
        Log.d(TAG, "Montant total calculé: $total FCFA")
    }

    fun mettreEnAttente(userId: Int, statut: String = "En attente") {
        Log.d(TAG, "=== MISE EN ATTENTE DU PANIER ===")
        Log.d(TAG, "UserId: $userId, Statut: $statut")

        val panierActuel = _panier.value
        Log.d(TAG, "Panier size: ${panierActuel?.size}")

        if (panierActuel.isNullOrEmpty()) {
            _errorMessage.value = "Le panier est vide"
            Log.e(TAG, "Erreur: Panier vide")
            return
        }

        if (userId <= 0) {
            _errorMessage.value = "Erreur: Utilisateur non connecté"
            Log.e(TAG, "Erreur: UserId invalide: $userId")
            return
        }

        viewModelScope.launch {
            try {
                val result = repository.mettreEnAttente(userId, panierActuel, statut)

                if (result.isSuccess) {
                    Log.d(TAG, "Panier mis en attente avec succès! ID: ${result.getOrNull()}")
                    _panier.value = mutableListOf()
                    _montantTotal.value = 0
                    _panierMisEnAttente.value = true
                } else {
                    val error = result.exceptionOrNull()?.message ?: "Erreur inconnue"
                    Log.e(TAG, "Échec de la mise en attente: $error")
                    _errorMessage.value = error
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e(TAG, "Exception lors de la mise en attente: ${e.message}", e)
                _errorMessage.value = "Erreur: ${e.message}"
            }
        }
    }

    fun validerVente(userId: Int) {
        Log.d(TAG, "=== DÉBUT VALIDATION VENTE ===")
        Log.d(TAG, "UserId: $userId")

        val panierActuel = _panier.value
        Log.d(TAG, "Panier size: ${panierActuel?.size}")

        if (panierActuel.isNullOrEmpty()) {
            _errorMessage.value = "Le panier est vide"
            Log.e(TAG, "Erreur: Panier vide")
            return
        }

        if (userId <= 0) {
            _errorMessage.value = "Erreur: Utilisateur non connecté"
            _venteSuccess.value = false
            Log.e(TAG, "Erreur: UserId invalide: $userId")
            return
        }

        Log.d(TAG, "Début de l'insertion en base de données...")
        viewModelScope.launch {
            try {
                panierActuel.forEach { item ->
                    Log.d(TAG, "Item: ${item.boisson.nom}, Qté: ${item.quantite}, Prix unitaire: ${item.boisson.prixUnitaire}")
                }

                val result = repository.insertVenteComplete(userId, panierActuel)

                Log.d(TAG, "Résultat insertion: ${if (result.isSuccess) "SUCCESS" else "FAILURE"}")

                if (result.isSuccess) {
                    Log.d(TAG, "Vente enregistrée avec succès!")
                    _panier.value = mutableListOf()
                    _montantTotal.value = 0
                    _venteSuccess.value = true
                } else {
                    val error = result.exceptionOrNull()?.message ?: "Erreur inconnue"
                    Log.e(TAG, "Échec de la vente: $error")
                    _errorMessage.value = error
                    _venteSuccess.value = false
                }

            } catch (e: Exception) {
                e.printStackTrace()
                Log.e(TAG, "Exception lors de la vente: ${e.message}", e)
                _errorMessage.value = "Erreur lors de la vente: ${e.message}"
                _venteSuccess.value = false
            }
        }
        Log.d(TAG, "=== FIN VALIDATION VENTE ===")
    }

    fun viderPanier() {
        Log.d(TAG, "Vidage du panier")
        val panierActuel = _panier.value

        panierActuel?.forEach { item ->
            viewModelScope.launch {
                repository.augmenterStock(item.boisson.boissonId, item.quantite)
                Log.d(TAG, "Stock restauré pour ${item.boisson.nom}: +${item.quantite}")
            }
        }

        _panier.value = mutableListOf()
        _montantTotal.value = 0
    }

    fun resetVenteSuccess() {
        _venteSuccess.value = false
        Log.d(TAG, "VenteSuccess reset")
    }
    fun getNombrePaniersEnAttente(userId: Int): LiveData<Int> {
        return repository.getNombrePaniersEnAttente(userId)
    }
    fun resetPanierMisEnAttente() {
        _panierMisEnAttente.value = false
    }

    fun getPaniersEnAttente(userId: Int): LiveData<List<PanierEnAttente>> {
        return repository.getPaniersEnAttente(userId)
    }

    fun chargerPanierAttente(panierId: Int) {
        viewModelScope.launch {
            try {
                val result = repository.chargerPanierAttente(panierId)
                if (result.isSuccess) {
                    _panier.value = result.getOrNull()?.toMutableList() ?: mutableListOf()
                    calculerMontantTotal()
                    Log.d(TAG, "Panier en attente chargé: ${_panier.value?.size} items")
                } else {
                    _errorMessage.value = "Erreur lors du chargement du panier"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Erreur lors du chargement du panier", e)
                _errorMessage.value = "Erreur: ${e.message}"
            }
        }
    }
}