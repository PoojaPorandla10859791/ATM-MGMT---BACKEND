package com.example.atm.monitoring.service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.monitoring.entity.AtmHealth;
import com.example.atm.monitoring.entity.MonitoringEvent;

import com.example.atm.monitoring.repository.AtmHealthRepository;
import com.example.atm.monitoring.repository.MonitoringEventRepository;

@Service
public class AtmMonitoringService {

    private final AtmHealthRepository atmHealthRepository;
    private final MonitoringEventRepository monitoringEventRepository;

    // Constructor Injection
    public AtmMonitoringService(
            AtmHealthRepository atmHealthRepository,
            MonitoringEventRepository monitoringEventRepository) {

        this.atmHealthRepository = atmHealthRepository;
        this.monitoringEventRepository = monitoringEventRepository;
    }

    // 1. Get all ATM health records
    public List<AtmHealth> getAllAtmHealth() {

        return atmHealthRepository.findAll();
    }

    // 2. Get ATM health by ID
    public AtmHealth getAtmHealthById(String atmId) {

        return atmHealthRepository.findById(atmId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "ATM health information not found"));
    }

    // 3. Get latest ATM heartbeat
    public Map<String, Object> getLatestHeartbeat(String atmId) {

        AtmHealth atm = getAtmHealthById(atmId);

        Map<String, Object> response = new HashMap<>();

        response.put("atmId", atm.getAtmId());
        response.put("connectivityStatus",
                atm.getConnectivityStatus());
        response.put("lastHeartbeat",
                atm.getLastHeartbeat());

        return response;
    }

    // 4. Get monitoring events by ATM ID
    public List<MonitoringEvent> getMonitoringEvents(String atmId) {

        // Check whether ATM exists
        getAtmHealthById(atmId);

        // Retrieve monitoring events
        return monitoringEventRepository
                .findByAtmIdOrderByEventTimeDesc(atmId);
    }
 // API: Get ATM device health
    public Map<String, Object> getDeviceHealth(String atmId) {

        AtmHealth atm = getAtmHealthById(atmId);

        Map<String, Object> response = new HashMap<>();

        response.put("atmId", atm.getAtmId());
        response.put("connectivityStatus",
                atm.getConnectivityStatus());

        response.put("deviceStatus",
                atm.getDeviceStatus());

        response.put("lastUpdated",
                atm.getLastUpdated());

        return response;
    }
}