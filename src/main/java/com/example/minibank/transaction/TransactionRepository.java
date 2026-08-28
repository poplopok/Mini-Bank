package com.example.minibank.transaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class TransactionRepository {
    Connection connection;

    public TransactionRepository(Connection connection) {
        this.connection = connection;
    }

    public Transaction deposit(Long accountId, BigDecimal amount) throws SQLException {

        try {
            connection.setAutoCommit(false);

            PreparedStatement ps1 = connection.prepareStatement(
                    "SELECT currency FROM accounts WHERE id = ?");

            ps1.setLong(1, accountId);

            ResultSet rs1 = ps1.executeQuery();

            if (!rs1.next()) {
                throw new SQLException("Аккаунт не найден");
            }

            String currency = rs1.getString("currency");

            PreparedStatement ps2 = connection.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE id = ?");

            ps2.setBigDecimal(1, amount);
            ps2.setLong(2, accountId);
            ps2.executeUpdate();

            PreparedStatement ps3 = connection.prepareStatement(
                    "INSERT INTO transactions (to_account_id, currency, amount, type) VALUES (?,?,?,?) RETURNING id, to_account_id, currency, amount, type, created_date");

            ps3.setLong(1, accountId);
            ps3.setString(2, currency);
            ps3.setBigDecimal(3, amount);
            ps3.setString(4, TransactionType.DEPOSIT.name());

            ResultSet rs2 = ps3.executeQuery();

            rs2.next();

            Long id = rs2.getLong("id");
            LocalDate date = rs2.getDate("created_date").toLocalDate();

            Transaction transaction = new Transaction(
                    null,
                    accountId,
                    currency,
                    amount,
                    TransactionType.DEPOSIT);

            transaction.setId(id);
            transaction.setDate(date);

            connection.commit();
            connection.setAutoCommit(true);

            return transaction;

        } catch (SQLException exception) {
            connection.rollback();
            connection.setAutoCommit(true);
            throw exception;
        }
    }
}
