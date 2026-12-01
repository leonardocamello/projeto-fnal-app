package br.edu.ifpe.agroplay.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE nomeUsuario = :nomeUsuario LIMIT 1")
    suspend fun getUsuarioByUsername(nomeUsuario: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE id = :id")
    fun getUsuarioByIdStream(id: Int): Flow<Usuario?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUsuario(usuario: Usuario): Long
}
