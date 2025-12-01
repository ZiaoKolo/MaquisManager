package com.example.maquis.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.maquis.R
import com.example.maquis.data.database.Boisson
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch
import java.io.InputStream

class AddEditBoissonActivity : AppCompatActivity() {

    private lateinit var viewModel: StockViewModel
    private var currentBoisson: Boisson? = null
    private var selectedImageBitmap: Bitmap? = null
    private var isEditMode = false

    private lateinit var imgBoissonPreview: ImageView
    private lateinit var btnSelectImage: MaterialButton
    private lateinit var btnTakePhoto: MaterialButton
    private lateinit var etNom: EditText
    private lateinit var etFormat: EditText
    private lateinit var etPrix: EditText
    private lateinit var etStock: EditText
    private lateinit var etSeuilAlerte: EditText
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button

    // Lanceurs d'activités pour la galerie et la caméra
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { loadImageFromUri(it) }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            selectedImageBitmap = it
            imgBoissonPreview.setImageBitmap(it)
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Permission caméra refusée", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_boisson)

        viewModel = ViewModelProvider(this)[StockViewModel::class.java]

        initViews()
        setupClickListeners()

        // Vérifier si on est en mode édition
        val boissonId = intent.getIntExtra("BOISSON_ID", -1)
        if (boissonId != -1) {
            isEditMode = true
            loadBoissonData(boissonId)
        }

        updateUI()
    }

    private fun initViews() {
        imgBoissonPreview = findViewById(R.id.imgBoissonPreview)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        btnTakePhoto = findViewById(R.id.btnTakePhoto)
        etNom = findViewById(R.id.etNom)
        etFormat = findViewById(R.id.etFormat)
        etPrix = findViewById(R.id.etPrix)
        etStock = findViewById(R.id.etStock)
        etSeuilAlerte = findViewById(R.id.etSeuilAlerte)
        btnSave = findViewById(R.id.btnSave)
        btnDelete = findViewById(R.id.btnDelete)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }
    }

    private fun setupClickListeners() {
        btnSelectImage.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        btnTakePhoto.setOnClickListener {
            checkCameraPermission()
        }

        btnSave.setOnClickListener {
            saveBoisson()
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                launchCamera()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun launchCamera() {
        cameraLauncher.launch(null)
    }

    private fun loadImageFromUri(uri: Uri) {
        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            selectedImageBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            imgBoissonPreview.setImageBitmap(selectedImageBitmap)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Erreur lors du chargement de l'image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadBoissonData(boissonId: Int) {
        lifecycleScope.launch {
            currentBoisson = viewModel.getBoissonById(boissonId)
            currentBoisson?.let { boisson ->
                etNom.setText(boisson.nom)
                etFormat.setText(boisson.format)
                etPrix.setText(boisson.prixUnitaire.toString())
                etStock.setText(boisson.stockActuel.toString())
                etSeuilAlerte.setText(boisson.seuilAlerte.toString())

                // Charger l'image existante
                if (!boisson.imageUrl.isNullOrEmpty()) {
                    val bitmap = viewModel.loadImage(boisson.imageUrl)
                    if (bitmap != null) {
                        imgBoissonPreview.setImageBitmap(bitmap)
                        selectedImageBitmap = bitmap
                    }
                }
            }
        }
    }

    private fun saveBoisson() {
        val nom = etNom.text.toString().trim()
        val format = etFormat.text.toString().trim()
        val prixStr = etPrix.text.toString().trim()
        val stockStr = etStock.text.toString().trim()
        val seuilStr = etSeuilAlerte.text.toString().trim()

        if (nom.isEmpty()) {
            etNom.error = "Le nom est obligatoire"
            return
        }

        if (format.isEmpty()) {
            etFormat.error = "Le format est obligatoire"
            return
        }

        val prix = prixStr.toIntOrNull()
        if (prix == null || prix <= 0) {
            etPrix.error = "Prix invalide"
            return
        }

        val stock = stockStr.toIntOrNull()
        if (stock == null || stock < 0) {
            etStock.error = "Stock invalide"
            return
        }

        val seuil = seuilStr.toIntOrNull() ?: 10

        if (isEditMode && currentBoisson != null) {
            val updatedBoisson = currentBoisson!!.copy(
                nom = nom,
                format = format,
                prixUnitaire = prix,
                stockActuel = stock,
                seuilAlerte = seuil
            )

            viewModel.updateBoisson(
                boisson = updatedBoisson,
                imageBitmap = selectedImageBitmap,
                onSuccess = {
                    Toast.makeText(this, "Boisson mise à jour", Toast.LENGTH_SHORT).show()
                    finish()
                },
                onError = { error ->
                    Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            val newBoisson = Boisson(
                nom = nom,
                format = format,
                prixUnitaire = prix,
                stockActuel = stock,
                seuilAlerte = seuil
            )

            viewModel.addBoisson(
                boisson = newBoisson,
                imageBitmap = selectedImageBitmap,
                onSuccess = {
                    Toast.makeText(this, "Boisson ajoutée", Toast.LENGTH_SHORT).show()
                    finish()
                },
                onError = { error ->
                    Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Supprimer la boisson")
            .setMessage("Êtes-vous sûr de vouloir supprimer cette boisson ?")
            .setPositiveButton("Supprimer") { _, _ ->
                currentBoisson?.let { boisson ->
                    viewModel.deleteBoisson(
                        boisson = boisson,
                        onSuccess = {
                            Toast.makeText(this, "Boisson supprimée", Toast.LENGTH_SHORT).show()
                            finish()
                        },
                        onError = { error ->
                            Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun updateUI() {
        if (isEditMode) {
            findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).title = "Modifier la boisson"
            btnDelete.visibility = Button.VISIBLE
            btnSave.text = "Mettre à jour"
        } else {
            findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar).title = "Nouvelle boisson"
            btnDelete.visibility = Button.GONE
            btnSave.text = "Ajouter"
        }
    }
}