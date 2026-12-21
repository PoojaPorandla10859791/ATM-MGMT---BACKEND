package com.example.atm.transaction.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.atm.transaction.dto.TransactionResponse;
import com.example.atm.transaction.service.TransactionService;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    // Constructor Injection
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // API 1: Get all transactions
    @GetMapping
    public List<TransactionResponse> getAllTransactions() {
        return transactionService.getAllTransactions();
    }

    // API 2: Get transaction by ID
    @GetMapping("/{id}")
    public TransactionResponse getTransactionById(@PathVariable Long id) {
        return transactionService.getTransactionById(id);
    }

    // API 3: Get transactions by ATM ID
    @GetMapping("/atm/{atmId}")
    public List<TransactionResponse> getTransactionsByAtmId(
            @PathVariable String atmId) {
        return transactionService.getTransactionsByAtmId(atmId);
    }

    // API 4: Get partial/no-dispense exceptions
    @GetMapping("/exceptions")
    public List<TransactionResponse> getTransactionExceptions() {
        return transactionService.getTransactionExceptions();
    }
}