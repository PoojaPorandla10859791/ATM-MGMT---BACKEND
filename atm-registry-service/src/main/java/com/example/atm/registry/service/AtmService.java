package com.example.atm.registry.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.registry.dto.CreateAtmRequest;
import com.example.atm.registry.entity.Atm;
import com.example.atm.registry.repository.AtmRepository;
import com.example.atm.registry.enums.AtmStatus;
import com.example.atm.registry.dto.UpdateAtmStatusRequest;

@Service
public class AtmService {

    private final AtmRepository atmRepository;

    // Constructor Injection
    public AtmService(AtmRepository atmRepository) {
        this.atmRepository = atmRepository;
    }
    

    // 1. Register a new ATM using DTO
    public Atm addAtm(CreateAtmRequest request) {

        // Check whether ATM already exists
        if (atmRepository.existsById(request.getAtmId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "ATM already exists");
        }

        // Convert DTO into Entity
        Atm atm = new Atm();

        atm.setAtmId(request.getAtmId());
        atm.setSiteId(request.getSiteId());
        atm.setRegionCode(request.getRegionCode());
        atm.setModel(request.getModel());
        atm.setVendorRef(request.getVendorRef());

        atm.setStatus(AtmStatus.DRAFT);

        // Save ATM into MySQL
        return atmRepository.save(atm);
    }

    // 2. Retrieve all ATMs
    public List<Atm> getAllAtms() {

        return atmRepository.findAll();
    }

    // 3. Retrieve ATM by ID
    public Atm getAtmById(String atmId) {

        return atmRepository.findById(atmId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "ATM not found"));
    }

    // 4. Update existing ATM details
    public Atm updateAtm(String atmId, Atm updatedAtm) {

        // Find existing ATM
        Atm existingAtm = atmRepository.findById(atmId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "ATM not found"));

        // Update ATM information
        existingAtm.setSiteId(updatedAtm.getSiteId());
        existingAtm.setRegionCode(updatedAtm.getRegionCode());
        existingAtm.setModel(updatedAtm.getModel());
        existingAtm.setVendorRef(updatedAtm.getVendorRef());

        // Save updated ATM details
        return atmRepository.save(existingAtm);
    }

    // 5. Delete ATM by ID
    public void deleteAtm(String atmId) {

        // Check whether ATM exists
        if (!atmRepository.existsById(atmId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "ATM not found");
        }

        // Delete ATM from MySQL
        atmRepository.deleteById(atmId);
    }
 
    public Atm updateAtmStatus(
            String atmId,
            UpdateAtmStatusRequest request) {

        // Find ATM
        Atm atm = atmRepository.findById(atmId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "ATM not found"));

        AtmStatus currentStatus = atm.getStatus();
        AtmStatus newStatus = request.getStatus();

        // Validate status transition
        boolean validTransition = switch (currentStatus) {

            case DRAFT ->
                newStatus == AtmStatus.SUBMITTED;

            case SUBMITTED ->
                newStatus == AtmStatus.APPROVED ||
                newStatus == AtmStatus.REJECTED;

            case APPROVED ->
                newStatus == AtmStatus.ACTIVE;

            case ACTIVE ->
                newStatus == AtmStatus.INACTIVE;

            default -> false;
        };

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid ATM status transition");
        }

        // Update status
        atm.setStatus(newStatus);

        return atmRepository.save(atm);
    }
 // Search ATMs by ID
    public List<Atm> searchAtms(String search) {

        return atmRepository.findByAtmIdContainingIgnoreCase(search);
    }
}