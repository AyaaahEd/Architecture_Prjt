package com.food.auth_service.repository;

import com.food.auth_service.entities.UserCredential;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserCredentialRepository extends JpaRepository<UserCredential, Integer> {
    Optional<UserCredential> findByName(String name);

    Optional<UserCredential> findByEmail(String email);
}
