package com.example.atm.replenishment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.atm.replenishment.entity.ReplenishmentRequest;

import jakarta.persistence.LockModeType;

public interface ReplenishmentRepository
        extends JpaRepository<ReplenishmentRequest, Long> {

    // Lock replenishment request during status changes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT r
           FROM ReplenishmentRequest r
           WHERE r.requestId = :requestId
           """)
    Optional<ReplenishmentRequest> findByIdForUpdate(
            @Param("requestId") Long requestId);
}