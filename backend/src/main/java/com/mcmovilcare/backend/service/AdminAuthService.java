package com.mcmovilcare.backend.service;

import com.mcmovilcare.backend.api.TicketDtos.AdminLoginRequest;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Supplier;
import java.util.Set;

@Service
public class AdminAuthService {
    private final RestClient authService;

    public AdminAuthService(RestClient.Builder restClientBuilder,
                            @Value("${app.auth-service.url}") String authServiceUrl) {
        this.authService = restClientBuilder.baseUrl(authServiceUrl).build();
    }

    public AdminLoginResponse iniciarSesion(String email, String password) {
        return ejecutar(() -> authService.post()
                .uri("/api/auth/admin")
                .body(new AdminLoginRequest(email, password))
                .retrieve()
                .body(AdminLoginResponse.class));
    }

    public void validarToken(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión de administrador no válida");
        }
        ejecutar(() -> authService.post()
                .uri("/internal/sessions/validate")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .toBodilessEntity());
    }

    public SessionIdentity obtenerIdentidad(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida");
        }
        return ejecutar(() -> authService.get()
                .uri("/internal/sessions/current")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .body(SessionIdentity.class));
    }

    public SessionIdentity exigirRol(String token, Set<String> allowedRoles) {
        SessionIdentity identity = obtenerIdentidad(token);
        if (identity == null || identity.role() == null || !allowedRoles.contains(identity.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu rol no permite esta operación");
        }
        return identity;
    }

    public void registrarCuenta(AccountRegistrationRequest request) {
        ejecutar(() -> authService.post().uri("/api/auth/accounts").body(request).retrieve().toBodilessEntity());
    }

    public AccountLoginResponse iniciarSesionCuenta(AccountLoginRequest request) {
        return ejecutar(() -> authService.post().uri("/api/auth/login").body(request).retrieve()
                .body(AccountLoginResponse.class));
    }

    public ProfileResponse consultarPerfil(String token) {
        return ejecutar(() -> authService.get().uri("/api/auth/profile")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + requireToken(token)).retrieve()
                .body(ProfileResponse.class));
    }

    public ProfileResponse actualizarPerfil(String token, ProfileUpdateRequest request) {
        return ejecutar(() -> authService.patch().uri("/api/auth/profile")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + requireToken(token)).body(request).retrieve()
                .body(ProfileResponse.class));
    }

    public RecoveryResponse solicitarRecuperacion(RecoveryRequest request) {
        return ejecutar(() -> authService.post().uri("/api/auth/recovery").body(request).retrieve()
                .body(RecoveryResponse.class));
    }

    public void confirmarRecuperacion(RecoveryConfirmationRequest request) {
        ejecutar(() -> authService.post().uri("/api/auth/recovery/confirm").body(request).retrieve()
                .toBodilessEntity());
    }

    public void crearCuentaPersonal(String token, StaffAccountRequest request) {
        ejecutar(() -> authService.post().uri("/api/admin/accounts")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + requireToken(token)).body(request).retrieve()
                .toBodilessEntity());
    }

    private String requireToken(String token) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión no válida");
        }
        return token;
    }

    public void cerrarSesion(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        ejecutar(() -> authService.post()
                .uri("/api/auth/admin/logout")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .retrieve()
                .toBodilessEntity());
    }

    private <T> T ejecutar(Supplier<T> request) {
        try {
            return request.get();
        } catch (RestClientResponseException exception) {
            HttpStatus status = exception.getStatusCode().is4xxClientError()
                    ? HttpStatus.valueOf(exception.getStatusCode().value())
                    : HttpStatus.SERVICE_UNAVAILABLE;
            throw new ResponseStatusException(status, "No fue posible completar la solicitud de autenticación");
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Servicio de autenticación no disponible");
        }
    }
}