package com.example.atm.alert.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.alert.entity.Alert;

public interface AlertRepository extends JpaRepository<Alert, Long> {

}
