package com.example.atm.replenishment.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.replenishment.entity.ReplenishmentRequest;

public interface ReplenishmentRepository
        extends JpaRepository<ReplenishmentRequest, Long> {

}