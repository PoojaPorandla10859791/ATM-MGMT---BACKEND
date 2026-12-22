package com.example.atm.monitoring.controller;

import java.util.*;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.atm.monitoring.entity.AtmHealth;
import com.example.atm.monitoring.entity.MonitoringEvent;
import com.example.atm.monitoring.service.AtmMonitoringService;

@RestController
@RequestMapping("/api/monitoring/atms")
public class AtmMonitoringController {

    private final AtmMonitoringService atmMonitoringService;

    // Constructor Injection
    public AtmMonitoringController(
            AtmMonitoringService atmMonitoringService) {

        this.atmMonitoringService = atmMonitoringService;
    }

    // API 1: Get all ATM health records
    @GetMapping
    public List<AtmHealth> getAllAtmHealth() {

        return atmMonitoringService.getAllAtmHealth();
    }

    // API 2: Get ATM health by ID
    @GetMapping("/{atmId}")
    public AtmHealth getAtmHealthById(
            @PathVariable String atmId) {

        return atmMonitoringService.getAtmHealthById(atmId);
    }
 // API 3: Get latest heartbeat
    @GetMapping("/{atmId}/heartbeat")
    public Map<String, Object> getLatestHeartbeat(
            @PathVariable String atmId) {

        return atmMonitoringService.getLatestHeartbeat(atmId);
    }
 // API 4: Get monitoring events by ATM ID
    @GetMapping("/{atmId}/events")
    public List<MonitoringEvent> getMonitoringEvents(
            @PathVariable String atmId) {

        return atmMonitoringService.getMonitoringEvents(atmId);
    }
 // API: Get ATM device health
    @GetMapping("/{atmId}/devices")
    public Map<String, Object> getDeviceHealth(
            @PathVariable String atmId) {

        return atmMonitoringService.getDeviceHealth(atmId);
    }
}