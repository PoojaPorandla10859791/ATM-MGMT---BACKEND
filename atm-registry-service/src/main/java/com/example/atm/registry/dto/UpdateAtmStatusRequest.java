package com.example.atm.registry.dto;

import jakarta.validation.constraints.NotNull;
import com.example.atm.registry.enums.AtmStatus;

public class UpdateAtmStatusRequest {

    @NotNull(message = "ATM status is required")
    private AtmStatus status;

    public UpdateAtmStatusRequest() {
    }

    public AtmStatus getStatus() {
        return status;
    }

    public void setStatus(AtmStatus status) {
        this.status = status;
    }
}