package com.example.atm.cashbalance.service;

import java.util.List;
import java.time.LocalDateTime;
import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.cashbalance.dto.CashObservationRequest;
import com.example.atm.cashbalance.entity.AtmCashBalance;
import com.example.atm.cashbalance.entity.CashCassette;
import com.example.atm.cashbalance.entity.CashObservation;

import com.example.atm.cashbalance.repository.AtmCashBalanceRepository;
import com.example.atm.cashbalance.repository.CashCassetteRepository;
import com.example.atm.cashbalance.repository.CashObservationRepository;

@Service
public class CashBalanceService {

    private final AtmCashBalanceRepository balanceRepository;
    private final CashCassetteRepository cassetteRepository;
    private final CashObservationRepository observationRepository;

    // Constructor Injection
    public CashBalanceService(
            AtmCashBalanceRepository balanceRepository,
            CashCassetteRepository cassetteRepository,
            CashObservationRepository observationRepository) {

        this.balanceRepository = balanceRepository;
        this.cassetteRepository = cassetteRepository;
        this.observationRepository = observationRepository;
    }

    // 1. Get all ATM cash balances
    public List<AtmCashBalance> getAllBalances() {

        return balanceRepository.findAll();
    }

    // 2. Get ATM cash balance by ID
    public AtmCashBalance getBalanceByAtmId(String atmId) {

        return balanceRepository.findById(atmId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "ATM cash balance not found"));
    }

    // 3. Get cassette balances
    public List<CashCassette> getCassettes(String atmId) {

        getBalanceByAtmId(atmId);

        return cassetteRepository.findByAtmId(atmId);
    }

    // 4. Get low-cash ATMs
    public List<AtmCashBalance> getLowCashAtms() {

        return balanceRepository.findAll()
                .stream()
                .filter(atm ->
                        atm.getTotalCash() != null
                        && atm.getLowCashThreshold() != null
                        && atm.getTotalCash().compareTo(
                                atm.getLowCashThreshold()) < 0)
                .toList();
    }

    // 5. Record simulated cash observation
    @Transactional
    public CashObservation recordObservation(
            CashObservationRequest request) {

        // Validate observed cash amount
        if (request.getObservedCash() == null ||
                request.getObservedCash().compareTo(
                        BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Observed cash must be zero or greater");
        }

        // Find existing ATM balance
        AtmCashBalance balance = balanceRepository
                .findById(request.getAtmId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "ATM cash balance not found"));

        // Validate currency
        if (balance.getCurrency() == null ||
                request.getCurrency() == null ||
                !balance.getCurrency().equalsIgnoreCase(
                        request.getCurrency())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Currency does not match ATM balance");
        }

        // Get current timestamp
        LocalDateTime now = LocalDateTime.now();

        // Create cash observation
        CashObservation observation = new CashObservation();

        observation.setAtmId(request.getAtmId());
        observation.setObservedCash(request.getObservedCash());
        observation.setCurrency(balance.getCurrency());
        observation.setSource("SIMULATED");
        observation.setObservationTime(now);

        // Update ATM cash balance
        balance.setTotalCash(request.getObservedCash());
        balance.setLastUpdated(now);

        // Save balance
        balanceRepository.save(balance);

        // Save observation
        return observationRepository.save(observation);
    }
}