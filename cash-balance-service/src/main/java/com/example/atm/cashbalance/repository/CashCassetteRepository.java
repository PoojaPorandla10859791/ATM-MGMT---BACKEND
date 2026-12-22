package com.example.atm.cashbalance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.atm.cashbalance.entity.CashCassette;

import jakarta.persistence.LockModeType;

public interface CashCassetteRepository
        extends JpaRepository<CashCassette, Long> {

    // Existing method: Retrieve ATM cassettes
    List<CashCassette> findByAtmId(String atmId);

    // New method: Lock cassettes during cash movement
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT c
           FROM CashCassette c
           WHERE c.atmId = :atmId
           ORDER BY c.cassetteId
           """)
    List<CashCassette> findByAtmIdForUpdate(
            @Param("atmId") String atmId);
}