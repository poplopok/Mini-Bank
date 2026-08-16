package com.example.minibank.user;

public class UserService {
    private final UserRepository userRepository = new UserRepository();
    private long id = 0;

    public User createUser(String name, String email) {
        User user = new User(name, email);
        user.setId(id);
        id++;
        userRepository.saveUser(user);
        return user;
    }
}
