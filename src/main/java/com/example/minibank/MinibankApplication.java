package com.example.minibank;

import java.io.IOException;
import java.sql.SQLException;

import com.example.minibank.account.AccountController;
import com.example.minibank.account.AccountRepository;
import com.example.minibank.account.AccountService;
import com.example.minibank.database.DatabaseConnection;
import com.example.minibank.http.Server;
import com.example.minibank.transaction.TransactionController;
import com.example.minibank.transaction.TransactionRepository;
import com.example.minibank.transaction.TransactionService;
import com.example.minibank.user.UserController;
import com.example.minibank.user.UserRepository;
import com.example.minibank.user.UserService;

public class MinibankApplication {

	public static void main(String[] args) throws IOException, SQLException {
		DatabaseConnection dbConnection = new DatabaseConnection();

		UserRepository userRepository = new UserRepository(dbConnection.getConnection());
		UserService userService = new UserService(userRepository);
		UserController userController = new UserController(userService);

		AccountRepository accountRepository = new AccountRepository(dbConnection.getConnection());
		AccountService accountService = new AccountService(accountRepository);
		AccountController accountController = new AccountController(accountService);

		TransactionRepository transactionRepository = new TransactionRepository(dbConnection.getConnection());
		TransactionService transactionService = new TransactionService(transactionRepository);
		TransactionController transactionController = new TransactionController(transactionService);

		Server httpServer = new Server(userController, accountController, transactionController);
		httpServer.start();

	}

}
