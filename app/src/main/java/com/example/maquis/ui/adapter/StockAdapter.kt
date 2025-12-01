package com.example.maquis.ui.adapter

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.maquis.R
import com.example.maquis.data.database.Boisson
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class StockAdapter(
    private val onPlusClick: (Boisson) -> Unit,
    private val onMinusClick: (Boisson) -> Unit,
    private val onItemClick: (Boisson) -> Unit
) : ListAdapter<Boisson, StockAdapter.BoissonViewHolder>(BoissonDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BoissonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stock_boisson, parent, false)
        return BoissonViewHolder(view)
    }

    override fun onBindViewHolder(holder: BoissonViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BoissonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imgBoisson: ImageView = itemView.findViewById(R.id.imgBoisson)
        private val tvNomBoisson: TextView = itemView.findViewById(R.id.tvNomBoisson)
        private val tvFormatBoisson: TextView = itemView.findViewById(R.id.tvFormatBoisson)
        private val tvPrixBoisson: TextView = itemView.findViewById(R.id.tvPrixBoisson)
        private val tvStockQuantite: TextView = itemView.findViewById(R.id.tvStockQuantite)
        private val btnPlus: MaterialCardView = itemView.findViewById(R.id.btnPlus)
        private val btnMinus: MaterialCardView = itemView.findViewById(R.id.btnMinus)

        fun bind(boisson: Boisson) {
            tvNomBoisson.text = boisson.nom
            tvFormatBoisson.text = "Format: ${boisson.format}"
            tvPrixBoisson.text = "${boisson.prixUnitaire} FCFA"
            tvStockQuantite.text = boisson.stockActuel.toString()

            // Charger l'image de manière asynchrone
            loadBoissonImage(boisson.imageUrl)

            // Nettoyer les anciens listeners
            btnPlus.setOnClickListener(null)
            btnMinus.setOnClickListener(null)
            itemView.setOnClickListener(null)

            // Configurer les nouveaux listeners
            btnPlus.setOnClickListener {
                onPlusClick(boisson)
            }

            btnMinus.setOnClickListener {
                if (boisson.stockActuel > 0) {
                    onMinusClick(boisson)
                }
            }

            // Mettre à jour l'état du bouton moins basé sur le stock actuel
            updateMinusButtonState(boisson.stockActuel)

            // Click sur l'item
            itemView.setOnClickListener {
                onItemClick(boisson)
            }
        }

        private fun updateMinusButtonState(currentStock: Int) {
            val isEnabled = currentStock > 0
            btnMinus.isEnabled = isEnabled
            btnMinus.alpha = if (isEnabled) 1.0f else 0.5f
        }

        private fun loadBoissonImage(imagePath: String?) {
            if (imagePath.isNullOrEmpty()) {
                imgBoisson.setImageResource(R.drawable.ic_coffee)
                return
            }

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val file = File(imagePath)
                    if (file.exists()) {
                        val bitmap = BitmapFactory.decodeFile(imagePath)
                        withContext(Dispatchers.Main) {
                            if (bitmap != null) {
                                imgBoisson.setImageBitmap(bitmap)
                            } else {
                                imgBoisson.setImageResource(R.drawable.ic_coffee)
                            }
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            imgBoisson.setImageResource(R.drawable.ic_coffee)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    withContext(Dispatchers.Main) {
                        imgBoisson.setImageResource(R.drawable.ic_coffee)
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

        // Optionnel: pour une meilleure performance avec les changements de payload
        override fun getChangePayload(oldItem: Boisson, newItem: Boisson): Any? {
            return if (oldItem.stockActuel != newItem.stockActuel) {
                "STOCK_CHANGED"
            } else {
                super.getChangePayload(oldItem, newItem)
            }
        }
    }
}