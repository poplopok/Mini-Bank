package com.example.minibank.user;

import java.sql.SQLException;

public class UserService {
  private final UserRepository userRepository;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public User getUserById(Long id) throws SQLException {

    User user = userRepository.getUserById(id);

    return user;
  }

  public User createUser(String name, String email, String phone) throws SQLException {
    User user = userRepository.createUser(name, email, phone);

    return user;
  }

}