package com.example.minibank.user;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    final private List<User> users = new ArrayList<>();

    public User saveUser(User user) {
        users.add(user);
        return user;
    }

}