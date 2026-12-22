package com.example.atm.replenishment.outbox;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.ObjectMapper;

import com.example.atm.replenishment.dto.CassetteAllocationRequest;
import com.example.atm.replenishment.dto.VerifyReplenishmentRequest;
import com.example.atm.replenishment.entity.ReplenishmentRequest;
import com.example.atm.replenishment.enums.ReplenishmentStatus;

@Service
public class ReplenishmentOutboxService {

    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public ReplenishmentOutboxService(
            OutboxEventRepository outboxRepository,
            ObjectMapper objectMapper) {

        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    // Create an event for verified cash-loading processing
    @Transactional
    public OutboxEvent createVerifiedEvent(
            ReplenishmentRequest replenishment,
            VerifyReplenishmentRequest request) {

        // Validate replenishment
        if (replenishment == null ||
                replenishment.getRequestId() == null ||
                replenishment.getRequestedAmount() == null ||
                replenishment.getRequestedAmount()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid replenishment details");
        }

        // Only loaded replenishments can proceed
        if (replenishment.getStatus() !=
                ReplenishmentStatus.LOADED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Replenishment must be LOADED");
        }

        // Validate verification evidence
        if (request == null ||
                isBlank(request.getHandoffReference()) ||
                isBlank(request.getVerificationReference()) ||
                request.getAllocations() == null ||
                request.getAllocations().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verification evidence and allocations are required");
        }

        // Check recorded handoff evidence
        if (replenishment.getArrivedAt() == null ||
                replenishment.getLoadedAt() == null ||
                isBlank(replenishment.getHandoffReference()) ||
                !replenishment.getHandoffReference().equals(
                        request.getHandoffReference().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Recorded arrival and loading evidence is invalid");
        }

        // Validate allocation structure
        Set<Long> cassetteIds = new HashSet<>();

        for (CassetteAllocationRequest allocation :
                request.getAllocations()) {

            if (allocation == null ||
                    allocation.getCassetteId() == null ||
                    allocation.getNoteCount() == null ||
                    allocation.getNoteCount() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid cassette allocation");
            }

            if (!cassetteIds.add(allocation.getCassetteId())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate cassette allocation");
            }
        }

        // Check existing outbox events for this request
        boolean eventExists = outboxRepository
                .findByAggregateTypeAndAggregateId(
                        "REPLENISHMENT",
                        replenishment.getRequestId().toString())
                .stream()
                .anyMatch(event ->
                        "REPLENISHMENT_VERIFIED".equals(
                                event.getEventType()));

        if (eventExists) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Verification event already exists");
        }

        // Create outbox record first
        OutboxEvent outbox = new OutboxEvent(
                "REPLENISHMENT",
                replenishment.getRequestId().toString(),
                "REPLENISHMENT_VERIFIED",
                "{}"
        );

        // Create event payload
        ReplenishmentVerifiedEvent event =
                new ReplenishmentVerifiedEvent();

        // Use the SAME event ID
        event.setEventId(outbox.getEventId());

        event.setRequestId(replenishment.getRequestId());
        event.setAtmId(replenishment.getAtmId());
        event.setAmount(replenishment.getRequestedAmount());
        event.setCurrency(replenishment.getCurrency());

        event.setHandoffReference(
                request.getHandoffReference().trim());

        event.setVerificationReference(
                request.getVerificationReference().trim());

        event.setAllocations(request.getAllocations());
        event.setEventTime(LocalDateTime.now());

        // Convert event to JSON
        String payload = objectMapper.writeValueAsString(event);

        // Store serialized event
        outbox.setPayload(payload);

        return outboxRepository.save(outbox);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}