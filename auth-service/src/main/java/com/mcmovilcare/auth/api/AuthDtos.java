package com.mcmovilcare.auth.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() { }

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
}