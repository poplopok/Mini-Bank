package com.example.minibank.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.minibank.account.Currency;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Transaction {

    public Transaction(Long fromAccountId, Long toAccountId, Currency currency, BigDecimal amount,
            TransactionType type) {
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.currency = currency;
        this.amount = amount;
        this.type = type;

    }

    private Long id;

    @JsonProperty("from_account_id")
    private Long fromAccountId;

    @JsonProperty("to_account_id")
    private Long toAccountId;

    private Currency currency;

    private BigDecimal amount;

    private TransactionType type;

    @JsonProperty("created_date")
    private LocalDate date;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getFromAccountId() {
        return fromAccountId;
    }

    public void setFromAccountId(Long fromAccountId) {
        this.fromAccountId = fromAccountId;
    }

    public Long getToAccountId() {
        return toAccountId;
    }

    public void setToAccountId(Long toAccountId) {
        this.toAccountId = toAccountId;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", fromAccountId=" + fromAccountId +
                ", toAccountId=" + toAccountId +
                ", currency='" + currency + '\'' +
                ", amount=" + amount +
                ", type=" + type +
                ", date=" + date +
                '}';
    }
}
