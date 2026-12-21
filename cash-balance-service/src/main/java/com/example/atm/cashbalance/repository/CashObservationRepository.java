package com.example.atm.cashbalance.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.cashbalance.entity.CashObservation;

public interface CashObservationRepository
        extends JpaRepository<CashObservation, Long> {

}