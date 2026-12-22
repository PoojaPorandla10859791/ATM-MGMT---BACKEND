package com.example.atm.replenishment.outbox;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository
        extends JpaRepository<OutboxEvent, String> {

    // Retrieve pending events in creation order
    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(
            OutboxStatus status);

    // Find events associated with a replenishment request
    List<OutboxEvent> findByAggregateTypeAndAggregateId(
            String aggregateType,
            String aggregateId);
}