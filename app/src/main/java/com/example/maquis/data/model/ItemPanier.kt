package com.example.maquis.data.model

import com.example.maquis.data.database.Boisson

/**
 * Classe représentant un article dans le panier de vente
 */
data class ItemPanier(
    val boisson: Boisson,
    var quantite: Int
)