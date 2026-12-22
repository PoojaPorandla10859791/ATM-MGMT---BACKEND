package com.example.atm.alert.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.atm.alert.dto.AcknowledgeAlertRequest;
import com.example.atm.alert.dto.AlertResponse;
import com.example.atm.alert.dto.EscalateAlertRequest;
import com.example.atm.alert.service.AlertService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    // API 1: Get all alerts
    @GetMapping
    public List<AlertResponse> getAllAlerts() {

        return alertService.getAllAlerts();
    }

    // API 2: Get alert by ID
    @GetMapping("/{id}")
    public AlertResponse getAlertById(
            @PathVariable Long id) {

        return alertService.getAlertById(id);
    }

    // API 3: Acknowledge alert
    @PostMapping("/{id}/acknowledge")
    public AlertResponse acknowledgeAlert(
            @PathVariable Long id,
            @Valid @RequestBody AcknowledgeAlertRequest request) {

        return alertService.acknowledgeAlert(id, request);
    }

    // API 4: Escalate alert
    @PostMapping("/{id}/escalate")
    public AlertResponse escalateAlert(
            @PathVariable Long id,
            @Valid @RequestBody EscalateAlertRequest request) {

        return alertService.escalateAlert(id, request);
    }
}