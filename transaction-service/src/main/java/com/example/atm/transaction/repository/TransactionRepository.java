package com.example.atm.transaction.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.transaction.entity.AtmTransaction;
import com.example.atm.transaction.enums.TransactionStatus;

public interface TransactionRepository
        extends JpaRepository<AtmTransaction, Long> {

    // Get transactions for a specific ATM
    List<AtmTransaction> findByAtmId(String atmId);

    // Get transactions matching specific statuses
    List<AtmTransaction> findByStatusIn(
            List<TransactionStatus> statuses);
}