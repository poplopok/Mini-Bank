package com.example.minibank.transaction.DTO;

import java.math.BigDecimal;

public class CreateDepositRequest {

    private BigDecimal amount;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}