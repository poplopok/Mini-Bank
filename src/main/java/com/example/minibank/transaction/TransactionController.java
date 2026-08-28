package com.example.minibank.transaction;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class TransactionController implements HttpHandler {
    TransactionService transactionService;
    ObjectMapper objectMapper = new ObjectMapper();

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;

    }

    public void handle(HttpExchange exchange) throws IOException {

        // POST /transactions
        if (exchange.getRequestMethod().equals("POST")) {
            // POST /transactions/deposit/{accountId}
            // body : { "amount": 500 }

            String[] arr = exchange.getRequestURI().getPath().split("/");
            if (arr.length == 4 && arr[2].equals("deposit")) {

                Long accountId = Long.parseLong(arr[3]);

                String body = new String(
                        exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8);

                CreateDepositRequest request = objectMapper.readValue(body, CreateDepositRequest.class);

                try {
                    Transaction transaction = transactionService.deposit(
                            accountId,
                            request.getAmount());
                    System.out.println(transaction);
                } catch (SQLException error) {
                    System.out.println("Ошибка пополения баланса: " + error);
                }

            }
        }
    }

}
