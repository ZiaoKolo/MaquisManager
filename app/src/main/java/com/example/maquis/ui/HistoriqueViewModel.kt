package com.example.maquis.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.example.maquis.data.database.AppDatabase
import com.example.maquis.data.database.Boisson
import com.example.maquis.data.database.Vente
import com.example.maquis.ui.adapter.BoissonVendue
import com.example.maquis.ui.adapter.VenteAvecBoissons
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

class HistoriqueViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val venteDao = database.venteDao()
    private val boissonDao = database.boissonDao()

    private val viewModelScope = CoroutineScope(Dispatchers.Main)

    // Filtre actuel
    private val _filtreActif = MutableLiveData<String>("Aujourd'hui")
    val filtreActif: LiveData<String> = _filtreActif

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

    // Ventes avec boissons - Mise à jour automatique
    val ventesAvecBoissons: LiveData<List<VenteAvecBoissons>> = MediatorLiveData<List<VenteAvecBoissons>>().apply {
        var ventes: List<Vente>? = null
        var boissons: List<Boisson>? = null
        var filtre: String = "Aujourd'hui"

        fun update() {
            val currentVentes = ventes
            val currentBoissons = boissons

            if (currentVentes != null && currentBoissons != null) {
                viewModelScope.launch(Dispatchers.IO) {
                    // Créer un map pour accéder rapidement aux boissons par ID
                    val boissonsMap = currentBoissons.associateBy { it.boissonId }

                    // Grouper les ventes par dateVente (timestamp proche = même transaction)
                    // Tolérance de 1 seconde pour regrouper les ventes de la même transaction
                    val ventesGroupees = mutableMapOf<Long, MutableList<Vente>>()

                    for (vente in currentVentes) {
                        // Chercher un groupe existant avec un timestamp proche (moins de 1 seconde)
                        var groupeTrouve = false
                        for ((timestamp, groupe) in ventesGroupees) {
                            if (Math.abs(timestamp - vente.dateVente) < 1000) { // 1 seconde
                                groupe.add(vente)
                                groupeTrouve = true
                                break
                            }
                        }

                        if (!groupeTrouve) {
                            ventesGroupees[vente.dateVente] = mutableListOf(vente)
                        }
                    }

                    val result = ventesGroupees.map { (timestamp, ventesGroupe) ->
                        // Prendre les infos de la première vente du groupe
                        val venteInfo = ventesGroupe.first()

                        // Créer la liste des boissons vendues
                        val boissonsVendues = ventesGroupe.mapNotNull { vente ->
                            val boisson = boissonsMap[vente.boissonId]
                            if (boisson != null) {
                                BoissonVendue(
                                    nom = "${boisson.nom} ${boisson.format}",
                                    quantite = vente.quantite,
                                    prixTotal = vente.montantTotal
                                )
                            } else null
                        }

                        // Calculer le montant total de toutes les boissons
                        val montantTotal = ventesGroupe.sumOf { it.montantTotal }

                        VenteAvecBoissons(
                            venteId = venteInfo.venteId,
                            montantTotal = montantTotal,
                            dateVente = timestamp,
                            statut = venteInfo.statut,
                            boissons = boissonsVendues
                        )
                    }.sortedByDescending { it.dateVente }

                    launch(Dispatchers.Main) {
                        value = result
                    }
                }
            } else {
                value = emptyList()
            }
        }

        // Observer le changement de filtre
        var venteSource: LiveData<List<Vente>>? = null

        addSource(_filtreActif) { nouveauFiltre ->
            filtre = nouveauFiltre

            // Retirer l'ancienne source
            venteSource?.let { removeSource(it) }

            // Ajouter la nouvelle source selon le filtre
            venteSource = if (filtre == "Aujourd'hui") {
                venteDao.getVentesDuJour(startOfDay)
            } else {
                venteDao.getAllVentes()
            }

            addSource(venteSource!!) { ventesData ->
                ventes = ventesData
                update()
            }
        }

        addSource(boissonDao.getAllBoissons()) { boissonsData ->
            boissons = boissonsData
            update()
        }

        // Initialiser avec le filtre "Aujourd'hui"
        venteSource = venteDao.getVentesDuJour(startOfDay)
        addSource(venteSource!!) { ventesData ->
            ventes = ventesData
            update()
        }
    }

    fun changerFiltre(nouveauFiltre: String) {
        _filtreActif.value = nouveauFiltre
    }
}