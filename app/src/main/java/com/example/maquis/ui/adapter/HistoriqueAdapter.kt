package com.example.maquis.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.maquis.R
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

data class VenteAvecBoissons(
    val venteId: Int,
    val montantTotal: Int,
    val dateVente: Long,
    val statut: String,
    val boissons: List<BoissonVendue>
)

data class BoissonVendue(
    val nom: String,
    val quantite: Int,
    val prixTotal: Int
)

class HistoriqueAdapter : ListAdapter<VenteAvecBoissons, HistoriqueAdapter.HistoriqueViewHolder>(VenteDiffCallback()) {

    private val expandedItems = mutableSetOf<Int>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoriqueViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_historique_vente, parent, false)
        return HistoriqueViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoriqueViewHolder, position: Int) {
        holder.bind(getItem(position), expandedItems.contains(position))
    }

    inner class HistoriqueViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val txtHeureVente: TextView = itemView.findViewById(R.id.txtHeureVente)
        private val txtMontantVente: TextView = itemView.findViewById(R.id.txtMontantVente)
        private val txtStatutVente: TextView = itemView.findViewById(R.id.txtStatutVente)
        private val listeBoissonsContainer: LinearLayout = itemView.findViewById(R.id.listeBoissonsContainer)
        private val boissonsListContainer: LinearLayout = itemView.findViewById(R.id.boissonsListContainer)
        private val btnExpandCollapse: ImageView = itemView.findViewById(R.id.btnExpandCollapse)

        fun bind(vente: VenteAvecBoissons, isExpanded: Boolean) {
            // Formater l'heure
            val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
            txtHeureVente.text = dateFormat.format(Date(vente.dateVente))

            // Formater le montant
            val formatter = NumberFormat.getNumberInstance(Locale.FRANCE)
            txtMontantVente.text = "${formatter.format(vente.montantTotal)} FCFA"

            // Statut avec couleurs selon la maquette
            txtStatutVente.text = vente.statut
            when (vente.statut) {
                "En cours" -> {
                    txtStatutVente.setBackgroundResource(R.drawable.bg_statut_moyen)
                    txtStatutVente.setTextColor(itemView.context.getColor(android.R.color.holo_orange_dark))
                }
                "Terminé" -> {
                    txtStatutVente.setBackgroundResource(R.drawable.bg_statut_bas)
                    txtStatutVente.setTextColor(itemView.context.getColor(android.R.color.holo_green_dark))
                }
                else -> {
                    txtStatutVente.setBackgroundResource(R.drawable.bg_statut_critique)
                    txtStatutVente.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
                }
            }

            // Afficher/masquer la liste des boissons avec animation
            if (isExpanded) {
                listeBoissonsContainer.visibility = View.VISIBLE
                btnExpandCollapse.animate().rotation(180f).setDuration(200).start()
                afficherBoissons(vente.boissons)
            } else {
                listeBoissonsContainer.visibility = View.GONE
                btnExpandCollapse.animate().rotation(0f).setDuration(200).start()
            }

            // Click listener pour expand/collapse
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    if (expandedItems.contains(position)) {
                        expandedItems.remove(position)
                    } else {
                        expandedItems.add(position)
                    }
                    notifyItemChanged(position)
                }
            }
        }

        private fun afficherBoissons(boissons: List<BoissonVendue>) {
            boissonsListContainer.removeAllViews()
            val formatter = NumberFormat.getNumberInstance(Locale.FRANCE)

            boissons.forEach { boisson ->
                val boissonView = LayoutInflater.from(itemView.context)
                    .inflate(R.layout.item_boisson_historique, boissonsListContainer, false)

                val txtQuantite = boissonView.findViewById<TextView>(R.id.txtQuantiteBoisson)
                val txtNom = boissonView.findViewById<TextView>(R.id.txtNomBoisson)
                val txtPrix = boissonView.findViewById<TextView>(R.id.txtPrixBoisson)

                txtQuantite.text = "${boisson.quantite}×"
                txtNom.text = boisson.nom
                txtPrix.text = formatter.format(boisson.prixTotal)

                boissonsListContainer.addView(boissonView)
            }
        }
    }

    class VenteDiffCallback : DiffUtil.ItemCallback<VenteAvecBoissons>() {
        override fun areItemsTheSame(oldItem: VenteAvecBoissons, newItem: VenteAvecBoissons): Boolean {
            return oldItem.venteId == newItem.venteId
        }

        override fun areContentsTheSame(oldItem: VenteAvecBoissons, newItem: VenteAvecBoissons): Boolean {
            return oldItem == newItem
        }
    }
}