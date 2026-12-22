package com.example.atm.replenishment.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public class VerifyReplenishmentRequest {

    @NotBlank(message = "Handoff reference is required")
    private String handoffReference;

    @NotBlank(message = "Verification reference is required")
    private String verificationReference;

    @Valid
    @NotEmpty(message = "Cassette allocations are required")
    private List<CassetteAllocationRequest> allocations;

    public VerifyReplenishmentRequest() {
    }

    public String getHandoffReference() {
        return handoffReference;
    }

    public void setHandoffReference(String handoffReference) {
        this.handoffReference = handoffReference;
    }

    public String getVerificationReference() {
        return verificationReference;
    }

    public void setVerificationReference(String verificationReference) {
        this.verificationReference = verificationReference;
    }

    public List<CassetteAllocationRequest> getAllocations() {
        return allocations;
    }

    public void setAllocations(
            List<CassetteAllocationRequest> allocations) {
        this.allocations = allocations;
    }
}