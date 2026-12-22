package com.example.atm.registry.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.registry.dto.CreateAtmRequest;
import com.example.atm.registry.dto.UpdateAtmRequest;
import com.example.atm.registry.dto.UpdateAtmStatusRequest;
import com.example.atm.registry.entity.Atm;
import com.example.atm.registry.enums.AtmStatus;
import com.example.atm.registry.repository.AtmRepository;

@Service
public class AtmService {

    private final AtmRepository atmRepository;

    // Constructor Injection
    public AtmService(AtmRepository atmRepository) {
        this.atmRepository = atmRepository;
    }

    // API 1: Register a new ATM
    @Transactional
    public Atm addAtm(CreateAtmRequest request) {

        if (request == null ||
                isBlank(request.getAtmId()) ||
                isBlank(request.getSiteId()) ||
                isBlank(request.getRegionCode()) ||
                isBlank(request.getModel()) ||
                isBlank(request.getVendorRef())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "All ATM registration fields are required");
        }

        String atmId = request.getAtmId().trim();

        if (atmRepository.existsById(atmId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "ATM already exists");
        }

        Atm atm = new Atm();

        atm.setAtmId(atmId);
        atm.setSiteId(request.getSiteId().trim());
        atm.setRegionCode(request.getRegionCode().trim());
        atm.setModel(request.getModel().trim());
        atm.setVendorRef(request.getVendorRef().trim());

        atm.setStatus(AtmStatus.DRAFT);
        atm.setCreatedAt(LocalDateTime.now());

        return atmRepository.save(atm);
    }

    // API 2: Retrieve all ATMs
    @Transactional(readOnly = true)
    public List<Atm> getAllAtms() {
        return atmRepository.findAll();
    }

    // API 3: Retrieve ATM by ID
    @Transactional(readOnly = true)
    public Atm getAtmById(String atmId) {
        return findAtm(atmId);
    }

    // API 4: Update ATM details using DTO
    @Transactional
    public Atm updateAtm(
            String atmId,
            UpdateAtmRequest request) {

        Atm existingAtm = findAtm(atmId);

        // Only DRAFT or REJECTED ATMs can be edited
        if (existingAtm.getStatus() != AtmStatus.DRAFT &&
                existingAtm.getStatus() != AtmStatus.REJECTED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ATM details cannot be modified in current status");
        }

        if (request == null ||
                isBlank(request.getSiteId()) ||
                isBlank(request.getRegionCode()) ||
                isBlank(request.getModel()) ||
                isBlank(request.getVendorRef())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "All ATM details are required");
        }

        existingAtm.setSiteId(request.getSiteId().trim());
        existingAtm.setRegionCode(request.getRegionCode().trim());
        existingAtm.setModel(request.getModel().trim());
        existingAtm.setVendorRef(request.getVendorRef().trim());

        return atmRepository.save(existingAtm);
    }

    // API 5: Delete ATM
    @Transactional
    public void deleteAtm(String atmId) {

        Atm atm = findAtm(atmId);

        // Only DRAFT ATMs can be deleted
        if (atm.getStatus() != AtmStatus.DRAFT) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only DRAFT ATMs can be deleted");
        }

        atmRepository.delete(atm);
    }

    // API 6: Update ATM lifecycle status
    @Transactional
    public Atm updateAtmStatus(
            String atmId,
            UpdateAtmStatusRequest request) {

        Atm atm = findAtm(atmId);

        if (request == null || request.getStatus() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ATM status is required");
        }

        AtmStatus currentStatus = atm.getStatus();
        AtmStatus newStatus = request.getStatus();

        // Validate lifecycle transition
        boolean validTransition = switch (currentStatus) {

            case DRAFT ->
                newStatus == AtmStatus.SUBMITTED;

            case SUBMITTED ->
                newStatus == AtmStatus.APPROVED ||
                newStatus == AtmStatus.REJECTED;

            case REJECTED ->
                newStatus == AtmStatus.DRAFT;

            case APPROVED ->
                newStatus == AtmStatus.COMMISSIONING;

            case COMMISSIONING ->
                newStatus == AtmStatus.ACTIVE;

            case ACTIVE ->
                newStatus == AtmStatus.SUSPENDED ||
                newStatus == AtmStatus.DECOMMISSIONED;

            case SUSPENDED ->
                newStatus == AtmStatus.ACTIVE ||
                newStatus == AtmStatus.DECOMMISSIONED;

            case INACTIVE ->
                newStatus == AtmStatus.SUSPENDED ||
                newStatus == AtmStatus.DECOMMISSIONED;

            case DECOMMISSIONED -> false;
        };

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid ATM status transition: " +
                    currentStatus + " to " + newStatus);
        }

        LocalDateTime now = LocalDateTime.now();

        // Record lifecycle timestamps
        switch (newStatus) {

            case SUBMITTED ->
                atm.setSubmittedAt(now);

            case APPROVED ->
                atm.setApprovedAt(now);

            case COMMISSIONING -> {
                if (isBlank(request.getCommissioningReference())) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Commissioning reference is required");
                }

                atm.setCommissioningReference(
                        request.getCommissioningReference().trim());
                atm.setCommissionedAt(now);
            }

            case ACTIVE -> {
                if (isBlank(atm.getCommissioningReference())) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Commissioning evidence is required before activation");
                }

                atm.setActivatedAt(now);
            }

            case SUSPENDED ->
                atm.setSuspendedAt(now);

            case DECOMMISSIONED ->
                atm.setDecommissionedAt(now);

            default -> {
                // No additional timestamp required
            }
        }

        atm.setStatus(newStatus);

        return atmRepository.save(atm);
    }

    // Search ATMs by ID
    @Transactional(readOnly = true)
    public List<Atm> searchAtms(String search) {

        if (isBlank(search)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Search value is required");
        }

        return atmRepository.findByAtmIdContainingIgnoreCase(
                search.trim());
    }

    // Helper method: Find ATM
    private Atm findAtm(String atmId) {

        if (isBlank(atmId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ATM ID is required");
        }

        return atmRepository.findById(atmId.trim())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "ATM not found"));
    }

    // Helper method: Validate strings
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}