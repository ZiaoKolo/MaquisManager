package com.example.maquis.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.maquis.R
import com.example.maquis.ui.adapter.BoissonsVenteAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textview.MaterialTextView

class VentesActivity : AppCompatActivity() {

    private lateinit var viewModel: VentesViewModel
    private lateinit var adapter: BoissonsVenteAdapter
    private var currentUserId: Int = 0

    private lateinit var recyclerViewBoissons: RecyclerView
    private lateinit var badgeNotif: MaterialTextView
    private lateinit var badgePaniersAttente: MaterialTextView
    private lateinit var btnNotifications: View
    private lateinit var btnPaniersAttente: View
    private lateinit var navHistorique: LinearLayout
    private lateinit var navVentes: LinearLayout

    companion object {
        private const val TAG = "VentesActivity"
        private const val REQUEST_CODE_PANIERS_ATTENTE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ventes)

        recyclerViewBoissons = findViewById(R.id.recyclerViewBoissons)
        badgeNotif = findViewById(R.id.badgeNotif)
        badgePaniersAttente = findViewById(R.id.badgePaniersAttente)
        btnNotifications = findViewById(R.id.btnNotifications)
        btnPaniersAttente = findViewById(R.id.btnPaniersAttente)
        navHistorique = findViewById(R.id.navHistorique)
        navVentes = findViewById(R.id.navVentes)

        currentUserId = intent.getIntExtra("USER_ID", 0)
        if (currentUserId == 0) {
            val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
            currentUserId = prefs.getInt("USER_ID", 0)
        }

        Log.d(TAG, "CurrentUserId: $currentUserId")

        if (currentUserId == 0) {
            Toast.makeText(this, "Erreur: Utilisateur non identifié", Toast.LENGTH_LONG).show()
            currentUserId = 1
        }

        setupViewModel()
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
        setupBottomNavigation()
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[VentesViewModel::class.java]
    }

    private fun setupBottomNavigation() {
        navVentes.setOnClickListener {
            // Déjà sur la page Ventes
        }

        navHistorique.setOnClickListener {
            val intent = Intent(this, HistoriqueActivity::class.java)
            intent.putExtra("USER_ID", currentUserId)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        adapter = BoissonsVenteAdapter { boisson ->
            viewModel.ajouterAuPanier(boisson)
            Toast.makeText(this, "${boisson.nom} ajouté au panier", Toast.LENGTH_SHORT).show()
        }

        recyclerViewBoissons.apply {
            layoutManager = GridLayoutManager(this@VentesActivity, 2)
            adapter = this@VentesActivity.adapter
        }
    }

    private fun setupObservers() {
        viewModel.boissons.observe(this) { boissons ->
            Log.d(TAG, "Boissons loaded: ${boissons.size}")
            adapter.submitList(boissons)
        }

        viewModel.panier.observe(this) { panier ->
            Log.d(TAG, "Panier updated: ${panier.size} items")
            updateCartBadge(panier.size)
        }

        // Observer le nombre de paniers en attente
        viewModel.getNombrePaniersEnAttente(currentUserId).observe(this) { nombre ->
            updatePaniersAttenteBadge(nombre)
        }

        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Log.e(TAG, "Error: $it")
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.venteSuccess.observe(this) { success ->
            Log.d(TAG, "Vente success: $success")
            if (success) {
                Toast.makeText(this, "Vente enregistrée avec succès!", Toast.LENGTH_LONG).show()
                viewModel.resetVenteSuccess()
            }
        }

        viewModel.panierMisEnAttente.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Panier mis en attente", Toast.LENGTH_SHORT).show()
                viewModel.resetPanierMisEnAttente()
            }
        }
    }

    private fun setupClickListeners() {
        btnNotifications.setOnClickListener {
            val panier = viewModel.panier.value
            Log.d(TAG, "Panier clicked, size: ${panier?.size}")
            if (panier.isNullOrEmpty()) {
                Toast.makeText(this, "Le panier est vide", Toast.LENGTH_SHORT).show()
            } else {
                showPanierDialog()
            }
        }

        // Nouveau bouton pour les paniers en attente
        btnPaniersAttente.setOnClickListener {
            val intent = Intent(this, PaniersAttenteActivity::class.java)
            intent.putExtra("USER_ID", currentUserId)
            startActivityForResult(intent, REQUEST_CODE_PANIERS_ATTENTE)
        }
    }

    private fun updateCartBadge(count: Int) {
        if (count > 0) {
            badgeNotif.visibility = View.VISIBLE
            badgeNotif.text = count.toString()
        } else {
            badgeNotif.visibility = View.GONE
        }
    }

    private fun updatePaniersAttenteBadge(count: Int) {
        if (count > 0) {
            badgePaniersAttente.visibility = View.VISIBLE
            badgePaniersAttente.text = count.toString()
        } else {
            badgePaniersAttente.visibility = View.GONE
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_PANIERS_ATTENTE && resultCode == RESULT_OK) {
            val panierId = data?.getIntExtra("PANIER_ID", -1) ?: -1
            if (panierId > 0) {
                // Charger le panier depuis les paniers en attente
                viewModel.chargerPanierAttente(panierId)
                Toast.makeText(this, "Panier chargé", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showPanierDialog() {
        val panier = viewModel.panier.value ?: return
        val montantTotal = viewModel.montantTotal.value ?: 0

        Log.d(TAG, "Showing panier dialog - Items: ${panier.size}, Total: $montantTotal, UserId: $currentUserId")

        val message = buildString {
            panier.forEach { item ->
                append("${item.boisson.nom} ${item.boisson.format}\n")
                append("  Quantité: ${item.quantite}\n")
                append("  Prix: ${item.boisson.prixUnitaire * item.quantite} FCFA\n\n")
            }
            append("TOTAL: $montantTotal FCFA")
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Panier (${panier.size} articles)")
            .setMessage(message)
            .setPositiveButton("Valider la vente") { dialog, which ->
                Log.d(TAG, "Valider la vente clicked")
                if (currentUserId > 0) {
                    viewModel.validerVente(currentUserId)
                } else {
                    Toast.makeText(this, "Erreur: Utilisateur non identifié", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Vider") { dialog, which ->
                Log.d(TAG, "Vider le panier clicked")
                viewModel.viderPanier()
                Toast.makeText(this, "Panier vidé", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Mettre en attente") { dialog, which ->
                Log.d(TAG, "Mettre en attente clicked")
                showStatutDialog()
            }
            .show()
    }

    private fun showStatutDialog() {
        val statuts = arrayOf("En attente", "En cours")

        MaterialAlertDialogBuilder(this)
            .setTitle("Choisir le statut")
            .setItems(statuts) { dialog, which ->
                val statutChoisi = statuts[which]
                if (currentUserId > 0) {
                    viewModel.mettreEnAttente(currentUserId, statutChoisi)
                    Toast.makeText(this, "Panier mis $statutChoisi", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Erreur: Utilisateur non identifié", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}