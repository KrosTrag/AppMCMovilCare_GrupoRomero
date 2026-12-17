package com.mcmovilcare.backend.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class TicketDtos {
    private TicketDtos() { }

    public record CreateTicketRequest(
            @NotBlank String clienteNombre,
            @NotBlank @Email String correoCliente,
            @NotBlank String equipoModelo,
            @NotBlank String numeroSerie,
            @NotBlank String diagnostico
    ) { }

    public record EditProblemRequest(@NotBlank String diagnostico) { }
    public record StatusRequest(@NotBlank String estado) { }
    public record AdminLoginRequest(@NotBlank @Email String email, @NotBlank String password) { }
    public record AdminLoginResponse(String token, String email) { }
    public record AccountRegistrationRequest(@NotBlank @Size(max = 100) String fullName,
                                             @NotBlank @Email String email,
                                             @NotBlank @Size(min = 8, max = 100) String password) { }
    public record AccountLoginRequest(@NotBlank @Email String email, @NotBlank String password) { }
    public record AccountLoginResponse(String token, String email, String fullName, String role) { }
    public record ProfileUpdateRequest(@NotBlank @Size(max = 100) String fullName) { }
    public record ProfileResponse(String email, String fullName, String role) { }
    public record RecoveryRequest(@NotBlank @Email String email) { }
    public record RecoveryResponse(String message, String recoveryCode) { }
    public record RecoveryConfirmationRequest(@NotBlank @Email String email,
                                              @NotBlank String recoveryCode,
                                              @NotBlank @Size(min = 8, max = 100) String newPassword) { }
    public record StaffAccountRequest(@NotBlank @Size(max = 100) String fullName,
                                     @NotBlank @Email String email,
                                     @NotBlank @Size(min = 8, max = 100) String password,
                                     @NotBlank String role) { }
    public record SessionIdentity(String email, String fullName, String role) { }
    public record TicketResponse(
            String id,
            String clienteNombre,
            String correoCliente,
            String equipoModelo,
            String numeroSerie,
            String diagnostico,
            String estado,
            boolean requiereAutorizacion,
            Instant creadoEn
    ) { }
}