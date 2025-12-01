package com.example.maquis.ui

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.maquis.R
import com.example.maquis.data.database.PanierEnAttente
import com.example.maquis.ui.adapter.PaniersAttenteAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textview.MaterialTextView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PaniersAttenteActivity : AppCompatActivity() {

    private lateinit var viewModel: PaniersAttenteViewModel
    private lateinit var adapter: PaniersAttenteAdapter
    private var currentUserId: Int = 0

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: View

    companion object {
        private const val TAG = "PaniersAttenteActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_paniers_attente)

        currentUserId = intent.getIntExtra("USER_ID", 0)
        if (currentUserId == 0) {
            val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
            currentUserId = prefs.getInt("USER_ID", 0)
        }

        if (currentUserId == 0) {
            Toast.makeText(this, "Erreur: Utilisateur non identifié", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupViewModel()
        setupViews()
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[PaniersAttenteViewModel::class.java]
        viewModel.chargerPaniers(currentUserId)
    }

    private fun setupViews() {
        recyclerView = findViewById(R.id.recyclerViewPaniersAttente)
        emptyView = findViewById(R.id.emptyViewPaniers)
    }

    private fun setupRecyclerView() {
        adapter = PaniersAttenteAdapter(
            onCharger = { panier ->
                showChargerDialog(panier)
            },
            onValider = { panier ->
                showValiderDialog(panier)
            },
            onSupprimer = { panier ->
                showSupprimerDialog(panier)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@PaniersAttenteActivity)
            adapter = this@PaniersAttenteActivity.adapter
        }
    }

    private fun setupObservers() {
        viewModel.paniers.observe(this) { paniers ->
            adapter.submitList(paniers)

            if (paniers.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyView.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyView.visibility = View.GONE
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.actionSuccess.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "Action effectuée avec succès", Toast.LENGTH_SHORT).show()
                viewModel.resetActionSuccess()
            }
        }
    }

    private fun setupClickListeners() {
        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    private fun showChargerDialog(panier: PanierEnAttente) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Charger le panier")
            .setMessage("Voulez-vous charger ce panier pour continuer la vente ?")
            .setPositiveButton("Charger") { _, _ ->
                // Retourner à VentesActivity avec l'ID du panier
                val intent = intent
                intent.putExtra("PANIER_ID", panier.panierId)
                setResult(RESULT_OK, intent)
                finish()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showValiderDialog(panier: PanierEnAttente) {
        CoroutineScope(Dispatchers.Main).launch {
            val items = viewModel.getItemsPreview(panier.panierId)
            val montantTotal = items.sumOf { it.prixUnitaire * it.quantite }

            val message = buildString {
                append("Articles dans ce panier :\n\n")
                items.forEach { item ->
                    append("• ${item.quantite}x article\n")
                }
                append("\nTotal: $montantTotal FCFA")
            }

            MaterialAlertDialogBuilder(this@PaniersAttenteActivity)
                .setTitle("Valider la vente")
                .setMessage(message)
                .setPositiveButton("Confirmer") { _, _ ->
                    viewModel.validerPanier(panier.panierId, currentUserId)
                    Toast.makeText(this@PaniersAttenteActivity, "Vente validée!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Annuler", null)
                .show()
        }
    }

    private fun showSupprimerDialog(panier: PanierEnAttente) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Supprimer le panier")
            .setMessage("Le stock sera restauré. Confirmer la suppression ?")
            .setPositiveButton("Supprimer") { _, _ ->
                viewModel.supprimerPanier(panier.panierId)
                Toast.makeText(this, "Panier supprimé", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }
}