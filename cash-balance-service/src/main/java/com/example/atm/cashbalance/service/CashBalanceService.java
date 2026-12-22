package com.example.atm.cashbalance.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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

    public CashBalanceService(
            AtmCashBalanceRepository balanceRepository,
            CashCassetteRepository cassetteRepository,
            CashObservationRepository observationRepository) {

        this.balanceRepository = balanceRepository;
        this.cassetteRepository = cassetteRepository;
        this.observationRepository = observationRepository;
    }

    // API 1: Get all ATM cash balances
    @Transactional(readOnly = true)
    public List<AtmCashBalance> getAllBalances() {

        return balanceRepository.findAll();
    }

    // API 2: Get ATM cash balance by ID
    @Transactional(readOnly = true)
    public AtmCashBalance getBalanceByAtmId(String atmId) {

        if (atmId == null || atmId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ATM ID is required");
        }

        return balanceRepository.findById(atmId.trim())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "ATM cash balance not found"));
    }

    // API 3: Get cassette balances
    @Transactional(readOnly = true)
    public List<CashCassette> getCassettes(String atmId) {

        AtmCashBalance balance = getBalanceByAtmId(atmId);

        return cassetteRepository.findByAtmId(
                balance.getAtmId());
    }

    // API 4: Get low-cash ATMs
    @Transactional(readOnly = true)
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

    // API 5: Record simulated cash observation
    @Transactional
    public CashObservation recordObservation(
            CashObservationRequest request) {

        // Validate request
        if (request == null ||
                request.getAtmId() == null ||
                request.getAtmId().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ATM ID is required");
        }

        if (request.getObservedCash() == null ||
                request.getObservedCash().compareTo(
                        BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Observed cash must be zero or greater");
        }

        // Find ATM balance
        AtmCashBalance balance =
                getBalanceByAtmId(request.getAtmId());

        // Validate currency
        if (balance.getCurrency() == null ||
                request.getCurrency() == null ||
                !balance.getCurrency().equalsIgnoreCase(
                        request.getCurrency().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Currency does not match ATM balance");
        }

        // Create observation
        CashObservation observation = new CashObservation();

        observation.setAtmId(balance.getAtmId());
        observation.setObservedCash(request.getObservedCash());
        observation.setCurrency(balance.getCurrency());
        observation.setSource("SIMULATED");
        observation.setObservationTime(LocalDateTime.now());

        // Do not overwrite ATM balance
        // Observations are reconciled separately

        return observationRepository.save(observation);
    }
}