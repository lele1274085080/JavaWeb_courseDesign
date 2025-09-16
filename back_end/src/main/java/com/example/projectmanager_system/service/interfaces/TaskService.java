// src/main/java/org/example/projectmanager_system/service/interfaces/TaskService.java
package com.example.projectmanager_system.service.interfaces;

import com.example.projectmanager_system.entity.Task;

import java.util.List;
import java.util.Map;

public interface TaskService {
    Task getTaskById(Integer id);
    List<Task> getTasksByProjectId(Integer projectId);
    List<Task> getTasksByAssigneeId(Integer assigneeId);
    Map<String, Object> getAllTasks(int page, int size);
    boolean addTask(Task task);
    boolean updateTask(Task task);
    boolean deleteTask(Integer id);
}
