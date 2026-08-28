package com.example.minibank.http;

import java.io.IOException;
import java.net.InetSocketAddress;

import com.example.minibank.account.AccountController;
import com.example.minibank.transaction.TransactionController;
import com.example.minibank.user.UserController;
import com.sun.net.httpserver.HttpServer;

public class Server {
    private final HttpServer server;

    public Server(UserController userController, AccountController accountController,
            TransactionController TransactionController) throws IOException {
        server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/users", userController);
        server.createContext("/accounts", accountController);
        server.createContext("/transactions", TransactionController);

    }

    public void start() {
        server.start();
    }
}
