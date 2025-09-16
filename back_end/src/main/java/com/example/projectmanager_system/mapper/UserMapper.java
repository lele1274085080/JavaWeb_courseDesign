// src/main/java/org/example/projectmanager_system/mapper/UserMapper.java
package com.example.projectmanager_system.mapper;

import com.example.projectmanager_system.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface UserMapper {
    User findById(Integer id);
    User findByUsername(String username);
    List<User> findAll();
    int insert(User user);
    int update(User user);
    int deleteById(Integer id);
}
