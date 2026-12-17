package com.mcmovilcare.auth.domain;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordRecoveryTokenRepository extends JpaRepository<PasswordRecoveryToken, String> {
    void deleteByEmail(String email);
}