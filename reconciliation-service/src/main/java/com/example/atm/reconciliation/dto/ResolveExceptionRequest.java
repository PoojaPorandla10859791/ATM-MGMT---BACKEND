package com.example.atm.reconciliation.dto;

import jakarta.validation.constraints.NotBlank;

public class ResolveExceptionRequest {

    @NotBlank(message = "Resolution notes are required")
    private String resolutionNotes;

    public ResolveExceptionRequest() {
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }
}