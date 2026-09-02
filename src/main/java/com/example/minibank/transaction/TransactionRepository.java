package com.example.minibank.transaction;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

import java.util.List;

import com.example.minibank.account.Currency;

public class TransactionRepository {
    Connection connection;

    public TransactionRepository(Connection connection) {
        this.connection = connection;
    }

    public List<Transaction> getAllTranstactionOfAccountId(Long accountId) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(
                "SELECT * FROM transactions " +
                        "WHERE from_account_id = ? OR to_account_id = ?");
        ps.setLong(1, accountId);
        ps.setLong(2, accountId);
        ResultSet rs = ps.executeQuery();

        ArrayList<Transaction> transactions = new ArrayList<>();
        Transaction transaction;

        while (rs.next()) {
            Long id = rs.getLong("id");
            Currency currency = Currency.valueOf(rs.getString("currency"));
            BigDecimal amount = rs.getBigDecimal("amount");
            TransactionType type = TransactionType.valueOf(rs.getString("type"));
            LocalDate date = rs.getDate("created_date").toLocalDate();

            transaction = new Transaction(null, accountId, currency, amount, type);
            transaction.setId(id);
            transaction.setDate(date);

            transactions.add(transaction);
        }
        rs.close();
        ps.close();
        if (transactions.isEmpty()) {
            throw new SQLException("Аккаунт не найден");
        }
        return transactions;
    }

    public BigDecimal getBalance(Long id) throws SQLException {
        PreparedStatement ps = connection.prepareStatement("SELECT * FROM accounts where id=?");
        ps.setLong(1, id);

        ResultSet rs = ps.executeQuery();
        rs.next();
        BigDecimal balance = rs.getBigDecimal("balance");
        return balance;
    }

    public Currency getCurrency(Long accountId) throws SQLException {
        PreparedStatement ps = connection
                .prepareStatement("SELECT currency FROM accounts where id = ?");
        ps.setLong(1, accountId);
        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            throw new SQLException("Ошибка получения валюты");
        }

        return Currency.valueOf((rs.getString("currency")));
    }

    public Transaction transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) throws SQLException {
        connection.setAutoCommit(false);
        try {
            BigDecimal balanceFrom = getBalance(fromAccountId);

            if ((balanceFrom.compareTo(amount)) < 0) {
                System.out.println(balanceFrom);
                System.out.println(amount);
                throw new SQLException("На балансе недостаточно средств ");

            }
            Currency accountFromCurrency = getCurrency(fromAccountId);
            Currency accountToCurrency = getCurrency(toAccountId);

            if (!(accountFromCurrency == accountToCurrency)) {
                throw new SQLException("Валюты не совпадают");
            }

            PreparedStatement updateBalancePs1 = connection
                    .prepareStatement("UPDATE accounts SET balance = balance - ? where id = ?");
            updateBalancePs1.setBigDecimal(1, amount);
            updateBalancePs1.setLong(2, fromAccountId);

            PreparedStatement updateBalancePs2 = connection
                    .prepareStatement("UPDATE accounts SET balance = balance + ? where id = ?");
            updateBalancePs2.setBigDecimal(1, amount);
            updateBalancePs2.setLong(2, toAccountId);

            if (updateBalancePs1.executeUpdate() != 1) {
                connection.rollback();
                throw new SQLException("Такого счета нет");
            }
            if (updateBalancePs2.executeUpdate() != 1) {
                connection.rollback();
                throw new SQLException("Такого счета нет");
            }
            Transaction transaction = createTransaction(fromAccountId, toAccountId, accountToCurrency, amount,
                    TransactionType.TRANSFER);
            connection.commit();

            return transaction;
        } catch (SQLException exception) {
            connection.rollback();
            throw exception;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // public Transaction transferByPhone(Long fromAccountId, String phone,
    // BigDecimal amount) throws SQLException {
    // connection.prepareStatement("SELECT * FROM ");
    // return transfer(fromAccountId, null, amount);
    // }

    public Transaction createTransaction(Long fromAccountId, Long toAccountId, Currency currency, BigDecimal amount,
            TransactionType type) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO transactions (from_account_id, to_account_id,currency,amount,type) VALUES (?,?,?,?,?) RETURNING *");

        ps.setLong(1, fromAccountId);
        ps.setLong(2, toAccountId);
        ps.setString(3, currency.name());
        ps.setBigDecimal(4, amount);
        ps.setString(5, type.name());

        ResultSet rs = ps.executeQuery();
        if (!rs.next()) {
            throw new SQLException("Ошибка создания транзакции");
        }
        Long id = rs.getLong("id");
        LocalDate date = rs.getDate("created_date").toLocalDate();
        Transaction transaction = new Transaction(fromAccountId, toAccountId, currency, amount, type);
        transaction.setId(id);
        transaction.setDate(date);

        return transaction;
    }

    public Transaction getTransaction(Long transactionId) throws SQLException {
        Transaction transaction;

        PreparedStatement ps = connection.prepareStatement("SELECT * FROM transactions where id = ?");
        ps.setLong(1, transactionId);
        ResultSet rs = ps.executeQuery();
        if (!rs.next()) {
            throw new SQLException("Транзакции не найдено");
        }

        Currency currency = Currency.valueOf(rs.getString("currency"));
        BigDecimal amount = rs.getBigDecimal("amount");
        TransactionType type = TransactionType.valueOf(rs.getString("type"));
        LocalDate date = rs.getDate("created_date").toLocalDate();
        Long fromAccountId = rs.getObject("from_account_id", Long.class);
        Long toAccountId = rs.getObject("to_account_id", Long.class);

        transaction = new Transaction(fromAccountId, toAccountId, currency, amount, type);
        transaction.setId(transactionId);
        transaction.setDate(date);
        rs.close();
        ps.close();
        return transaction;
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

            Currency currency = Currency.valueOf(rs1.getString("currency"));

            PreparedStatement ps2 = connection.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE id = ?");

            ps2.setBigDecimal(1, amount);
            ps2.setLong(2, accountId);
            ps2.executeUpdate();

            PreparedStatement ps3 = connection.prepareStatement(
                    "INSERT INTO transactions (to_account_id, currency, amount, type) VALUES (?,?,?,?) RETURNING id, to_account_id, currency, amount, type, created_date");

            ps3.setLong(1, accountId);
            ps3.setString(2, currency.toString());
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
