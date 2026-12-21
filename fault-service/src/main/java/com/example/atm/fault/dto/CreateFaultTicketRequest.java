package com.example.atm.fault.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateFaultTicketRequest {

    @NotBlank(message = "ATM ID is required")
    private String atmId;

    @NotBlank(message = "Fault type is required")
    private String faultType;

    @NotBlank(message = "Description is required")
    private String description;

    public CreateFaultTicketRequest() {
    }

    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        this.atmId = atmId;
    }

    public String getFaultType() {
        return faultType;
    }

    public void setFaultType(String faultType) {
        this.faultType = faultType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}