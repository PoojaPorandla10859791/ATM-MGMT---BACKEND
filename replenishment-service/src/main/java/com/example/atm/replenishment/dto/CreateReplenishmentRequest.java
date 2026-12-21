package com.example.atm.replenishment.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateReplenishmentRequest {

    @NotBlank(message = "ATM ID is required")
    private String atmId;

    @NotNull(message = "Requested amount is required")
    @DecimalMin(value = "0.01",
            message = "Requested amount must be greater than zero")
    private BigDecimal requestedAmount;

    @NotBlank(message = "Currency is required")
    private String currency;

    public CreateReplenishmentRequest() {
    }

    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        this.atmId = atmId;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public void setRequestedAmount(BigDecimal requestedAmount) {
        this.requestedAmount = requestedAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}