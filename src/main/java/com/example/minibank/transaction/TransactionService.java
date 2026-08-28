package com.example.minibank.transaction;

import java.math.BigDecimal;
import java.sql.SQLException;

public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction deposit(Long accountId, BigDecimal amount) throws SQLException {
        Transaction transaction = transactionRepository.deposit(accountId, amount);

        return transaction;
    }
}