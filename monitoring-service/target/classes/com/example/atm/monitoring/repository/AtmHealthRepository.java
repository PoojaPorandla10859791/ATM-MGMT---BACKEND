package com.example.atm.monitoring.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.monitoring.entity.AtmHealth;

public interface AtmHealthRepository
        extends JpaRepository<AtmHealth, String> {

}