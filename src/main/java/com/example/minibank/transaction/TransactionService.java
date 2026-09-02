package com.example.minibank.transaction;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class TransactionService {

    private final TransactionRepository transactionRepository;

    private String normalizePhone(String phone) {
        if (phone.startsWith("8")) {
            return phone.substring(2);
        }
        if (phone.startsWith("+7")) {
            return phone.substring(2);
        }
        return phone;
    }

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;

    }

    public Transaction deposit(Long accountId, BigDecimal amount) throws SQLException {
        Transaction transaction = transactionRepository.deposit(accountId, amount);

        return transaction;
    }

    public Transaction transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) throws SQLException {

        if (amount.compareTo(BigDecimal.ONE) < 0) {
            throw new NumberFormatException("Некорректная сумма перевода");
        }
        Transaction transaction = transactionRepository.transfer(fromAccountId, toAccountId, amount);
        return transaction;
    }

    public List<Transaction> getAllTranstactionOfAccountId(Long accountId) throws SQLException {
        return transactionRepository.getAllTranstactionOfAccountId(accountId);
    }

    // public Transaction transferByPhone(Long fromAccountId, String phone,
    // BigDecimal amount) throws SQLException {
    // String normalizedPhone = normalizePhone(phone);

    // if (amount.compareTo(BigDecimal.ONE) < 0) {
    // throw new NumberFormatException("Некорректная сумма перевода");
    // }
    // Transaction transaction =
    // transactionRepository.transferByPhone(fromAccountId, normalizedPhone,
    // amount);
    // return transaction;
    // }

}