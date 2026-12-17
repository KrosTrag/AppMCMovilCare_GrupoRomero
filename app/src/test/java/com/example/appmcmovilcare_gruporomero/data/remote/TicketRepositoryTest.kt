package com.example.appmcmovilcare_gruporomero.data.remote

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TicketRepositoryTest {
    private val api = FakeTicketApiService()
    private val catalog = FakeExternalCatalogApi()
    private val repository = TicketRepository(api, catalog)

    @Test
    fun crearEnviaLaSolicitudYDevuelveLaOrden() = runBlocking {
        val request = CreateTicketRequest("Ana Pérez", "ana@example.com", "Laptop", "SN-10", "No enciende")

        val result = repository.crear("token-123", request)

        assertEquals("Bearer token-123", api.createAuthorization)

        assertEquals(request, api.createRequest)
        assertEquals(api.ticket, result)
    }

    @Test
    fun buscarYEditarUsanSesionIdentificadorYProblemaDelCliente() = runBlocking {
        val found = repository.buscarParaCliente("token-123", "OT-10")
        val updated = repository.editarProblema("token-123", "OT-10", "Se apaga al iniciar")

        assertEquals("OT-10", api.searchedId)
        assertEquals("Bearer token-123", api.searchAuthorization)
        assertEquals(api.ticket, found)
        assertEquals("OT-10", api.editedId)
        assertEquals("Bearer token-123", api.editAuthorization)
        assertEquals(EditProblemRequest("Se apaga al iniciar"), api.editRequest)
        assertEquals(api.ticket, updated)
    }

    @Test
    fun administraSesionEstadosYOrdenesConTokenBearer() = runBlocking {
        val login = repository.iniciarSesion("admin@example.com", "secreto")
        val tickets = repository.listarAdministrador("token-123")
        val changed = repository.cambiarEstado("token-123", "OT-10", "Reparado")
        repository.eliminar("token-123", "OT-10")
        repository.cerrarSesion("token-123")

        assertEquals(AccountLoginRequest("admin@example.com", "secreto"), api.accountLoginRequest)
        assertEquals(AccountLoginResponse("token-123", "admin@example.com", "Admin", "ADMINISTRADOR"), login)
        assertEquals("Bearer token-123", api.listAuthorization)
        assertEquals(listOf(api.ticket.toEntity()), tickets)
        assertEquals("Bearer token-123", api.statusAuthorization)
        assertEquals("OT-10", api.statusId)
        assertEquals(StatusRequest("Reparado"), api.statusRequest)
        assertEquals(api.ticket.toEntity(), changed)
        assertEquals("Bearer token-123", api.deleteAuthorization)
        assertEquals("OT-10", api.deletedId)
        assertEquals("Bearer token-123", api.logoutAuthorization)
    }

    @Test
    fun consultaCatalogoExterno() = runBlocking {
        val products = repository.cargarProductos()

        assertEquals(5, catalog.limit)
        assertEquals(listOf(ProductDto(1, "Teléfono", 499.99)), products)
    }

    @Test
    fun convierteTicketRemotoEnOrdenLocalSinPerderSusDatos() {
        val entity = api.ticket.toEntity()

        assertEquals(api.ticket.id, entity.id)
        assertEquals(api.ticket.clienteNombre, entity.clienteNombre)
        assertEquals(api.ticket.correoCliente, entity.correoCliente)
        assertEquals(api.ticket.equipoModelo, entity.equipoModelo)
        assertEquals(api.ticket.numeroSerie, entity.numeroSerie)
        assertEquals(api.ticket.diagnostico, entity.diagnostico)
        assertEquals(api.ticket.estado, entity.estado)
        assertTrue(entity.requiereAutorizacion)
        assertNull(entity.imagenEvidenciaUri)
    }

    @Test
    fun reenviaRegistroRecuperacionPerfilYCreacionDePersonal() = runBlocking {
        repository.registrarCuenta("Ana", "ana@example.com", "Password123")
        val recovery = repository.solicitarRecuperacion("ana@example.com")
        repository.confirmarRecuperacion("ana@example.com", "code", "Password456")
        val profile = repository.consultarPerfil("token-123")
        val updated = repository.actualizarPerfil("token-123", "Ana Actualizada")
        val staffRequest = StaffAccountRequest("Técnico", "tech@example.com", "Password789", "TECNICO")
        repository.crearCuentaPersonal("token-123", staffRequest)

        assertEquals(AccountRegistrationRequest("Ana", "ana@example.com", "Password123"), api.registrationRequest)
        assertEquals("Si existe", recovery.message)
        assertEquals(RecoveryRequest("ana@example.com"), api.recoveryRequest)
        assertEquals(RecoveryConfirmationRequest("ana@example.com", "code", "Password456"), api.confirmationRequest)
        assertEquals("Bearer token-123", api.profileAuthorization)
        assertEquals("Ana", profile.fullName)
        assertEquals("Bearer token-123", api.profileUpdateAuthorization)
        assertEquals(ProfileUpdateRequest("Ana Actualizada"), api.profileUpdateRequest)
        assertEquals("Bearer token-123", api.staffAuthorization)
        assertEquals(staffRequest, api.staffRequest)
    }
}

private class FakeTicketApiService : TicketApiService {
    val ticket = TicketDto(
        id = "OT-10",
        clienteNombre = "Ana Pérez",
        correoCliente = "ana@example.com",
        equipoModelo = "Laptop",
        numeroSerie = "SN-10",
        diagnostico = "No enciende",
        estado = "Ingresado",
        requiereAutorizacion = true
    )
    var createRequest: CreateTicketRequest? = null
    var createAuthorization: String? = null
    var searchAuthorization: String? = null
    var searchedId: String? = null
    var editedId: String? = null
    var editAuthorization: String? = null
    var editRequest: EditProblemRequest? = null
    var loginRequest: AdminLoginRequest? = null
    var accountLoginRequest: AccountLoginRequest? = null
    var registrationRequest: AccountRegistrationRequest? = null
    var recoveryRequest: RecoveryRequest? = null
    var confirmationRequest: RecoveryConfirmationRequest? = null
    var profileAuthorization: String? = null
    var profileUpdateAuthorization: String? = null
    var profileUpdateRequest: ProfileUpdateRequest? = null
    var staffAuthorization: String? = null
    var staffRequest: StaffAccountRequest? = null
    var listAuthorization: String? = null
    var statusAuthorization: String? = null
    var statusId: String? = null
    var statusRequest: StatusRequest? = null
    var deleteAuthorization: String? = null
    var deletedId: String? = null
    var logoutAuthorization: String? = null

    override suspend fun crear(authorization: String, request: CreateTicketRequest): TicketDto {
        createAuthorization = authorization
        createRequest = request
        return ticket
    }

    override suspend fun buscarParaCliente(authorization: String, id: String): TicketDto {
        searchAuthorization = authorization
        searchedId = id
        return ticket
    }

    override suspend fun editarProblema(authorization: String, id: String, request: EditProblemRequest): TicketDto {
        editAuthorization = authorization
        editedId = id
        editRequest = request
        return ticket
    }

    override suspend fun iniciarSesion(request: AdminLoginRequest): AdminLoginResponse {
        loginRequest = request
        return AdminLoginResponse("token-123", request.email)
    }

    override suspend fun registrarCuenta(request: AccountRegistrationRequest) {
        registrationRequest = request
    }

    override suspend fun iniciarSesionCuenta(request: AccountLoginRequest): AccountLoginResponse {
        accountLoginRequest = request
        return AccountLoginResponse("token-123", request.email, "Admin", "ADMINISTRADOR")
    }

    override suspend fun solicitarRecuperacion(request: RecoveryRequest): RecoveryResponse {
        recoveryRequest = request
        return RecoveryResponse("Si existe", "code")
    }

    override suspend fun confirmarRecuperacion(request: RecoveryConfirmationRequest) {
        confirmationRequest = request
    }

    override suspend fun consultarPerfil(authorization: String): ProfileResponse {
        profileAuthorization = authorization
        return ProfileResponse("ana@example.com", "Ana", "CLIENTE")
    }

    override suspend fun actualizarPerfil(authorization: String, request: ProfileUpdateRequest): ProfileResponse {
        profileUpdateAuthorization = authorization
        profileUpdateRequest = request
        return ProfileResponse("ana@example.com", request.fullName, "CLIENTE")
    }

    override suspend fun crearCuentaPersonal(authorization: String, request: StaffAccountRequest) {
        staffAuthorization = authorization
        staffRequest = request
    }

    override suspend fun cerrarSesion(authorization: String) {
        logoutAuthorization = authorization
    }

    override suspend fun listarAdministrador(authorization: String): List<TicketDto> {
        listAuthorization = authorization
        return listOf(ticket)
    }

    override suspend fun cambiarEstado(
        authorization: String,
        id: String,
        request: StatusRequest
    ): TicketDto {
        statusAuthorization = authorization
        statusId = id
        statusRequest = request
        return ticket
    }

    override suspend fun eliminar(authorization: String, id: String) {
        deleteAuthorization = authorization
        deletedId = id
    }
}

private class FakeExternalCatalogApi : ExternalCatalogApi {
    var limit: Int? = null

    override suspend fun smartphones(limit: Int): ProductResponse {
        this.limit = limit
        return ProductResponse(listOf(ProductDto(1, "Teléfono", 499.99)))
    }
}