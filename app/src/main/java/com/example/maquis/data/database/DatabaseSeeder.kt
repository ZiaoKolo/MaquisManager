package com.example.maquis.data.database

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseSeeder {

    suspend fun seedDatabase(database: AppDatabase) = withContext(Dispatchers.IO) {
        val boissonDao = database.boissonDao()
        val venteDao = database.venteDao()

        // Vérifier si la base est déjà remplie
        val existingBoissons = boissonDao.getAllBoissonsSync()
        if (existingBoissons.isNotEmpty()) {
            return@withContext // Déjà remplie
        }

        // Ajouter des boissons
        val boissons = listOf(
            Boisson(nom = "Bière locale", format = "33cl", prixUnitaire = 500, stockActuel = 45, seuilAlerte = 10),
            Boisson(nom = "Bière importée", format = "33cl", prixUnitaire = 800, stockActuel = 32, seuilAlerte = 10),
            Boisson(nom = "Vin rouge", format = "75cl", prixUnitaire = 3000, stockActuel = 18, seuilAlerte = 5),
            Boisson(nom = "Vin blanc", format = "75cl", prixUnitaire = 3200, stockActuel = 12, seuilAlerte = 5),
            Boisson(nom = "Spiritueux", format = "70cl", prixUnitaire = 5000, stockActuel = 8, seuilAlerte = 5),
            Boisson(nom = "Champagne", format = "75cl", prixUnitaire = 8000, stockActuel = 6, seuilAlerte = 3),
            Boisson(nom = "Whisky", format = "70cl", prixUnitaire = 12000, stockActuel = 4, seuilAlerte = 3),
            Boisson(nom = "Vodka", format = "70cl", prixUnitaire = 6000, stockActuel = 3, seuilAlerte = 5),
            Boisson(nom = "Rhum", format = "70cl", prixUnitaire = 5500, stockActuel = 7, seuilAlerte = 5),
            Boisson(nom = "Coca-Cola", format = "33cl", prixUnitaire = 300, stockActuel = 50, seuilAlerte = 20)
        )

        val boissonIds = mutableListOf<Long>()
        boissons.forEach { boisson ->
            val id = boissonDao.insertBoisson(boisson)
            boissonIds.add(id)
        }

        // Ajouter quelques ventes du jour
        val aujourdhui = System.currentTimeMillis()
        val ventesDuJour = listOf(
            Vente(boissonId = 1, quantite = 5, montantTotal = 2500, userId = 1, dateVente = aujourdhui),
            Vente(boissonId = 2, quantite = 3, montantTotal = 2400, userId = 1, dateVente = aujourdhui),
            Vente(boissonId = 3, quantite = 2, montantTotal = 6000, userId = 1, dateVente = aujourdhui),
            Vente(boissonId = 1, quantite = 4, montantTotal = 2000, userId = 1, dateVente = aujourdhui),
            Vente(boissonId = 5, quantite = 1, montantTotal = 5000, userId = 1, dateVente = aujourdhui),
            Vente(boissonId = 4, quantite = 2, montantTotal = 6400, userId = 1, dateVente = aujourdhui),
            Vente(boissonId = 2, quantite = 6, montantTotal = 4800, userId = 1, dateVente = aujourdhui)
        )

        ventesDuJour.forEach { vente ->
            venteDao.insertVente(vente)
        }
    }
}