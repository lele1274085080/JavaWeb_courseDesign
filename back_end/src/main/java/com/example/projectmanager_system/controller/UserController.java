// src/main/java/org/example/projectmanager_system/controller/UserController.java
package com.example.projectmanager_system.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import com.example.projectmanager_system.entity.User;
import com.example.projectmanager_system.service.interfaces.UserService;
import com.example.projectmanager_system.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Integer id) {
        User user = userService.getUserById(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping
    public ResponseEntity<?> addUser(@RequestBody User user) {
        if (userService.addUser(user)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Integer id, @RequestBody User user) {
        user.setId(id);
        if (userService.updateUser(user)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        if (userService.deleteUser(id)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginForm, HttpServletRequest request) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        String captchaInput = loginForm.get("captcha");

        // 验证验证码
        HttpSession session = request.getSession();
        String sessionCaptcha = (String) session.getAttribute("captcha");

        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captchaInput)) {
            return ResponseEntity.badRequest().body("验证码错误");
        }

        // 验证码正确，继续登录流程
        User user = userService.login(username, password);
        if (user != null) {
            String token = JwtUtil.generateToken(user);
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", user);
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body("用户名或密码错误");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, Object> registerForm, HttpServletRequest request) {
        // 提取用户信息和验证码
        String captchaInput = (String) registerForm.get("captcha");

        // 验证验证码
        HttpSession session = request.getSession();
        String sessionCaptcha = (String) session.getAttribute("captcha");

        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captchaInput)) {
            return ResponseEntity.badRequest().body("验证码错误");
        }

        // 验证码正确，继续注册流程
        User user = new User();
        user.setUsername((String) registerForm.get("username"));
        user.setPassword((String) registerForm.get("password"));
        user.setEmail((String) registerForm.get("email"));
        user.setRole((String) registerForm.get("role"));

        if (userService.addUser(user)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().body("注册失败，用户名可能已存在");
        }
    }

}
