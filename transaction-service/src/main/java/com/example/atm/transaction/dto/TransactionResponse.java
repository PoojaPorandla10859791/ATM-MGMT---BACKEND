
package com.example.atm.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.atm.transaction.enums.TransactionStatus;

public class TransactionResponse {

    private Long transactionId;
    private String atmId;
    private BigDecimal requestedAmount;
    private BigDecimal dispensedAmount;
    private String currency;
    private TransactionStatus status;
    private LocalDateTime transactionTime;
    private String failureReason;

    public TransactionResponse() {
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

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public void setRequestedAmount(BigDecimal requestedAmount) {
        this.requestedAmount = requestedAmount;
    }

    public BigDecimal getDispensedAmount() {
        return dispensedAmount;
    }

    public void setDispensedAmount(BigDecimal dispensedAmount) {
        this.dispensedAmount = dispensedAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }

    public void setTransactionTime(LocalDateTime transactionTime) {
        this.transactionTime = transactionTime;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
}