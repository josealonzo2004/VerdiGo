package com.example.verdigo.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.verdigo.R
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun LoginScreen(
    firestore: FirebaseFirestore,
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var correoOUsuario by remember { mutableStateOf("") }
    var contraseña by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var mensajeColor by remember { mutableStateOf(android.graphics.Color.BLACK) }

    val primaryGreen = Color(0xFF28B446)
    val lightGreen = Color(0xFFF4FAF4)
    val secondaryGreen = Color(0xFFE8F5E9)
    
    // Gradiente Radial Profesional: Más luz en el centro, profundidad en las esquinas
    val backgroundBrush = Brush.radialGradient(
        colors = listOf(Color.White, lightGreen, secondaryGreen),
        center = androidx.compose.ui.geometry.Offset(0.5f, 0.4f),
        radius = 1500f
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Sección Superior: Logo con elevación visual
            Box(
                modifier = Modifier
                    .padding(top = 60.dp)
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_verdigo),
                    contentDescription = "Logo VerdiGo",
                    modifier = Modifier.size(280.dp),
                    contentScale = ContentScale.Fit
                )
            }

            // Sección Central: Formulario en tarjeta elegante
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-20).dp),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Text(
                        "Bienvenido de nuevo",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1B5E20)
                    )

                    OutlinedTextField(
                        value = correoOUsuario,
                        onValueChange = { correoOUsuario = it },
                        placeholder = { Text("Correo o Usuario", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = primaryGreen) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryGreen,
                            unfocusedBorderColor = Color(0xFFEEEEEE),
                            focusedContainerColor = Color(0xFFF9F9F9),
                            unfocusedContainerColor = Color(0xFFF9F9F9)
                        )
                    )

                    OutlinedTextField(
                        value = contraseña,
                        onValueChange = { contraseña = it },
                        placeholder = { Text("Contraseña", color = Color.Gray) },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = primaryGreen) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = Color.Gray
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryGreen,
                            unfocusedBorderColor = Color(0xFFEEEEEE),
                            focusedContainerColor = Color(0xFFF9F9F9),
                            unfocusedContainerColor = Color(0xFFF9F9F9)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { }) {
                            Text("¿Olvidaste tu contraseña?", color = primaryGreen, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Sección Inferior: Acciones con feedback de carga
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Mensaje de error animado
                AnimatedVisibility(
                    visible = mensaje.isNotEmpty(),
                    enter = fadeIn() + slideInVertically()
                ) {
                    Text(
                        mensaje,
                        color = Color(mensajeColor),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                Button(
                    onClick = {
                        isLoading = true
                        validarLogin(correoOUsuario, contraseña, firestore, onLoginSuccess) { msg, color ->
                            mensaje = msg
                            mensajeColor = color
                            isLoading = false
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                    } else {
                        Text("INICIAR SESIÓN", fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onNavigateToRegister,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, primaryGreen)
                ) {
                    Text("REGISTRARSE", color = primaryGreen, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("© VerdiGo 2026", color = Color.LightGray, fontSize = 12.sp)
            }
        }
    }
}

fun validarLogin(
    correoOUsuario: String,
    contraseña: String,
    firestore: FirebaseFirestore,
    onLoginSuccess: (String) -> Unit,
    showMessage: (String, Int) -> Unit
) {
    // Validar campos vacíos
    when {
        correoOUsuario.isBlank() -> {
            showMessage("Por favor, ingrese su correo o nombre de usuario.", android.graphics.Color.RED)
            return
        }
        contraseña.isBlank() -> {
            showMessage("Por favor, ingrese su contraseña.", android.graphics.Color.RED)
            return
        }
        contraseña.length < 6 -> {
            showMessage("La contraseña debe tener al menos 6 caracteres.", android.graphics.Color.RED)
            return
        }
    }

    // Buscar usuario en Firestore
    firestore.collection("usuarios")
        .whereEqualTo("correo", correoOUsuario)
        .get()
        .addOnSuccessListener { documents ->
            if (documents.isEmpty) {
                // Buscar por usuario
                firestore.collection("usuarios")
                    .whereEqualTo("usuario", correoOUsuario)
                    .get()
                    .addOnSuccessListener { docs ->
                        if (docs.isEmpty) {
                            showMessage("El usuario no existe.", android.graphics.Color.RED)
                        } else {
                            val usuarioDoc = docs.documents[0]
                            val contraseniaGuardada = usuarioDoc.getString("contraseña")
                            if (contraseniaGuardada == contraseña) {
                                showMessage("¡Inicio de sesión exitoso!", android.graphics.Color.GREEN)
                                onLoginSuccess(usuarioDoc.id)
                            } else {
                                showMessage("Contraseña incorrecta.", android.graphics.Color.RED)
                            }
                        }
                    }
            } else {
                val usuarioDoc = documents.documents[0]
                val contraseniaGuardada = usuarioDoc.getString("contraseña")
                if (contraseniaGuardada == contraseña) {
                    showMessage("¡Inicio de sesión exitoso!", android.graphics.Color.GREEN)
                    onLoginSuccess(usuarioDoc.id)
                } else {
                    showMessage("Contraseña incorrecta.", android.graphics.Color.RED)
                }
            }
        }
        .addOnFailureListener {
            showMessage("Error al conectar con la base de datos.", android.graphics.Color.RED)
        }
}