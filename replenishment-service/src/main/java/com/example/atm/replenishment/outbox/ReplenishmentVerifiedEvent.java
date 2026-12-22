package com.example.atm.replenishment.outbox;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.atm.replenishment.dto.CassetteAllocationRequest;

public class ReplenishmentVerifiedEvent {

    private String eventId;
    private Long requestId;
    private String atmId;
    private BigDecimal amount;
    private String currency;

    private String handoffReference;
    private String verificationReference;

    private List<CassetteAllocationRequest> allocations;

    private LocalDateTime eventTime;

    public ReplenishmentVerifiedEvent() {
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public Long getRequestId() {
        return requestId;
    }

    public void setRequestId(Long requestId) {
        this.requestId = requestId;
    }

    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        this.atmId = atmId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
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

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }
}