package com.example.minibank.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class UserController {

    private final HttpServer server;
    private final UserService userService = new UserService();

    public UserController() throws IOException {
        server = HttpServer.create(
                new InetSocketAddress(8080),
                0);

        server.createContext("/users", exchange -> {

            if (exchange.getRequestMethod().equals("POST")) {
                String request = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                ObjectMapper mapper = new ObjectMapper();
                User user = mapper.readValue(request, User.class);

                user = userService.createUser(user.getName(), user.getEmail());
                String json = mapper.writeValueAsString(user);
                byte[] response = json.getBytes(StandardCharsets.UTF_8);
                System.out.println(json);
                exchange.sendResponseHeaders(201, response.length);
                exchange.getResponseBody().write(response);
                exchange.getResponseBody().close();

            }

        });

        server.start();
    }
}