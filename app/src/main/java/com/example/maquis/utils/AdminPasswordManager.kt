package com.example.maquis.utils

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

class AdminPasswordManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("maquis_admin_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ADMIN_PASSWORD = "admin_password_hash"
        private const val DEFAULT_PASSWORD = "admin123" // Mot de passe par défaut
    }

    init {
        // Initialiser avec un mot de passe par défaut si aucun n'existe
        if (!hasPassword()) {
            setPassword(DEFAULT_PASSWORD)
        }
    }

    /**
     * Hash le mot de passe avec SHA-256
     */
    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Vérifie si un mot de passe admin existe
     */
    private fun hasPassword(): Boolean {
        return prefs.contains(KEY_ADMIN_PASSWORD)
    }

    /**
     * Définit un nouveau mot de passe admin
     */
    fun setPassword(password: String): Boolean {
        return try {
            val hashedPassword = hashPassword(password)
            prefs.edit().putString(KEY_ADMIN_PASSWORD, hashedPassword).apply()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Vérifie si le mot de passe fourni est correct
     */
    fun verifyPassword(password: String): Boolean {
        val storedHash = prefs.getString(KEY_ADMIN_PASSWORD, null) ?: return false
        val inputHash = hashPassword(password)
        return storedHash == inputHash
    }

    /**
     * Obtient le mot de passe par défaut (pour information)
     */
    fun getDefaultPassword(): String {
        return DEFAULT_PASSWORD
    }

    /**
     * Réinitialise le mot de passe au mot de passe par défaut
     */
    fun resetPassword() {
        setPassword(DEFAULT_PASSWORD)
    }
}