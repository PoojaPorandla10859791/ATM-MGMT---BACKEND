package com.example.atm.monitoring.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.monitoring.entity.MonitoringEvent;

public interface MonitoringEventRepository
        extends JpaRepository<MonitoringEvent, Long> {

    // Find monitoring events for a particular ATM
    List<MonitoringEvent> findByAtmIdOrderByEventTimeDesc(String atmId);

}