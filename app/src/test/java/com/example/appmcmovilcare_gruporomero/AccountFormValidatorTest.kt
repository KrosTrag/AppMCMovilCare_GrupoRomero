package com.example.appmcmovilcare_gruporomero

import com.example.appmcmovilcare_gruporomero.model.AccountFormValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountFormValidatorTest {
    @Test
    fun validaNombreObligatorio() {
        assertEquals("El nombre completo es obligatorio", AccountFormValidator.validarNombre(" "))
        assertNull(AccountFormValidator.validarNombre("Ana Pérez"))
    }

    @Test
    fun validaCorreoObligatorioYFormato() {
        assertEquals("El correo es obligatorio", AccountFormValidator.validarCorreo(" "))
        assertEquals("Formato de correo inválido", AccountFormValidator.validarCorreo("correo-invalido"))
        assertEquals("Formato de correo inválido", AccountFormValidator.validarCorreo("ana@dominio..com"))
        assertEquals("Formato de correo inválido", AccountFormValidator.validarCorreo("ana@dominio"))
        assertNull(AccountFormValidator.validarCorreo("ana@example.com"))
    }

    @Test
    fun exigeContrasenaDeOchoCaracteres() {
        assertEquals(
            "La contraseña debe tener al menos 8 caracteres",
            AccountFormValidator.validarContrasena("1234567")
        )
        assertNull(AccountFormValidator.validarContrasena("12345678"))
    }

    @Test
    fun exigeCodigoDeRecuperacion() {
        assertEquals(
            "El código de recuperación es obligatorio",
            AccountFormValidator.validarCodigoRecuperacion(" ")
        )
        assertNull(AccountFormValidator.validarCodigoRecuperacion("ABC123"))
    }
}