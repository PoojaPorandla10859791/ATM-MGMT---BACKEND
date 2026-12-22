package com.example.atm.auth.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.auth.dto.AuditEventResponse;
import com.example.atm.auth.entity.AuditEvent;
import com.example.atm.auth.repository.AuditEventRepository;

@Service
public class AuditEventService {

    private final AuditEventRepository auditEventRepository;

    public AuditEventService(
            AuditEventRepository auditEventRepository) {

        this.auditEventRepository = auditEventRepository;
    }

    // API 47: Get all audit events
    @Transactional(readOnly = true)
    public List<AuditEventResponse> getAllAuditEvents() {

        return auditEventRepository
                .findAllByOrderByEventTimeDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // API 48: Get audit event by ID
    @Transactional(readOnly = true)
    public AuditEventResponse getAuditEventById(Long id) {

        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid audit event ID is required");
        }

        AuditEvent event = auditEventRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Audit event not found"));

        return convertToResponse(event);
    }

    // API 49: Get audit history by entity ID
    @Transactional(readOnly = true)
    public List<AuditEventResponse> getAuditEventsByEntityId(
            String entityId) {

        if (entityId == null || entityId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Entity ID is required");
        }

        return auditEventRepository
                .findByEntityIdOrderByEventTimeDesc(
                        entityId.trim())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Convert entity to response DTO
    private AuditEventResponse convertToResponse(
            AuditEvent event) {

        AuditEventResponse response = new AuditEventResponse();

        response.setAuditId(event.getAuditId());
        response.setUsername(event.getUsername());
        response.setAction(event.getAction());
        response.setEntityType(event.getEntityType());
        response.setEntityId(event.getEntityId());
        response.setDescription(event.getDescription());
        response.setEventTime(event.getEventTime());
        response.setOutcome(event.getOutcome());

        return response;
    }
}