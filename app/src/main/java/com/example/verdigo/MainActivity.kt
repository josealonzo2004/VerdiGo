package com.example.verdigo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.*
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.example.verdigo.presentation.LoginScreen
import com.example.verdigo.presentation.RegisterScreen
import com.example.verdigo.presentation.WelcomeScreen
import com.example.verdigo.ui.VerdiGoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            VerdiGoTheme {
                val firestore = remember { Firebase.firestore }
                var pantalla by remember { mutableStateOf(Pantalla.LOGIN) }
                var usuarioNombre by remember { mutableStateOf("") }

                when (pantalla) {
                    Pantalla.LOGIN -> {
                        LoginScreen(
                            firestore = firestore,
                            onLoginSuccess = { usuarioId ->
                                // Obtener nombre del usuario desde Firestore
                                firestore.collection("usuarios").document(usuarioId).get()
                                    .addOnSuccessListener { document ->
                                        usuarioNombre = document.getString("nombres") ?: "Usuario"
                                        pantalla = Pantalla.BIENVENIDA
                                    }
                            },
                            onNavigateToRegister = { pantalla = Pantalla.REGISTRO }
                        )
                    }

                    Pantalla.REGISTRO -> {
                        RegisterScreen(
                            context = this,
                            firestore = firestore,
                            onRegisterSuccess = {
                                pantalla = Pantalla.LOGIN
                            },
                            onBackClick = { pantalla = Pantalla.LOGIN }
                        )
                    }

                    Pantalla.BIENVENIDA -> {
                        WelcomeScreen(
                            usuarioNombre = usuarioNombre,
                            firestore = firestore,
                            onNavigateToRegister = { pantalla = Pantalla.REGISTRO },
                            onLogout = { pantalla = Pantalla.LOGIN }
                        )
                    }
                }
            }
        }
    }
}

enum class Pantalla {
    LOGIN,
    REGISTRO,
    BIENVENIDA
}