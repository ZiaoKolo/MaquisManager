package com.example.maquis.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.maquis.R
import com.example.maquis.ui.adapter.HistoriqueAdapter
import com.google.android.material.button.MaterialButton

class HistoriqueActivity : AppCompatActivity() {

    private lateinit var viewModel: HistoriqueViewModel
    private lateinit var adapter: HistoriqueAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyView: View
    private lateinit var btnAujourdhui: MaterialButton
    private lateinit var btnTout: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historique)

        // Initialiser le ViewModel
        viewModel = ViewModelProvider(this)[HistoriqueViewModel::class.java]

        // Initialiser les vues
        initViews()

        // Configurer le RecyclerView
        setupRecyclerView()

        // Observer les données
        observeData()

        // Configurer les filtres
        setupFilters()

        // Bouton retour
        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewHistorique)
        emptyView = findViewById(R.id.emptyView)
        btnAujourdhui = findViewById(R.id.btnAujourdhui)
        btnTout = findViewById(R.id.btnTout)
    }

    private fun setupRecyclerView() {
        adapter = HistoriqueAdapter()
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun observeData() {
        viewModel.ventesAvecBoissons.observe(this) { ventes ->
            adapter.submitList(ventes)

            // Afficher/masquer le message vide
            if (ventes.isEmpty()) {
                recyclerView.visibility = View.GONE
                emptyView.visibility = View.VISIBLE
            } else {
                recyclerView.visibility = View.VISIBLE
                emptyView.visibility = View.GONE
            }
        }

        viewModel.filtreActif.observe(this) { filtre ->
            updateFilterButtons(filtre)
        }
    }

    private fun setupFilters() {
        btnAujourdhui.setOnClickListener {
            viewModel.changerFiltre("Aujourd'hui")
        }

        btnTout.setOnClickListener {
            viewModel.changerFiltre("Tout")
        }
    }

    private fun updateFilterButtons(filtreActif: String) {
        val orangePrimary = Color.parseColor("#FF5722")
        val orangeClair = Color.parseColor("#FFE5DD")
        val blanc = Color.WHITE

        if (filtreActif == "Aujourd'hui") {
            // Bouton Aujourd'hui actif (orange foncé avec texte blanc)
            btnAujourdhui.backgroundTintList = android.content.res.ColorStateList.valueOf(orangePrimary)
            btnAujourdhui.setTextColor(blanc)
            btnAujourdhui.iconTint = android.content.res.ColorStateList.valueOf(blanc)
            btnAujourdhui.strokeWidth = 0

            // Bouton Tout inactif (orange clair avec texte orange)
            btnTout.backgroundTintList = android.content.res.ColorStateList.valueOf(orangeClair)
            btnTout.setTextColor(orangePrimary)
            btnTout.iconTint = android.content.res.ColorStateList.valueOf(orangePrimary)
            btnTout.strokeWidth = 0
        } else {
            // Bouton Tout actif (orange foncé avec texte blanc)
            btnTout.backgroundTintList = android.content.res.ColorStateList.valueOf(orangePrimary)
            btnTout.setTextColor(blanc)
            btnTout.iconTint = android.content.res.ColorStateList.valueOf(blanc)
            btnTout.strokeWidth = 0

            // Bouton Aujourd'hui inactif (orange clair avec texte orange)
            btnAujourdhui.backgroundTintList = android.content.res.ColorStateList.valueOf(orangeClair)
            btnAujourdhui.setTextColor(orangePrimary)
            btnAujourdhui.iconTint = android.content.res.ColorStateList.valueOf(orangePrimary)
            btnAujourdhui.strokeWidth = 0
        }
    }
}