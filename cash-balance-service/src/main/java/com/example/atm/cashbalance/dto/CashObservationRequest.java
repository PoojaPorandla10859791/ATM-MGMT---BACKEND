package com.example.atm.cashbalance.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CashObservationRequest {

    @NotBlank(message = "ATM ID is required")
    private String atmId;

    @NotNull(message = "Observed cash is required")
    @DecimalMin(value = "0.00", message = "Cash cannot be negative")
    private BigDecimal observedCash;

    @NotBlank(message = "Currency is required")
    private String currency;

    // Getters and Setters

    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        this.atmId = atmId;
    }

    public BigDecimal getObservedCash() {
        return observedCash;
    }

    public void setObservedCash(BigDecimal observedCash) {
        this.observedCash = observedCash;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}