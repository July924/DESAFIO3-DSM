package recursos.util

import android.content.Context
import java.security.MessageDigest
import java.util.*

/**
 * AuthManager: almacenamiento local simple de usuarios y token.
 * - Guarda usuario y contraseña hasheada en SharedPreferences (NO para producción).
 * - Genera token local (UUID) al iniciar sesión.
 */

class AuthManager(private val ctx: Context) {
    private val prefs = ctx.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    fun saveUser(email: String, passwordPlain: String) {
        val hash = sha256(passwordPlain)
        prefs.edit().putString("user_email", email).putString("user_hash", hash).apply()
    }

    fun checkCredentials(email: String, passwordPlain: String): Boolean {
        val storedEmail = prefs.getString("user_email", null)
        val storedHash = prefs.getString("user_hash", null) ?: return false
        val hash = sha256(passwordPlain)
        return storedEmail == email && storedHash == hash
    }

    fun isRegistered(): Boolean {
        return prefs.contains("user_email")
    }

    fun saveToken(token: String) {
        prefs.edit().putString("token", token).apply()
    }

    fun getToken(): String? = prefs.getString("token", null)

    fun logout() {
        prefs.edit().remove("token").apply()
    }

    fun generateAndSaveToken(): String {
        val token = UUID.randomUUID().toString()
        saveToken(token)
        return token
    }

    private fun sha256(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
