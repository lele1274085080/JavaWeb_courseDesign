// src/main/java/org/example/projectmanager_system/service/impl/TaskServiceImpl.java
package com.example.projectmanager_system.service.impl;

import com.example.projectmanager_system.mapper.TaskMapper;
import com.example.projectmanager_system.entity.Task;
import com.example.projectmanager_system.service.interfaces.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskServiceImpl implements TaskService {

    @Autowired
    private TaskMapper taskMapper;

    @Override
    public Task getTaskById(Integer id) {
        return taskMapper.findById(id);
    }

    @Override
    public List<Task> getTasksByProjectId(Integer projectId) {
        return taskMapper.findByProjectId(projectId);
    }

    @Override
    public List<Task> getTasksByAssigneeId(Integer assigneeId) {
        return taskMapper.findByAssigneeId(assigneeId);
    }

    @Override
    public Map<String, Object> getAllTasks(int page, int size) {
        int offset = (page - 1) * size;
        List<Task> tasks = taskMapper.findAll(offset, size);
        int total = taskMapper.getTotalCount();

        Map<String, Object> result = new HashMap<>();
        result.put("tasks", tasks);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    @Override
    public boolean addTask(Task task) {
        task.setCreateTime(new Date());
        task.setUpdateTime(new Date());
        return taskMapper.insert(task) > 0;
    }

    @Override
    public boolean updateTask(Task task) {
        task.setUpdateTime(new Date());
        return taskMapper.update(task) > 0;
    }

    @Override
    public boolean deleteTask(Integer id) {
        return taskMapper.deleteById(id) > 0;
    }
}
