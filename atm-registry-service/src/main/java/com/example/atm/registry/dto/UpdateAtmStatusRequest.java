package com.example.atm.registry.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.example.atm.registry.enums.AtmStatus;

public class UpdateAtmStatusRequest {

    @NotNull(message = "ATM status is required")
    private AtmStatus status;

    @Size(max = 255, message = "Commissioning reference cannot exceed 255 characters")
    private String commissioningReference;

    @Size(max = 500, message = "Remarks cannot exceed 500 characters")
    private String remarks;

    public UpdateAtmStatusRequest() {
    }

    public AtmStatus getStatus() {
        return status;
    }

    public void setStatus(AtmStatus status) {
        this.status = status;
    }

    public String getCommissioningReference() {
        return commissioningReference;
    }

    public void setCommissioningReference(String commissioningReference) {
        this.commissioningReference = commissioningReference;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}