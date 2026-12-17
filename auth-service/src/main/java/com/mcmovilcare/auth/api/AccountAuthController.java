package com.mcmovilcare.auth.api;

import com.mcmovilcare.auth.api.AuthDtos.AccountLoginRequest;
import com.mcmovilcare.auth.api.AuthDtos.AccountLoginResponse;
import com.mcmovilcare.auth.api.AuthDtos.AccountRegistrationRequest;
import com.mcmovilcare.auth.api.AuthDtos.ProfileResponse;
import com.mcmovilcare.auth.api.AuthDtos.ProfileUpdateRequest;
import com.mcmovilcare.auth.api.AuthDtos.RecoveryConfirmationRequest;
import com.mcmovilcare.auth.api.AuthDtos.RecoveryRequest;
import com.mcmovilcare.auth.api.AuthDtos.RecoveryResponse;
import com.mcmovilcare.auth.api.AuthDtos.StaffAccountRequest;
import com.mcmovilcare.auth.service.AdminAuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AccountAuthController {
    private final AdminAuthService authService;

    public AccountAuthController(AdminAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrar(@Valid @RequestBody AccountRegistrationRequest request) {
        authService.registrarCliente(request.fullName(), request.email(), request.password());
    }

    @PostMapping("/auth/login")
    public AccountLoginResponse iniciarSesion(@Valid @RequestBody AccountLoginRequest request) {
        return authService.iniciarSesionCuenta(request.email(), request.password());
    }

    @GetMapping("/auth/profile")
    public ProfileResponse perfil(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return authService.consultarPerfil(AdminAuthController.token(authorization));
    }

    @PatchMapping("/auth/profile")
    public ProfileResponse actualizarPerfil(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody ProfileUpdateRequest request) {
        return authService.actualizarPerfil(AdminAuthController.token(authorization), request.fullName());
    }

    @PostMapping("/auth/recovery")
    public RecoveryResponse recuperar(@Valid @RequestBody RecoveryRequest request) {
        return authService.solicitarRecuperacion(request.email());
    }

    @PostMapping("/auth/recovery/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmarRecuperacion(@Valid @RequestBody RecoveryConfirmationRequest request) {
        authService.confirmarRecuperacion(request.email(), request.recoveryCode(), request.newPassword());
    }

    @PostMapping("/admin/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public void crearPersonal(@RequestHeader(value = "Authorization", required = false) String authorization,
                              @Valid @RequestBody StaffAccountRequest request) {
        authService.crearCuentaPersonal(AdminAuthController.token(authorization), request);
    }
}