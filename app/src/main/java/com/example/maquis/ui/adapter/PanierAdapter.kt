// app/src/main/java/com/example/maquis/ui/adapter/PanierAdapter.kt
package com.example.maquis.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.maquis.R
import com.example.maquis.data.model.ItemPanier
import com.google.android.material.button.MaterialButton
import com.google.android.material.textview.MaterialTextView

class PanierAdapter(
    private val onAugmenter: (ItemPanier) -> Unit,
    private val onDiminuer: (ItemPanier) -> Unit,
    private val onRetirer: (ItemPanier) -> Unit
) : ListAdapter<ItemPanier, PanierAdapter.PanierViewHolder>(PanierDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanierViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_panier, parent, false)
        return PanierViewHolder(view)
    }

    override fun onBindViewHolder(holder: PanierViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PanierViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val txtNom: MaterialTextView = itemView.findViewById(R.id.txtNomPanier)
        private val txtPrix: MaterialTextView = itemView.findViewById(R.id.txtPrixPanier)
        private val txtQuantite: MaterialTextView = itemView.findViewById(R.id.txtQuantitePanier)
        private val txtSousTotal: MaterialTextView = itemView.findViewById(R.id.txtSousTotalPanier)
        private val btnMoins: MaterialButton = itemView.findViewById(R.id.btnMoins)
        private val btnPlus: MaterialButton = itemView.findViewById(R.id.btnPlus)

        fun bind(item: ItemPanier) {
            txtNom.text = "${item.boisson.nom} ${item.boisson.format}"
            txtPrix.text = "${item.boisson.prixUnitaire} FCFA"
            txtQuantite.text = item.quantite.toString()
            val sousTotal = item.boisson.prixUnitaire * item.quantite
            txtSousTotal.text = "$sousTotal FCFA"

            btnPlus.setOnClickListener { onAugmenter(item) }
            btnMoins.setOnClickListener { onDiminuer(item) }
        }
    }

    class PanierDiffCallback : DiffUtil.ItemCallback<ItemPanier>() {
        override fun areItemsTheSame(oldItem: ItemPanier, newItem: ItemPanier): Boolean {
            return oldItem.boisson.boissonId == newItem.boisson.boissonId
        }

        override fun areContentsTheSame(oldItem: ItemPanier, newItem: ItemPanier): Boolean {
            return oldItem.quantite == newItem.quantite
        }
    }
}