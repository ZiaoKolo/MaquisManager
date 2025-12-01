package com.example.maquis.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.maquis.R

class RegisterActivity : AppCompatActivity() {

    private lateinit var viewModel: RegisterViewModel
    private lateinit var usernameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var confirmPasswordInput: EditText
    private lateinit var registerButton: Button
    private lateinit var errorText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var loginLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Initialiser le ViewModel
        viewModel = ViewModelProvider(this)[RegisterViewModel::class.java]

        // Initialiser les vues
        initViews()

        // Observer les résultats
        observeViewModel()

        // Configurer les listeners
        setupListeners()
    }

    private fun initViews() {
        usernameInput = findViewById(R.id.usernameInput)
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        confirmPasswordInput = findViewById(R.id.confirmPasswordInput)
        registerButton = findViewById(R.id.registerButton)
        errorText = findViewById(R.id.errorText)
        progressBar = findViewById(R.id.progressBar)
        loginLink = findViewById(R.id.loginLink)
    }

    private fun observeViewModel() {
        // Observer le résultat d'inscription
        viewModel.registerResult.observe(this) { result ->
            result.onSuccess { user ->
                Toast.makeText(this, "Compte créé avec succès!", Toast.LENGTH_SHORT).show()
                // Rediriger vers LoginActivity
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            result.onFailure { exception ->
                errorText.visibility = View.VISIBLE
                errorText.text = exception.message ?: "Erreur lors de l'inscription"
            }
        }

        // Observer l'état de chargement
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                progressBar.visibility = View.VISIBLE
                registerButton.text = ""
                registerButton.isEnabled = false
            } else {
                progressBar.visibility = View.GONE
                registerButton.text = "Créer un compte"
                registerButton.isEnabled = true
            }
        }
    }

    private fun setupListeners() {
        // Bouton d'inscription
        registerButton.setOnClickListener {
            hideError()
            val username = usernameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val confirmPassword = confirmPasswordInput.text.toString().trim()

            // Effectuer l'inscription (la validation est faite dans le ViewModel)
            viewModel.register(username, email, password, confirmPassword)
        }

        // Lien vers connexion
        loginLink.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun hideError() {
        errorText.visibility = View.GONE
    }
}