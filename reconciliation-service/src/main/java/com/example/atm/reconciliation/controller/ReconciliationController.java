package com.example.atm.reconciliation.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.example.atm.reconciliation.dto.*;
import com.example.atm.reconciliation.service.ReconciliationService;

@RestController
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    // Constructor Injection
    public ReconciliationController(
            ReconciliationService reconciliationService) {

        this.reconciliationService = reconciliationService;
    }

    // API 1: Start reconciliation
    @PostMapping("/api/reconciliation-runs")
    @ResponseStatus(HttpStatus.CREATED)
    public ReconciliationRunResponse startReconciliation(
            @Valid @RequestBody StartReconciliationRequest request) {

        return reconciliationService.startReconciliation(request);
    }

    // API 2: List reconciliation runs
    @GetMapping("/api/reconciliation-runs")
    public List<ReconciliationRunResponse> getAllRuns() {

        return reconciliationService.getAllRuns();
    }

    // API 3: List reconciliation exceptions
    @GetMapping("/api/reconciliation/exceptions")
    public List<ReconciliationExceptionResponse> getAllExceptions() {

        return reconciliationService.getAllExceptions();
    }

    // API 4: Get exception details
    @GetMapping("/api/reconciliation/exceptions/{id}")
    public ReconciliationExceptionResponse getExceptionById(
            @PathVariable Long id) {

        return reconciliationService.getExceptionById(id);
    }

    // API 5: Update investigation status
    @PatchMapping("/api/reconciliation/exceptions/{id}/status")
    public ReconciliationExceptionResponse updateExceptionStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateExceptionStatusRequest request) {

        return reconciliationService.updateExceptionStatus(id, request);
    }

    // API 6: Resolve exception
    @PostMapping("/api/reconciliation/exceptions/{id}/resolve")
    public ReconciliationExceptionResponse resolveException(
            @PathVariable Long id,
            @Valid @RequestBody ResolveExceptionRequest request) {

        return reconciliationService.resolveException(id, request);
    }
}