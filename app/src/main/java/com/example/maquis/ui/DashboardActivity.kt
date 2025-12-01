package com.example.maquis.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import com.example.maquis.R
import com.example.maquis.data.database.Boisson
import com.example.maquis.utils.AdminPasswordManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var viewModel: DashboardViewModel
    private lateinit var revenuDuJourTextView: TextView
    private lateinit var revenuTotalTextView: TextView
    private lateinit var bouteillesVenduesTextView: TextView
    private lateinit var transactionsDuJourTextView: TextView
    private lateinit var alertesContainer: LinearLayout
    private lateinit var adminPasswordManager: AdminPasswordManager
    private lateinit var contentLayout: View

    // Références pour les barres du graphique
    private lateinit var barChart1: View
    private lateinit var barChart2: View
    private lateinit var barChart3: View
    private lateinit var barChart4: View
    private lateinit var barChart5: View

    private lateinit var label1: TextView
    private lateinit var label2: TextView
    private lateinit var label3: TextView
    private lateinit var label4: TextView
    private lateinit var label5: TextView

    private lateinit var chartContainer: LinearLayout
    private lateinit var emptyChartMessage: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        adminPasswordManager = AdminPasswordManager(this)
        viewModel = ViewModelProvider(this)[DashboardViewModel::class.java]

        initViews()
        observeData()
        setupNavigation()
        setupPasswordButton()
        setupExportButton()
    }

    private fun initViews() {
        revenuDuJourTextView = findViewById(R.id.revenuDuJour)
        revenuTotalTextView = findViewById(R.id.revenuTotal)
        bouteillesVenduesTextView = findViewById(R.id.bouteillesVendues)
        transactionsDuJourTextView = findViewById(R.id.transactionsDuJour)
        alertesContainer = findViewById(R.id.alertesContainer)
        contentLayout = findViewById(R.id.dashboardContent)

        barChart1 = findViewById(R.id.barChart1)
        barChart2 = findViewById(R.id.barChart2)
        barChart3 = findViewById(R.id.barChart3)
        barChart4 = findViewById(R.id.barChart4)
        barChart5 = findViewById(R.id.barChart5)

        label1 = findViewById(R.id.label1)
        label2 = findViewById(R.id.label2)
        label3 = findViewById(R.id.label3)
        label4 = findViewById(R.id.label4)
        label5 = findViewById(R.id.label5)

        chartContainer = findViewById(R.id.chartContainer)
        emptyChartMessage = findViewById(R.id.emptyChartMessage)
    }

    private fun setupExportButton() {
        val btnExport = findViewById<ImageView>(R.id.btnExport)
        btnExport.setOnClickListener {
            showExportDialog()
        }
    }

    private fun showExportDialog() {
        val options = arrayOf("Exporter en PDF", "Exporter en Image")

        AlertDialog.Builder(this)
            .setTitle("Exporter le tableau de bord")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> exportToPdf()
                    1 -> exportToImage()
                }
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun exportToPdf() {
        try {
            val dateFormat = SimpleDateFormat("dd-MM-yyyy_HH-mm", Locale.FRANCE)
            val fileName = "Dashboard_${dateFormat.format(Date())}.pdf"

            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
            val page = pdfDocument.startPage(pageInfo)

            val canvas = page.canvas
            val paint = android.graphics.Paint()
            val formatter = NumberFormat.getNumberInstance(Locale.FRANCE)

            // Titre
            paint.textSize = 24f
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            paint.color = resources.getColor(R.color.text_primary, null)
            canvas.drawText("RAPPORT DASHBOARD", 50f, 50f, paint)

            // Date
            paint.textSize = 14f
            paint.typeface = android.graphics.Typeface.DEFAULT
            paint.color = resources.getColor(R.color.text_secondary, null)
            canvas.drawText("Date: ${SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.FRANCE).format(Date())}", 50f, 80f, paint)

            var yPos = 120f

            // Statistiques principales
            paint.textSize = 18f
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            paint.color = resources.getColor(R.color.text_primary, null)
            canvas.drawText("STATISTIQUES", 50f, yPos, paint)
            yPos += 40f

            paint.textSize = 14f
            paint.typeface = android.graphics.Typeface.DEFAULT

            // Revenu du jour
            canvas.drawText("Revenu du jour:", 70f, yPos, paint)
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText("${revenuDuJourTextView.text}", 300f, yPos, paint)
            yPos += 30f

            // Revenu total
            paint.typeface = android.graphics.Typeface.DEFAULT
            canvas.drawText("Revenu total:", 70f, yPos, paint)
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText("${revenuTotalTextView.text}", 300f, yPos, paint)
            yPos += 30f

            // Bouteilles vendues
            paint.typeface = android.graphics.Typeface.DEFAULT
            canvas.drawText("Bouteilles vendues:", 70f, yPos, paint)
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText("${bouteillesVenduesTextView.text}", 300f, yPos, paint)
            yPos += 30f

            // Transactions
            paint.typeface = android.graphics.Typeface.DEFAULT
            canvas.drawText("Transactions du jour:", 70f, yPos, paint)
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText("${transactionsDuJourTextView.text}", 300f, yPos, paint)
            yPos += 50f

            // Top 5 des boissons
            paint.textSize = 18f
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            paint.color = resources.getColor(R.color.text_primary, null)
            canvas.drawText("TOP 5 DES BOISSONS VENDUES", 50f, yPos, paint)
            yPos += 40f

            paint.textSize = 14f
            viewModel.topBoissonsVendues.value?.let { topBoissons ->
                if (topBoissons.isEmpty()) {
                    paint.typeface = android.graphics.Typeface.DEFAULT
                    paint.color = resources.getColor(R.color.text_secondary, null)
                    canvas.drawText("Aucune vente aujourd'hui", 70f, yPos, paint)
                    yPos += 30f
                } else {
                    topBoissons.forEachIndexed { index, (nom, quantite) ->
                        paint.typeface = android.graphics.Typeface.DEFAULT
                        paint.color = resources.getColor(R.color.text_primary, null)
                        canvas.drawText("${index + 1}. $nom", 70f, yPos, paint)
                        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
                        canvas.drawText("$quantite unités", 350f, yPos, paint)
                        yPos += 30f
                    }
                }
            }
            yPos += 20f

            // Alertes stock
            paint.textSize = 18f
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            paint.color = resources.getColor(R.color.text_primary, null)
            canvas.drawText("ALERTES STOCK", 50f, yPos, paint)
            yPos += 40f

            paint.textSize = 14f
            viewModel.boissonsEnAlerte.value?.let { boissons ->
                if (boissons.isEmpty()) {
                    paint.typeface = android.graphics.Typeface.DEFAULT
                    paint.color = resources.getColor(R.color.text_secondary, null)
                    canvas.drawText("✓ Aucune alerte stock", 70f, yPos, paint)
                } else {
                    boissons.forEach { boisson ->
                        paint.typeface = android.graphics.Typeface.DEFAULT
                        paint.color = android.graphics.Color.RED
                        canvas.drawText("⚠ ${boisson.nom}", 70f, yPos, paint)
                        val stockText = when {
                            boisson.stockActuel == 0 -> "Stock épuisé!"
                            boisson.stockActuel <= boisson.seuilAlerte / 2 -> "Stock très bas: ${boisson.stockActuel}"
                            else -> "Stock faible: ${boisson.stockActuel}"
                        }
                        canvas.drawText(stockText, 350f, yPos, paint)
                        yPos += 30f
                    }
                }
            }

            pdfDocument.finishPage(page)

            // Sauvegarder le fichier
            val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            pdfDocument.close()
            fos.close()

            Toast.makeText(this, "PDF exporté: ${file.absolutePath}", Toast.LENGTH_LONG).show()

            // Partager le fichier
            shareFile(file, "application/pdf")

        } catch (e: Exception) {
            Toast.makeText(this, "Erreur lors de l'export PDF: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun exportToImage() {
        try {
            val dateFormat = SimpleDateFormat("dd-MM-yyyy_HH-mm", Locale.FRANCE)
            val fileName = "Dashboard_${dateFormat.format(Date())}.png"

            // Créer un bitmap avec fond blanc
            val width = 1080
            val height = 1920
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(android.graphics.Color.WHITE)

            val paint = android.graphics.Paint()
            val formatter = NumberFormat.getNumberInstance(Locale.FRANCE)

            // Titre
            paint.textSize = 48f
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            paint.color = resources.getColor(R.color.text_primary, null)
            canvas.drawText("RAPPORT DASHBOARD", 80f, 100f, paint)

            // Date
            paint.textSize = 32f
            paint.typeface = android.graphics.Typeface.DEFAULT
            paint.color = resources.getColor(R.color.text_secondary, null)
            canvas.drawText("Date: ${SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.FRANCE).format(Date())}", 80f, 160f, paint)

            var yPos = 250f

            // Statistiques principales
            paint.textSize = 40f
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            paint.color = resources.getColor(R.color.text_primary, null)
            canvas.drawText("STATISTIQUES", 80f, yPos, paint)
            yPos += 80f

            paint.textSize = 32f
            paint.typeface = android.graphics.Typeface.DEFAULT

            // Revenu du jour
            canvas.drawText("Revenu du jour:", 120f, yPos, paint)
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText("${revenuDuJourTextView.text}", 600f, yPos, paint)
            yPos += 60f

            // Revenu total
            paint.typeface = android.graphics.Typeface.DEFAULT
            canvas.drawText("Revenu total:", 120f, yPos, paint)
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText("${revenuTotalTextView.text}", 600f, yPos, paint)
            yPos += 60f

            // Bouteilles vendues
            paint.typeface = android.graphics.Typeface.DEFAULT
            canvas.drawText("Bouteilles vendues:", 120f, yPos, paint)
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText("${bouteillesVenduesTextView.text}", 600f, yPos, paint)
            yPos += 60f

            // Transactions
            paint.typeface = android.graphics.Typeface.DEFAULT
            canvas.drawText("Transactions du jour:", 120f, yPos, paint)
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            canvas.drawText("${transactionsDuJourTextView.text}", 600f, yPos, paint)
            yPos += 100f

            // Top 5 des boissons
            paint.textSize = 40f
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            paint.color = resources.getColor(R.color.text_primary, null)
            canvas.drawText("TOP 5 DES BOISSONS", 80f, yPos, paint)
            yPos += 80f

            paint.textSize = 32f
            viewModel.topBoissonsVendues.value?.let { topBoissons ->
                if (topBoissons.isEmpty()) {
                    paint.typeface = android.graphics.Typeface.DEFAULT
                    paint.color = resources.getColor(R.color.text_secondary, null)
                    canvas.drawText("Aucune vente aujourd'hui", 120f, yPos, paint)
                    yPos += 60f
                } else {
                    topBoissons.forEachIndexed { index, (nom, quantite) ->
                        paint.typeface = android.graphics.Typeface.DEFAULT
                        paint.color = resources.getColor(R.color.text_primary, null)
                        canvas.drawText("${index + 1}. $nom", 120f, yPos, paint)
                        paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
                        canvas.drawText("$quantite unités", 700f, yPos, paint)
                        yPos += 60f
                    }
                }
            }
            yPos += 40f

            // Alertes stock
            paint.textSize = 40f
            paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
            paint.color = resources.getColor(R.color.text_primary, null)
            canvas.drawText("ALERTES STOCK", 80f, yPos, paint)
            yPos += 80f

            paint.textSize = 32f
            viewModel.boissonsEnAlerte.value?.let { boissons ->
                if (boissons.isEmpty()) {
                    paint.typeface = android.graphics.Typeface.DEFAULT
                    paint.color = resources.getColor(R.color.text_secondary, null)
                    canvas.drawText("✓ Aucune alerte stock", 120f, yPos, paint)
                } else {
                    boissons.forEach { boisson ->
                        paint.typeface = android.graphics.Typeface.DEFAULT
                        paint.color = android.graphics.Color.RED
                        canvas.drawText("⚠ ${boisson.nom}", 120f, yPos, paint)
                        val stockText = when {
                            boisson.stockActuel == 0 -> "Stock épuisé!"
                            boisson.stockActuel <= boisson.seuilAlerte / 2 -> "Très bas: ${boisson.stockActuel}"
                            else -> "Faible: ${boisson.stockActuel}"
                        }
                        canvas.drawText(stockText, 700f, yPos, paint)
                        yPos += 60f
                    }
                }
            }

            // Sauvegarder l'image
            val file = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), fileName)
            val fos = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            fos.close()

            Toast.makeText(this, "Image exportée: ${file.absolutePath}", Toast.LENGTH_LONG).show()

            // Partager le fichier
            shareFile(file, "image/png")

        } catch (e: Exception) {
            Toast.makeText(this, "Erreur lors de l'export image: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun shareFile(file: File, mimeType: String) {
        try {
            val uri = FileProvider.getUriForFile(
                this,
                "${applicationContext.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Partager le tableau de bord"))
        } catch (e: Exception) {
            Toast.makeText(this, "Erreur lors du partage: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupPasswordButton() {
        val btnCalendar = findViewById<ImageView>(R.id.btnCalendar)
        btnCalendar.setOnClickListener {
            showChangePasswordDialog()
        }
    }

    private fun showChangePasswordDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        val oldPasswordInputLayout = dialogView.findViewById<TextInputLayout>(R.id.oldPasswordInputLayout)
        val oldPasswordInput = dialogView.findViewById<TextInputEditText>(R.id.oldPasswordInput)
        val newPasswordInputLayout = dialogView.findViewById<TextInputLayout>(R.id.newPasswordInputLayout)
        val newPasswordInput = dialogView.findViewById<TextInputEditText>(R.id.newPasswordInput)
        val confirmPasswordInputLayout = dialogView.findViewById<TextInputLayout>(R.id.confirmPasswordInputLayout)
        val confirmPasswordInput = dialogView.findViewById<TextInputEditText>(R.id.confirmPasswordInput)
        val errorMessage = dialogView.findViewById<TextView>(R.id.errorMessage)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)
        val btnSave = dialogView.findViewById<MaterialButton>(R.id.btnSave)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val oldPassword = oldPasswordInput.text?.toString() ?: ""
            val newPassword = newPasswordInput.text?.toString() ?: ""
            val confirmPassword = confirmPasswordInput.text?.toString() ?: ""

            oldPasswordInputLayout.error = null
            newPasswordInputLayout.error = null
            confirmPasswordInputLayout.error = null
            errorMessage.visibility = View.GONE

            when {
                oldPassword.isEmpty() -> {
                    oldPasswordInputLayout.error = "Requis"
                    errorMessage.text = "Veuillez remplir tous les champs"
                    errorMessage.visibility = View.VISIBLE
                }
                newPassword.isEmpty() -> {
                    newPasswordInputLayout.error = "Requis"
                    errorMessage.text = "Veuillez remplir tous les champs"
                    errorMessage.visibility = View.VISIBLE
                }
                confirmPassword.isEmpty() -> {
                    confirmPasswordInputLayout.error = "Requis"
                    errorMessage.text = "Veuillez remplir tous les champs"
                    errorMessage.visibility = View.VISIBLE
                }
                !adminPasswordManager.verifyPassword(oldPassword) -> {
                    oldPasswordInputLayout.error = "Incorrect"
                    errorMessage.text = "L'ancien mot de passe est incorrect"
                    errorMessage.visibility = View.VISIBLE
                }
                newPassword.length < 6 -> {
                    newPasswordInputLayout.error = "Trop court"
                    errorMessage.text = "Le mot de passe doit contenir au moins 6 caractères"
                    errorMessage.visibility = View.VISIBLE
                }
                newPassword != confirmPassword -> {
                    confirmPasswordInputLayout.error = "Différent"
                    errorMessage.text = "Les mots de passe ne correspondent pas"
                    errorMessage.visibility = View.VISIBLE
                }
                else -> {
                    if (adminPasswordManager.setPassword(newPassword)) {
                        dialog.dismiss()
                        Toast.makeText(
                            this,
                            "Mot de passe changé avec succès",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        errorMessage.text = "Erreur lors du changement de mot de passe"
                        errorMessage.visibility = View.VISIBLE
                    }
                }
            }
        }

        dialog.show()
    }

    private fun observeData() {
        val formatter = NumberFormat.getNumberInstance(Locale.FRANCE)

        viewModel.revenuDuJour.observe(this) { revenu ->
            revenuDuJourTextView.text = "${formatter.format(revenu ?: 0)} FCFA"
        }

        viewModel.revenuTotal.observe(this) { revenu ->
            revenuTotalTextView.text = "${formatter.format(revenu ?: 0)} FCFA"
        }

        viewModel.totalBouteillesVendues.observe(this) { total ->
            bouteillesVenduesTextView.text = total.toString()
        }

        viewModel.nombreVentesDuJour.observe(this) { nombre ->
            transactionsDuJourTextView.text = nombre.toString()
        }

        viewModel.topBoissonsVendues.observe(this) { topBoissons ->
            updateBarChart(topBoissons)
        }

        viewModel.boissonsEnAlerte.observe(this) { boissons ->
            updateAlertes(boissons)
        }
    }

    private fun updateBarChart(topBoissons: List<Pair<String, Int>>) {
        val bars = listOf(barChart1, barChart2, barChart3, barChart4, barChart5)
        val labels = listOf(label1, label2, label3, label4, label5)

        if (topBoissons.isEmpty()) {
            chartContainer.visibility = View.GONE
            emptyChartMessage.visibility = View.VISIBLE
            return
        }

        chartContainer.visibility = View.VISIBLE
        emptyChartMessage.visibility = View.GONE

        bars.forEach {
            it.visibility = View.GONE
            val params = it.layoutParams as LinearLayout.LayoutParams
            params.weight = 0f
            it.layoutParams = params
        }
        labels.forEach {
            it.visibility = View.GONE
            it.text = ""
        }

        val maxQuantite = topBoissons.maxOfOrNull { it.second } ?: 1

        topBoissons.forEachIndexed { index, (nom, quantite) ->
            if (index < bars.size) {
                bars[index].visibility = View.VISIBLE
                labels[index].visibility = View.VISIBLE

                val formattedNom = if (nom.length > 12) {
                    val words = nom.split(" ")
                    if (words.size > 1) {
                        "${words[0]}\n${words.drop(1).joinToString(" ").take(10)}"
                    } else {
                        "${nom.take(10)}\n..."
                    }
                } else {
                    nom
                }
                labels[index].text = formattedNom

                val heightPercent = maxOf(10, (quantite.toFloat() / maxQuantite * 100).toInt())
                val layoutParams = bars[index].layoutParams as LinearLayout.LayoutParams
                layoutParams.weight = heightPercent.toFloat()
                bars[index].layoutParams = layoutParams
            }
        }
    }

    private fun updateAlertes(boissons: List<Boisson>) {
        alertesContainer.removeAllViews()

        if (boissons.isEmpty()) {
            val noAlertView = TextView(this).apply {
                text = "✓ Aucune alerte stock"
                textSize = 14f
                setTextColor(resources.getColor(R.color.text_secondary, null))
                setPadding(
                    resources.getDimensionPixelSize(R.dimen.padding_medium),
                    resources.getDimensionPixelSize(R.dimen.padding_medium),
                    resources.getDimensionPixelSize(R.dimen.padding_medium),
                    resources.getDimensionPixelSize(R.dimen.padding_medium)
                )
            }
            alertesContainer.addView(noAlertView)
            return
        }

        boissons.forEach { boisson ->
            val alertView = layoutInflater.inflate(R.layout.item_alerte_stock, alertesContainer, false)

            val nomBoisson = alertView.findViewById<TextView>(R.id.nomBoisson)
            val stockActuel = alertView.findViewById<TextView>(R.id.stockActuel)

            nomBoisson.text = boisson.nom

            val stockText = when {
                boisson.stockActuel == 0 -> "⚠️ Stock épuisé!"
                boisson.stockActuel <= boisson.seuilAlerte / 2 -> "⚠️ Stock très bas: ${boisson.stockActuel}"
                else -> "⚠️ Stock faible: ${boisson.stockActuel} (Seuil: ${boisson.seuilAlerte})"
            }
            stockActuel.text = stockText

            val layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            layoutParams.setMargins(16, 0, 16, 8)
            alertView.layoutParams = layoutParams

            alertesContainer.addView(alertView)
        }
    }

    private fun setupNavigation() {
        findViewById<LinearLayout>(R.id.navDashboard).setOnClickListener {
            // Déjà sur le dashboard
        }

        findViewById<LinearLayout>(R.id.navStock).setOnClickListener {
            val intent = Intent(this, StockActivity::class.java)
            startActivity(intent)
        }

        findViewById<LinearLayout>(R.id.navHistorique).setOnClickListener {
            val intent = Intent(this, HistoriqueActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
    }
}