package com.example.verdigo.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "usuarios")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombres: String,
    val correo: String,
    val usuario: String,
    val contraseña: String,
    val telefono: String,
    val fechaRegistro: String = LocalDateTime.now().toString(),
    val latitud: Double = 0.0,
    val longitud: Double = 0.0
)