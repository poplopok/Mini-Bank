package com.example.minibank.account;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AccountRepository {
    private Connection connection;

    public AccountRepository(Connection connection) {
        this.connection = connection;
    }

    private Account mapAccount(ResultSet rs) throws SQLException {

        Account account = new Account();

        account.setId(rs.getLong("id"));
        account.setUserId(rs.getLong("user_id"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setCurrency(rs.getString("currency"));
        account.setCreatedDate(
                rs.getDate("created_date").toLocalDate());

        return account;
    }

    public BigDecimal getBalance(Long id) throws SQLException {
        PreparedStatement ps = connection.prepareStatement("SELECT * FROM accounts where id=?");
        ps.setLong(1, id);

        ResultSet rs = ps.executeQuery();
        rs.next();
        BigDecimal balance = rs.getBigDecimal("balance");
        return balance;
    }

    public Account getAccount(Long id) throws SQLException {
        PreparedStatement ps = connection.prepareStatement("SELECT * FROM accounts where id=?");
        ps.setLong(1, id);
        ResultSet rs = ps.executeQuery();
        rs.next();
        return mapAccount(rs);
    }

    public List<Account> getAccountsByUserId(Long userId) throws SQLException {
        PreparedStatement ps = connection.prepareStatement("SELECT * FROM accounts where user_id=?");
        ps.setLong(1, userId);
        ResultSet rs = ps.executeQuery();
        ArrayList<Account> arrayList = new ArrayList<>();

        while (rs.next()) {
            arrayList.add(mapAccount(rs));
        }

        return arrayList;
    }

    public Account createAccount(Long userId, String currency) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO accounts (user_id, currency) VALUES (?,?) RETURNING id,user_id, balance, currency, created_date;");
        ps.setLong(1, userId);
        ps.setString(2, currency);

        ResultSet rs = ps.executeQuery();
        rs.next();
        LocalDate date = rs.getDate("created_date").toLocalDate();
        BigDecimal balance = rs.getBigDecimal("balance");
        Long id = rs.getLong("id");
        Account account = new Account(userId, balance, currency, date);
        account.setId(id);

        return account;
    }

}
