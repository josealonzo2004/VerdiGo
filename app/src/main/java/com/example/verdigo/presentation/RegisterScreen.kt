package com.example.verdigo.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RegisterScreen(
    context: Context,
    firestore: FirebaseFirestore,
    onRegisterSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    var nombres by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var usuario by remember { mutableStateOf("") }
    var contraseña by remember { mutableStateOf("") }
    var confirmarContraseña by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var latitud by remember { mutableDoubleStateOf(0.0) }
    var longitud by remember { mutableDoubleStateOf(0.0) }
    var ubicacionTexto by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var mensajeColor by remember { mutableStateOf(android.graphics.Color.BLACK) }

    val primaryGreen = Color(0xFF28B446)
    val lightGreen = Color(0xFFF4FAF4)
    val secondaryGreen = Color(0xFFE8F5E9)

    // Gradiente Radial Profesional
    val backgroundBrush = Brush.radialGradient(
        colors = listOf(Color.White, lightGreen, secondaryGreen),
        center = androidx.compose.ui.geometry.Offset(0.5f, 0.4f),
        radius = 2000f
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.all { it }
        if (granted) {
            obtenerUbicacion(context) { lat, lon, info ->
                if (lat != -1.0) {
                    latitud = lat
                    longitud = lon
                    ubicacionTexto = info
                    mensaje = "Ubicación capturada correctamente"
                    mensajeColor = android.graphics.Color.GREEN
                } else {
                    mensaje = "No se pudo obtener la ubicación. Verifique que el GPS esté encendido."
                    mensajeColor = android.graphics.Color.RED
                }
            }
        } else {
            mensaje = "Se requieren permisos de ubicación para registrarse."
            mensajeColor = android.graphics.Color.RED
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                "Crear Cuenta",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = primaryGreen,
                textAlign = TextAlign.Center
            )
            
            Text(
                "Únete a VerdiGo y empieza a reciclar",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Campos de entrada
                    CustomTextField(
                        value = nombres,
                        onValueChange = { nombres = it },
                        placeholder = "Nombres Completos",
                        icon = Icons.Default.Person,
                        primaryGreen = primaryGreen
                    )

                    CustomTextField(
                        value = correo,
                        onValueChange = { correo = it },
                        placeholder = "Correo Electrónico",
                        icon = Icons.Default.Email,
                        primaryGreen = primaryGreen
                    )

                    CustomTextField(
                        value = usuario,
                        onValueChange = { usuario = it },
                        placeholder = "Usuario",
                        icon = Icons.Default.AccountCircle,
                        primaryGreen = primaryGreen
                    )

                    CustomTextField(
                        value = contraseña,
                        onValueChange = { contraseña = it },
                        placeholder = "Contraseña",
                        icon = Icons.Default.Lock,
                        isPassword = true,
                        primaryGreen = primaryGreen
                    )

                    CustomTextField(
                        value = confirmarContraseña,
                        onValueChange = { confirmarContraseña = it },
                        placeholder = "Confirmar Contraseña",
                        icon = Icons.Default.LockReset,
                        isPassword = true,
                        primaryGreen = primaryGreen
                    )

                    CustomTextField(
                        value = telefono,
                        onValueChange = { telefono = it },
                        placeholder = "Teléfono",
                        icon = Icons.Default.Phone,
                        primaryGreen = primaryGreen
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Botón para obtener ubicación
                    Button(
                        onClick = {
                            val hasFineLocation = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val hasCoarseLocation = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED

                            if (hasFineLocation && hasCoarseLocation) {
                                obtenerUbicacion(context) { lat, lon, info ->
                                    if (lat != -1.0) {
                                        latitud = lat
                                        longitud = lon
                                        ubicacionTexto = info
                                        mensaje = "Ubicación capturada"
                                        mensajeColor = android.graphics.Color.GREEN
                                    } else {
                                        mensaje = "No se pudo obtener la ubicación."
                                        mensajeColor = android.graphics.Color.RED
                                    }
                                }
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (latitud != 0.0) primaryGreen.copy(alpha = 0.7f) else Color.Gray
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (latitud != 0.0) ubicacionTexto.ifEmpty { "Ubicación Capturada" } else "Capturar Ubicación")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (mensaje.isNotEmpty()) {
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
                    validarYRegistrar(
                        nombres, correo, usuario, contraseña, confirmarContraseña,
                        telefono, latitud, longitud, firestore,
                        onRegisterSuccess,
                        { msg, color ->
                            mensaje = msg
                            mensajeColor = color
                            isLoading = false
                        }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryGreen),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("REGISTRARSE", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            TextButton(
                onClick = onBackClick,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("¿Ya tienes cuenta? Inicia sesión", color = Color.Gray)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    primaryGreen: Color,
    isPassword: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.LightGray) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Color.LightGray) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFFE0E0E0),
            focusedBorderColor = primaryGreen
        ),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = true
    )
}

fun obtenerUbicacion(context: Context, callback: (Double, Double, String) -> Unit) {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    // Función auxiliar para obtener ciudad y país
    fun obtenerDireccion(lat: Double, lon: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            if (!addresses.isNullOrEmpty()) {
                val city = addresses[0].locality ?: addresses[0].subAdminArea ?: "Ciudad desconocida"
                val country = addresses[0].countryName ?: "País desconocido"
                "$city, $country"
            } else {
                "Ubicación capturada"
            }
        } catch (e: Exception) {
            "Ubicación capturada"
        }
    }

    // Verificar si el GPS o la Red están habilitados
    val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
    val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

    if (!isGpsEnabled && !isNetworkEnabled) {
        callback(-1.0, -78.0, "") 
        return
    }

    try {
        // Intentar obtener la última ubicación conocida (rápido)
        val location = if (isNetworkEnabled) {
            locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        } else {
            locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        }

        if (location != null) {
            callback(location.latitude, location.longitude, obtenerDireccion(location.latitude, location.longitude))
        } else {
            // Si no hay ubicación conocida, intentar obtener la actual (API 30+)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                locationManager.getCurrentLocation(
                    if (isGpsEnabled) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER,
                    null,
                    context.mainExecutor
                ) { loc ->
                    if (loc != null) {
                        callback(loc.latitude, loc.longitude, obtenerDireccion(loc.latitude, loc.longitude))
                    } else {
                        callback(-1.0, -78.0, "")
                    }
                }
            } else {
                callback(-1.0, -78.0, "")
            }
        }
    } catch (e: SecurityException) {
        callback(-1.0, -78.0, "")
    }
}

fun validarYRegistrar(
    nombres: String,
    correo: String,
    usuario: String,
    contraseña: String,
    confirmarContraseña: String,
    telefono: String,
    latitud: Double,
    longitud: Double,
    firestore: FirebaseFirestore,
    onSuccess: () -> Unit,
    showMessage: (String, Int) -> Unit
) {
    // 1. Validar que ningún campo esté vacío primero
    if (nombres.isBlank() || correo.isBlank() || usuario.isBlank() || 
        contraseña.isBlank() || confirmarContraseña.isBlank() || telefono.isBlank()) {
        showMessage("Todos los campos son obligatorios.", android.graphics.Color.RED)
        return
    }

    // 2. Validaciones de formato específico
    when {
        !ValidationUtils.isValidName(nombres) -> {
            showMessage("El nombre debe tener al menos 3 letras y no contener caracteres especiales.", android.graphics.Color.RED)
            return
        }
        !ValidationUtils.isValidEmail(correo) -> {
            showMessage("Ingrese un correo electrónico válido (ejemplo@correo.com).", android.graphics.Color.RED)
            return
        }
        !ValidationUtils.isValidUsername(usuario) -> {
            showMessage("El usuario debe tener al menos 4 caracteres y no contener espacios.", android.graphics.Color.RED)
            return
        }
        !ValidationUtils.isValidPassword(contraseña) -> {
            showMessage("La contraseña debe tener al menos 6 caracteres.", android.graphics.Color.RED)
            return
        }
        contraseña != confirmarContraseña -> {
            showMessage("Las contraseñas no coinciden.", android.graphics.Color.RED)
            return
        }
        !ValidationUtils.isValidPhone(telefono) -> {
            showMessage("Ingrese un número de teléfono válido (10 dígitos).", android.graphics.Color.RED)
            return
        }
        latitud == 0.0 || longitud == 0.0 -> {
            showMessage("Por favor, capture su ubicación antes de registrarse.", android.graphics.Color.RED)
            return
        }
    }

    // Verificar si el correo ya existe
    firestore.collection("usuarios")
        .whereEqualTo("correo", correo)
        .get()
        .addOnSuccessListener { correoDocs ->
            if (!correoDocs.isEmpty) {
                showMessage("El correo electrónico ya está registrado.", android.graphics.Color.RED)
                return@addOnSuccessListener
            }

            // Verificar si el usuario ya existe
            firestore.collection("usuarios")
                .whereEqualTo("usuario", usuario)
                .get()
                .addOnSuccessListener { usuarioDocs ->
                    if (!usuarioDocs.isEmpty) {
                        showMessage("El nombre de usuario ya está en uso.", android.graphics.Color.RED)
                        return@addOnSuccessListener
                    }

                    val fechaRegistro = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
                    val nuevoUsuario = hashMapOf(
                        "nombres" to nombres,
                        "correo" to correo,
                        "usuario" to usuario,
                        "contraseña" to contraseña,
                        "telefono" to telefono,
                        "fechaRegistro" to fechaRegistro,
                        "latitud" to latitud,
                        "longitud" to longitud
                    )

                    firestore.collection("usuarios").add(nuevoUsuario)
                        .addOnSuccessListener {
                            showMessage("¡Usuario registrado exitosamente!", android.graphics.Color.GREEN)
                            onSuccess()
                        }
                        .addOnFailureListener {
                            showMessage("Error al conectar con la base de datos.", android.graphics.Color.RED)
                        }
                }
                .addOnFailureListener {
                    showMessage("Error al verificar el nombre de usuario.", android.graphics.Color.RED)
                }
        }
        .addOnFailureListener {
            showMessage("Error al verificar el correo electrónico.", android.graphics.Color.RED)
        }
}
