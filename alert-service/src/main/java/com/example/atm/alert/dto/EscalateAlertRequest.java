package com.example.atm.alert.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class EscalateAlertRequest {

    @NotBlank(message = "Escalation reason is required")
    private String reason;

    @NotNull(message = "Escalation level is required")
    @Min(value = 1, message = "Escalation level must be at least 1")
    private Integer escalationLevel;

    public EscalateAlertRequest() {
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Integer getEscalationLevel() {
        return escalationLevel;
    }

    public void setEscalationLevel(Integer escalationLevel) {
        this.escalationLevel = escalationLevel;
    }
}