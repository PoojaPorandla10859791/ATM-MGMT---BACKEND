package com.example.atm.cashbalance.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.cashbalance.dto.ReplenishmentAllocation;
import com.example.atm.cashbalance.entity.AtmCashBalance;
import com.example.atm.cashbalance.entity.CashCassette;
import com.example.atm.cashbalance.entity.CashMovement;
import com.example.atm.cashbalance.repository.AtmCashBalanceRepository;
import com.example.atm.cashbalance.repository.CashCassetteRepository;
import com.example.atm.cashbalance.repository.CashMovementRepository;

@Service
public class CashMovementService {

    private final AtmCashBalanceRepository balanceRepository;
    private final CashCassetteRepository cassetteRepository;
    private final CashMovementRepository movementRepository;

    public CashMovementService(
            AtmCashBalanceRepository balanceRepository,
            CashCassetteRepository cassetteRepository,
            CashMovementRepository movementRepository) {

        this.balanceRepository = balanceRepository;
        this.cassetteRepository = cassetteRepository;
        this.movementRepository = movementRepository;
    }

    // Process a confirmed withdrawal
    @Transactional
    public CashMovement processMovement(
            String atmId,
            String movementType,
            BigDecimal amount,
            String currency,
            String referenceId) {

        validateMovement(atmId, amount, currency, referenceId);

        if (!"WITHDRAWAL".equalsIgnoreCase(movementType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Use verified replenishment processing for cash loading");
        }

        AtmCashBalance balance =
                lockAndValidateBalance(atmId, currency);

        validateUniqueReference(referenceId);

        List<CashCassette> cassettes =
                lockAndValidateCassettes(atmId, balance);

        if (balance.getTotalCash().compareTo(amount) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient ATM cash");
        }

        Map<Long, Integer> withdrawalPlan =
                calculateWithdrawalPlan(cassettes, amount);

        LocalDateTime now = LocalDateTime.now();

        for (CashCassette cassette : cassettes) {

            int notesToDeduct =
                    withdrawalPlan.getOrDefault(
                            cassette.getCassetteId(), 0);

            cassette.setNoteCount(
                    cassette.getNoteCount() - notesToDeduct);

            updateCassetteAmount(cassette, now);
        }

        saveBalances(balance, cassettes, now);

        return saveMovement(
                atmId, "WITHDRAWAL", amount,
                currency, referenceId, now);
    }

    // Process a verified replenishment with cassette allocations
    @Transactional
    public CashMovement processVerifiedReplenishment(
            String atmId,
            BigDecimal amount,
            String currency,
            String referenceId,
            List<ReplenishmentAllocation> allocations) {

        validateMovement(atmId, amount, currency, referenceId);

        if (allocations == null || allocations.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Verified cassette allocations are required");
        }

        AtmCashBalance balance =
                lockAndValidateBalance(atmId, currency);

        validateUniqueReference(referenceId);

        List<CashCassette> cassettes =
                lockAndValidateCassettes(atmId, balance);

        Map<Long, CashCassette> cassetteMap = new HashMap<>();

        for (CashCassette cassette : cassettes) {
            cassetteMap.put(cassette.getCassetteId(), cassette);
        }

        Set<Long> allocatedCassetteIds = new HashSet<>();

        BigDecimal calculatedAmount = BigDecimal.ZERO;

        // Validate allocations before modifying cassette records
        for (ReplenishmentAllocation allocation : allocations) {

            if (allocation == null ||
                    allocation.getCassetteId() == null ||
                    allocation.getNoteCount() == null ||
                    allocation.getNoteCount() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid replenishment allocation");
            }

            Long cassetteId = allocation.getCassetteId();

            if (!allocatedCassetteIds.add(cassetteId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate cassette allocation");
            }

            CashCassette cassette = cassetteMap.get(cassetteId);

            if (cassette == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cassette does not belong to the ATM");
            }

            // Check note-count overflow
            if ((long) cassette.getNoteCount()
                    + allocation.getNoteCount() > Integer.MAX_VALUE) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cassette note count exceeds supported range");
            }

            BigDecimal allocationAmount =
                    BigDecimal.valueOf(cassette.getDenomination())
                            .multiply(BigDecimal.valueOf(
                                    allocation.getNoteCount()));

            calculatedAmount =
                    calculatedAmount.add(allocationAmount);
        }

        // Verify the declared replenishment amount
        if (calculatedAmount.compareTo(amount) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Replenishment amount does not match cassette allocations");
        }

        LocalDateTime now = LocalDateTime.now();

        // Apply validated allocations
        for (ReplenishmentAllocation allocation : allocations) {

            CashCassette cassette =
                    cassetteMap.get(allocation.getCassetteId());

            cassette.setNoteCount(
                    cassette.getNoteCount()
                            + allocation.getNoteCount());

            updateCassetteAmount(cassette, now);
        }

        saveBalances(balance, cassettes, now);

        return saveMovement(
                atmId, "REPLENISHMENT", amount,
                currency, referenceId, now);
    }

    // Validate movement request
    private void validateMovement(
            String atmId,
            BigDecimal amount,
            String currency,
            String referenceId) {

        if (isBlank(atmId) ||
                isBlank(currency) ||
                isBlank(referenceId) ||
                amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid cash movement details");
        }
    }

    // Lock and validate ATM balance
    private AtmCashBalance lockAndValidateBalance(
            String atmId, String currency) {

        AtmCashBalance balance = balanceRepository
                .findByAtmIdForUpdate(atmId.trim())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "ATM cash balance not found"));

        if (balance.getCurrency() == null ||
                !balance.getCurrency().equalsIgnoreCase(
                        currency.trim())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Currency mismatch");
        }

        return balance;
    }

    // Prevent duplicate processing
    private void validateUniqueReference(String referenceId) {

        if (movementRepository.existsByReferenceId(
                referenceId.trim())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cash movement already processed");
        }
    }

    // Lock cassettes and verify balance consistency
    private List<CashCassette> lockAndValidateCassettes(
            String atmId,
            AtmCashBalance balance) {

        List<CashCassette> cassettes =
                cassetteRepository.findByAtmIdForUpdate(atmId.trim());

        if (cassettes.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No cash cassettes configured for ATM");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (CashCassette cassette : cassettes) {

            if (cassette.getCassetteId() == null ||
                    cassette.getDenomination() == null ||
                    cassette.getDenomination() <= 0 ||
                    cassette.getNoteCount() == null ||
                    cassette.getNoteCount() < 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid cassette configuration");
            }

            BigDecimal calculated =
                    BigDecimal.valueOf(cassette.getDenomination())
                            .multiply(BigDecimal.valueOf(
                                    cassette.getNoteCount()));

            total = total.add(calculated);
        }

        if (balance.getTotalCash() == null ||
                balance.getTotalCash().compareTo(total) != 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "ATM and cassette balances are inconsistent");
        }

        return cassettes;
    }

    // Calculate a valid withdrawal note allocation
    private Map<Long, Integer> calculateWithdrawalPlan(
            List<CashCassette> cassettes,
            BigDecimal amount) {

        final long target;

        try {
            target = amount.longValueExact();
        } catch (ArithmeticException ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Withdrawal amount must be a whole currency amount");
        }

        List<CashCassette> sorted = new ArrayList<>(cassettes);

        sorted.sort(
                Comparator.comparing(
                        CashCassette::getDenomination).reversed()
                .thenComparing(CashCassette::getCassetteId));

        Map<Long, Integer> plan = new HashMap<>();

        if (!allocateNotes(sorted, 0, target, plan)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Amount cannot be dispensed using available denominations");
        }

        return plan;
    }

    // Find a valid combination of available notes
    private boolean allocateNotes(
            List<CashCassette> cassettes,
            int index,
            long remaining,
            Map<Long, Integer> plan) {

        if (remaining == 0) {
            return true;
        }

        if (index >= cassettes.size()) {
            return false;
        }

        CashCassette cassette = cassettes.get(index);

        long denomination = cassette.getDenomination();

        int maximumNotes = (int) Math.min(
                remaining / denomination,
                (long) cassette.getNoteCount());

        for (int count = maximumNotes; count >= 0; count--) {

            long newRemaining =
                    remaining - denomination * count;

            if (allocateNotes(
                    cassettes,
                    index + 1,
                    newRemaining,
                    plan)) {

                plan.put(cassette.getCassetteId(), count);
                return true;
            }
        }

        return false;
    }

    // Recalculate cassette amount
    private void updateCassetteAmount(
            CashCassette cassette,
            LocalDateTime now) {

        BigDecimal total =
                BigDecimal.valueOf(cassette.getDenomination())
                        .multiply(BigDecimal.valueOf(
                                cassette.getNoteCount()));

        cassette.setTotalAmount(total);
        cassette.setLastUpdated(now);
    }

    // Save cassettes and aggregate ATM balance
    private void saveBalances(
            AtmCashBalance balance,
            List<CashCassette> cassettes,
            LocalDateTime now) {

        cassetteRepository.saveAll(cassettes);

        BigDecimal updatedTotal = BigDecimal.ZERO;

        for (CashCassette cassette : cassettes) {

            updatedTotal =
                    updatedTotal.add(cassette.getTotalAmount());
        }

        balance.setTotalCash(updatedTotal);
        balance.setLastUpdated(now);

        balanceRepository.save(balance);
    }

    // Save cash movement
    private CashMovement saveMovement(
            String atmId,
            String movementType,
            BigDecimal amount,
            String currency,
            String referenceId,
            LocalDateTime now) {

        CashMovement movement = new CashMovement();

        movement.setAtmId(atmId.trim());
        movement.setMovementType(movementType);
        movement.setAmount(amount);
        movement.setCurrency(currency.trim().toUpperCase());
        movement.setReferenceId(referenceId.trim());
        movement.setMovementTime(now);

        return movementRepository.save(movement);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}