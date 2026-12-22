package com.example.atm.replenishment.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.replenishment.dto.CreateReplenishmentRequest;
import com.example.atm.replenishment.dto.ReplenishmentResponse;
import com.example.atm.replenishment.dto.ScheduleReplenishmentRequest;
import com.example.atm.replenishment.dto.VerifyReplenishmentRequest;
import com.example.atm.replenishment.entity.ReplenishmentRequest;
import com.example.atm.replenishment.enums.ReplenishmentStatus;
import com.example.atm.replenishment.outbox.ReplenishmentOutboxService;
import com.example.atm.replenishment.repository.ReplenishmentRepository;

@Service
public class ReplenishmentService {

    private final ReplenishmentRepository repository;
    private final ReplenishmentOutboxService outboxService;

    public ReplenishmentService(
            ReplenishmentRepository repository,
            ReplenishmentOutboxService outboxService) {

        this.repository = repository;
        this.outboxService = outboxService;
    }

    // API 1: Create replenishment request
    @Transactional
    public ReplenishmentResponse createRequest(
            CreateReplenishmentRequest request,
            String username,
            String role) {

        requireRole(username, role, "ADMIN", "OPERATOR");

        if (request == null
                || isBlank(request.getAtmId())
                || isBlank(request.getCurrency())
                || request.getRequestedAmount() == null
                || request.getRequestedAmount()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid replenishment request");
        }

        ReplenishmentRequest entity = new ReplenishmentRequest();

        entity.setAtmId(request.getAtmId().trim());
        entity.setRequestedAmount(request.getRequestedAmount());
        entity.setCurrency(
                request.getCurrency().trim().toUpperCase());

        entity.setStatus(ReplenishmentStatus.REQUESTED);
        entity.setRequestedBy(username);
        entity.setRequestedAt(LocalDateTime.now());

        return toResponse(repository.save(entity));
    }

    // API 2: Get all replenishment requests
    @Transactional(readOnly = true)
    public List<ReplenishmentResponse> getAllRequests() {

        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // API 3: Get replenishment request by ID
    @Transactional(readOnly = true)
    public ReplenishmentResponse getRequestById(Long id) {

        return toResponse(findRequest(id));
    }

    // API 4: Approve replenishment request
    @Transactional
    public ReplenishmentResponse approveRequest(
            Long id,
            String username,
            String role) {

        requireRole(username, role, "ADMIN", "APPROVER");

        ReplenishmentRequest entity = findRequestForUpdate(id);

        validateStatus(entity, ReplenishmentStatus.REQUESTED);

        if (isBlank(entity.getRequestedBy())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Request creator is missing");
        }

        // Maker-checker validation
        if (entity.getRequestedBy().equals(username)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot approve your own request");
        }

        entity.setApprovedBy(username);
        entity.setApprovedAt(LocalDateTime.now());
        entity.setStatus(ReplenishmentStatus.APPROVED);

        return toResponse(repository.save(entity));
    }

    // API 5: Schedule replenishment
    @Transactional
    public ReplenishmentResponse scheduleRequest(
            Long id,
            ScheduleReplenishmentRequest request,
            String username,
            String role) {

        requireRole(username, role, "ADMIN", "OPERATOR");

        ReplenishmentRequest entity = findRequestForUpdate(id);

        validateStatus(entity, ReplenishmentStatus.APPROVED);

        if (request == null
                || request.getScheduledAt() == null
                || !request.getScheduledAt()
                        .isAfter(LocalDateTime.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Scheduled time must be in the future");
        }

        entity.setScheduledAt(LocalDateTime.now());
        entity.setScheduledFor(request.getScheduledAt());
        entity.setStatus(ReplenishmentStatus.SCHEDULED);

        return toResponse(repository.save(entity));
    }

    // API 6: Dispatch replenishment
    @Transactional
    public ReplenishmentResponse dispatchRequest(
            Long id,
            String username,
            String role) {

        requireRole(username, role, "ADMIN", "OPERATOR");

        ReplenishmentRequest entity = findRequestForUpdate(id);

        validateStatus(entity, ReplenishmentStatus.SCHEDULED);

        entity.setStatus(ReplenishmentStatus.DISPATCHED);
        entity.setDispatchedAt(LocalDateTime.now());

        return toResponse(repository.save(entity));
    }

    // API 7: Verify cash loading
    @Transactional
    public ReplenishmentResponse verifyRequest(
            Long id,
            VerifyReplenishmentRequest request,
            String username,
            String role) {

        requireRole(username, role, "ADMIN", "OPERATOR");

        ReplenishmentRequest entity = findRequestForUpdate(id);

        validateStatus(entity, ReplenishmentStatus.LOADED);

        if (request == null
                || isBlank(request.getHandoffReference())
                || isBlank(request.getVerificationReference())
                || request.getAllocations() == null
                || request.getAllocations().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verification evidence and cassette allocations are required");
        }

        if (entity.getArrivedAt() == null
                || entity.getLoadedAt() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Arrival and loading must be recorded");
        }

        if (isBlank(entity.getHandoffReference())
                || !entity.getHandoffReference().equals(
                        request.getHandoffReference().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Handoff reference does not match");
        }

        entity.setVerifiedBy(username);
        entity.setVerificationReference(
                request.getVerificationReference().trim());

        // Preserve transactional outbox processing
        outboxService.createVerifiedEvent(entity, request);

        // Await Cash Balance confirmation
        entity.setStatus(
                ReplenishmentStatus.VERIFICATION_PENDING);

        return toResponse(repository.save(entity));
    }

    // API 8: Cancel replenishment request
    @Transactional
    public ReplenishmentResponse cancelRequest(
            Long id,
            String username,
            String role) {

        requireRole(username, role, "ADMIN", "OPERATOR");

        ReplenishmentRequest entity = findRequestForUpdate(id);

        if (entity.getStatus() != ReplenishmentStatus.REQUESTED
                && entity.getStatus() != ReplenishmentStatus.APPROVED
                && entity.getStatus() != ReplenishmentStatus.SCHEDULED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Request cannot be cancelled in current status");
        }

        entity.setStatus(ReplenishmentStatus.CANCELLED);
        entity.setCancelledAt(LocalDateTime.now());

        return toResponse(repository.save(entity));
    }

    // Validate authenticated username and role
    private void requireRole(
            String username,
            String role,
            String... allowedRoles) {

        if (isBlank(username)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        for (String allowedRole : allowedRoles) {
            if (allowedRole.equals(role)) {
                return;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not authorized for this operation");
    }

    // Find request
    private ReplenishmentRequest findRequest(Long id) {

        validateRequestId(id);

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Replenishment request not found"));
    }

    // Find and lock request
    private ReplenishmentRequest findRequestForUpdate(Long id) {

        validateRequestId(id);

        return repository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Replenishment request not found"));
    }

    // Validate request ID
    private void validateRequestId(Long id) {

        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid replenishment request ID is required");
        }
    }

    // Validate lifecycle status
    private void validateStatus(
            ReplenishmentRequest entity,
            ReplenishmentStatus expectedStatus) {

        if (entity.getStatus() != expectedStatus) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid replenishment status transition. Expected: "
                            + expectedStatus
                            + ", Actual: "
                            + entity.getStatus());
        }
    }

    // Convert entity to response DTO
    private ReplenishmentResponse toResponse(
            ReplenishmentRequest entity) {

        ReplenishmentResponse response = new ReplenishmentResponse();

        response.setRequestId(entity.getRequestId());
        response.setAtmId(entity.getAtmId());
        response.setRequestedAmount(entity.getRequestedAmount());
        response.setCurrency(entity.getCurrency());
        response.setStatus(entity.getStatus());

        response.setRequestedBy(entity.getRequestedBy());
        response.setRequestedAt(entity.getRequestedAt());

        response.setApprovedBy(entity.getApprovedBy());
        response.setApprovedAt(entity.getApprovedAt());

        response.setScheduledAt(entity.getScheduledAt());
        response.setScheduledFor(entity.getScheduledFor());

        response.setDispatchedAt(entity.getDispatchedAt());
        response.setArrivedAt(entity.getArrivedAt());

        response.setLoadedAt(entity.getLoadedAt());
        response.setHandoffReference(entity.getHandoffReference());

        response.setVerifiedBy(entity.getVerifiedBy());
        response.setVerifiedAt(entity.getVerifiedAt());
        response.setVerificationReference(
                entity.getVerificationReference());

        response.setCancelledAt(entity.getCancelledAt());

        return response;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}