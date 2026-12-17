package com.mcmovilcare.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "admin_sessions")
public class AdminSession {
    @Id
    @Column(length = 64)
    private String token;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(length = 32)
    private String role;

    protected AdminSession() { }

    public AdminSession(String token, String email, Instant expiresAt) {
        this(token, email, expiresAt, AccountRole.ADMINISTRADOR);
    }

    public AdminSession(String token, String email, Instant expiresAt, AccountRole role) {
        this.token = token;
        this.email = email;
        this.expiresAt = expiresAt;
        this.role = role.name();
    }

    public Instant expiresAt() {
        return expiresAt;
    }

    public String email() {
        return email;
    }

    public AccountRole role() {
        return role == null ? AccountRole.ADMINISTRADOR : AccountRole.valueOf(role);
    }
}