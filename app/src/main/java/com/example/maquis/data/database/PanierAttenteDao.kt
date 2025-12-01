// app/src/main/java/com/example/maquis/data/database/PanierAttenteDao.kt
package com.example.maquis.data.database

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface PanierAttenteDao {

    @Insert
    suspend fun insertPanier(panier: PanierEnAttente): Long

    @Insert
    suspend fun insertItemsPanier(items: List<ItemPanierAttente>)

    @Transaction
    suspend fun insertPanierComplet(panier: PanierEnAttente, items: List<ItemPanierAttente>): Long {
        val panierId = insertPanier(panier)
        val itemsAvecPanierId = items.map { it.copy(panierId = panierId.toInt()) }
        insertItemsPanier(itemsAvecPanierId)
        return panierId
    }

    @Query("SELECT * FROM paniers_attente WHERE userId = :userId AND statut IN ('En attente', 'En cours') ORDER BY dateCreation DESC")
    fun getPaniersEnAttente(userId: Int): LiveData<List<PanierEnAttente>>

    @Query("SELECT * FROM items_panier_attente WHERE panierId = :panierId")
    suspend fun getItemsDuPanier(panierId: Int): List<ItemPanierAttente>

    @Query("UPDATE paniers_attente SET statut = :statut WHERE panierId = :panierId")
    suspend fun updateStatutPanier(panierId: Int, statut: String)

    @Query("DELETE FROM paniers_attente WHERE panierId = :panierId")
    suspend fun deletePanier(panierId: Int)

    @Query("DELETE FROM items_panier_attente WHERE panierId = :panierId")
    suspend fun deleteItemsPanier(panierId: Int)

    @Transaction
    suspend fun supprimerPanierComplet(panierId: Int) {
        deleteItemsPanier(panierId)
        deletePanier(panierId)
    }

    @Query("SELECT COUNT(*) FROM paniers_attente WHERE userId = :userId AND statut IN ('En attente', 'En cours')")
    fun getNombrePaniersEnAttente(userId: Int): LiveData<Int>
}