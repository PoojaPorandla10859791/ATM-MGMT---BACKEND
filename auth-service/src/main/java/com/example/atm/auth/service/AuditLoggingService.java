package com.example.atm.auth.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.example.atm.auth.entity.AuditEvent;
import com.example.atm.auth.repository.AuditEventRepository;

@Service
public class AuditLoggingService {

    private final AuditEventRepository auditEventRepository;

    public AuditLoggingService(
            AuditEventRepository auditEventRepository) {

        this.auditEventRepository = auditEventRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logEvent(
            String username,
            String action,
            String entityType,
            String entityId,
            String description,
            String outcome) {

        AuditEvent event = new AuditEvent();

        event.setUsername(username);
        event.setAction(action);
        event.setEntityType(entityType);
        event.setEntityId(entityId);
        event.setDescription(description);
        event.setEventTime(LocalDateTime.now());
        event.setOutcome(outcome);

        auditEventRepository.save(event);
    }
}
