package com.example.atm.reconciliation.dto;

import jakarta.validation.constraints.NotNull;

import com.example.atm.reconciliation.enums.ReconciliationExceptionStatus;

public class UpdateExceptionStatusRequest {

    @NotNull(message = "Exception status is required")
    private ReconciliationExceptionStatus status;

    public UpdateExceptionStatusRequest() {
    }

    public ReconciliationExceptionStatus getStatus() {
        return status;
    }

    public void setStatus(ReconciliationExceptionStatus status) {
        this.status = status;
    }
}