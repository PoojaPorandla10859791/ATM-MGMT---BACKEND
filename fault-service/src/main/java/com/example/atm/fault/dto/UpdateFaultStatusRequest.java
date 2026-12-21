package com.example.atm.fault.dto;

import jakarta.validation.constraints.NotNull;

import com.example.atm.fault.enums.FaultStatus;

public class UpdateFaultStatusRequest {

    @NotNull(message = "Fault status is required")
    private FaultStatus status;

    public UpdateFaultStatusRequest() {
    }

    public FaultStatus getStatus() {
        return status;
    }

    public void setStatus(FaultStatus status) {
        this.status = status;
    }
}