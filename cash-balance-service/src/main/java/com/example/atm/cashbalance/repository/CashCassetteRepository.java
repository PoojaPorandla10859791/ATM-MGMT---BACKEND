package com.example.atm.cashbalance.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.cashbalance.entity.CashCassette;

public interface CashCassetteRepository
        extends JpaRepository<CashCassette, Long> {

    // Find all cassettes belonging to an ATM
    List<CashCassette> findByAtmId(String atmId);
}