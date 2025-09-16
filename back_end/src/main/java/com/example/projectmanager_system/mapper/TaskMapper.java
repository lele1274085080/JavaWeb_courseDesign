// src/main/java/org/example/projectmanager_system/mapper/TaskMapper.java
package com.example.projectmanager_system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.example.projectmanager_system.entity.Task;

import java.util.List;
@Mapper
public interface TaskMapper {
    Task findById(Integer id);
    List<Task> findByProjectId(Integer projectId);
    List<Task> findByAssigneeId(Integer assigneeId);
    List<Task> findAll(@Param("offset") int offset, @Param("limit") int limit);
    int getTotalCount();
    int insert(Task task);
    int update(Task task);
    int deleteById(Integer id);
}
