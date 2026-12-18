package com.example.appmcmovilcare_gruporomero.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appmcmovilcare_gruporomero.model.AccountFormValidator
import com.example.appmcmovilcare_gruporomero.ui.components.FieldValidationIcon
import com.example.appmcmovilcare_gruporomero.viewmodel.UsuarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountProfileScreen(
    viewModel: UsuarioViewModel,
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val session by viewModel.adminUiState.collectAsState()
    val accountState by viewModel.accountUiState.collectAsState()
    key(session.email) {
        var fullName by remember { mutableStateOf(session.fullName.orEmpty()) }
        val errorNombre = AccountFormValidator.validarNombre(fullName)

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Mi cuenta") },
                    navigationIcon = { TextButton(onClick = onVolver) { Text("← Volver") } },
                    actions = {
                        TextButton(onClick = { viewModel.cerrarSesionAdministrador(onCerrarSesion) }) {
                            Text("Cerrar sesión")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(session.email.orEmpty(), style = MaterialTheme.typography.titleMedium)
                Text("Rol: ${session.role?.let(::rolLegible).orEmpty()}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nombre completo") },
                    supportingText = {
                        Text(errorNombre ?: "Ingresa tu nombre completo")
                    },
                    isError = errorNombre != null,
                    trailingIcon = {
                        FieldValidationIcon(
                            error = errorNombre,
                            isValid = fullName.isNotBlank() && errorNombre == null
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                accountState.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                accountState.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                Button(
                    onClick = { viewModel.actualizarPerfil(fullName) },
                    enabled = errorNombre == null && !accountState.cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (accountState.cargando) CircularProgressIndicator()
                    else Text("Guardar cambios")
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