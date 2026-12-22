package com.example.atm.alert.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.alert.dto.AcknowledgeAlertRequest;
import com.example.atm.alert.dto.AlertResponse;
import com.example.atm.alert.dto.EscalateAlertRequest;
import com.example.atm.alert.entity.Alert;
import com.example.atm.alert.enums.AlertStatus;
import com.example.atm.alert.repository.AlertRepository;

@Service
public class AlertService {

    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    // API 1: Get all alerts
    @Transactional(readOnly = true)
    public List<AlertResponse> getAllAlerts() {

        return alertRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // API 2: Get alert by ID
    @Transactional(readOnly = true)
    public AlertResponse getAlertById(Long id) {

        return toResponse(findAlert(id));
    }

    // API 3: Acknowledge alert
    @Transactional
    public AlertResponse acknowledgeAlert(
            Long id,
            AcknowledgeAlertRequest request) {

        Alert alert = findAlert(id);

        if (alert.getStatus() != AlertStatus.NEW) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only NEW alerts can be acknowledged");
        }

        if (request == null
                || request.getRemarks() == null
                || request.getRemarks().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Acknowledgement remarks are required");
        }

        alert.setAcknowledgementRemarks(
                request.getRemarks().trim());

        alert.setStatus(AlertStatus.ACKNOWLEDGED);
        alert.setAcknowledgedAt(LocalDateTime.now());

        return toResponse(alertRepository.save(alert));
    }

    // API 4: Escalate alert
    @Transactional
    public AlertResponse escalateAlert(
            Long id,
            EscalateAlertRequest request) {

        Alert alert = findAlert(id);

        if (alert.getStatus() != AlertStatus.NEW
                && alert.getStatus() != AlertStatus.ACKNOWLEDGED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Alert cannot be escalated in current status");
        }

        if (request == null
                || request.getReason() == null
                || request.getReason().isBlank()
                || request.getEscalationLevel() == null
                || request.getEscalationLevel() < 1) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid escalation reason and level are required");
        }

        alert.setEscalationReason(
                request.getReason().trim());

        alert.setEscalationLevel(
                request.getEscalationLevel());

        alert.setStatus(AlertStatus.ESCALATED);
        alert.setEscalatedAt(LocalDateTime.now());

        return toResponse(alertRepository.save(alert));
    }

    // Find alert by ID
    private Alert findAlert(Long id) {

        return alertRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Alert not found"));
    }

    // Convert entity to response DTO
    private AlertResponse toResponse(Alert alert) {

        AlertResponse response = new AlertResponse();

        response.setAlertId(alert.getAlertId());
        response.setAtmId(alert.getAtmId());
        response.setAlertType(alert.getAlertType());
        response.setMessage(alert.getMessage());
        response.setSeverity(alert.getSeverity());
        response.setStatus(alert.getStatus());

        response.setCreatedAt(alert.getCreatedAt());
        response.setAcknowledgedAt(alert.getAcknowledgedAt());
        response.setEscalatedAt(alert.getEscalatedAt());

        response.setAcknowledgementRemarks(
                alert.getAcknowledgementRemarks());

        response.setEscalationReason(
                alert.getEscalationReason());

        response.setEscalationLevel(
                alert.getEscalationLevel());

        return response;
    }
}