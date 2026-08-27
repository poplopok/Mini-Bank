package com.example.minibank.user;

import java.io.IOException;

import java.sql.SQLException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class UserController implements HttpHandler {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // GET /users/{userId}
        if (exchange.getRequestMethod().equals("GET")) {
            String path = exchange.getRequestURI().getPath();
            String[] str = path.split("/");

            if (str.length == 3) {
                try {
                    userService.getUserById(Long.parseLong(str[2]));
                } catch (SQLException error) {
                    System.out.println("Не найдено пользователя " + error);
                }
            }

        }
        // POST /users
        // Body: { "name": "", "email": "" }
        if (exchange.getRequestMethod().equals("POST")) {
            ObjectMapper objectMapper = new ObjectMapper();
            User user = objectMapper.readValue(exchange.getRequestBody(), User.class);

            try {
                userService.createUser(user.getName(), user.getEmail());
            } catch (SQLException error) {
                System.out.println("Ошибка создания: " + error);
            }
        }
    }
}
