package com.example.projectmanager_system.controller;

import com.google.code.kaptcha.Producer;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CaptchaController {

    @Autowired
    private Producer captchaProducer;

    /**
     * 生成验证码图片
     */
    @GetMapping("/captcha")
    public void generateCaptcha(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 清除浏览器缓存
        response.setDateHeader("Expires", 0);
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.addHeader("Cache-Control", "post-check=0, pre-check=0");
        response.setHeader("Pragma", "no-cache");
        response.setContentType("image/jpeg");

        // 生成验证码文本
        String capText = captchaProducer.createText();

        // 将验证码存入session
        HttpSession session = request.getSession();
        session.setAttribute("captcha", capText);

        // 创建验证码图片
        BufferedImage bi = captchaProducer.createImage(capText);

        // 输出图片
        ServletOutputStream out = response.getOutputStream();
        ImageIO.write(bi, "jpg", out);
        try {
            out.flush();
        } finally {
            out.close();
        }
    }

    /**
     * 验证验证码
     */
    @PostMapping("/verify-captcha")
    public ResponseEntity<Map<String, Object>> verifyCaptcha(
            @RequestBody Map<String, String> params,
            HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();

        try {
            String captchaInput = params.get("captchaInput");
            String sessionCaptcha = (String) request.getSession().getAttribute("captcha");

            if (sessionCaptcha != null && sessionCaptcha.equalsIgnoreCase(captchaInput)) {
                response.put("success", true);
                response.put("message", "验证码正确");
                response.put("code", 200);
            } else {
                response.put("success", false);
                response.put("message", "验证码错误");
                response.put("code", 400);
            }

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "验证码验证失败：" + e.getMessage());
            response.put("code", 500);
            return ResponseEntity.status(500).body(response);
        }
    }
}