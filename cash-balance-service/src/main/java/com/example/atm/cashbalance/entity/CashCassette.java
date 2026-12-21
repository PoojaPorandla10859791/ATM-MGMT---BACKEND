package com.example.atm.cashbalance.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "cash_cassette")
public class CashCassette {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cassetteId;

    private String atmId;

    private Integer denomination;

    private Integer noteCount;

    @Column(precision = 19, scale = 2)
    private BigDecimal totalAmount;

    private LocalDateTime lastUpdated;

    public CashCassette() {
    }

    public Long getCassetteId() {
        return cassetteId;
    }

    public void setCassetteId(Long cassetteId) {
        this.cassetteId = cassetteId;
    }

    public String getAtmId() {
        return atmId;
    }

    public void setAtmId(String atmId) {
        this.atmId = atmId;
    }

    public Integer getDenomination() {
        return denomination;
    }

    public void setDenomination(Integer denomination) {
        this.denomination = denomination;
    }

    public Integer getNoteCount() {
        return noteCount;
    }

    public void setNoteCount(Integer noteCount) {
        this.noteCount = noteCount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}