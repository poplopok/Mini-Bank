package com.example.minibank.account;

import java.io.IOException;
import java.math.BigDecimal;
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

            CreateAccountRequest accountRequest = om.readValue(
                    exchange.getRequestBody(),
                    CreateAccountRequest.class);

            try {
                Account account = accountService.createAccount(
                        accountRequest.getUserId(),
                        accountRequest.getCurrency());

                String response = om.writeValueAsString(account);

                exchange.getResponseHeaders().set(
                        "Content-Type",
                        "application/json");

                byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

                exchange.sendResponseHeaders(200, bytes.length);

                exchange.getResponseBody().write(bytes);
                exchange.getResponseBody().close();

            } catch (SQLException error) {
                System.out.println(
                        "Ошибка создания нового аккаунта: " + error);
            }
        }

        // GET
        if (exchange.getRequestMethod().equals("GET")) {

            String[] path = exchange.getRequestURI().getPath().split("/");
            String query = exchange.getRequestURI().getQuery();

            // GET /accounts/{accountId} - get account
            if (path.length == 3 && query == null) {

                try {
                    Account account = accountService.getAccount(
                            Long.parseLong(path[2]));

                    ObjectMapper om = new ObjectMapper();

                    String response = om.writeValueAsString(account);

                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "application/json");

                    byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

                    exchange.sendResponseHeaders(200, bytes.length);

                    exchange.getResponseBody().write(bytes);
                    exchange.getResponseBody().close();

                } catch (SQLException error) {
                    System.out.println(
                            "Ошибка получения аккаунта: " + error);
                }
            }

            // GET /accounts/{accountId}/balance - get balance
            if (path.length == 4 && path[3].equals("balance")) {

                try {
                    BigDecimal balance = accountService.getBalance(
                            Long.parseLong(path[2]));

                    ObjectMapper om = new ObjectMapper();

                    String response = om.writeValueAsString(balance);

                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "application/json");

                    byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

                    exchange.sendResponseHeaders(200, bytes.length);

                    exchange.getResponseBody().write(bytes);
                    exchange.getResponseBody().close();

                } catch (SQLException error) {
                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "application/json");
                    String response = "Ошибка получения баланса: " + error;
                    byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(500, bytes.length);
                    exchange.getResponseBody().write(bytes);
                    exchange.getResponseBody().close();

                    System.out.println(
                            "Ошибка получения баланса: " + error);
                }
            }
        }
    }
}