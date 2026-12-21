package com.example.atm.transaction.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.atm.transaction.dto.TransactionResponse;
import com.example.atm.transaction.entity.AtmTransaction;
import com.example.atm.transaction.enums.TransactionStatus;
import com.example.atm.transaction.repository.TransactionRepository;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    // Constructor Injection
    public TransactionService(
            TransactionRepository transactionRepository) {

        this.transactionRepository = transactionRepository;
    }

    // 1. Get all transactions
    public List<TransactionResponse> getAllTransactions() {

        return transactionRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 2. Get transaction by ID
    public TransactionResponse getTransactionById(Long id) {

        AtmTransaction transaction = transactionRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Transaction not found"));

        return toResponse(transaction);
    }

    // 3. Get transactions by ATM ID
    public List<TransactionResponse> getTransactionsByAtmId(String atmId) {

        return transactionRepository.findByAtmId(atmId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // 4. Get partial/no-dispense exceptions
    public List<TransactionResponse> getTransactionExceptions() {

        List<TransactionStatus> statuses = List.of(
                TransactionStatus.PARTIAL_DISPENSE,
                TransactionStatus.NO_DISPENSE);

        return transactionRepository.findByStatusIn(statuses)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Convert Entity to Response DTO
    private TransactionResponse toResponse(AtmTransaction transaction) {

        TransactionResponse response = new TransactionResponse();

        response.setTransactionId(transaction.getTransactionId());
        response.setAtmId(transaction.getAtmId());
        response.setRequestedAmount(transaction.getRequestedAmount());
        response.setDispensedAmount(transaction.getDispensedAmount());
        response.setCurrency(transaction.getCurrency());
        response.setStatus(transaction.getStatus());
        response.setTransactionTime(transaction.getTransactionTime());
        response.setFailureReason(transaction.getFailureReason());

        return response;
    }
}