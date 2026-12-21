package com.example.atm.cashbalance.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.example.atm.cashbalance.dto.CashObservationRequest;
import com.example.atm.cashbalance.entity.AtmCashBalance;
import com.example.atm.cashbalance.entity.CashCassette;
import com.example.atm.cashbalance.entity.CashObservation;
import com.example.atm.cashbalance.service.CashBalanceService;

@RestController
@RequestMapping("/api/cash")
public class CashBalanceController {

    private final CashBalanceService cashBalanceService;

    public CashBalanceController(CashBalanceService cashBalanceService) {
        this.cashBalanceService = cashBalanceService;
    }

    // 1. Get all ATM cash balances
    @GetMapping("/atms")
    public List<AtmCashBalance> getAllBalances() {
        return cashBalanceService.getAllBalances();
    }

    // 2. Get ATM cash details
    @GetMapping("/atms/{atmId}")
    public AtmCashBalance getBalanceByAtmId(
            @PathVariable String atmId) {
        return cashBalanceService.getBalanceByAtmId(atmId);
    }

    // 3. Get cassette balances
    @GetMapping("/atms/{atmId}/cassettes")
    public List<CashCassette> getCassettes(
            @PathVariable String atmId) {
        return cashBalanceService.getCassettes(atmId);
    }

    // 4. Get low-cash ATMs
    @GetMapping("/low-balance")
    public List<AtmCashBalance> getLowCashAtms() {
        return cashBalanceService.getLowCashAtms();
    }

    // 5. Record simulated cash observation
    @PostMapping("/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public CashObservation recordObservation(
            @Valid @RequestBody CashObservationRequest request) {
        return cashBalanceService.recordObservation(request);
    }
}