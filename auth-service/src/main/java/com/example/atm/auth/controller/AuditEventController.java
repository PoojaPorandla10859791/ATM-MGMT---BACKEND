package com.example.atm.auth.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.atm.auth.dto.AuditEventResponse;
import com.example.atm.auth.service.AuditEventService;

@RestController
@RequestMapping("/api/audit-events")
public class AuditEventController {

    private final AuditEventService auditEventService;

    public AuditEventController(
            AuditEventService auditEventService) {

        this.auditEventService = auditEventService;
    }

    // API 47 and API 49:
    // Get all audit events or filter by entity ID
    @GetMapping
    public List<AuditEventResponse> getAuditEvents(
            @RequestParam(required = false) String entityId) {

        if (entityId == null || entityId.isBlank()) {
            return auditEventService.getAllAuditEvents();
        }

        return auditEventService.getAuditEventsByEntityId(
                entityId.trim());
    }

    // API 48: Get audit event by ID
    @GetMapping("/{id}")
    public AuditEventResponse getAuditEventById(
            @PathVariable Long id) {

        return auditEventService.getAuditEventById(id);
    }
}