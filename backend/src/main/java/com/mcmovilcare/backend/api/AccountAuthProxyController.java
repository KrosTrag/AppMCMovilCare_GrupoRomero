package com.mcmovilcare.backend.api;

import com.mcmovilcare.backend.api.TicketDtos.AccountLoginRequest;
import com.mcmovilcare.backend.api.TicketDtos.AccountLoginResponse;
import com.mcmovilcare.backend.api.TicketDtos.AccountRegistrationRequest;
import com.mcmovilcare.backend.api.TicketDtos.ProfileResponse;
import com.mcmovilcare.backend.api.TicketDtos.ProfileUpdateRequest;
import com.mcmovilcare.backend.api.TicketDtos.RecoveryConfirmationRequest;
import com.mcmovilcare.backend.api.TicketDtos.RecoveryRequest;
import com.mcmovilcare.backend.api.TicketDtos.RecoveryResponse;
import com.mcmovilcare.backend.api.TicketDtos.StaffAccountRequest;
import com.mcmovilcare.backend.service.AdminAuthService;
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
public class AccountAuthProxyController {
    private final AdminAuthService authService;

    public AccountAuthProxyController(AdminAuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public void registrar(@Valid @RequestBody AccountRegistrationRequest request) {
        authService.registrarCuenta(request);
    }

    @PostMapping("/auth/login")
    public AccountLoginResponse iniciarSesion(@Valid @RequestBody AccountLoginRequest request) {
        return authService.iniciarSesionCuenta(request);
    }

    @GetMapping("/auth/profile")
    public ProfileResponse perfil(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return authService.consultarPerfil(AdminAuthController.token(authorization));
    }

    @PatchMapping("/auth/profile")
    public ProfileResponse actualizarPerfil(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody ProfileUpdateRequest request) {
        return authService.actualizarPerfil(AdminAuthController.token(authorization), request);
    }

    @PostMapping("/auth/recovery")
    public RecoveryResponse recuperar(@Valid @RequestBody RecoveryRequest request) {
        return authService.solicitarRecuperacion(request);
    }

    @PostMapping("/auth/recovery/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmarRecuperacion(@Valid @RequestBody RecoveryConfirmationRequest request) {
        authService.confirmarRecuperacion(request);
    }

    @PostMapping("/admin/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public void crearPersonal(@RequestHeader(value = "Authorization", required = false) String authorization,
                              @Valid @RequestBody StaffAccountRequest request) {
        authService.crearCuentaPersonal(AdminAuthController.token(authorization), request);
    }
}