package com.example.atm.replenishment.workflow;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.replenishment.entity.ReplenishmentRequest;
import com.example.atm.replenishment.enums.ReplenishmentStatus;
import com.example.atm.replenishment.repository.ReplenishmentRepository;

@Service
public class ReplenishmentWorkflowService {

    private final ReplenishmentRepository repository;

    public ReplenishmentWorkflowService(
            ReplenishmentRepository repository) {

        this.repository = repository;
    }

    // Record confirmed cash delivery arrival
    @Transactional
    public ReplenishmentRequest recordArrival(
            Long requestId,
            String handoffReference) {

        validateReference(handoffReference);

        ReplenishmentRequest entity =
                findRequestForUpdate(requestId);

        if (entity.getStatus() !=
                ReplenishmentStatus.DISPATCHED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only DISPATCHED requests can be marked ARRIVED");
        }

        LocalDateTime now = LocalDateTime.now();

        entity.setStatus(ReplenishmentStatus.ARRIVED);
        entity.setArrivedAt(now);
        entity.setHandoffReference(handoffReference.trim());

        return repository.save(entity);
    }

    // Record confirmed cash loading
    @Transactional
    public ReplenishmentRequest recordLoading(
            Long requestId,
            String handoffReference) {

        validateReference(handoffReference);

        ReplenishmentRequest entity =
                findRequestForUpdate(requestId);

        if (entity.getStatus() !=
                ReplenishmentStatus.ARRIVED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only ARRIVED requests can be marked LOADED");
        }

        if (entity.getArrivedAt() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Arrival must be recorded before loading");
        }

        if (entity.getHandoffReference() == null ||
                !entity.getHandoffReference().equals(
                        handoffReference.trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Handoff reference does not match");
        }

        entity.setStatus(ReplenishmentStatus.LOADED);
        entity.setLoadedAt(LocalDateTime.now());

        return repository.save(entity);
    }

    // Find and lock replenishment request
    private ReplenishmentRequest findRequestForUpdate(
            Long requestId) {

        if (requestId == null || requestId <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid request ID is required");
        }

        return repository.findByIdForUpdate(requestId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Replenishment request not found"));
    }

    // Validate handoff reference
    private void validateReference(String reference) {

        if (reference == null || reference.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Handoff reference is required");
        }

        if (reference.trim().length() > 255) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Handoff reference cannot exceed 255 characters");
        }
    }
}