package com.example.maquis.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

// Utilisateur
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val userId: Int = 0,
    val username: String,
    val email: String,
    val password: String, // À hasher en production
    val createdAt: Long = System.currentTimeMillis()
)

// Session utilisateur
@Entity(tableName = "sessions")
data class Session(
    @PrimaryKey val sessionId: String,
    val userId: Int,
    val loginTime: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

// Boisson
@Entity(tableName = "boissons")
data class Boisson(
    @PrimaryKey(autoGenerate = true) val boissonId: Int = 0,
    val nom: String,
    val format: String, // ex: "33cl", "50cl", "1L"
    val prixUnitaire: Int, // en FCFA
    val stockActuel: Int,
    val seuilAlerte: Int = 10, // Alerte si stock < 10
    val imageUrl: String? = null
)

// Vente
@Entity(tableName = "ventes")
data class Vente(
    @PrimaryKey(autoGenerate = true) val venteId: Int = 0,
    val boissonId: Int,
    val quantite: Int,
    val montantTotal: Int, // en FCFA
    val userId: Int,
    val dateVente: Long = System.currentTimeMillis(),
    val statut: String = "Terminé" // "En cours", "Terminé", "Annulé"
)
@Entity(tableName = "paniers_attente")
data class PanierEnAttente(
    @PrimaryKey(autoGenerate = true) val panierId: Int = 0,
    val userId: Int,
    val dateCreation: Long = System.currentTimeMillis(),
    val statut: String = "En attente" // "En attente" ou "En cours"
)

@Entity(tableName = "items_panier_attente")
data class ItemPanierAttente(
    @PrimaryKey(autoGenerate = true) val itemId: Int = 0,
    val panierId: Int,
    val boissonId: Int,
    val quantite: Int,
    val prixUnitaire: Int
)