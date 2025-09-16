// src/main/java/org/example/projectmanager_system/service/interfaces/ProjectService.java
package com.example.projectmanager_system.service.interfaces;

import com.example.projectmanager_system.entity.Project;

import java.util.List;
import java.util.Map;

public interface ProjectService {
    Project getProjectById(Integer id);
    List<Project> getProjectsByCreatorId(Integer creatorId);
    Map<String, Object> getAllProjects(int page, int size);
    boolean addProject(Project project);
    boolean updateProject(Project project);
    boolean deleteProject(Integer id);

}
