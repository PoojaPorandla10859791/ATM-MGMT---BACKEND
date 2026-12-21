package com.example.atm.reconciliation.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.atm.reconciliation.enums.ReconciliationExceptionStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "reconciliation_exception")
public class ReconciliationException {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long exceptionId;

    private Long runId;

    private Long transactionId;

    private String atmId;

    @Column(precision = 19, scale = 2)
    private BigDecimal expectedAmount;

    @Column(precision = 19, scale = 2)
    private BigDecimal actualAmount;

    @Column(precision = 19, scale = 2)
    private BigDecimal differenceAmount;

    @Enumerated(EnumType.STRING)
    private ReconciliationExceptionStatus status =
            ReconciliationExceptionStatus.OPEN;

    private String resolutionNotes;

    private LocalDateTime createdAt;

    private LocalDateTime resolvedAt;

    public ReconciliationException() {
    }

    public Long getExceptionId() {
        return exceptionId;
    }

    public void setExceptionId(Long exceptionId) {
        this.exceptionId = exceptionId;
    }

    public Long getRunId() {
        return runId;
    }

    public void setRunId(Long runId) {
        this.runId = runId;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        this.atmId = atmId;
    }

    public BigDecimal getExpectedAmount() {
        return expectedAmount;
    }

    public void setExpectedAmount(BigDecimal expectedAmount) {
        this.expectedAmount = expectedAmount;
    }

    public BigDecimal getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }

    public BigDecimal getDifferenceAmount() {
        return differenceAmount;
    }

    public void setDifferenceAmount(BigDecimal differenceAmount) {
        this.differenceAmount = differenceAmount;
    }

    public ReconciliationExceptionStatus getStatus() {
        return status;
    }

    public void setStatus(ReconciliationExceptionStatus status) {
        this.status = status;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}