package com.example.atm.cashbalance.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.cashbalance.entity.CashMovement;

public interface CashMovementRepository
        extends JpaRepository<CashMovement, Long> {

    // Find movement by unique transaction reference
    Optional<CashMovement> findByReferenceId(String referenceId);

    // Check whether movement already exists
    boolean existsByReferenceId(String referenceId);

    // Retrieve movements for an ATM
    List<CashMovement> findByAtmIdOrderByMovementTimeDesc(String atmId);
}