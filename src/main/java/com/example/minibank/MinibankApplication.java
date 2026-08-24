package com.example.minibank;

import java.io.IOException;
import java.sql.SQLException;

import com.example.minibank.database.DatabaseConnection;
import com.example.minibank.http.Server;
import com.example.minibank.user.UserController;
import com.example.minibank.user.UserRepository;
import com.example.minibank.user.UserService;

public class MinibankApplication {

	public static void main(String[] args) throws IOException, SQLException {
		DatabaseConnection dbConnection = new DatabaseConnection();
		UserRepository userRepository = new UserRepository(dbConnection.getConnection());
		UserService userService = new UserService(userRepository);
		UserController userController = new UserController(userService);
		Server httpServer = new Server(userController);
		httpServer.start();

	}

}
