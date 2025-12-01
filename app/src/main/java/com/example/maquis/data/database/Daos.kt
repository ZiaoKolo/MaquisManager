package com.example.maquis.data.database

import androidx.lifecycle.LiveData
import androidx.room.*

// UserDao
@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun getUserByCredentials(email: String, password: String): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUserById(userId: Int): User?
}

// SessionDao
@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: Session)

    @Query("SELECT * FROM sessions WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveSession(): Session?

    @Query("UPDATE sessions SET isActive = 0 WHERE sessionId = :sessionId")
    suspend fun deactivateSession(sessionId: String)
}

// BoissonDao
@Dao
interface BoissonDao {
    @Insert
    suspend fun insertBoisson(boisson: Boisson): Long

    @Update
    suspend fun updateBoisson(boisson: Boisson)

    @Delete
    suspend fun deleteBoisson(boisson: Boisson)

    @Query("SELECT * FROM boissons ORDER BY nom ASC")
    fun getAllBoissons(): LiveData<List<Boisson>>

    @Query("SELECT * FROM boissons")
    suspend fun getAllBoissonsSync(): List<Boisson>

    @Query("SELECT * FROM boissons WHERE boissonId = :id")
    suspend fun getBoissonById(id: Int): Boisson?

    @Query("SELECT * FROM boissons WHERE stockActuel <= seuilAlerte")
    fun getBoissonsEnAlerte(): LiveData<List<Boisson>>

    @Query("UPDATE boissons SET stockActuel = stockActuel - :quantite WHERE boissonId = :id")
    suspend fun reduireStock(id: Int, quantite: Int)

    @Query("UPDATE boissons SET stockActuel = stockActuel + :quantite WHERE boissonId = :id")
    suspend fun augmenterStock(id: Int, quantite: Int)
}

// VenteDao
@Dao
interface VenteDao {
    @Insert
    suspend fun insertVente(vente: Vente): Long

    // Nouvelle méthode pour insérer plusieurs ventes dans une transaction
    @Transaction
    suspend fun insertMultipleVentes(ventes: List<Vente>): List<Long> {
        val ids = mutableListOf<Long>()
        ventes.forEach { vente ->
            val id = insertVente(vente)
            ids.add(id)
        }
        return ids
    }

    @Query("SELECT * FROM ventes ORDER BY dateVente DESC")
    suspend fun getAllVentesSync(): List<Vente>

    @Query("SELECT * FROM ventes ORDER BY dateVente DESC")
    fun getAllVentes(): LiveData<List<Vente>>

    @Query("SELECT * FROM ventes WHERE dateVente BETWEEN :startDate AND :endDate ORDER BY dateVente DESC")
    fun getVentesByPeriod(startDate: Long, endDate: Long): LiveData<List<Vente>>

    // Méthode LiveData pour les ventes du jour
    @Query("SELECT * FROM ventes WHERE dateVente >= :startOfDay ORDER BY dateVente DESC")
    fun getVentesDuJour(startOfDay: Long): LiveData<List<Vente>>

    // Méthode synchrone pour les ventes du jour
    @Query("SELECT * FROM ventes WHERE dateVente >= :startOfDay")
    suspend fun getVentesDuJourSync(startOfDay: Long): List<Vente>

    // Revenu du jour en temps réel
    @Query("SELECT SUM(montantTotal) FROM ventes WHERE dateVente >= :startOfDay")
    fun getRevenuDuJour(startOfDay: Long): LiveData<Int?>

    // Revenu total (depuis le début) en temps réel
    @Query("SELECT SUM(montantTotal) FROM ventes")
    fun getRevenuTotal(): LiveData<Int?>

    // Nombre de ventes du jour en temps réel
    @Query("SELECT COUNT(*) FROM ventes WHERE dateVente >= :startOfDay")
    fun getNombreVentesDuJour(startOfDay: Long): LiveData<Int>

    // Total des bouteilles vendues du jour en temps réel
    @Query("SELECT COALESCE(SUM(quantite), 0) FROM ventes WHERE dateVente >= :startOfDay")
    fun getTotalBouteillesVendues(startOfDay: Long): LiveData<Int>
}