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
import com.example.maquis.MainActivity
import com.example.maquis.R

class LoginActivity : AppCompatActivity() {

    private lateinit var viewModel: LoginViewModel
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var errorText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var registerLink: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialiser le ViewModel
        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]

        // Initialiser les vues
        initViews()

        // Observer les résultats
        observeViewModel()

        // Configurer les listeners
        setupListeners()
    }

    private fun initViews() {
        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        errorText = findViewById(R.id.errorText)
        progressBar = findViewById(R.id.progressBar)
        registerLink = findViewById(R.id.registerLink)
    }

    private fun observeViewModel() {
        // Observer le résultat de connexion
        viewModel.loginResult.observe(this) { result ->
            // ✅ Vérifie si result n'est pas null avant d'y accéder
            result?.onSuccess { user ->
                Toast.makeText(this, "Bienvenue ${user.username}!", Toast.LENGTH_SHORT).show()
                // Rediriger vers MainActivity
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }

            result?.onFailure { exception ->
                errorText.visibility = View.VISIBLE
                errorText.text = exception.message ?: "Erreur de connexion"
            }
        }

        // Observer l'état de chargement
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                progressBar.visibility = View.VISIBLE
                loginButton.text = ""
                loginButton.isEnabled = false
            } else {
                progressBar.visibility = View.GONE
                loginButton.text = "Se connecter"
                loginButton.isEnabled = true
            }
        }
    }


    private fun setupListeners() {
        // Bouton de connexion
        loginButton.setOnClickListener {
            hideError()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            // Effectuer la connexion (la validation est dans le ViewModel)
            viewModel.loginUser(email, password)
        }

        // Lien vers inscription
        registerLink.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showError(message: String) {
        errorText.visibility = View.VISIBLE
        errorText.text = message
    }

    private fun hideError() {
        errorText.visibility = View.GONE
    }
}