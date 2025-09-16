package com.example.projectmanager_system.service.impl;

import com.example.projectmanager_system.mapper.ProjectMapper;
import com.example.projectmanager_system.entity.Project;
import com.example.projectmanager_system.service.interfaces.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ProjectServiceImpl implements ProjectService {

    @Autowired
    private ProjectMapper projectMapper;

    @Override
    public Project getProjectById(Integer id) {
        return projectMapper.findById(id);
    }

    @Override
    public List<Project> getProjectsByCreatorId(Integer creatorId) {
        return projectMapper.findByCreatorId(creatorId);
    }

    @Override
    public Map<String, Object> getAllProjects(int page, int size) {
        int offset = (page - 1) * size;
        List<Project> projects = projectMapper.findAll(offset, size);
        int total = projectMapper.getTotalCount();

        Map<String, Object> result = new HashMap<>();
        result.put("projects", projects);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);

        return result;
    }

    @Override
    public boolean addProject(Project project) {
        // 确保startDate不为null
        if (project.getStartDate() == null) {
            project.setStartDate(new Date());
        }

        // 确保endDate不为null
        if (project.getEndDate() == null) {
            // 设置默认结束日期为30天后
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, 30);
            project.setEndDate(calendar.getTime());
        }

        // 确保creator_id不为null
        if (project.getCreatorId() == null) {
            // 设置默认创建者ID为1（假设ID为1的用户是系统管理员）
            project.setCreatorId(1);
        }

        project.setCreateTime(new Date());
        project.setUpdateTime(new Date());
        return projectMapper.insert(project) > 0;
    }

    @Override
    public boolean updateProject(Project project) {
        // 确保startDate不为null
        if (project.getStartDate() == null) {
            project.setStartDate(new Date());
        }

        // 确保endDate不为null
        if (project.getEndDate() == null) {
            // 设置默认结束日期为30天后
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, 30);
            project.setEndDate(calendar.getTime());
        }

        project.setUpdateTime(new Date());
        return projectMapper.update(project) > 0;
    }

    @Override
    public boolean deleteProject(Integer id) {
        return projectMapper.deleteById(id) > 0;
    }


}
