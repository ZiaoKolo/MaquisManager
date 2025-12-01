package com.example.maquis.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.maquis.R
import com.example.maquis.data.database.PanierEnAttente
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class PaniersAttenteAdapter(
    private val onCharger: (PanierEnAttente) -> Unit,
    private val onValider: (PanierEnAttente) -> Unit,
    private val onSupprimer: (PanierEnAttente) -> Unit
) : ListAdapter<PanierEnAttente, PaniersAttenteAdapter.PanierViewHolder>(PanierDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanierViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_panier_attente, parent, false)
        return PanierViewHolder(view)
    }

    override fun onBindViewHolder(holder: PanierViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PanierViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val txtStatut: TextView = itemView.findViewById(R.id.txtStatutPanier)
        private val txtDate: TextView = itemView.findViewById(R.id.txtDatePanier)
        private val txtNumero: TextView = itemView.findViewById(R.id.txtNumeroPanier)
        private val btnCharger: MaterialButton = itemView.findViewById(R.id.btnChargerPanier)
        private val btnValider: MaterialButton = itemView.findViewById(R.id.btnValiderPanier)
        private val btnSupprimer: MaterialButton = itemView.findViewById(R.id.btnSupprimerPanier)

        fun bind(panier: PanierEnAttente) {
            txtStatut.text = panier.statut
            txtNumero.text = "Panier #${panier.panierId}"

            // Formater la date
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            txtDate.text = dateFormat.format(Date(panier.dateCreation))

            // Couleur du statut
            when (panier.statut) {
                "En attente" -> {
                    txtStatut.setBackgroundResource(R.drawable.bg_statut_moyen)
                    txtStatut.setTextColor(itemView.context.getColor(android.R.color.holo_orange_dark))
                }
                "En cours" -> {
                    txtStatut.setBackgroundResource(R.drawable.bg_statut_bas)
                    txtStatut.setTextColor(itemView.context.getColor(android.R.color.holo_blue_dark))
                }
            }

            btnCharger.setOnClickListener { onCharger(panier) }
            btnValider.setOnClickListener { onValider(panier) }
            btnSupprimer.setOnClickListener { onSupprimer(panier) }
        }
    }

    class PanierDiffCallback : DiffUtil.ItemCallback<PanierEnAttente>() {
        override fun areItemsTheSame(oldItem: PanierEnAttente, newItem: PanierEnAttente): Boolean {
            return oldItem.panierId == newItem.panierId
        }

        override fun areContentsTheSame(oldItem: PanierEnAttente, newItem: PanierEnAttente): Boolean {
            return oldItem == newItem
        }
    }
}