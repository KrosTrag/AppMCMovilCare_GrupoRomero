package com.mcmovilcare.backend.service;

import com.mcmovilcare.backend.api.TicketDtos.AdminLoginResponse;
import com.mcmovilcare.backend.api.TicketDtos.AccountLoginRequest;
import com.mcmovilcare.backend.api.TicketDtos.AccountLoginResponse;
import com.mcmovilcare.backend.api.TicketDtos.AccountRegistrationRequest;
import com.mcmovilcare.backend.api.TicketDtos.ProfileResponse;
import com.mcmovilcare.backend.api.TicketDtos.ProfileUpdateRequest;
import com.mcmovilcare.backend.api.TicketDtos.RecoveryConfirmationRequest;
import com.mcmovilcare.backend.api.TicketDtos.RecoveryRequest;
import com.mcmovilcare.backend.api.TicketDtos.RecoveryResponse;
import com.mcmovilcare.backend.api.TicketDtos.SessionIdentity;
import com.mcmovilcare.backend.api.TicketDtos.StaffAccountRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class AdminAuthServiceTest {
    private MockRestServiceServer server;
    private AdminAuthService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        service = new AdminAuthService(builder, "http://auth-service");
    }

    @Test
    void reenviaInicioDeSesionAlServicioDeAutenticacion() {
        server.expect(requestTo("http://auth-service/api/auth/admin"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"token\":\"token-1\",\"email\":\"admin@example.com\"}",
                        org.springframework.http.MediaType.APPLICATION_JSON));

        AdminLoginResponse response = service.iniciarSesion("admin@example.com", "secret");

        assertEquals("token-1", response.token());
        assertEquals("admin@example.com", response.email());
        server.verify();
    }

    @Test
    void validaTokenRemotamenteYRechazaTokenAusente() {
        server.expect(requestTo("http://auth-service/internal/sessions/validate"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-1"))
                .andRespond(withNoContent());

        service.validarToken("token-1");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.validarToken(null));
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        server.verify();
    }

    @Test
    void reenviaCierreDeSesionYOmiteTokenVacio() {
        server.expect(requestTo("http://auth-service/api/auth/admin/logout"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token-1"))
                .andRespond(withNoContent());

        service.cerrarSesion("token-1");
        service.cerrarSesion(" ");

        server.verify();
    }

    @Test
    void traduceErroresDelServicioDeAutenticacion() {
        server.expect(requestTo("http://auth-service/api/auth/admin"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));
        server.expect(requestTo("http://auth-service/internal/sessions/validate"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        ResponseStatusException unauthorized = assertThrows(ResponseStatusException.class,
                () -> service.iniciarSesion("admin@example.com", "incorrecta"));
        assertEquals(HttpStatus.UNAUTHORIZED, unauthorized.getStatusCode());

        ResponseStatusException unavailable = assertThrows(ResponseStatusException.class,
                () -> service.validarToken("token-1"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, unavailable.getStatusCode());
        server.verify();
    }

    @Test
    void traduceErroresDeConexionComoServicioNoDisponible() {
        RestClient.Builder offlineBuilder = RestClient.builder()
                .requestFactory((uri, method) -> {
                    throw new IOException("Servicio desconectado");
                });
        AdminAuthService offlineService = new AdminAuthService(offlineBuilder, "http://auth-service");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> offlineService.validarToken("token-1"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
    }

    @Test
    void obtieneIdentidadYRechazaRolesNoAutorizados() {
        server.expect(requestTo("http://auth-service/internal/sessions/current"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer cliente-token"))
                .andRespond(withSuccess("""
                        {"email":"cliente@example.com","fullName":"Cliente","role":"CLIENTE"}
                        """, org.springframework.http.MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://auth-service/internal/sessions/current"))
                .andRespond(withSuccess("""
                        {"email":"cliente@example.com","fullName":"Cliente","role":"CLIENTE"}
                        """, org.springframework.http.MediaType.APPLICATION_JSON));

        SessionIdentity identity = service.exigirRol("cliente-token", java.util.Set.of("CLIENTE"));
        assertEquals("cliente@example.com", identity.email());
        ResponseStatusException forbidden = assertThrows(ResponseStatusException.class,
                () -> service.exigirRol("cliente-token", java.util.Set.of("ADMINISTRADOR")));
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());

        ResponseStatusException unauthorized = assertThrows(ResponseStatusException.class,
                () -> service.obtenerIdentidad(" "));
        assertEquals(HttpStatus.UNAUTHORIZED, unauthorized.getStatusCode());
        server.verify();
    }

    @Test
    void reenviaOperacionesDeCuentaPerfilRecuperacionYPersonal() {
        server.expect(requestTo("http://auth-service/api/auth/accounts"))
                .andExpect(method(HttpMethod.POST)).andRespond(withStatus(HttpStatus.CREATED));
        server.expect(requestTo("http://auth-service/api/auth/login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {"token":"client-token","email":"client@example.com","fullName":"Cliente","role":"CLIENTE"}
                        """, org.springframework.http.MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://auth-service/api/auth/profile"))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Bearer client-token"))
                .andRespond(withSuccess("""
                        {"email":"client@example.com","fullName":"Cliente","role":"CLIENTE"}
                        """, org.springframework.http.MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://auth-service/api/auth/profile"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(header("Authorization", "Bearer client-token"))
                .andRespond(withSuccess("""
                        {"email":"client@example.com","fullName":"Nuevo nombre","role":"CLIENTE"}
                        """, org.springframework.http.MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://auth-service/api/auth/recovery"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {"message":"Si la cuenta existe, recibirás instrucciones de recuperación.","recoveryCode":"code"}
                        """, org.springframework.http.MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://auth-service/api/auth/recovery/confirm"))
                .andExpect(method(HttpMethod.POST)).andRespond(withNoContent());
        server.expect(requestTo("http://auth-service/api/admin/accounts"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer admin-token"))
                .andRespond(withStatus(HttpStatus.CREATED));

        service.registrarCuenta(new AccountRegistrationRequest("Cliente", "client@example.com", "pass12345"));
        AccountLoginResponse login = service.iniciarSesionCuenta(new AccountLoginRequest("client@example.com", "pass12345"));
        ProfileResponse profile = service.consultarPerfil(login.token());
        ProfileResponse updated = service.actualizarPerfil(login.token(), new ProfileUpdateRequest("Nuevo nombre"));
        RecoveryResponse recovery = service.solicitarRecuperacion(new RecoveryRequest("client@example.com"));
        service.confirmarRecuperacion(new RecoveryConfirmationRequest("client@example.com", "code", "nextpass123"));
        service.crearCuentaPersonal("admin-token", new StaffAccountRequest(
                "Técnico", "tech@example.com", "techpass123", "TECNICO"));

        assertEquals("CLIENTE", login.role());
        assertEquals("Cliente", profile.fullName());
        assertEquals("Nuevo nombre", updated.fullName());
        assertTrue(recovery.recoveryCode().equals("code"));
        server.verify();
    }

    @Test
    void conservaErroresDeClienteYRechazaTokenVacioAlConsultarPerfil() {
        server.expect(requestTo("http://auth-service/api/auth/accounts"))
                .andRespond(withStatus(HttpStatus.CONFLICT));
        ResponseStatusException conflict = assertThrows(ResponseStatusException.class,
                () -> service.registrarCuenta(new AccountRegistrationRequest(
                        "Cliente", "client@example.com", "pass12345")));
        assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());

        ResponseStatusException unauthorized = assertThrows(ResponseStatusException.class,
                () -> service.consultarPerfil(null));
        assertEquals(HttpStatus.UNAUTHORIZED, unauthorized.getStatusCode());
        server.verify();
    }
}