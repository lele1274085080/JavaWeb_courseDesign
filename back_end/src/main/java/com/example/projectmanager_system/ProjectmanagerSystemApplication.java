package com.example.projectmanager_system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.projectmanager_system.mapper")
public class ProjectmanagerSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProjectmanagerSystemApplication.class, args);
    }
}
