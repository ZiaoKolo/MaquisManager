package com.example.maquis.data.repository

import androidx.lifecycle.LiveData
import com.example.maquis.data.database.*
import com.example.maquis.data.model.ItemPanier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class MaquisRepository(private val database: AppDatabase) {

    // === Authentication methods ===
    suspend fun loginUser(email: String, password: String): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                val user = database.userDao().getUserByCredentials(email, password)
                if (user != null) {
                    // Créer une session
                    val session = Session(
                        sessionId = UUID.randomUUID().toString(),
                        userId = user.userId,
                        loginTime = System.currentTimeMillis(),
                        isActive = true
                    )
                    database.sessionDao().insertSession(session)
                    Result.success(user)
                } else {
                    Result.failure(Exception("Email ou mot de passe incorrect"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Erreur de connexion: ${e.message}"))
            }
        }
    }

    suspend fun registerUser(username: String, email: String, password: String): Result<User> {
        return withContext(Dispatchers.IO) {
            try {
                // Vérifier si l'email existe déjà
                val existingUser = database.userDao().getUserByEmail(email)
                if (existingUser != null) {
                    return@withContext Result.failure(Exception("Cet email est déjà utilisé"))
                }

                // Créer le nouvel utilisateur
                val newUser = User(
                    username = username,
                    email = email,
                    password = password, // En production, hasher le mot de passe
                    createdAt = System.currentTimeMillis()
                )

                val userId = database.userDao().insertUser(newUser)
                val createdUser = newUser.copy(userId = userId.toInt())

                // Créer une session automatiquement
                val session = Session(
                    sessionId = UUID.randomUUID().toString(),
                    userId = createdUser.userId,
                    loginTime = System.currentTimeMillis(),
                    isActive = true
                )
                database.sessionDao().insertSession(session)

                Result.success(createdUser)
            } catch (e: Exception) {
                Result.failure(Exception("Erreur lors de l'inscription: ${e.message}"))
            }
        }
    }

    suspend fun logout() {
        withContext(Dispatchers.IO) {
            try {
                val activeSession = database.sessionDao().getActiveSession()
                activeSession?.let {
                    database.sessionDao().deactivateSession(it.sessionId)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // === User methods ===
    suspend fun insertUser(user: User): Long {
        return withContext(Dispatchers.IO) {
            database.userDao().insertUser(user)
        }
    }

    suspend fun getUserByCredentials(email: String, password: String): User? {
        return withContext(Dispatchers.IO) {
            database.userDao().getUserByCredentials(email, password)
        }
    }

    suspend fun getUserByEmail(email: String): User? {
        return withContext(Dispatchers.IO) {
            database.userDao().getUserByEmail(email)
        }
    }

    suspend fun getUserById(userId: Int): User? {
        return withContext(Dispatchers.IO) {
            database.userDao().getUserById(userId)
        }
    }

    // === Session methods ===
    suspend fun insertSession(session: Session) {
        withContext(Dispatchers.IO) {
            database.sessionDao().insertSession(session)
        }
    }

    suspend fun getActiveSession(): Session? {
        return withContext(Dispatchers.IO) {
            database.sessionDao().getActiveSession()
        }
    }

    suspend fun deactivateSession(sessionId: String) {
        withContext(Dispatchers.IO) {
            database.sessionDao().deactivateSession(sessionId)
        }
    }

    // === Boisson methods ===
    suspend fun insertBoisson(boisson: Boisson): Long {
        return withContext(Dispatchers.IO) {
            database.boissonDao().insertBoisson(boisson)
        }
    }

    suspend fun updateBoisson(boisson: Boisson) {
        withContext(Dispatchers.IO) {
            database.boissonDao().updateBoisson(boisson)
        }
    }

    suspend fun deleteBoisson(boisson: Boisson) {
        withContext(Dispatchers.IO) {
            database.boissonDao().deleteBoisson(boisson)
        }
    }

    fun getAllBoissons(): LiveData<List<Boisson>> {
        return database.boissonDao().getAllBoissons()
    }

    suspend fun getAllBoissonsSync(): List<Boisson> {
        return withContext(Dispatchers.IO) {
            database.boissonDao().getAllBoissonsSync()
        }
    }

    suspend fun getBoissonById(id: Int): Boisson? {
        return withContext(Dispatchers.IO) {
            database.boissonDao().getBoissonById(id)
        }
    }

    fun getBoissonsEnAlerte(): LiveData<List<Boisson>> {
        return database.boissonDao().getBoissonsEnAlerte()
    }

    suspend fun reduireStock(boissonId: Int, quantite: Int) {
        withContext(Dispatchers.IO) {
            try {
                database.boissonDao().reduireStock(boissonId, quantite)
            } catch (e: Exception) {
                e.printStackTrace()
                throw e
            }
        }
    }

    suspend fun augmenterStock(boissonId: Int, quantite: Int) {
        withContext(Dispatchers.IO) {
            try {
                database.boissonDao().augmenterStock(boissonId, quantite)
            } catch (e: Exception) {
                e.printStackTrace()
                throw e
            }
        }
    }

    // === Vente methods ===
    suspend fun insertVente(vente: Vente): Long {
        return withContext(Dispatchers.IO) {
            database.venteDao().insertVente(vente)
        }
    }

    suspend fun getAllVentesSync(): List<Vente> {
        return withContext(Dispatchers.IO) {
            database.venteDao().getAllVentesSync()
        }
    }

    fun getAllVentes(): LiveData<List<Vente>> {
        return database.venteDao().getAllVentes()
    }

    fun getVentesByPeriod(startDate: Long, endDate: Long): LiveData<List<Vente>> {
        return database.venteDao().getVentesByPeriod(startDate, endDate)
    }

    fun getVentesDuJour(startOfDay: Long): LiveData<List<Vente>> {
        return database.venteDao().getVentesDuJour(startOfDay)
    }

    suspend fun getVentesDuJourSync(startOfDay: Long): List<Vente> {
        return withContext(Dispatchers.IO) {
            database.venteDao().getVentesDuJourSync(startOfDay)
        }
    }

    fun getRevenuDuJour(startOfDay: Long): LiveData<Int?> {
        return database.venteDao().getRevenuDuJour(startOfDay)
    }

    fun getRevenuTotal(): LiveData<Int?> {
        return database.venteDao().getRevenuTotal()
    }

    fun getNombreVentesDuJour(startOfDay: Long): LiveData<Int> {
        return database.venteDao().getNombreVentesDuJour(startOfDay)
    }

    fun getTotalBouteillesVendues(startOfDay: Long): LiveData<Int> {
        return database.venteDao().getTotalBouteillesVendues(startOfDay)
    }
    suspend fun mettreEnAttente(userId: Int, panier: List<ItemPanier>, statut: String = "En attente"): Result<Long> {
        return withContext(Dispatchers.IO) {
            try {
                if (panier.isEmpty()) {
                    return@withContext Result.failure(Exception("Le panier est vide"))
                }

                val panierEnAttente = PanierEnAttente(
                    userId = userId,
                    dateCreation = System.currentTimeMillis(),
                    statut = statut
                )

                val items = panier.map { itemPanier ->
                    ItemPanierAttente(
                        panierId = 0, // Sera défini lors de l'insertion
                        boissonId = itemPanier.boisson.boissonId,
                        quantite = itemPanier.quantite,
                        prixUnitaire = itemPanier.boisson.prixUnitaire
                    )
                }

                val panierId = database.panierAttenteDao().insertPanierComplet(panierEnAttente, items)
                Result.success(panierId)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(e)
            }
        }
    }

    fun getPaniersEnAttente(userId: Int): LiveData<List<PanierEnAttente>> {
        return database.panierAttenteDao().getPaniersEnAttente(userId)
    }

    suspend fun getItemsDuPanier(panierId: Int): List<ItemPanierAttente> {
        return withContext(Dispatchers.IO) {
            database.panierAttenteDao().getItemsDuPanier(panierId)
        }
    }

    suspend fun chargerPanierAttente(panierId: Int): Result<List<ItemPanier>> {
        return withContext(Dispatchers.IO) {
            try {
                val items = database.panierAttenteDao().getItemsDuPanier(panierId)
                val boissons = items.mapNotNull { item ->
                    val boisson = database.boissonDao().getBoissonById(item.boissonId)
                    boisson?.let { ItemPanier(it, item.quantite) }
                }
                Result.success(boissons)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(e)
            }
        }
    }

    suspend fun supprimerPanierAttente(panierId: Int): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // Restaurer le stock avant de supprimer
                val items = database.panierAttenteDao().getItemsDuPanier(panierId)
                items.forEach { item ->
                    database.boissonDao().augmenterStock(item.boissonId, item.quantite)
                }
                database.panierAttenteDao().supprimerPanierComplet(panierId)
                Result.success(Unit)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(e)
            }
        }
    }

    suspend fun validerPanierAttente(panierId: Int, userId: Int): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val items = database.panierAttenteDao().getItemsDuPanier(panierId)

                val ventes = items.map { item ->
                    Vente(
                        boissonId = item.boissonId,
                        quantite = item.quantite,
                        montantTotal = item.prixUnitaire * item.quantite,
                        userId = userId,
                        dateVente = System.currentTimeMillis(),
                        statut = "Terminé"
                    )
                }

                val ids = database.venteDao().insertMultipleVentes(ventes)

                if (ids.any { it <= 0 }) {
                    return@withContext Result.failure(Exception("Erreur lors de l'insertion des ventes"))
                }

                // Supprimer le panier en attente (sans restaurer le stock car déjà déduit)
                database.panierAttenteDao().supprimerPanierComplet(panierId)

                Result.success(Unit)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(e)
            }
        }
    }

    fun getNombrePaniersEnAttente(userId: Int): LiveData<Int> {
        return database.panierAttenteDao().getNombrePaniersEnAttente(userId)
    }

    // Méthode existante mise à jour pour supporter le statut
    suspend fun insertVenteComplete(userId: Int, panier: List<ItemPanier>): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                if (panier.isEmpty()) {
                    return@withContext Result.failure(Exception("Le panier est vide"))
                }

                if (userId <= 0) {
                    return@withContext Result.failure(Exception("Utilisateur non valide"))
                }

                val ventes = panier.map { item ->
                    Vente(
                        boissonId = item.boisson.boissonId,
                        quantite = item.quantite,
                        montantTotal = item.boisson.prixUnitaire * item.quantite,
                        userId = userId,
                        dateVente = System.currentTimeMillis(),
                        statut = "Terminé"
                    )
                }

                val ids = database.venteDao().insertMultipleVentes(ventes)

                if (ids.any { it <= 0 }) {
                    return@withContext Result.failure(
                        Exception("Erreur lors de l'insertion des ventes")
                    )
                }

                Result.success(Unit)

            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(e)
            }
        }
    }

}