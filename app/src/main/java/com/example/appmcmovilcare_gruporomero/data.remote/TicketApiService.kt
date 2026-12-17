package com.example.appmcmovilcare_gruporomero.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TicketApiService {
    @POST("api/tickets")
    suspend fun crear(@Header("Authorization") authorization: String, @Body request: CreateTicketRequest): TicketDto

    @GET("api/tickets/{id}")
    suspend fun buscarParaCliente(@Header("Authorization") authorization: String, @Path("id") id: String): TicketDto

    @PUT("api/tickets/{id}")
    suspend fun editarProblema(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: EditProblemRequest
    ): TicketDto

    @POST("api/auth/admin")
    suspend fun iniciarSesion(@Body request: AdminLoginRequest): AdminLoginResponse

    @POST("api/auth/accounts")
    suspend fun registrarCuenta(@Body request: AccountRegistrationRequest)

    @POST("api/auth/login")
    suspend fun iniciarSesionCuenta(@Body request: AccountLoginRequest): AccountLoginResponse

    @POST("api/auth/recovery")
    suspend fun solicitarRecuperacion(@Body request: RecoveryRequest): RecoveryResponse

    @POST("api/auth/recovery/confirm")
    suspend fun confirmarRecuperacion(@Body request: RecoveryConfirmationRequest)

    @GET("api/auth/profile")
    suspend fun consultarPerfil(@Header("Authorization") authorization: String): ProfileResponse

    @PATCH("api/auth/profile")
    suspend fun actualizarPerfil(
        @Header("Authorization") authorization: String,
        @Body request: ProfileUpdateRequest
    ): ProfileResponse

    @POST("api/admin/accounts")
    suspend fun crearCuentaPersonal(
        @Header("Authorization") authorization: String,
        @Body request: StaffAccountRequest
    )

    @POST("api/auth/admin/logout")
    suspend fun cerrarSesion(@Header("Authorization") authorization: String)

    @GET("api/admin/tickets")
    suspend fun listarAdministrador(@Header("Authorization") authorization: String): List<TicketDto>

    @PATCH("api/admin/tickets/{id}/status")
    suspend fun cambiarEstado(
        @Header("Authorization") authorization: String,
        @Path("id") id: String,
        @Body request: StatusRequest
    ): TicketDto

    @DELETE("api/admin/tickets/{id}")
    suspend fun eliminar(@Header("Authorization") authorization: String, @Path("id") id: String)
}