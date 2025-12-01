package com.example.maquis.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.maquis.MainActivity
import com.example.maquis.R
import com.example.maquis.data.database.Boisson
import com.example.maquis.ui.adapter.StockAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class StockActivity : AppCompatActivity() {

    private lateinit var viewModel: StockViewModel
    private lateinit var adapter: StockAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout
    private lateinit var btnAddBoisson: ExtendedFloatingActionButton
    private val alertedBoissons = mutableSetOf<Int>() // Pour éviter les alertes dupliquées

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stock)

        // Initialiser le ViewModel
        viewModel = ViewModelProvider(this)[StockViewModel::class.java]

        // Initialiser les vues
        initViews()

        // Configurer le RecyclerView
        setupRecyclerView()

        // Observer les données
        observeData()

        // Observer les alertes de stock
        observeStockAlerts()

        // Navigation
        setupNavigation()

        // Bouton retour
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        // Bouton ajouter
        btnAddBoisson.setOnClickListener {
            val intent = Intent(this, AddEditBoissonActivity::class.java)
            startActivity(intent)
        }
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewStock)
        emptyStateLayout = findViewById(R.id.emptyStateLayout)
        btnAddBoisson = findViewById(R.id.btnAddBoisson)
    }

    private fun setupRecyclerView() {
        adapter = StockAdapter(
            onPlusClick = { boisson ->
                viewModel.incrementStock(boisson)
            },
            onMinusClick = { boisson ->
                viewModel.decrementStock(boisson)
            },
            onItemClick = { boisson ->
                // Ouvrir l'écran d'édition
                val intent = Intent(this, AddEditBoissonActivity::class.java)
                intent.putExtra("BOISSON_ID", boisson.boissonId)
                startActivity(intent)
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@StockActivity)
            adapter = this@StockActivity.adapter
        }
    }

    private fun observeData() {
        viewModel.allBoissons.observe(this) { boissons ->
            if (boissons.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyStateLayout.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyStateLayout.visibility = View.GONE
                adapter.submitList(boissons)
            }
        }
    }

    private fun observeStockAlerts() {
        // Cette observation est maintenant inutile car les alertes
        // s'affichent dans le Dashboard via updateAlertes()
        // Cette méthode n'est conservée que pour les dialogues popup (optionnel)
        viewModel.boissonsEnAlerte.observe(this) { boissonsEnAlerte ->
            // Les alertes s'affichent maintenant dans le Dashboard
            // Vous pouvez ajouter ici des notifications toast/dialogues si souhaité
        }
    }

    private fun showLowStockAlert(boisson: Boisson) {
        // Déterminer le type d'alerte selon le stock
        val (titre, dialogMessage, icon) = when {
            boisson.stockActuel == 0 -> {
                Triple(
                    "Rupture de stock",
                    "${boisson.nom} est en rupture de stock!",
                    R.drawable.ic_warning
                )
            }
            boisson.stockActuel <= boisson.seuilAlerte -> {
                Triple(
                    "Stock faible",
                    "${boisson.nom} - Stock actuel: ${boisson.stockActuel} ${boisson.format}\nSeuil d'alerte: ${boisson.seuilAlerte}",
                    R.drawable.ic_alert
                )
            }
            else -> return // Pas d'alerte nécessaire
        }

        // Afficher un dialogue d'alerte
        MaterialAlertDialogBuilder(this)
            .setTitle(titre)
            .setMessage(dialogMessage)
            .setIcon(icon)
            .setPositiveButton("Recharger") { _, _ ->
                // Ouvrir l'écran d'édition pour recharger le stock
                val intent = Intent(this, AddEditBoissonActivity::class.java)
                intent.putExtra("BOISSON_ID", boisson.boissonId)
                startActivity(intent)
            }
            .setNegativeButton("Fermer") { dialog, _ ->
                dialog.dismiss()
            }
            .show()

        // Afficher également un Toast pour notification rapide
        val toastMessage = when {
            boisson.stockActuel == 0 -> "${boisson.nom}: RUPTURE DE STOCK"
            else -> "${boisson.nom}: Stock faible (${boisson.stockActuel})"
        }
        Toast.makeText(this, toastMessage, Toast.LENGTH_LONG).show()
    }

    private fun setupNavigation() {
        findViewById<LinearLayout>(R.id.navDashboard).setOnClickListener {
            val intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.navStock).setOnClickListener {
            // Déjà sur Stock - faire rien ou rafraîchir
        }

        findViewById<LinearLayout>(R.id.navHistorique).setOnClickListener {
            val intent = Intent(this, HistoriqueActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        // Réinitialiser les alertes affichées quand on revient à l'activité
        // Pour permettre les alertes à nouveau
        // (optionnel selon votre besoin)
    }
}