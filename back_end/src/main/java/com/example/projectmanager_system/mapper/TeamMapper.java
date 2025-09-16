// src/main/java/org/example/projectmanager_system/mapper/TeamMapper.java
package com.example.projectmanager_system.mapper;

import com.example.projectmanager_system.entity.Project;
import com.example.projectmanager_system.entity.Team;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
@Mapper
public interface TeamMapper {
    Team findById(Integer id);
    List<Team> findAll();
    int insert(Team team);
    int update(Team team);
    int deleteById(Integer id);
    List<Project> findProjectsByTeamId(Integer teamId);
    Team findByProjectId(Integer projectId);

}
