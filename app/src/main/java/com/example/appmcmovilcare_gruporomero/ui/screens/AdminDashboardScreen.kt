package com.example.appmcmovilcare_gruporomero.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.appmcmovilcare_gruporomero.data.local.OrdenTrabajoEntity
import com.example.appmcmovilcare_gruporomero.model.AccountFormValidator
import com.example.appmcmovilcare_gruporomero.ui.components.FieldValidationIcon
import com.example.appmcmovilcare_gruporomero.viewmodel.UsuarioViewModel

private val estadosOrden = listOf("Ingresado", "En Diagnóstico", "Esperando Autorización", "Reparado", "Entregado")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: UsuarioViewModel, onCerrarSesion: () -> Unit) {
    val state by viewModel.adminUiState.collectAsState()
    val accountState by viewModel.accountUiState.collectAsState()
    var staffName by remember { mutableStateOf("") }
    var staffEmail by remember { mutableStateOf("") }
    var staffPassword by remember { mutableStateOf("") }
    var staffRole by remember { mutableStateOf("TECNICO") }
    var mostrarErroresPersonal by remember { mutableStateOf(false) }
    val errorNombrePersonal = AccountFormValidator.validarNombre(staffName)
    val errorCorreoPersonal = AccountFormValidator.validarCorreo(staffEmail)
    val errorContrasenaPersonal = AccountFormValidator.validarContrasena(staffPassword)
    val mostrarErrorNombrePersonal = (staffName.isNotBlank() || mostrarErroresPersonal) && errorNombrePersonal != null
    val mostrarErrorCorreoPersonal = (staffEmail.isNotBlank() || mostrarErroresPersonal) && errorCorreoPersonal != null
    val mostrarErrorContrasenaPersonal = (staffPassword.isNotBlank() || mostrarErroresPersonal) && errorContrasenaPersonal != null
    LaunchedEffect(state.token) {
        if (state.token != null && state.solicitudes.isEmpty()) viewModel.cargarSolicitudesAdministrador()
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Solicitudes · ${state.role?.let(::rolLegible).orEmpty()}") },
            actions = { TextButton(onClick = { viewModel.cerrarSesionAdministrador(onCerrarSesion) }) { Text("Cerrar sesión") } }
        )
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.role == "ADMINISTRADOR") {
                Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Crear cuenta de personal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = staffName,
                            onValueChange = { staffName = it },
                            label = { Text("Nombre") },
                            supportingText = {
                                Text(if (mostrarErrorNombrePersonal) errorNombrePersonal.orEmpty() else "Campo obligatorio")
                            },
                            isError = mostrarErrorNombrePersonal,
                            trailingIcon = {
                                FieldValidationIcon(
                                    error = if (mostrarErrorNombrePersonal) errorNombrePersonal else null,
                                    isValid = staffName.isNotBlank() && errorNombrePersonal == null
                                )
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = staffEmail,
                            onValueChange = { staffEmail = it },
                            label = { Text("Correo del personal") },
                            supportingText = {
                                Text(if (mostrarErrorCorreoPersonal) errorCorreoPersonal.orEmpty() else "Usa el formato nombre@dominio.cl")
                            },
                            isError = mostrarErrorCorreoPersonal,
                            trailingIcon = {
                                FieldValidationIcon(
                                    error = if (mostrarErrorCorreoPersonal) errorCorreoPersonal else null,
                                    isValid = staffEmail.isNotBlank() && errorCorreoPersonal == null
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = staffPassword,
                            onValueChange = { staffPassword = it },
                            label = { Text("Contraseña (mínimo 8 caracteres)") },
                            supportingText = {
                                Text(if (mostrarErrorContrasenaPersonal) errorContrasenaPersonal.orEmpty() else "Mínimo 8 caracteres")
                            },
                            isError = mostrarErrorContrasenaPersonal,
                            trailingIcon = {
                                FieldValidationIcon(
                                    error = if (mostrarErrorContrasenaPersonal) errorContrasenaPersonal else null,
                                    isValid = staffPassword.isNotBlank() && errorContrasenaPersonal == null
                                )
                            },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { staffRole = "RECEPCIONISTA" }) { Text("Recepción") }
                            OutlinedButton(onClick = { staffRole = "TECNICO" }) { Text("Técnico") }
                        }
                        Text("Rol seleccionado: ${rolLegible(staffRole)}")
                        accountState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        accountState.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                        Button(
                            onClick = {
                                mostrarErroresPersonal = true
                                if (errorNombrePersonal == null && errorCorreoPersonal == null &&
                                    errorContrasenaPersonal == null
                                ) {
                                    viewModel.crearCuentaPersonal(staffName, staffEmail, staffPassword, staffRole)
                                }
                            },
                            enabled = !accountState.cargando,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Crear cuenta") }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Órdenes registradas: ${state.solicitudes.size}", fontWeight = FontWeight.Bold)
                TextButton(onClick = viewModel::cargarSolicitudesAdministrador) { Text("Actualizar") }
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp)) }
            if (state.cargando && state.solicitudes.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            } else if (state.solicitudes.isEmpty()) {
                Text("No hay solicitudes registradas.", modifier = Modifier.padding(20.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.solicitudes, key = { it.id }) { ticket ->
                        AdminTicketCard(
                            ticket = ticket,
                            onCambiarEstado = { viewModel.cambiarEstadoAdministrador(ticket.id, siguienteEstado(ticket.estado)) },
                            onEliminar = { viewModel.eliminarSolicitudAdministrador(ticket.id) },
                            puedeCambiarEstado = state.role == "TECNICO" || state.role == "ADMINISTRADOR",
                            puedeEliminar = state.role == "ADMINISTRADOR"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTicketCard(
    ticket: OrdenTrabajoEntity,
    onCambiarEstado: () -> Unit,
    onEliminar: () -> Unit,
    puedeCambiarEstado: Boolean,
    puedeEliminar: Boolean
) {
    var detallesVisibles by remember(ticket.id) { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth().animateContentSize()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("${ticket.id} · ${ticket.estado}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("${ticket.clienteNombre} · ${ticket.equipoModelo}")
            TextButton(onClick = { detallesVisibles = !detallesVisibles }) {
                Text(if (detallesVisibles) "Ocultar detalles" else "Ver detalles")
            }
            AnimatedVisibility(
                visible = detallesVisibles,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Correo: ${ticket.correoCliente}")
                    Text("Número de serie: ${ticket.numeroSerie}")
                    Text("Problema: ${ticket.diagnostico}")
                }
            }
            if (puedeCambiarEstado || puedeEliminar) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (puedeCambiarEstado) Button(onClick = onCambiarEstado) { Text("Avanzar estado") }
                    if (puedeEliminar) OutlinedButton(onClick = onEliminar) { Text("Eliminar") }
                }
            }
        }
    }
}

private fun rolLegible(role: String): String = when (role) {
    "CLIENTE" -> "Cliente"
    "RECEPCIONISTA" -> "Recepcionista"
    "TECNICO" -> "Técnico"
    "ADMINISTRADOR" -> "Administrador"
    else -> role
}

private fun siguienteEstado(actual: String): String {
    val index = estadosOrden.indexOf(actual)
    return estadosOrden[(index + 1).coerceAtLeast(0) % estadosOrden.size]
}