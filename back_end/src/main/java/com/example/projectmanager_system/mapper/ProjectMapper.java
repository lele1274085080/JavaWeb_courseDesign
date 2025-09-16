// src/main/java/org/example/projectmanager_system/mapper/ProjectMapper.java
package com.example.projectmanager_system.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.example.projectmanager_system.entity.Project;

import java.util.List;
@Mapper
public interface ProjectMapper {
    Project findById(Integer id);
    List<Project> findByCreatorId(Integer creatorId);
    List<Project> findAll(@Param("offset") int offset, @Param("limit") int limit);
    int getTotalCount();
    int insert(Project project);
    int update(Project project);
    int deleteById(Integer id);
    List<Project> findByTeamId(Integer teamId);

}
