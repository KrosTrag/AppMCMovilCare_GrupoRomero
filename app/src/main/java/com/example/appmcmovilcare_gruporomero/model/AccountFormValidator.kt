package com.example.appmcmovilcare_gruporomero.model

object AccountFormValidator {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)+$")

    fun validarNombre(nombre: String): String? =
        if (nombre.isBlank()) "El nombre completo es obligatorio" else null

    fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "El correo es obligatorio"
        !emailRegex.matches(correo.trim()) -> "Formato de correo inválido"
        else -> null
    }

    fun validarContrasena(contrasena: String): String? =
        if (contrasena.length < 8) "La contraseña debe tener al menos 8 caracteres" else null

    fun validarCodigoRecuperacion(codigo: String): String? =
        if (codigo.isBlank()) "El código de recuperación es obligatorio" else null
}