package com.example.minibank.account;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CreateAccountRequest {

    @JsonProperty("user_id")
    private Long userId;

    private String currency;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}