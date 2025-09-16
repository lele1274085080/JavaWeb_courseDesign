// src/main/java/org/example/projectmanager_system/service/interfaces/TeamService.java
package com.example.projectmanager_system.service.interfaces;

import com.example.projectmanager_system.entity.Project;
import com.example.projectmanager_system.entity.Team;
import com.example.projectmanager_system.entity.TeamMember;
import com.example.projectmanager_system.entity.User;

import java.util.List;

public interface TeamService {
    Team getTeamById(Integer id);
    List<Team> getAllTeams();
    boolean addTeam(Team team);
    boolean updateTeam(Team team);
    boolean deleteTeam(Integer id);
    boolean addMember(TeamMember teamMember);
    boolean removeMember(Integer teamId, Integer userId);
    List<User> getTeamMembers(Integer teamId);
    List<Project> getTeamProjects(Integer teamId);
    Team getTeamByProjectId(Integer projectId);

}
