package com.example.atm.fault.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.atm.fault.dto.AssignTechnicianRequest;
import com.example.atm.fault.dto.CreateFaultTicketRequest;
import com.example.atm.fault.dto.FaultTicketResponse;
import com.example.atm.fault.dto.ResolveFaultRequest;
import com.example.atm.fault.dto.UpdateFaultStatusRequest;
import com.example.atm.fault.service.FaultService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/fault-tickets")
public class FaultController {

    private final FaultService faultService;

    public FaultController(FaultService faultService) {
        this.faultService = faultService;
    }

    // API 1: Create fault ticket
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FaultTicketResponse createTicket(
            @Valid @RequestBody CreateFaultTicketRequest request) {

        return faultService.createTicket(request);
    }

    // API 2: Get all fault tickets
    @GetMapping
    public List<FaultTicketResponse> getAllTickets() {

        return faultService.getAllTickets();
    }

    // API 3: Get fault ticket by ID
    @GetMapping("/{id}")
    public FaultTicketResponse getTicketById(
            @PathVariable Long id) {

        return faultService.getTicketById(id);
    }

    // API 4: Assign technician
    @PatchMapping("/{id}/assign")
    public FaultTicketResponse assignTechnician(
            @PathVariable Long id,
            @Valid @RequestBody AssignTechnicianRequest request) {

        return faultService.assignTechnician(id, request);
    }

    // API 5: Update fault status
    @PatchMapping("/{id}/status")
    public FaultTicketResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFaultStatusRequest request) {

        return faultService.updateStatus(id, request);
    }

    // API 6: Resolve fault ticket
    @PostMapping("/{id}/resolve")
    public FaultTicketResponse resolveTicket(
            @PathVariable Long id,
            @Valid @RequestBody ResolveFaultRequest request) {

        return faultService.resolveTicket(id, request);
    }
}