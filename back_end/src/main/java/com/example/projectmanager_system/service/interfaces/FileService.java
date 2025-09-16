// src/main/java/org/example/projectmanager_system/service/interfaces/FileService.java
package com.example.projectmanager_system.service.interfaces;

import com.example.projectmanager_system.entity.File;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {
    File getFileById(Integer id);
    List<File> getFilesByProjectId(Integer projectId);
    File uploadFile(MultipartFile file, Integer projectId, Integer uploaderId);
    boolean deleteFile(Integer id);

}
