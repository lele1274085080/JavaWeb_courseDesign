// src/main/java/org/example/projectmanager_system/service/interfaces/UserService.java
package com.example.projectmanager_system.service.interfaces;

import com.example.projectmanager_system.entity.User;

import java.util.List;

public interface UserService {
    User getUserById(Integer id);
    User getUserByUsername(String username);
    List<User> getAllUsers();
    boolean addUser(User user);
    boolean updateUser(User user);
    boolean deleteUser(Integer id);
    User login(String username, String password);
}
