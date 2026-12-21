package com.example.atm.registry.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.atm.registry.entity.Atm;
import com.example.atm.registry.service.AtmService;

import jakarta.validation.Valid;
import com.example.atm.registry.dto.CreateAtmRequest;
import com.example.atm.registry.dto.UpdateAtmStatusRequest;
@RestController
@RequestMapping("/api/atms")
public class AtmController {

    private final AtmService atmService;

    // Constructor Injection
    public AtmController(AtmService atmService) {
        this.atmService = atmService;
    }

 // API 1: Register a new ATM using DTO
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Atm addAtm(
            @Valid @RequestBody CreateAtmRequest request) {

        return atmService.addAtm(request);
    }

    // API 2: Retrieve all ATMs
 // Get all ATMs or search by ATM ID
    @GetMapping
    public List<Atm> getAllAtms(
            @RequestParam(required = false) String search) {

        if (search == null || search.isBlank()) {
            return atmService.getAllAtms();
        }

        return atmService.searchAtms(search);
    }

    // API 3: Retrieve ATM by ID
    @GetMapping("/{atmId}")
    public Atm getAtmById(@PathVariable String atmId) {

        return atmService.getAtmById(atmId);
    }
 // API 4: Update ATM details
    @PutMapping("/{atmId}")
    public Atm updateAtm(
            @PathVariable String atmId,
            @RequestBody Atm updatedAtm) {

        return atmService.updateAtm(atmId, updatedAtm);
    }
 // API 5: Delete ATM
    @DeleteMapping("/{atmId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAtm(@PathVariable String atmId) {

        atmService.deleteAtm(atmId);
    }

    @PatchMapping("/{atmId}/status")
    public Atm updateAtmStatus(
            @PathVariable String atmId,
            @Valid @RequestBody UpdateAtmStatusRequest request) {

        return atmService.updateAtmStatus(atmId, request);
    }
    
}