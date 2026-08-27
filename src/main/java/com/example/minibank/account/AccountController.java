package com.example.minibank.account;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import tools.jackson.databind.ObjectMapper;

public class AccountController implements HttpHandler {
    private AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        // POST /accounts
        // body {user_id, currency}
        if (exchange.getRequestMethod().equals("POST")) {

            ObjectMapper om = new ObjectMapper();
            CreateAccountRequest accountRequest = om.readValue(exchange.getRequestBody(), CreateAccountRequest.class);
            try {
                accountService.createAccount(accountRequest.getUserId(), accountRequest.getCurrency());
            } catch (SQLException error) {
                System.out.println("Ошибка создания нового аккаунта: " + error);
            }
        }
        // GET
        if (exchange.getRequestMethod().equals("GET")) {
            String[] path = exchange.getRequestURI().getPath().split("/");
            String query = exchange.getRequestURI().getQuery();
            // GET /accounts/{accountId} - get account
            if (path.length == 3 && query == null) {
                try {
                    System.out.println(accountService.getAccount(Long.parseLong(path[2])));
                } catch (SQLException error) {
                    System.out.println("Ошибка получения аккаунта: " + error);
                }
            }
            // GET /accounts/{accountId}/balance - get account
            if (path.length == 4 && path[3].equals("balance")) {
                try {
                    System.out.println(accountService.getBalance(Long.parseLong(path[2])));
                } catch (SQLException error) {
                    System.out.println("Ошибка получения баланса: " + error);
                }
            }

        }
    }
}
