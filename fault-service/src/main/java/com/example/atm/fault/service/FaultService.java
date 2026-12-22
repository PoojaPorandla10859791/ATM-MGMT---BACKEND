package com.example.atm.fault.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.fault.dto.AssignTechnicianRequest;
import com.example.atm.fault.dto.CreateFaultTicketRequest;
import com.example.atm.fault.dto.FaultTicketResponse;
import com.example.atm.fault.dto.ResolveFaultRequest;
import com.example.atm.fault.dto.UpdateFaultStatusRequest;
import com.example.atm.fault.entity.FaultTicket;
import com.example.atm.fault.enums.FaultStatus;
import com.example.atm.fault.repository.FaultTicketRepository;

@Service
public class FaultService {

    private final FaultTicketRepository repository;

    public FaultService(FaultTicketRepository repository) {
        this.repository = repository;
    }

    // API 1: Create fault ticket
    @Transactional
    public FaultTicketResponse createTicket(
            CreateFaultTicketRequest request) {

        FaultTicket ticket = new FaultTicket();

        ticket.setAtmId(request.getAtmId());
        ticket.setFaultType(request.getFaultType());
        ticket.setDescription(request.getDescription());
        ticket.setStatus(FaultStatus.OPEN);

        LocalDateTime now = LocalDateTime.now();

        ticket.setCreatedAt(now);
        ticket.setUpdatedAt(now);

        return toResponse(repository.save(ticket));
    }

    // API 2: Get all fault tickets
    @Transactional(readOnly = true)
    public List<FaultTicketResponse> getAllTickets() {

        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // API 3: Get fault ticket by ID
    @Transactional(readOnly = true)
    public FaultTicketResponse getTicketById(Long id) {

        return toResponse(findTicket(id));
    }

    // API 4: Assign technician
    @Transactional
    public FaultTicketResponse assignTechnician(
            Long id,
            AssignTechnicianRequest request) {

        FaultTicket ticket = findTicket(id);

        if (ticket.getStatus() != FaultStatus.OPEN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only OPEN tickets can be assigned");
        }

        ticket.setAssignedTechnician(
                request.getTechnicianName());

        ticket.setStatus(FaultStatus.ASSIGNED);
        ticket.setUpdatedAt(LocalDateTime.now());

        return toResponse(repository.save(ticket));
    }

    // API 5: Update fault status
    @Transactional
    public FaultTicketResponse updateStatus(
            Long id,
            UpdateFaultStatusRequest request) {

        FaultTicket ticket = findTicket(id);

        FaultStatus current = ticket.getStatus();
        FaultStatus requested = request.getStatus();

        boolean validTransition =
                (current == FaultStatus.ASSIGNED
                        && requested == FaultStatus.IN_PROGRESS)
                ||
                (current == FaultStatus.RESOLVED
                        && requested == FaultStatus.CLOSED);

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid fault status transition");
        }

        ticket.setStatus(requested);
        ticket.setUpdatedAt(LocalDateTime.now());

        return toResponse(repository.save(ticket));
    }

    // API 6: Resolve fault ticket
    @Transactional
    public FaultTicketResponse resolveTicket(
            Long id,
            ResolveFaultRequest request) {

        FaultTicket ticket = findTicket(id);

        if (ticket.getStatus() != FaultStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only IN_PROGRESS tickets can be resolved");
        }

        if (request == null
                || request.getResolutionNotes() == null
                || request.getResolutionNotes().isBlank()
                || request.getEvidenceReference() == null
                || request.getEvidenceReference().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Resolution notes and evidence reference are required");
        }

        LocalDateTime now = LocalDateTime.now();

        ticket.setResolutionNotes(
                request.getResolutionNotes().trim());

        ticket.setEvidenceReference(
                request.getEvidenceReference().trim());

        ticket.setStatus(FaultStatus.RESOLVED);
        ticket.setResolvedAt(now);
        ticket.setUpdatedAt(now);

        return toResponse(repository.save(ticket));
    }

    // Find ticket
    private FaultTicket findTicket(Long id) {

        return repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Fault ticket not found"));
    }

    // Convert entity to response DTO
    private FaultTicketResponse toResponse(FaultTicket ticket) {

        FaultTicketResponse response = new FaultTicketResponse();

        response.setTicketId(ticket.getTicketId());
        response.setAtmId(ticket.getAtmId());
        response.setFaultType(ticket.getFaultType());
        response.setDescription(ticket.getDescription());
        response.setStatus(ticket.getStatus());
        response.setAssignedTechnician(
                ticket.getAssignedTechnician());

        response.setCreatedAt(ticket.getCreatedAt());
        response.setUpdatedAt(ticket.getUpdatedAt());
        response.setResolvedAt(ticket.getResolvedAt());

        response.setResolutionNotes(
                ticket.getResolutionNotes());

        response.setEvidenceReference(
                ticket.getEvidenceReference());

        return response;
    }
}