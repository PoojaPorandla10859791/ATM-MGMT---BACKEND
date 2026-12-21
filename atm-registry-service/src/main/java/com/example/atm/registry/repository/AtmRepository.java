package com.example.atm.registry.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.registry.entity.Atm;

public interface AtmRepository extends JpaRepository<Atm, String> {

    List<Atm> findByAtmIdContainingIgnoreCase(String atmId);

}