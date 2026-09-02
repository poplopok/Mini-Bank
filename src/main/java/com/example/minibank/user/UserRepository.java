package com.example.minibank.user;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserRepository {
    private Connection connection;

    public UserRepository(Connection connection) {
        this.connection = connection;
    }

    public User getUserById(Long id) throws SQLException {
        PreparedStatement ps = connection.prepareStatement("SELECT * FROM users WHERE id =?");
        ps.setLong(1, id);
        ResultSet rs = ps.executeQuery();
        rs.next();
        String name = rs.getString("name");
        String email = rs.getString("email");
        String phone = rs.getString("phone");
        User user = new User(name, email, phone);
        user.setId(id);

        return user;
    }

    public User createUser(String name, String email, String phone) throws SQLException {
        PreparedStatement ps = connection
                .prepareStatement("INSERT INTO users (name, email, phone) VALUES (?,?,?) RETURNING *;");

        ps.setString(1, name);
        ps.setString(2, email);
        ps.setString(3, phone);

        ResultSet rs = ps.executeQuery();
        rs.next();
        Long id = rs.getLong("id");

        User newUser = new User(name, email, phone);
        newUser.setId(id);

        return newUser;
    }

}