package com.example.atm.cashbalance.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.cashbalance.entity.AtmCashBalance;

public interface AtmCashBalanceRepository
        extends JpaRepository<AtmCashBalance, String> {

    // Find ATMs with cash below their threshold
    List<AtmCashBalance>
        findByTotalCashLessThan(BigDecimal amount);
}