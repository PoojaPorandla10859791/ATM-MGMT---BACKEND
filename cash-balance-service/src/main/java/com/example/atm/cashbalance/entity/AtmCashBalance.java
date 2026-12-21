package com.example.atm.cashbalance.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "atm_cash_balance")
public class AtmCashBalance {

    @Id
    private String atmId;

    @Column(precision = 19, scale = 2)
    private BigDecimal totalCash;

    private String currency;

    @Column(precision = 19, scale = 2)
    private BigDecimal lowCashThreshold;

    private LocalDateTime lastUpdated;

    public AtmCashBalance() {
    }

    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        this.atmId = atmId;
    }

    public BigDecimal getTotalCash() {
        return totalCash;
    }

    public void setTotalCash(BigDecimal totalCash) {
        this.totalCash = totalCash;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getLowCashThreshold() {
        return lowCashThreshold;
    }

    public void setLowCashThreshold(BigDecimal lowCashThreshold) {
        this.lowCashThreshold = lowCashThreshold;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}