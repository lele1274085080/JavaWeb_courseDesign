package com.example.projectmanager_system.controller;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.example.projectmanager_system.entity.File;
import com.example.projectmanager_system.service.interfaces.FileService;
import com.example.projectmanager_system.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileService fileService;

    /**
     * 获取项目文件列表
     */
    @GetMapping("/project/{projectId}")
    public ResponseEntity<Map<String, Object>> getProjectFiles(@PathVariable Integer projectId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<File> files = fileService.getFilesByProjectId(projectId);
            response.put("success", true);
            response.put("data", files);
            response.put("message", "获取文件列表成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取文件列表失败：" + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 文件上传
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("projectId") Integer projectId,
            HttpServletRequest request) {

        Map<String, Object> response = new HashMap<>();

        // 从请求头获取token
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.put("success", false);
            response.put("message", "未授权访问");
            return ResponseEntity.status(401).body(response);
        }

        String token = authHeader.substring(7);

        try {
            // 从token中提取用户信息
            Claims claims = JwtUtil.extractAllClaims(token);
            Integer userId = Integer.parseInt(claims.get("id").toString());

            File uploadedFile = fileService.uploadFile(file, projectId, userId);
            if (uploadedFile != null) {
                response.put("success", true);
                response.put("data", uploadedFile);
                response.put("message", "文件上传成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "文件上传失败");
                return ResponseEntity.status(400).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "无效的令牌：" + e.getMessage());
            return ResponseEntity.status(401).body(response);
        }
    }

    /**
     * 文件下载
     */
    @GetMapping("/{id}/download")
    public void downloadFile(@PathVariable("id") Integer id, HttpServletResponse response) throws IOException {
        File file = fileService.getFileById(id);
        if (file == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
            return;
        }

        java.io.File fileObj = new java.io.File(file.getFilePath());
        if (!fileObj.exists()) {
            fileObj = new java.io.File(System.getProperty("user.dir"), file.getFilePath());
            if (!fileObj.exists()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "文件不存在");
                return;
            }
        }

        // 确保文件名有正确扩展名
        String originalName = file.getOriginalName();
        if (!originalName.toLowerCase().contains(".")) {
            if ("image/png".equals(file.getFileType())) {
                originalName += ".png";
            }
        }

        // 设置响应头
        response.setContentType(file.getFileType());
        response.setContentLength((int) fileObj.length());
        response.setHeader("Content-Disposition", "attachment; filename=\"" + originalName + "\"");

        // 复制文件内容到响应输出流
        try (FileInputStream in = new FileInputStream(fileObj);
             OutputStream out = response.getOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteFile(@PathVariable Integer id, HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();

        // 验证权限
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.put("success", false);
            response.put("message", "未授权访问");
            return ResponseEntity.status(401).body(response);
        }

        String token = authHeader.substring(7);

        try {
            // 从token中提取用户信息
            Claims claims = JwtUtil.extractAllClaims(token);
            String role = claims.get("role").toString();
            Integer userId = Integer.parseInt(claims.get("id").toString());

            // 获取文件信息
            File file = fileService.getFileById(id);
            if (file == null) {
                response.put("success", false);
                response.put("message", "文件不存在");
                return ResponseEntity.status(404).body(response);
            }

            // 检查权限：只有管理员或文件上传者可以删除
            if ("ADMIN".equals(role) || userId.equals(file.getUploaderId())) {
                if (fileService.deleteFile(id)) {
                    response.put("success", true);
                    response.put("message", "删除文件成功");
                    return ResponseEntity.ok(response);
                } else {
                    response.put("success", false);
                    response.put("message", "删除文件失败");
                    return ResponseEntity.status(500).body(response);
                }
            } else {
                response.put("success", false);
                response.put("message", "没有权限删除此文件");
                return ResponseEntity.status(403).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "无效的令牌：" + e.getMessage());
            return ResponseEntity.status(401).body(response);
        }
    }
}