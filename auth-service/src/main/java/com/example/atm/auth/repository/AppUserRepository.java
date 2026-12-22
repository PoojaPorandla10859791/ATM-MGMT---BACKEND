package com.example.atm.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.auth.entity.AppUser;

public interface AppUserRepository
        extends JpaRepository<AppUser, Long> {

    // Find user by username for login
    Optional<AppUser> findByUsername(String username);

    // Check whether username already exists
    boolean existsByUsername(String username);
}