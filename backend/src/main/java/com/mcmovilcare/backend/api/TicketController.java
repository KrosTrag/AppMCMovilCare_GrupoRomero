package com.mcmovilcare.backend.api;

import com.mcmovilcare.backend.api.TicketDtos.CreateTicketRequest;
import com.mcmovilcare.backend.api.TicketDtos.EditProblemRequest;
import com.mcmovilcare.backend.api.TicketDtos.TicketResponse;
import com.mcmovilcare.backend.api.TicketDtos.SessionIdentity;
import com.mcmovilcare.backend.service.AdminAuthService;
import com.mcmovilcare.backend.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketService ticketService;
    private final AdminAuthService authService;

    public TicketController(TicketService ticketService, AdminAuthService authService) {
        this.ticketService = ticketService;
        this.authService = authService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse crear(@RequestHeader(value = "Authorization", required = false) String authorization,
                                @Valid @RequestBody CreateTicketRequest request) {
        SessionIdentity identity = authService.exigirRol(AdminAuthController.token(authorization), Set.of("CLIENTE"));
        CreateTicketRequest authenticatedRequest = new CreateTicketRequest(identity.fullName(), identity.email(),
                request.equipoModelo(), request.numeroSerie(), request.diagnostico());
        return ticketService.crear(authenticatedRequest);
    }

    @GetMapping("/{id}")
    public TicketResponse buscarParaCliente(@RequestHeader(value = "Authorization", required = false) String authorization,
                                            @PathVariable String id) {
        SessionIdentity identity = authService.exigirRol(AdminAuthController.token(authorization), Set.of("CLIENTE"));
        return ticketService.buscarParaCliente(id, identity.email());
    }

    @PutMapping("/{id}")
    public TicketResponse editarProblema(@RequestHeader(value = "Authorization", required = false) String authorization,
                                         @PathVariable String id,
                                         @Valid @RequestBody EditProblemRequest request) {
        SessionIdentity identity = authService.exigirRol(AdminAuthController.token(authorization), Set.of("CLIENTE"));
        return ticketService.editarProblema(id, identity.email(), request);
    }
}