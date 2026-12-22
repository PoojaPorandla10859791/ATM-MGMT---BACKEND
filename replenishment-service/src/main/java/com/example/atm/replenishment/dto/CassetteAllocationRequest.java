package com.example.atm.replenishment.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CassetteAllocationRequest {

    @NotNull(message = "Cassette ID is required")
    private Long cassetteId;

    @NotNull(message = "Note count is required")
    @Min(value = 1, message = "Note count must be greater than zero")
    private Integer noteCount;

    public CassetteAllocationRequest() {
    }

    public Long getCassetteId() {
        return cassetteId;
    }

    public void setCassetteId(Long cassetteId) {
        this.cassetteId = cassetteId;
    }

    public Integer getNoteCount() {
        return noteCount;
    }

    public void setNoteCount(Integer noteCount) {
        this.noteCount = noteCount;
    }
}