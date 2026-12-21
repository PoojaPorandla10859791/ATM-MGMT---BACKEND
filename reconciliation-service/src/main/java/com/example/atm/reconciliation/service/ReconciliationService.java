package com.example.atm.reconciliation.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.reconciliation.dto.StartReconciliationRequest;
import com.example.atm.reconciliation.dto.UpdateExceptionStatusRequest;
import com.example.atm.reconciliation.dto.ResolveExceptionRequest;
import com.example.atm.reconciliation.dto.ReconciliationRunResponse;
import com.example.atm.reconciliation.dto.ReconciliationExceptionResponse;

import com.example.atm.reconciliation.entity.ReconciliationRun;
import com.example.atm.reconciliation.entity.ReconciliationException;

import com.example.atm.reconciliation.enums.ReconciliationRunStatus;
import com.example.atm.reconciliation.enums.ReconciliationExceptionStatus;

import com.example.atm.reconciliation.repository.ReconciliationRunRepository;
import com.example.atm.reconciliation.repository.ReconciliationExceptionRepository;

@Service
public class ReconciliationService {

    private final ReconciliationRunRepository runRepository;
    private final ReconciliationExceptionRepository exceptionRepository;

    // Constructor Injection
    public ReconciliationService(
            ReconciliationRunRepository runRepository,
            ReconciliationExceptionRepository exceptionRepository) {

        this.runRepository = runRepository;
        this.exceptionRepository = exceptionRepository;
    }

    // 1. Start simulated reconciliation
    @Transactional
    public ReconciliationRunResponse startReconciliation(
            StartReconciliationRequest request) {

        ReconciliationRun run = new ReconciliationRun();

        run.setStartedAt(LocalDateTime.now());
        run.setStatus(ReconciliationRunStatus.STARTED);
        run.setTotalTransactions(request.getTotalTransactions());
        run.setExceptionCount(0);

        return toRunResponse(runRepository.save(run));
    }

    // 2. List all reconciliation runs
    public List<ReconciliationRunResponse> getAllRuns() {

        return runRepository.findAll()
                .stream()
                .map(this::toRunResponse)
                .toList();
    }

    // 3. List all reconciliation exceptions
    public List<ReconciliationExceptionResponse> getAllExceptions() {

        return exceptionRepository.findAll()
                .stream()
                .map(this::toExceptionResponse)
                .toList();
    }

    // 4. Get reconciliation exception by ID
    public ReconciliationExceptionResponse getExceptionById(Long id) {

        return toExceptionResponse(findException(id));
    }

    // 5. Update investigation status
    @Transactional
    public ReconciliationExceptionResponse updateExceptionStatus(
            Long id, UpdateExceptionStatusRequest request) {

        ReconciliationException exception = findException(id);

        if (exception.getStatus() != ReconciliationExceptionStatus.OPEN ||
                request.getStatus() !=
                        ReconciliationExceptionStatus.UNDER_INVESTIGATION) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid reconciliation exception status transition");
        }

        exception.setStatus(
                ReconciliationExceptionStatus.UNDER_INVESTIGATION);

        return toExceptionResponse(
                exceptionRepository.save(exception));
    }

    // 6. Resolve reconciliation exception
    @Transactional
    public ReconciliationExceptionResponse resolveException(
            Long id, ResolveExceptionRequest request) {

        ReconciliationException exception = findException(id);

        if (exception.getStatus() !=
                ReconciliationExceptionStatus.UNDER_INVESTIGATION) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only UNDER_INVESTIGATION exceptions can be resolved");
        }

        exception.setStatus(ReconciliationExceptionStatus.RESOLVED);

        exception.setResolutionNotes(request.getResolutionNotes());

        exception.setResolvedAt(LocalDateTime.now());

        return toExceptionResponse(
                exceptionRepository.save(exception));
    }

    // Helper Method: Find exception by ID
    private ReconciliationException findException(Long id) {

        return exceptionRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Reconciliation exception not found"));
    }

    // Helper Method: Convert Run Entity to Response DTO
    private ReconciliationRunResponse toRunResponse(
            ReconciliationRun run) {

        ReconciliationRunResponse response =
                new ReconciliationRunResponse();

        response.setRunId(run.getRunId());
        response.setStartedAt(run.getStartedAt());
        response.setCompletedAt(run.getCompletedAt());
        response.setStatus(run.getStatus());
        response.setTotalTransactions(run.getTotalTransactions());
        response.setExceptionCount(run.getExceptionCount());

        return response;
    }

    // Helper Method: Convert Exception Entity to Response DTO
    private ReconciliationExceptionResponse toExceptionResponse(
            ReconciliationException exception) {

        ReconciliationExceptionResponse response =
                new ReconciliationExceptionResponse();

        response.setExceptionId(exception.getExceptionId());
        response.setRunId(exception.getRunId());
        response.setTransactionId(exception.getTransactionId());
        response.setAtmId(exception.getAtmId());
        response.setExpectedAmount(exception.getExpectedAmount());
        response.setActualAmount(exception.getActualAmount());
        response.setDifferenceAmount(exception.getDifferenceAmount());
        response.setStatus(exception.getStatus());
        response.setResolutionNotes(exception.getResolutionNotes());
        response.setCreatedAt(exception.getCreatedAt());
        response.setResolvedAt(exception.getResolvedAt());

        return response;
    }
}