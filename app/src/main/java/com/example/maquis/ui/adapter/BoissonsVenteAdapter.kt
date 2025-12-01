package com.example.maquis.ui.adapter

import android.graphics.BitmapFactory
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.maquis.R
import com.example.maquis.data.database.Boisson
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textview.MaterialTextView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class BoissonsVenteAdapter(
    private val onBoissonClick: (Boisson) -> Unit
) : ListAdapter<Boisson, BoissonsVenteAdapter.BoissonViewHolder>(BoissonDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoissonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stock_vente_boisson, parent, false)
        return BoissonViewHolder(view)
    }

    override fun onBindViewHolder(holder: BoissonViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BoissonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardBoisson: MaterialCardView = itemView.findViewById(R.id.cardBoisson)
        private val frameImage: View = itemView.findViewById(R.id.frameImage)
        private val viewBackground: View = itemView.findViewById(R.id.viewBackground)
        private val imgBoisson: ImageView = itemView.findViewById(R.id.imgBoisson)
        private val txtNomBoisson: MaterialTextView = itemView.findViewById(R.id.txtNomBoisson)
        private val txtPrixBoisson: MaterialTextView = itemView.findViewById(R.id.txtPrixBoisson)
        private val txtStockBoisson: MaterialTextView = itemView.findViewById(R.id.txtStockBoisson)
        private val btnAjouter: FloatingActionButton = itemView.findViewById(R.id.btnAjouterPanier)

        fun bind(boisson: Boisson) {
            txtNomBoisson.text = "${boisson.nom} ${boisson.format}"
            txtPrixBoisson.text = "${boisson.prixUnitaire} FCFA"
            txtStockBoisson.text = "Stock: ${boisson.stockActuel}"

            // Charger l'image de la boisson
            loadBoissonImage(boisson.imageUrl)

            // Fond blanc pour toutes les cartes
            viewBackground.setBackgroundColor(Color.WHITE)

            // Changer la couleur du badge selon le stock
            // Changer la couleur du badge selon le stock
            when {
                boisson.stockActuel > 20 -> {
                    txtStockBoisson.setBackgroundResource(R.drawable.bg_statut_bas)
                    txtStockBoisson.setTextColor(Color.parseColor("#4CAF50")) // Vert
                }
                boisson.stockActuel > 10 -> {
                    txtStockBoisson.setBackgroundResource(R.drawable.bg_statut_moyen)
                    txtStockBoisson.setTextColor(Color.parseColor("#FF9800")) // Orange
                }
                else -> {
                    txtStockBoisson.setBackgroundResource(R.drawable.bg_statut_critique)
                    txtStockBoisson.setTextColor(Color.parseColor("#F44336")) // Rouge
                }
            }

            // Désactiver si stock épuisé
            btnAjouter.isEnabled = boisson.stockActuel > 0
            cardBoisson.alpha = if (boisson.stockActuel > 0) 1f else 0.5f

            btnAjouter.setOnClickListener {
                if (boisson.stockActuel > 0) {
                    onBoissonClick(boisson)
                }
            }
        }

        private fun loadBoissonImage(imagePath: String?) {
            if (imagePath.isNullOrEmpty()) {
                // Image par défaut
                imgBoisson.setImageResource(R.drawable.ic_bottle)
                return
            }

            // Charger l'image en arrière-plan
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val file = File(imagePath)
                    if (file.exists()) {
                        val bitmap = BitmapFactory.decodeFile(imagePath)
                        withContext(Dispatchers.Main) {
                            if (bitmap != null) {
                                imgBoisson.setImageBitmap(bitmap)
                            } else {
                                imgBoisson.setImageResource(R.drawable.ic_bottle)
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            imgBoisson.setImageResource(R.drawable.ic_bottle)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(Dispatchers.Main) {
                        imgBoisson.setImageResource(R.drawable.ic_bottle)
                    }
                }
            }
        }
    }

    class BoissonDiffCallback : DiffUtil.ItemCallback<Boisson>() {
        override fun areItemsTheSame(oldItem: Boisson, newItem: Boisson): Boolean {
            return oldItem.boissonId == newItem.boissonId
        }

        override fun areContentsTheSame(oldItem: Boisson, newItem: Boisson): Boolean {
            return oldItem == newItem
        }
    }
}