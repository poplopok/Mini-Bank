package com.example.minibank.account;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class AccountService {
    private AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account createAccount(Long user_id, String currency) throws SQLException {
        Account account = accountRepository.createAccount(user_id, currency);
        return account;
    }

    public BigDecimal getBalance(Long user_id) throws SQLException {

        return accountRepository.getBalance(user_id);
    }

    public Account getAccount(Long id) throws SQLException {
        return accountRepository.getAccount(id);
    }

    public List<Account> getAccountsByUserId(Long userId) throws SQLException {
        return accountRepository.getAccountsByUserId(userId);
    }
}
