package com.example.atm.alert.dto;

import jakarta.validation.constraints.NotBlank;

public class AcknowledgeAlertRequest {

    @NotBlank(message = "Acknowledgement remarks are required")
    private String remarks;

    public AcknowledgeAlertRequest() {
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}