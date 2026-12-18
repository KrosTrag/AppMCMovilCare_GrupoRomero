package com.example.appmcmovilcare_gruporomero.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun FieldValidationIcon(error: String?, isValid: Boolean) {
    when {
        error != null -> Icon(
            imageVector = Icons.Default.Error,
            contentDescription = error,
            tint = MaterialTheme.colorScheme.error
        )
        isValid -> Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Campo válido",
            tint = MaterialTheme.colorScheme.primary
        )
    }
}