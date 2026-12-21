package com.example.atm.reconciliation.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.reconciliation.entity.ReconciliationRun;

public interface ReconciliationRunRepository
        extends JpaRepository<ReconciliationRun, Long> {

}