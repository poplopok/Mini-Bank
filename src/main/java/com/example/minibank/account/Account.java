package com.example.minibank.account;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Account {
    private Long id;
    private Long userId;
    private BigDecimal balance;
    private String currency;
    private LocalDate createdDate;

    public Account() {

    }

    public Account(Long userId, BigDecimal balance, String currency, LocalDate createdDate) {
        this.userId = userId;
        this.balance = balance;
        this.currency = currency;
        this.createdDate = createdDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", userId=" + userId +
                ", balance=" + balance +
                ", currency='" + currency + '\'' +
                ", createdDate=" + createdDate +
                '}';
    }

}
