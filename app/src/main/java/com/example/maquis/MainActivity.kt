package com.example.maquis

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.maquis.ui.DashboardActivity
import com.example.maquis.ui.VentesActivity
import com.example.maquis.utils.AdminPasswordManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class MainActivity : AppCompatActivity() {

    private lateinit var cardServeuse: CardView
    private lateinit var cardGerant: CardView
    private lateinit var adminPasswordManager: AdminPasswordManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialiser le gestionnaire de mot de passe admin
        adminPasswordManager = AdminPasswordManager(this)

        setupViews()
        setupClickListeners()
    }

    private fun setupViews() {
        cardServeuse = findViewById(R.id.cardServeuse)
        cardGerant = findViewById(R.id.cardGerant)
    }

    private fun setupClickListeners() {
        // Clic sur SERVEUSE → VentesActivity (accès direct)
        cardServeuse.setOnClickListener {
            val intent = Intent(this, VentesActivity::class.java)
            intent.putExtra("USER_ID", 1)
            intent.putExtra("USERNAME", "Serveuse")
            intent.putExtra("USER_ROLE", "serveuse")
            startActivity(intent)
        }

        // Clic sur GÉRANT → Dialog d'authentification
        cardGerant.setOnClickListener {
            showAdminLoginDialog()
        }
    }

    private fun showAdminLoginDialog() {
        // Créer le dialog
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_login, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        // Récupérer les vues du dialog
        val passwordInputLayout = dialogView.findViewById<TextInputLayout>(R.id.passwordInputLayout)
        val passwordInput = dialogView.findViewById<TextInputEditText>(R.id.passwordInput)
        val errorMessage = dialogView.findViewById<TextView>(R.id.errorMessage)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btnCancel)
        val btnLogin = dialogView.findViewById<MaterialButton>(R.id.btnLogin)

        // Bouton Annuler
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        // Bouton Valider
        btnLogin.setOnClickListener {
            val password = passwordInput.text?.toString() ?: ""

            if (password.isEmpty()) {
                errorMessage.text = "Veuillez entrer un mot de passe"
                errorMessage.visibility = View.VISIBLE
                passwordInputLayout.error = " "
                return@setOnClickListener
            }

            // Vérifier le mot de passe
            if (adminPasswordManager.verifyPassword(password)) {
                // Mot de passe correct → Accéder au dashboard
                dialog.dismiss()
                openDashboard()
            } else {
                // Mot de passe incorrect
                errorMessage.text = "Mot de passe incorrect"
                errorMessage.visibility = View.VISIBLE
                passwordInputLayout.error = " "
                passwordInput.setText("")

                // Animation de secousse (shake)
                passwordInputLayout.animate()
                    .translationX(-10f)
                    .setDuration(50)
                    .withEndAction {
                        passwordInputLayout.animate()
                            .translationX(10f)
                            .setDuration(50)
                            .withEndAction {
                                passwordInputLayout.animate()
                                    .translationX(0f)
                                    .setDuration(50)
                                    .start()
                            }
                            .start()
                    }
                    .start()
            }
        }

        // Permettre la validation avec la touche "Entrée"
        passwordInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                btnLogin.performClick()
                true
            } else {
                false
            }
        }

        // Masquer l'erreur quand l'utilisateur tape
        passwordInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                errorMessage.visibility = View.GONE
                passwordInputLayout.error = null
            }
        }

        // Afficher le dialog
        dialog.show()

        // Focus automatique sur le champ de mot de passe
        passwordInput.requestFocus()
    }

    private fun openDashboard() {
        val intent = Intent(this, DashboardActivity::class.java)
        intent.putExtra("USER_ID", 2)
        intent.putExtra("USERNAME", "Gérant")
        intent.putExtra("USER_ROLE", "gerant")
        startActivity(intent)
    }
}