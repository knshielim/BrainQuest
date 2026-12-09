package com.example.brainquest.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Patterns
import androidx.core.content.edit

// Log in and sign up
class AuthManager(context: Context) {

    private val appContext = context.applicationContext
    private val db = DatabaseHelper(appContext)
    private val prefs: SharedPreferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Logged-in user
    val currentEmail: String? get() = prefs.getString(KEY_CURRENT, null)

    val isLoggedIn: Boolean get() = currentUser != null

    val currentUser: User? get() = currentEmail?.let { db.getUserByEmail(it) }

    val currentUserId: Long? get() = currentUser?.id

    val isAdmin: Boolean get() = currentUser?.role == Roles.ADMIN

    // Name from sign up
    fun nameFor(email: String): String = db.getUserByEmail(normalise(email))?.name.orEmpty()

    // Sign up
    fun signUp(name: String, email: String, password: String, confirm: String, role: String): String? {
        val mail = normalise(email)
        val error = when {
            name.isBlank() -> "Please enter your name"
            !Patterns.EMAIL_ADDRESS.matcher(mail).matches() -> "Please enter a valid e-mail"
            db.getUserByEmail(mail) != null -> "An account with this e-mail already exists"
            password.length < MIN_PASSWORD -> "Password must be at least $MIN_PASSWORD characters"
            password != confirm -> "Passwords do not match"
            role == Roles.ADMIN -> "Admin accounts are made by an admin"
            else -> null
        }
        if (error != null) return error

        if (db.addUser(name.trim(), mail, PasswordHasher.newHash(password), role) == -1L) {
            return "Could not create the account"
        }
        // Fresh start (clears old progress saved for this e-mail)
        appContext.deleteSharedPreferences(progressFileForEmail(mail))
        prefs.edit { putString(KEY_CURRENT, mail) }
        return null
    }

    // Log in
    fun login(email: String, password: String): String? {
        val mail = normalise(email)
        if (mail.isEmpty() || password.isEmpty()) return "Please enter your e-mail and password"
        val saved = db.getPasswordHash(mail) ?: return "No account found for this e-mail"
        if (!PasswordHasher.matches(password, saved)) return "Wrong password, please try again"
        prefs.edit { putString(KEY_CURRENT, mail) }
        return null
    }

    fun logout() {
        prefs.edit { remove(KEY_CURRENT) }
    }

    private fun normalise(email: String) = email.trim().lowercase()

    companion object {
        private const val PREFS_NAME = "brainquest_accounts"
        private const val KEY_CURRENT = "current_user"
        const val MIN_PASSWORD = 6

        // Progress file
        fun progressFileFor(context: Context): String {
            val email = AuthManager(context).currentEmail ?: return "brainquest_prefs"
            return progressFileForEmail(email)
        }

        fun progressFileForEmail(email: String): String =
            "brainquest_prefs_" + email.replace(Regex("[^a-z0-9]"), "_")
    }
}
