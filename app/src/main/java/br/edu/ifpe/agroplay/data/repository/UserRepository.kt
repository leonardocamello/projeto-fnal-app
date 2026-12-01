package br.edu.ifpe.agroplay.data.repository

import android.content.Context
import android.content.SharedPreferences
import br.edu.ifpe.agroplay.data.local.Usuario
import br.edu.ifpe.agroplay.data.local.UsuarioDao
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

class UserRepository(
    private val usuarioDao: UsuarioDao,
    context: Context
) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("agroplay_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "logged_in_user_id"
    }

    fun saveSession(userId: Int) {
        sharedPreferences.edit().putInt(KEY_USER_ID, userId).apply()
    }

    fun getSessionUserId(): Int {
        return sharedPreferences.getInt(KEY_USER_ID, -1)
    }

    fun clearSession() {
        sharedPreferences.edit().remove(KEY_USER_ID).apply()
    }

    suspend fun getUsuarioByUsername(username: String): Usuario? {
        return usuarioDao.getUsuarioByUsername(username)
    }

    fun getUsuarioByIdStream(id: Int): Flow<Usuario?> {
        return usuarioDao.getUsuarioByIdStream(id)
    }

    suspend fun insertUsuario(usuario: Usuario): Long {
        return usuarioDao.insertUsuario(usuario)
    }

    fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
}
