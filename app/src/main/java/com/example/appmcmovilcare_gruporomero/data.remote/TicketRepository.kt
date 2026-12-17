package com.example.appmcmovilcare_gruporomero.data.remote

class TicketRepository(
    private val ticketApi: TicketApiService = ApiClient.tickets,
    private val catalogApi: ExternalCatalogApi = ApiClient.catalog
) : TicketDataSource {
    override suspend fun crear(token: String, request: CreateTicketRequest) =
        ticketApi.crear("Bearer $token", request)

    override suspend fun buscarParaCliente(token: String, id: String) =
        ticketApi.buscarParaCliente("Bearer $token", id)

    override suspend fun editarProblema(token: String, id: String, diagnostico: String) =
        ticketApi.editarProblema("Bearer $token", id, EditProblemRequest(diagnostico))

    override suspend fun iniciarSesion(email: String, password: String) =
        ticketApi.iniciarSesionCuenta(AccountLoginRequest(email, password))

    override suspend fun registrarCuenta(fullName: String, email: String, password: String) =
        ticketApi.registrarCuenta(AccountRegistrationRequest(fullName, email, password))

    override suspend fun solicitarRecuperacion(email: String) =
        ticketApi.solicitarRecuperacion(RecoveryRequest(email))

    override suspend fun confirmarRecuperacion(email: String, recoveryCode: String, newPassword: String) =
        ticketApi.confirmarRecuperacion(RecoveryConfirmationRequest(email, recoveryCode, newPassword))

    override suspend fun consultarPerfil(token: String) = ticketApi.consultarPerfil("Bearer $token")

    override suspend fun actualizarPerfil(token: String, fullName: String) =
        ticketApi.actualizarPerfil("Bearer $token", ProfileUpdateRequest(fullName))

    override suspend fun crearCuentaPersonal(token: String, request: StaffAccountRequest) =
        ticketApi.crearCuentaPersonal("Bearer $token", request)

    override suspend fun listarAdministrador(token: String) =
        ticketApi.listarAdministrador("Bearer $token").map(TicketDto::toEntity)

    override suspend fun cambiarEstado(token: String, id: String, estado: String) =
        ticketApi.cambiarEstado("Bearer $token", id, StatusRequest(estado)).toEntity()

    override suspend fun eliminar(token: String, id: String) = ticketApi.eliminar("Bearer $token", id)

    override suspend fun cerrarSesion(token: String) = ticketApi.cerrarSesion("Bearer $token")

    override suspend fun cargarProductos() = catalogApi.smartphones().products
}