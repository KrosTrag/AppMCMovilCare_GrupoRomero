package com.mcmovilcare.auth.domain;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountUserRepository extends JpaRepository<AccountUser, String> {
}