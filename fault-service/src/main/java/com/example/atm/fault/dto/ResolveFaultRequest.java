package com.example.atm.fault.dto;

import jakarta.validation.constraints.NotBlank;

public class ResolveFaultRequest {

    @NotBlank(message = "Resolution notes are required")
    private String resolutionNotes;

    @NotBlank(message = "Evidence reference is required")
    private String evidenceReference;

    public ResolveFaultRequest() {
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public String getEvidenceReference() {
        return evidenceReference;
    }

    public void setEvidenceReference(String evidenceReference) {
        this.evidenceReference = evidenceReference;
    }
}