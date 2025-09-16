package com.example.projectmanager_system.controller;

import com.example.projectmanager_system.entity.Project;
import com.example.projectmanager_system.entity.Team;
import com.example.projectmanager_system.entity.TeamMember;
import com.example.projectmanager_system.entity.User;
import com.example.projectmanager_system.service.interfaces.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @GetMapping("/{id}")
    public ResponseEntity<Team> getTeamById(@PathVariable Integer id) {
        Team team = teamService.getTeamById(id);
        if (team != null) {
            return ResponseEntity.ok(team);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Team>> getAllTeams() {
        List<Team> teams = teamService.getAllTeams();
        return ResponseEntity.ok(teams);
    }

    @PostMapping
    public ResponseEntity<?> addTeam(@RequestBody Team team) {
        if (teamService.addTeam(team)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTeam(@PathVariable Integer id, @RequestBody Team team) {
        team.setId(id);
        if (teamService.updateTeam(team)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTeam(@PathVariable Integer id) {
        if (teamService.deleteTeam(id)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{teamId}/members")
    public ResponseEntity<List<User>> getTeamMembers(@PathVariable Integer teamId) {
        Team team = teamService.getTeamById(teamId);
        if (team == null) {
            return ResponseEntity.notFound().build();
        }

        List<User> members = teamService.getTeamMembers(teamId);
        return ResponseEntity.ok(members);
    }

    @PostMapping("/{teamId}/members")
    public ResponseEntity<?> addMember(@PathVariable Integer teamId, @RequestBody Map<String, Object> request) {
        Integer userId = (Integer) request.get("userId");
        String role = (String) request.get("role");

        if (userId == null) {
            return ResponseEntity.badRequest().body("User ID is required");
        }

        TeamMember teamMember = new TeamMember();
        teamMember.setTeamId(teamId);
        teamMember.setUserId(userId);

        // 如果提供了角色，设置角色
        if (role != null) {
            teamMember.setRole(role);
        }

        if (teamService.addMember(teamMember)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{teamId}/projects")
    public ResponseEntity<List<Project>> getTeamProjects(@PathVariable Integer teamId) {
        Team team = teamService.getTeamById(teamId);
        if (team == null) {
            return ResponseEntity.notFound().build();
        }

        // 通过服务层获取团队项目，而不是直接依赖 repository
        List<Project> projects = teamService.getTeamProjects(teamId);
        return ResponseEntity.ok(projects);
    }


    @DeleteMapping("/{teamId}/members/{userId}")
    public ResponseEntity<?> removeMember(@PathVariable Integer teamId, @PathVariable Integer userId) {
        if (teamService.removeMember(teamId, userId)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }
}
