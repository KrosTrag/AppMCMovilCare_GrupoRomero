package com.example.appmcmovilcare_gruporomero.data.remote

import com.example.appmcmovilcare_gruporomero.data.local.OrdenTrabajoEntity

interface TicketDataSource {
    suspend fun crear(token: String, request: CreateTicketRequest): TicketDto
    suspend fun buscarParaCliente(token: String, id: String): TicketDto
    suspend fun editarProblema(token: String, id: String, diagnostico: String): TicketDto
    suspend fun iniciarSesion(email: String, password: String): AccountLoginResponse
    suspend fun registrarCuenta(fullName: String, email: String, password: String)
    suspend fun solicitarRecuperacion(email: String): RecoveryResponse
    suspend fun confirmarRecuperacion(email: String, recoveryCode: String, newPassword: String)
    suspend fun consultarPerfil(token: String): ProfileResponse
    suspend fun actualizarPerfil(token: String, fullName: String): ProfileResponse
    suspend fun crearCuentaPersonal(token: String, request: StaffAccountRequest)
    suspend fun listarAdministrador(token: String): List<OrdenTrabajoEntity>
    suspend fun cambiarEstado(token: String, id: String, estado: String): OrdenTrabajoEntity
    suspend fun eliminar(token: String, id: String)
    suspend fun cerrarSesion(token: String)
    suspend fun cargarProductos(): List<ProductDto>
}