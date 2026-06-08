package com.example.verdigo.presentation

import android.util.Patterns

object ValidationUtils {

    fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPassword(password: String): Boolean {
        // Al menos 6 caracteres
        return password.length >= 6
    }

    fun isValidUsername(username: String): Boolean {
        // Al menos 4 caracteres y sin espacios
        return username.isNotBlank() && username.length >= 4 && !username.contains(" ")
    }

    fun isValidPhone(phone: String): Boolean {
        // 10 dígitos (típico en Ecuador y otros países)
        return phone.isNotBlank() && phone.length == 10 && phone.all { it.isDigit() }
    }

    fun isValidName(name: String): Boolean {
        // Solo letras y espacios, al menos 3 caracteres
        return name.isNotBlank() && name.length >= 3 && name.all { it.isLetter() || it.isWhitespace() }
    }
}
