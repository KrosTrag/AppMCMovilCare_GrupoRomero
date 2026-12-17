package com.mcmovilcare.auth.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcmovilcare.auth.domain.PasswordRecoveryToken;
import com.mcmovilcare.auth.domain.PasswordRecoveryTokenRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;
import java.time.Instant;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:account-auth-test;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.admin.email=admin@test.local",
        "app.admin.password=test-password",
        "app.recovery.expose-token=true"
})
@AutoConfigureMockMvc
class AccountAuthIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private PasswordRecoveryTokenRepository recoveryTokenRepository;

    @Test
    void registersOnlyCustomersAndAllowsProfileUpdate() throws Exception {
        String email = email();
        mockMvc.perform(post("/api/auth/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Cliente de prueba","email":"%s","password":"Cliente#123","role":"ADMINISTRADOR"}
                                """.formatted(email)))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Cliente#123"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("CLIENTE"))
                .andReturn();
        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("token").asText();

        mockMvc.perform(get("/api/auth/profile").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
        mockMvc.perform(patch("/api/auth/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Nombre actualizado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Nombre actualizado"));
    }

    @Test
    void recoveryTokenIsOneTimeAndInvalidatesTheOldPassword() throws Exception {
        String email = email();
        mockMvc.perform(post("/api/auth/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Cliente","email":"%s","password":"Cliente#123"}
                                """.formatted(email)))
                .andExpect(status().isCreated());

        MvcResult recoveryResult = mockMvc.perform(post("/api/auth/recovery")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s"}
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode recovery = objectMapper.readTree(recoveryResult.getResponse().getContentAsString());
        String code = recovery.get("recoveryCode").asText();

        mockMvc.perform(post("/api/auth/recovery/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","recoveryCode":"%s","newPassword":"Nueva#Clave123"}
                                """.formatted(email, code)))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Cliente#123"}
                                """.formatted(email)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/recovery/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","recoveryCode":"%s","newPassword":"Otra#Clave123"}
                                """.formatted(email, code)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Nueva#Clave123"}
                                """.formatted(email)))
                .andExpect(status().isOk());
    }

    @Test
    void nonExistentAccountRecoveryDoesNotRevealWhetherEmailExists() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/recovery")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"absent@example.com"}
                                """))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals("Si la cuenta existe, recibirás instrucciones de recuperación.", response.get("message").asText());
        assertFalse(response.hasNonNull("recoveryCode"));
    }

    @Test
    void adminCanCreateOnlyStaffRolesAndEditItsOwnProfile() throws Exception {
        MvcResult adminLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"admin@test.local","password":"test-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMINISTRADOR"))
                .andReturn();
        String adminToken = objectMapper.readTree(adminLogin.getResponse().getContentAsString())
                .get("token").asText();

        String staffEmail = email();
        mockMvc.perform(post("/api/admin/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Recepción","email":"%s","password":"Recepcion#123","role":"RECEPCIONISTA"}
                                """.formatted(staffEmail)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Recepcion#123"}
                                """.formatted(staffEmail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("RECEPCIONISTA"));

        String clientEmail = email();
        mockMvc.perform(post("/api/auth/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Cliente","email":"%s","password":"Cliente#123"}
                                """.formatted(clientEmail)))
                .andExpect(status().isCreated());
        MvcResult clientLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"Cliente#123"}
                                """.formatted(clientEmail)))
                .andExpect(status().isOk())
                .andReturn();
        String clientToken = objectMapper.readTree(clientLogin.getResponse().getContentAsString())
                .get("token").asText();
        mockMvc.perform(post("/api/admin/accounts")
                        .header("Authorization", "Bearer " + clientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"No permitido","email":"%s","password":"Recepcion#123","role":"TECNICO"}
                                """.formatted(email())))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"No permitido","email":"%s","password":"Admin#12345","role":"ADMINISTRADOR"}
                                """.formatted(email())))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/api/auth/profile")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"Admin renovado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Admin renovado"));
    }

    @Test
    void duplicateRegistrationAndExpiredRecoveryAreRejected() throws Exception {
        String email = email();
        String registration = """
                {"fullName":"Cliente","email":"%s","password":"Cliente#123"}
                """.formatted(email);
        mockMvc.perform(post("/api/auth/accounts").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/auth/accounts").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isConflict());

        String expiredCode = "expired-code";
        recoveryTokenRepository.save(new PasswordRecoveryToken(
                hash(expiredCode), email, Instant.now().minusSeconds(1)));
        mockMvc.perform(post("/api/auth/recovery/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","recoveryCode":"%s","newPassword":"Nueva#Clave123"}
                                """.formatted(email, expiredCode)))
                .andExpect(status().isUnauthorized());
    }

    private static String hash(String value) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }

    private static String email() {
        return "client-" + UUID.randomUUID() + "@example.com";
    }
}