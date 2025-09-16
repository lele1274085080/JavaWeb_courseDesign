// src/main/java/org/example/projectmanager_system/mapper/FileMapper.java
package com.example.projectmanager_system.mapper;

import com.example.projectmanager_system.entity.File;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface FileMapper {
    File findById(Integer id);
    List<File> findByProjectId(Integer projectId);
    int insert(File file);
    int deleteById(Integer id);
}
