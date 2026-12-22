package com.example.atm.registry.dto;

import jakarta.validation.constraints.NotBlank;

public class UpdateAtmRequest {

    @NotBlank(message = "Site ID is required")
    private String siteId;

    @NotBlank(message = "Region code is required")
    private String regionCode;

    @NotBlank(message = "Model is required")
    private String model;

    @NotBlank(message = "Vendor reference is required")
    private String vendorRef;

    public UpdateAtmRequest() {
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