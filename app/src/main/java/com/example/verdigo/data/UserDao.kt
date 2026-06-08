package com.example.verdigo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UserDao {
    @Insert
    suspend fun registrarUsuario(user: User)

    @Query("SELECT * FROM usuarios WHERE correo = :email AND contraseña = :password LIMIT 1")
    suspend fun validarLogin(email: String, password: String): User?

    @Query("SELECT * FROM usuarios WHERE correo = :email LIMIT 1")
    suspend fun buscarUsuarioPorEmail(email: String): User?

    @Delete
    suspend fun eliminarUsuario(user: User)

    @Query("DELETE FROM usuarios")
    suspend fun eliminarTodos()
}