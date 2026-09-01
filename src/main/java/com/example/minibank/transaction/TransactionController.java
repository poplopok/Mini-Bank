package com.example.minibank.transaction;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;

import com.example.minibank.transaction.DTO.CreateDepositRequest;
import com.example.minibank.transaction.DTO.TransferRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class TransactionController implements HttpHandler {
    TransactionService transactionService;
    ObjectMapper objectMapper = new ObjectMapper();

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
        objectMapper.registerModule(new JavaTimeModule());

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

                    String response = objectMapper.writeValueAsString(transaction);

                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "application/json");

                    byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);

                    exchange.sendResponseHeaders(200, responseBytes.length);

                    exchange.getResponseBody().write(responseBytes);
                    exchange.getResponseBody().close();

                } catch (SQLException error) {
                    System.out.println("Ошибка пополнения баланса: " + error);
                }
            }
            // POST /transactions/transfer/
            // body : {
            // "from_account_id": 1,
            // "to_account_id": 2,
            // "amount": 500
            // }

            if (arr.length == 3 && arr[2].equals("transfer")) {
                TransferRequest transferRequest = objectMapper.readValue(exchange.getRequestBody().readAllBytes(),
                        TransferRequest.class);
                try {
                    Transaction transaction = transactionService.transfer(transferRequest.getFromAccountId(),
                            transferRequest.getToAccountId(),
                            transferRequest.getAmount());
                    byte[] response = objectMapper.writeValueAsBytes(transaction);
                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "application/json");
                    exchange.sendResponseHeaders(200, response.length);
                    exchange.getResponseBody().write(response);
                    exchange.getResponseBody().close();

                } catch (SQLException error) {
                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "application/json");
                    String response = "Ошибка перевода средств";
                    byte[] bytes = response.getBytes();
                    exchange.sendResponseHeaders(500, bytes.length);
                    exchange.getResponseBody().write(bytes);
                    exchange.getRequestBody().close();
                    System.out.println(error);
                }
            }

        }

        // GET /transactions/{accountId} - get all transactions of account_id
        if (exchange.getRequestMethod().equals("GET")) {
            String[] path = exchange.getRequestURI().getPath().split("/");
            List<Transaction> transactions;

            if (path.length == 3) {
                Long accountId = Long.parseLong(path[2]);
                try {
                    transactions = transactionService.getAllTranstactionOfAccountId(accountId);
                    byte[] bytes = objectMapper.writeValueAsBytes(transactions);
                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "application/json");
                    exchange.sendResponseHeaders(200, bytes.length);
                    exchange.getResponseBody().write(bytes);
                    exchange.getResponseBody().close();

                } catch (SQLException error) {
                    exchange.getResponseHeaders().set(
                            "Content-Type",
                            "application/json");
                    String response = "Транзакций не найдено";
                    byte[] bytes = response.getBytes();
                    exchange.sendResponseHeaders(500, bytes.length);
                    exchange.getResponseBody().write(bytes);
                    exchange.getRequestBody().close();

                    System.out.println("Ошибка: " + error);
                }
            }

        }
    }

}
