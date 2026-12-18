package com.example.appmcmovilcare_gruporomero.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.appmcmovilcare_gruporomero.model.AccountFormValidator
import com.example.appmcmovilcare_gruporomero.ui.components.FieldValidationIcon
import com.example.appmcmovilcare_gruporomero.viewmodel.UsuarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoginScreen(viewModel: UsuarioViewModel, onVolver: () -> Unit, onLoginExitoso: () -> Unit) {
    val state by viewModel.adminUiState.collectAsState()
    val accountState by viewModel.accountUiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(AccessMode.LOGIN) }
    var passwordVisible by remember { mutableStateOf(false) }
    var mostrarErrores by remember { mutableStateOf(false) }
    val errorNombre = AccountFormValidator.validarNombre(fullName)
    val errorCorreo = AccountFormValidator.validarCorreo(email)
    val errorContrasena = when (mode) {
        AccessMode.LOGIN -> if (password.isBlank()) "La contraseña es obligatoria" else null
        AccessMode.REGISTER, AccessMode.CONFIRM_RECOVERY ->
            AccountFormValidator.validarContrasena(password)
        AccessMode.RECOVER -> null
    }
    val errorCodigo = if (mode == AccessMode.CONFIRM_RECOVERY) {
        AccountFormValidator.validarCodigoRecuperacion(recoveryCode)
    } else {
        null
    }
    val mostrarErrorNombre = (fullName.isNotBlank() || mostrarErrores) && errorNombre != null
    val mostrarErrorCorreo = (email.isNotBlank() || mostrarErrores) && errorCorreo != null
    val mostrarErrorContrasena = (password.isNotBlank() || mostrarErrores) && errorContrasena != null
    val mostrarErrorCodigo = (recoveryCode.isNotBlank() || mostrarErrores) && errorCodigo != null
    val puedeContinuar = errorCorreo == null && !state.cargando && !accountState.cargando && when (mode) {
        AccessMode.LOGIN -> errorContrasena == null
        AccessMode.REGISTER -> errorNombre == null && errorContrasena == null
        AccessMode.RECOVER -> true
        AccessMode.CONFIRM_RECOVERY -> errorCodigo == null && errorContrasena == null
    }
    val iniciarSesion = {
        if (puedeContinuar) {
            when (mode) {
                AccessMode.LOGIN -> viewModel.iniciarSesionAdministrador(email.trim(), password, onLoginExitoso)
                AccessMode.REGISTER -> viewModel.registrarCuenta(fullName, email, password) {
                    mode = AccessMode.LOGIN
                    password = ""
                    mostrarErrores = false
                }
                AccessMode.RECOVER -> viewModel.solicitarRecuperacion(email)
                AccessMode.CONFIRM_RECOVERY -> viewModel.confirmarRecuperacion(
                    email, recoveryCode, password
                ) {
                    mode = AccessMode.LOGIN
                    password = ""
                    recoveryCode = ""
                    mostrarErrores = false
                }
            }
        }
    }
    val enviarFormulario = {
        if (puedeContinuar) iniciarSesion() else mostrarErrores = true
    }

    LaunchedEffect(accountState.mensaje) {
        if (mode == AccessMode.RECOVER && accountState.mensaje != null) {
            mode = AccessMode.CONFIRM_RECOVERY
            mostrarErrores = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (mode) {
                            AccessMode.LOGIN -> "Ingresar a MCmovil Care"
                            AccessMode.REGISTER -> "Crear cuenta de cliente"
                            AccessMode.RECOVER -> "Recuperar contraseña"
                            AccessMode.CONFIRM_RECOVERY -> "Restablecer contraseña"
                        },
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = { TextButton(onClick = onVolver) { Text("← Volver") } },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(42.dp)
                    )
                    Text(
                        when (mode) {
                            AccessMode.LOGIN -> "Acceso seguro"
                            AccessMode.REGISTER -> "Regístrate para gestionar tus solicitudes"
                            AccessMode.RECOVER -> "Te enviaremos instrucciones si la cuenta existe"
                            AccessMode.CONFIRM_RECOVERY -> "Ingresa el código de recuperación"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        when (mode) {
                            AccessMode.LOGIN -> "Clientes y personal ingresan con su cuenta. Administración, recepción y técnicos tienen permisos diferentes."
                            AccessMode.REGISTER -> "La cuenta nueva tendrá permisos de cliente. Los permisos de personal solo los asigna administración."
                            AccessMode.RECOVER -> "Usa el correo asociado a tu cuenta. La respuesta no confirma si ese correo está registrado."
                            AccessMode.CONFIRM_RECOVERY -> "El código vence en 15 minutos y solo se puede usar una vez."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    if (mode == AccessMode.REGISTER) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Nombre completo") },
                            supportingText = {
                                Text(if (mostrarErrorNombre) errorNombre.orEmpty() else "Campo obligatorio")
                            },
                            isError = mostrarErrorNombre,
                            trailingIcon = {
                                FieldValidationIcon(
                                    error = if (mostrarErrorNombre) errorNombre else null,
                                    isValid = fullName.isNotBlank() && errorNombre == null
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Correo electrónico") },
                        supportingText = {
                            Text(if (mostrarErrorCorreo) errorCorreo.orEmpty() else "Usa el formato nombre@dominio.cl")
                        },
                        isError = mostrarErrorCorreo,
                        trailingIcon = {
                            FieldValidationIcon(
                                error = if (mostrarErrorCorreo) errorCorreo else null,
                                isValid = email.isNotBlank() && errorCorreo == null
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (mode == AccessMode.CONFIRM_RECOVERY) {
                        OutlinedTextField(
                            value = recoveryCode,
                            onValueChange = { recoveryCode = it },
                            label = { Text("Código recibido") },
                            supportingText = {
                                Text(if (mostrarErrorCodigo) errorCodigo.orEmpty() else "Código de un solo uso")
                            },
                            isError = mostrarErrorCodigo,
                            trailingIcon = {
                                FieldValidationIcon(
                                    error = if (mostrarErrorCodigo) errorCodigo else null,
                                    isValid = recoveryCode.isNotBlank() && errorCodigo == null
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (mode == AccessMode.LOGIN || mode == AccessMode.REGISTER || mode == AccessMode.CONFIRM_RECOVERY) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = {
                                Text(if (mode == AccessMode.CONFIRM_RECOVERY) "Nueva contraseña (mínimo 8 caracteres)" else "Contraseña (mínimo 8 caracteres)")
                            },
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    FieldValidationIcon(
                                        error = if (mostrarErrorContrasena) errorContrasena else null,
                                        isValid = password.isNotBlank() && errorContrasena == null
                                    )
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                                        )
                                    }
                                }
                            },
                            supportingText = {
                                Text(if (mostrarErrorContrasena) errorContrasena.orEmpty() else if (mode == AccessMode.LOGIN) {
                                    "Campo obligatorio"
                                } else {
                                    "Mínimo 8 caracteres"
                                })
                            },
                            isError = mostrarErrorContrasena,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { enviarFormulario() }),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    state.error?.let {
                        Text(
                            it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    accountState.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    accountState.mensaje?.let {
                        Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                    }
                    accountState.recoveryCode?.let {
                        Text("Código local de demostración: $it", color = MaterialTheme.colorScheme.tertiary)
                    }
                    Spacer(Modifier.height(2.dp))
                    Button(
                        onClick = enviarFormulario,
                        enabled = !state.cargando && !accountState.cargando,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (state.cargando || accountState.cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                when (mode) {
                                    AccessMode.LOGIN -> "Iniciar sesión"
                                    AccessMode.REGISTER -> "Crear cuenta"
                                    AccessMode.RECOVER -> "Solicitar código"
                                    AccessMode.CONFIRM_RECOVERY -> "Guardar contraseña"
                                }
                            )
                        }
                    }
                    when (mode) {
                        AccessMode.LOGIN -> {
                            TextButton(onClick = { mode = AccessMode.REGISTER; mostrarErrores = false }) { Text("Crear cuenta de cliente") }
                            TextButton(onClick = { mode = AccessMode.RECOVER; mostrarErrores = false }) { Text("Olvidé mi contraseña") }
                        }
                        AccessMode.REGISTER, AccessMode.RECOVER, AccessMode.CONFIRM_RECOVERY ->
                            TextButton(onClick = { mode = AccessMode.LOGIN; mostrarErrores = false }) { Text("Volver al inicio de sesión") }
                    }
                }
            }
        }
    }
}

private enum class AccessMode {
    LOGIN,
    REGISTER,
    RECOVER,
    CONFIRM_RECOVERY
}