package com.example.atm.registry.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import com.example.atm.registry.enums.AtmStatus;

@Entity
@Table(name = "atm")
public class Atm {

    @Id
    private String atmId;

    private String siteId;
    private String regionCode;
    private String model;
    private String vendorRef;
    @Enumerated(EnumType.STRING)
    private AtmStatus status = AtmStatus.DRAFT;

    // Default constructor
    public Atm() {
    }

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

    public AtmStatus getStatus() {
        return status;
    }

    public void setStatus(AtmStatus status) {
        this.status = status;
    }
}