package com.example.atm.replenishment.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.replenishment.dto.CreateReplenishmentRequest;
import com.example.atm.replenishment.dto.ReplenishmentResponse;
import com.example.atm.replenishment.dto.ScheduleReplenishmentRequest;
import com.example.atm.replenishment.entity.ReplenishmentRequest;
import com.example.atm.replenishment.enums.ReplenishmentStatus;
import com.example.atm.replenishment.repository.ReplenishmentRepository;

@Service
public class ReplenishmentService {

    private final ReplenishmentRepository repository;

    public ReplenishmentService(ReplenishmentRepository repository) {
        this.repository = repository;
    }

    // 1. Create replenishment request
    @Transactional
    public ReplenishmentResponse createRequest(
            CreateReplenishmentRequest request) {

        ReplenishmentRequest entity = new ReplenishmentRequest();

        entity.setAtmId(request.getAtmId());
        entity.setRequestedAmount(request.getRequestedAmount());
        entity.setCurrency(request.getCurrency());
        entity.setStatus(ReplenishmentStatus.REQUESTED);
        entity.setRequestedAt(LocalDateTime.now());

        return toResponse(repository.save(entity));
    }

    // 2. List all replenishment requests
    public List<ReplenishmentResponse> getAllRequests() {

        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 3. Get request details by ID
    public ReplenishmentResponse getRequestById(Long id) {

        return toResponse(findRequest(id));
    }

    // 4. Approve request
    @Transactional
    public ReplenishmentResponse approveRequest(Long id) {

        ReplenishmentRequest entity = findRequest(id);

        validateStatus(entity, ReplenishmentStatus.REQUESTED);

        entity.setStatus(ReplenishmentStatus.APPROVED);

        return toResponse(repository.save(entity));
    }

    // 5. Schedule replenishment
    @Transactional
    public ReplenishmentResponse scheduleRequest(
            Long id, ScheduleReplenishmentRequest request) {

        ReplenishmentRequest entity = findRequest(id);

        validateStatus(entity, ReplenishmentStatus.APPROVED);

        if (request.getScheduledAt() == null ||
                !request.getScheduledAt().isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Scheduled time must be in the future");
        }

        entity.setScheduledAt(request.getScheduledAt());
        entity.setStatus(ReplenishmentStatus.SCHEDULED);

        return toResponse(repository.save(entity));
    }

    // 6. Simulate dispatch
    @Transactional
    public ReplenishmentResponse dispatchRequest(Long id) {

        ReplenishmentRequest entity = findRequest(id);

        validateStatus(entity, ReplenishmentStatus.SCHEDULED);

        entity.setStatus(ReplenishmentStatus.DISPATCHED);
        entity.setDispatchedAt(LocalDateTime.now());

        return toResponse(repository.save(entity));
    }

    // 7. Verify simulated cash load
    @Transactional
    public ReplenishmentResponse verifyRequest(Long id) {

        ReplenishmentRequest entity = findRequest(id);

        validateStatus(entity, ReplenishmentStatus.DISPATCHED);

        entity.setStatus(ReplenishmentStatus.VERIFIED);
        entity.setVerifiedAt(LocalDateTime.now());

        return toResponse(repository.save(entity));
    }

    // 8. Cancel request
    @Transactional
    public ReplenishmentResponse cancelRequest(Long id) {

        ReplenishmentRequest entity = findRequest(id);

        if (entity.getStatus() != ReplenishmentStatus.REQUESTED &&
                entity.getStatus() != ReplenishmentStatus.APPROVED &&
                entity.getStatus() != ReplenishmentStatus.SCHEDULED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request cannot be cancelled in current status");
        }

        entity.setStatus(ReplenishmentStatus.CANCELLED);
        entity.setCancelledAt(LocalDateTime.now());

        return toResponse(repository.save(entity));
    }

    // Helper: Find request
    private ReplenishmentRequest findRequest(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Replenishment request not found"));
    }

    // Helper: Validate current status
    private void validateStatus(
            ReplenishmentRequest entity,
            ReplenishmentStatus expectedStatus) {

        if (entity.getStatus() != expectedStatus) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid replenishment status transition");
        }
    }

    // Helper: Convert Entity to Response DTO
    private ReplenishmentResponse toResponse(
            ReplenishmentRequest entity) {

        ReplenishmentResponse response = new ReplenishmentResponse();

        response.setRequestId(entity.getRequestId());
        response.setAtmId(entity.getAtmId());
        response.setRequestedAmount(entity.getRequestedAmount());
        response.setCurrency(entity.getCurrency());
        response.setStatus(entity.getStatus());

        response.setRequestedAt(entity.getRequestedAt());
        response.setScheduledAt(entity.getScheduledAt());
        response.setDispatchedAt(entity.getDispatchedAt());
        response.setVerifiedAt(entity.getVerifiedAt());
        response.setCancelledAt(entity.getCancelledAt());

        return response;
    }
}