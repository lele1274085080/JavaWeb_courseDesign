// src/main/java/org/example/projectmanager_system/service/impl/TeamServiceImpl.java
package com.example.projectmanager_system.service.impl;

import com.example.projectmanager_system.mapper.ProjectMapper;
import com.example.projectmanager_system.mapper.TeamMapper;
import com.example.projectmanager_system.mapper.TeamMemberMapper;
import com.example.projectmanager_system.mapper.UserMapper;
import com.example.projectmanager_system.entity.Project;
import com.example.projectmanager_system.entity.Team;
import com.example.projectmanager_system.entity.TeamMember;
import com.example.projectmanager_system.entity.User;
import com.example.projectmanager_system.service.interfaces.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class TeamServiceImpl implements TeamService {

    @Autowired
    private TeamMapper teamMapper;

    @Autowired
    private TeamMemberMapper teamMemberMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProjectMapper projectMapper;


    @Override
    public Team getTeamById(Integer id) {
        return teamMapper.findById(id);
    }

    @Override
    public List<Team> getAllTeams() {
        return teamMapper.findAll();
    }

    @Override
    public boolean addTeam(Team team) {
        team.setCreateTime(new Date());
        team.setUpdateTime(new Date());
        return teamMapper.insert(team) > 0;
    }

    @Override
    public boolean updateTeam(Team team) {
        team.setUpdateTime(new Date());
        return teamMapper.update(team) > 0;
    }

    @Override
    public boolean deleteTeam(Integer id) {
        return teamMapper.deleteById(id) > 0;
    }

    @Override
    public boolean addMember(TeamMember teamMember) {
        teamMember.setJoinTime(new Date());
        return teamMemberMapper.insert(teamMember) > 0;
    }

    @Override
    public boolean removeMember(Integer teamId, Integer userId) {
        return teamMemberMapper.deleteByTeamIdAndUserId(teamId, userId) > 0;
    }

    @Override
    public List<User> getTeamMembers(Integer teamId) {
        List<TeamMember> teamMembers = teamMemberMapper.findByTeamId(teamId);
        List<User> members = new ArrayList<>();

        for (TeamMember member : teamMembers) {
            User user = userMapper.findById(member.getUserId());
            if (user != null) {
                members.add(user);
            }
        }

        return members;
    }

    @Override
    public List<Project> getTeamProjects(Integer teamId) {
        return projectMapper.findByTeamId(teamId);
    }

    @Override
    public Team getTeamByProjectId(Integer projectId) {
        return teamMapper.findByProjectId(projectId);
    }
}
