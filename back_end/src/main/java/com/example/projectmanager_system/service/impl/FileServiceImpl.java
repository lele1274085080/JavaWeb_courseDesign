package com.example.projectmanager_system.service.impl;

import com.example.projectmanager_system.mapper.FileMapper;
import com.example.projectmanager_system.entity.File;
import com.example.projectmanager_system.service.interfaces.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private static final String UPLOAD_DIR = "uploads/";

    @Autowired
    private FileMapper fileMapper;

    @Override
    public File getFileById(Integer id) {
        return fileMapper.findById(id);
    }

    @Override
    public List<File> getFilesByProjectId(Integer projectId) {
        return fileMapper.findByProjectId(projectId);
    }

    @Override
    public File uploadFile(MultipartFile multipartFile, Integer projectId, Integer uploaderId) {
        try {
            // 创建上传目录
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 获取原始文件名和扩展名
            String originalFilename = multipartFile.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // 生成新的文件名
            String storedFilename = UUID.randomUUID().toString() + "_" + System.currentTimeMillis() + fileExtension;

            // 保存文件
            Path filePath = uploadPath.resolve(storedFilename);
            Files.copy(multipartFile.getInputStream(), filePath);

            // 创建文件记录
            File file = new File();
            file.setOriginalName(originalFilename);
            file.setStoredName(storedFilename);
            file.setFilePath(UPLOAD_DIR + storedFilename);
            file.setFileSize(multipartFile.getSize());
            file.setFileType(multipartFile.getContentType());
            file.setUploaderId(uploaderId);
            file.setProjectId(projectId);
            file.setUploadTime(new Date());

            // 保存到数据库
            fileMapper.insert(file);

            return file;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public boolean deleteFile(Integer id) {
        File file = fileMapper.findById(id);
        if (file != null) {
            try {
                // 删除物理文件
                Path filePath = Paths.get(file.getFilePath());
                Files.deleteIfExists(filePath);

                // 删除数据库记录
                return fileMapper.deleteById(id) > 0;
            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        }
        return false;
    }


}