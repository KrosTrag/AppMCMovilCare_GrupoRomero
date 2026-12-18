package com.example.appmcmovilcare_gruporomero

import com.example.appmcmovilcare_gruporomero.model.TicketFormValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TicketFormValidatorTest {
    @Test
    fun acceptsCompleteFormAndEmailWithPlusAlias() {
        val result = TicketFormValidator.validar("Ana", "ana+soporte@example.com", "Laptop", "SN-4", "No enciende")

        assertTrue(result.esValido)
        assertEquals(null, result.errorCorreo)
        assertEquals(null, result.errorDiagnostico)
    }

    @Test
    fun reportsMissingFieldsAndInvalidEmail() {
        val result = TicketFormValidator.validar(" ", "correo-invalido", "", "", " ")

        assertEquals("El nombre es obligatorio", result.errorNombre)
        assertEquals("Formato de correo inválido", result.errorCorreo)
        assertEquals("El modelo es obligatorio", result.errorModelo)
        assertEquals("El N° de serie es obligatorio", result.errorSerie)
        assertEquals("Describe el problema del equipo", result.errorDiagnostico)
        assertTrue(!result.esValido)
    }

    @Test
    fun requiresEmail() {
        assertEquals(
            "El correo es obligatorio",
            TicketFormValidator.validar("Ana", "", "Laptop", "SN-4", "No enciende").errorCorreo
        )
    }

    @Test
    fun rejectsEmailWithoutValidDomainLabels() {
        val result = TicketFormValidator.validar("Ana", "ana@domain..com", "Laptop", "SN-4", "No enciende")

        assertEquals("Formato de correo inválido", result.errorCorreo)
        assertTrue(!result.esValido)
    }
}