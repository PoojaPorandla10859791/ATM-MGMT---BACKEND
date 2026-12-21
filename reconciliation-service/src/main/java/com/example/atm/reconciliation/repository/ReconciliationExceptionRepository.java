package com.example.atm.reconciliation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.reconciliation.entity.ReconciliationException;

public interface ReconciliationExceptionRepository
        extends JpaRepository<ReconciliationException, Long> {

    // Find exceptions belonging to a reconciliation run
    List<ReconciliationException> findByRunId(Long runId);
}