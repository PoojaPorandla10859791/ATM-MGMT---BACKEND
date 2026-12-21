package com.example.atm.replenishment.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.example.atm.replenishment.dto.CreateReplenishmentRequest;
import com.example.atm.replenishment.dto.ScheduleReplenishmentRequest;
import com.example.atm.replenishment.dto.ReplenishmentResponse;
import com.example.atm.replenishment.service.ReplenishmentService;

@RestController
@RequestMapping("/api/replenishment-requests")
public class ReplenishmentController {

    private final ReplenishmentService replenishmentService;

    // Constructor Injection
    public ReplenishmentController(
            ReplenishmentService replenishmentService) {

        this.replenishmentService = replenishmentService;
    }

    // API 1: Create replenishment request
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReplenishmentResponse createRequest(
            @Valid @RequestBody CreateReplenishmentRequest request) {

        return replenishmentService.createRequest(request);
    }

    // API 2: Get all replenishment requests
    @GetMapping
    public List<ReplenishmentResponse> getAllRequests() {

        return replenishmentService.getAllRequests();
    }

    // API 3: Get replenishment request by ID
    @GetMapping("/{id}")
    public ReplenishmentResponse getRequestById(
            @PathVariable Long id) {

        return replenishmentService.getRequestById(id);
    }

    // API 4: Approve replenishment request
    @PostMapping("/{id}/approve")
    public ReplenishmentResponse approveRequest(
            @PathVariable Long id) {

        return replenishmentService.approveRequest(id);
    }

    // API 5: Schedule replenishment
    @PostMapping("/{id}/schedule")
    public ReplenishmentResponse scheduleRequest(
            @PathVariable Long id,
            @Valid @RequestBody ScheduleReplenishmentRequest request) {

        return replenishmentService.scheduleRequest(id, request);
    }

    // API 6: Simulate dispatch
    @PostMapping("/{id}/dispatch")
    public ReplenishmentResponse dispatchRequest(
            @PathVariable Long id) {

        return replenishmentService.dispatchRequest(id);
    }

    // API 7: Verify simulated cash load
    @PostMapping("/{id}/verify")
    public ReplenishmentResponse verifyRequest(
            @PathVariable Long id) {

        return replenishmentService.verifyRequest(id);
    }

    // API 8: Cancel replenishment request
    @PostMapping("/{id}/cancel")
    public ReplenishmentResponse cancelRequest(
            @PathVariable Long id) {

        return replenishmentService.cancelRequest(id);
    }
}