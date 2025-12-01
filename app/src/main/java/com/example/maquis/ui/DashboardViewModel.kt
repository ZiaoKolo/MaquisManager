package com.example.maquis.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import com.example.maquis.data.database.AppDatabase
import com.example.maquis.data.database.Boisson
import com.example.maquis.data.database.Vente
import java.util.*

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val venteDao = database.venteDao()
    private val boissonDao = database.boissonDao()

    // Date du début du jour
    private val startOfDay: Long
        get() {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            return calendar.timeInMillis
        }

    // Revenu du jour - Mise à jour automatique en temps réel
    val revenuDuJour: LiveData<Int?> = venteDao.getRevenuDuJour(startOfDay)

    // Revenu total (depuis le début) - Mise à jour automatique
    val revenuTotal: LiveData<Int?> = venteDao.getRevenuTotal()

    // Nombre de transactions du jour - Mise à jour automatique
    val nombreVentesDuJour: LiveData<Int> = venteDao.getNombreVentesDuJour(startOfDay)

    // Total de bouteilles vendues
    val totalBouteillesVendues: LiveData<Int> = venteDao.getTotalBouteillesVendues(startOfDay)

    // Boissons en alerte - Utilise MediatorLiveData pour écouter les changements
    val boissonsEnAlerte: LiveData<List<Boisson>> = MediatorLiveData<List<Boisson>>().apply {
        addSource(boissonDao.getAllBoissons()) { boissons ->
            // Filtrer les boissons en alerte chaque fois que la liste change
            value = boissons.filter { boisson ->
                boisson.stockActuel <= boisson.seuilAlerte
            }
        }
    }

    // Top 5 des boissons vendues - Mise à jour automatique et combinée
    val topBoissonsVendues: LiveData<List<Pair<String, Int>>> = MediatorLiveData<List<Pair<String, Int>>>().apply {
        var ventes: List<Vente>? = null
        var boissons: List<Boisson>? = null

        fun update() {
            val currentVentes = ventes
            val currentBoissons = boissons

            if (currentVentes != null && currentBoissons != null) {
                // Calculer les quantités vendues par boisson
                val ventesParBoisson = mutableMapOf<Int, Int>()
                for (vente in currentVentes) {
                    ventesParBoisson[vente.boissonId] =
                        ventesParBoisson.getOrDefault(vente.boissonId, 0) + vente.quantite
                }

                // Créer la liste des boissons avec leurs quantités
                val boissonsAvecVentes = currentBoissons.mapNotNull { boisson ->
                    val quantite = ventesParBoisson[boisson.boissonId] ?: 0
                    if (quantite > 0) {
                        boisson.nom to quantite
                    } else {
                        null
                    }
                }

                // Trier par quantité décroissante et prendre le top 5
                val top5 = boissonsAvecVentes
                    .sortedByDescending { it.second }
                    .take(5)

                value = top5
            } else {
                value = emptyList()
            }
        }

        addSource(venteDao.getVentesDuJour(startOfDay)) { ventesData ->
            ventes = ventesData
            update()
        }

        addSource(boissonDao.getAllBoissons()) { boissonsData ->
            boissons = boissonsData
            update()
        }
    }
}