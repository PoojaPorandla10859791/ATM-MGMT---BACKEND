package com.example.atm.registry.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateAtmRequest {

    @NotBlank(message = "ATM ID is required")
    private String atmId;

    @NotBlank(message = "Site ID is required")
    private String siteId;

    @NotBlank(message = "Region code is required")
    private String regionCode;

    @NotBlank(message = "Model is required")
    private String model;

    @NotBlank(message = "Vendor reference is required")
    private String vendorRef;

    // Getters and Setters

    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        this.atmId = atmId;
    }

    public String getSiteId() {
        return siteId;
    }

    public void setSiteId(String siteId) {
        this.siteId = siteId;
    }

    public String getRegionCode() {
        return regionCode;
    }

    public void setRegionCode(String regionCode) {
        this.regionCode = regionCode;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getVendorRef() {
        return vendorRef;
    }

    public void setVendorRef(String vendorRef) {
        this.vendorRef = vendorRef;
    }
}