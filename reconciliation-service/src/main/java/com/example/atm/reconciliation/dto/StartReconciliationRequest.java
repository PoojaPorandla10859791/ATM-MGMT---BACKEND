package com.example.atm.reconciliation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class StartReconciliationRequest {

    @NotNull(message = "Total transactions is required")
    @Min(value = 0, message = "Total transactions cannot be negative")
    private Integer totalTransactions;

    public StartReconciliationRequest() {
    }

    public Integer getTotalTransactions() {
        return totalTransactions;
    }

    public void setTotalTransactions(Integer totalTransactions) {
        this.totalTransactions = totalTransactions;
    }
}