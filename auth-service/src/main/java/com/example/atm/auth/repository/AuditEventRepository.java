package com.example.atm.auth.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.atm.auth.entity.AuditEvent;

public interface AuditEventRepository
        extends JpaRepository<AuditEvent, Long> {

    // Retrieve all audit events, newest first
    List<AuditEvent> findAllByOrderByEventTimeDesc();

    // Retrieve audit history for a user
    List<AuditEvent> findByUsernameOrderByEventTimeDesc(
            String username);

    // Retrieve audit history for a specific entity
    List<AuditEvent> findByEntityIdOrderByEventTimeDesc(
            String entityId);
}
