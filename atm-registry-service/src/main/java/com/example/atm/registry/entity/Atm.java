package com.example.atm.registry.entity;

import java.time.LocalDateTime;

import com.example.atm.registry.enums.AtmStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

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

    // Lifecycle information
    private LocalDateTime createdAt;
    private LocalDateTime submittedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime commissionedAt;
    private LocalDateTime activatedAt;
    private LocalDateTime suspendedAt;
    private LocalDateTime decommissionedAt;

    // Approval and commissioning information
    private String approvedBy;
    private String commissionedBy;
    private String commissioningReference;

    public Atm() {
    }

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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public LocalDateTime getCommissionedAt() {
        return commissionedAt;
    }

    public void setCommissionedAt(LocalDateTime commissionedAt) {
        this.commissionedAt = commissionedAt;
    }

    public LocalDateTime getActivatedAt() {
        return activatedAt;
    }

    public void setActivatedAt(LocalDateTime activatedAt) {
        this.activatedAt = activatedAt;
    }

    public LocalDateTime getSuspendedAt() {
        return suspendedAt;
    }

    public void setSuspendedAt(LocalDateTime suspendedAt) {
        this.suspendedAt = suspendedAt;
    }

    public LocalDateTime getDecommissionedAt() {
        return decommissionedAt;
    }

    public void setDecommissionedAt(LocalDateTime decommissionedAt) {
        this.decommissionedAt = decommissionedAt;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getCommissionedBy() {
        return commissionedBy;
    }

    public void setCommissionedBy(String commissionedBy) {
        this.commissionedBy = commissionedBy;
    }

    public String getCommissioningReference() {
        return commissioningReference;
    }

    public void setCommissioningReference(String commissioningReference) {
        this.commissioningReference = commissioningReference;
    }
}
