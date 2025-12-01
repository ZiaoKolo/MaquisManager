package com.example.maquis.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.maquis.data.database.AppDatabase
import com.example.maquis.data.database.Boisson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class StockViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val boissonDao = database.boissonDao()
    private val context = application.applicationContext

    // Liste de toutes les boissons
    val allBoissons: LiveData<List<Boisson>> = boissonDao.getAllBoissons()

    // Liste des boissons en alerte (stock <= seuilAlerte)
    val boissonsEnAlerte: LiveData<List<Boisson>> = boissonDao.getBoissonsEnAlerte()

    // Répertoire pour stocker les images
    private val imagesDir = File(context.filesDir, "boisson_images").apply {
        if (!exists()) mkdirs()
    }

    // Sauvegarder une image et retourner le chemin
    suspend fun saveImage(bitmap: Bitmap, boissonId: Int? = null): String? = withContext(Dispatchers.IO) {
        try {
            val fileName = if (boissonId != null) {
                "boisson_$boissonId.jpg"
            } else {
                "boisson_temp_${System.currentTimeMillis()}.jpg"
            }

            val imageFile = File(imagesDir, fileName)
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            imageFile.absolutePath
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    // Charger une image depuis le chemin
    suspend fun loadImage(imagePath: String?): Bitmap? = withContext(Dispatchers.IO) {
        if (imagePath == null) return@withContext null
        try {
            val file = File(imagePath)
            if (file.exists()) {
                BitmapFactory.decodeFile(imagePath)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Supprimer une image
    private suspend fun deleteImage(imagePath: String?) = withContext(Dispatchers.IO) {
        if (imagePath != null) {
            try {
                val file = File(imagePath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Ajouter une nouvelle boisson avec image
    fun addBoisson(boisson: Boisson, imageBitmap: Bitmap?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                if (boisson.nom.isBlank()) {
                    onError("Le nom de la boisson est obligatoire")
                    return@launch
                }
                if (boisson.prixUnitaire <= 0) {
                    onError("Le prix doit être supérieur à 0")
                    return@launch
                }
                if (boisson.stockActuel < 0) {
                    onError("Le stock ne peut pas être négatif")
                    return@launch
                }

                // Insérer d'abord la boisson pour obtenir l'ID
                val newId = boissonDao.insertBoisson(boisson)

                // Sauvegarder l'image si elle existe
                if (imageBitmap != null) {
                    val imagePath = saveImage(imageBitmap, newId.toInt())
                    if (imagePath != null) {
                        // Mettre à jour la boisson avec le chemin de l'image
                        val updatedBoisson = boisson.copy(
                            boissonId = newId.toInt(),
                            imageUrl = imagePath
                        )
                        boissonDao.updateBoisson(updatedBoisson)
                    }
                }

                onSuccess()
            } catch (e: Exception) {
                onError("Erreur lors de l'ajout: ${e.message}")
            }
        }
    }

    // Mettre à jour une boisson avec image
    fun updateBoisson(boisson: Boisson, imageBitmap: Bitmap?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                if (boisson.nom.isBlank()) {
                    onError("Le nom de la boisson est obligatoire")
                    return@launch
                }
                if (boisson.prixUnitaire <= 0) {
                    onError("Le prix doit être supérieur à 0")
                    return@launch
                }
                if (boisson.stockActuel < 0) {
                    onError("Le stock ne peut pas être négatif")
                    return@launch
                }

                var updatedBoisson = boisson

                // Si une nouvelle image est fournie
                if (imageBitmap != null) {
                    // Supprimer l'ancienne image si elle existe
                    deleteImage(boisson.imageUrl)

                    // Sauvegarder la nouvelle image
                    val imagePath = saveImage(imageBitmap, boisson.boissonId)
                    if (imagePath != null) {
                        updatedBoisson = boisson.copy(imageUrl = imagePath)
                    }
                }

                boissonDao.updateBoisson(updatedBoisson)
                onSuccess()
            } catch (e: Exception) {
                onError("Erreur lors de la mise à jour: ${e.message}")
            }
        }
    }

    // Supprimer une boisson et son image
    fun deleteBoisson(boisson: Boisson, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                // Supprimer l'image associée
                deleteImage(boisson.imageUrl)

                // Supprimer la boisson
                boissonDao.deleteBoisson(boisson)
                onSuccess()
            } catch (e: Exception) {
                onError("Erreur lors de la suppression: ${e.message}")
            }
        }
    }

    // Augmenter le stock
    fun incrementStock(boisson: Boisson, quantity: Int = 1) {
        viewModelScope.launch {
            try {
                val updatedBoisson = boisson.copy(stockActuel = boisson.stockActuel + quantity)
                boissonDao.updateBoisson(updatedBoisson)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Diminuer le stock
    fun decrementStock(boisson: Boisson, quantity: Int = 1) {
        viewModelScope.launch {
            try {
                if (boisson.stockActuel >= quantity) {
                    val updatedBoisson = boisson.copy(stockActuel = boisson.stockActuel - quantity)
                    boissonDao.updateBoisson(updatedBoisson)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Obtenir une boisson par ID
    suspend fun getBoissonById(id: Int): Boisson? {
        return try {
            boissonDao.getBoissonById(id)
        } catch (e: Exception) {
            null
        }
    }
}