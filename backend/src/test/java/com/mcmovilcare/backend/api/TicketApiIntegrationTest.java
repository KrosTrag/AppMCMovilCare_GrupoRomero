package com.mcmovilcare.backend.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcmovilcare.backend.api.TicketDtos.AdminLoginResponse;
import com.mcmovilcare.backend.api.TicketDtos.SessionIdentity;
import com.mcmovilcare.backend.domain.TicketRepository;
import com.mcmovilcare.backend.service.AdminAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:care-api-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.auth-service.url=http://localhost:9999"
})
@AutoConfigureMockMvc
class TicketApiIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private TicketRepository ticketRepository;
    @MockitoBean private AdminAuthService authService;

    @BeforeEach
    void limpiarSolicitudes() {
        ticketRepository.deleteAll();
        doAnswer(invocation -> {
            String token = invocation.getArgument(0);
            Set<String> allowedRoles = invocation.getArgument(1);
            SessionIdentity identity = switch (token == null ? "" : token) {
                case "token-de-prueba" -> new SessionIdentity("admin@test.local", "Admin", "ADMINISTRADOR");
                case "token-cliente" -> new SessionIdentity("ana@example.com", "Ana", "CLIENTE");
                case "token-otro-cliente" -> new SessionIdentity("otro@example.com", "Otra", "CLIENTE");
                case "token-recepcionista" -> new SessionIdentity("recepcion@example.com", "Recepción", "RECEPCIONISTA");
                case "token-tecnico" -> new SessionIdentity("tecnico@example.com", "Técnico", "TECNICO");
                default -> throw new ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED);
            };
            if (!allowedRoles.contains(identity.role())) {
                throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
            }
            return identity;
        }).when(authService).exigirRol(nullable(String.class), anySet());
        when(authService.iniciarSesion("admin@test.local", "test-password"))
                .thenReturn(new AdminLoginResponse("token-de-prueba", "admin@test.local"));
    }

    @Test
    void createCustomerEditAndAdminFlow() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/tickets")
                        .header("Authorization", "Bearer token-cliente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteNombre":"Usuario falsificado","correoCliente":"otro@example.com","equipoModelo":"Laptop","numeroSerie":"SN-7","diagnostico":"No enciende"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("Ingresado"))
                .andExpect(jsonPath("$.clienteNombre").value("Ana"))
                .andExpect(jsonPath("$.correoCliente").value("ana@example.com"))
                .andReturn();
        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String id = created.get("id").asText();
        assertNotNull(id);

        mockMvc.perform(get("/api/tickets/{id}", id).header("Authorization", "Bearer token-cliente"))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/tickets/{id}", id)
                        .header("Authorization", "Bearer token-cliente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diagnostico\":\"Pantalla rota\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diagnostico").value("Pantalla rota"));
        mockMvc.perform(put("/api/tickets/{id}", id)
                        .header("Authorization", "Bearer token-otro-cliente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"diagnostico\":\"Cambio no autorizado\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/tickets").header("Authorization", "Bearer token-cliente"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/tickets")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/tickets").header("Authorization", "Bearer token-recepcionista"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/api/admin/tickets/{id}/status", id)
                        .header("Authorization", "Bearer token-recepcionista")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"Reparado\"}"))
                .andExpect(status().isForbidden());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@test.local\",\"password\":\"test-password\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("token").asText();
        mockMvc.perform(get("/api/admin/tickets").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));
        mockMvc.perform(patch("/api/admin/tickets/{id}/status", id)
                        .header("Authorization", "Bearer token-tecnico")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"Reparado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("Reparado"));
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                        "/api/admin/tickets/{id}", id).header("Authorization", "Bearer token-tecnico"))
                .andExpect(status().isForbidden());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                        "/api/admin/tickets/{id}", id).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void ticketCreationRequiresAnAuthenticatedCustomer() throws Exception {
        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"clienteNombre":"Ana","correoCliente":"ana@example.com","equipoModelo":"Laptop","numeroSerie":"SN-7","diagnostico":"No enciende"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}