package com.example.atm.cashbalance.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.atm.cashbalance.entity.AtmCashBalance;

import jakarta.persistence.LockModeType;

public interface AtmCashBalanceRepository
        extends JpaRepository<AtmCashBalance, String> {

    // Existing method: Find ATMs below a specified amount
    List<AtmCashBalance> findByTotalCashLessThan(
            BigDecimal amount);

    // New method: Lock ATM balance during cash movement
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT a
           FROM AtmCashBalance a
           WHERE a.atmId = :atmId
           """)
    Optional<AtmCashBalance> findByAtmIdForUpdate(
            @Param("atmId") String atmId);
}