// src/main/java/org/example/projectmanager_system/controller/ProjectController.java
package com.example.projectmanager_system.controller;

import com.example.projectmanager_system.entity.Project;
import com.example.projectmanager_system.entity.Team;
import com.example.projectmanager_system.service.interfaces.ProjectService;
import com.example.projectmanager_system.service.interfaces.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TeamService teamService;


    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Integer id) {
        Project project = projectService.getProjectById(id);
        if (project != null) {
            return ResponseEntity.ok(project);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/creator/{creatorId}")
    public ResponseEntity<List<Project>> getProjectsByCreatorId(@PathVariable Integer creatorId) {
        return ResponseEntity.ok(projectService.getProjectsByCreatorId(creatorId));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllProjects(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(projectService.getAllProjects(page, size));
    }

    @GetMapping("/{projectId}/team")
    public ResponseEntity<Team> getProjectTeam(@PathVariable Integer projectId) {
        try {
            Project project = projectService.getProjectById(projectId);
            if (project == null) {
                return ResponseEntity.notFound().build();
            }

            // 通过关联表查询项目关联的团队
            Team team = teamService.getTeamByProjectId(projectId);
            if (team == null) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(team);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> addProject(@RequestBody Project project) {
        try {
            if (projectService.addProject(project)) {
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.badRequest().body("Failed to add project");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Integer id, @RequestBody Project project) {
        project.setId(id);
        if (projectService.updateProject(project)) {
            Project updatedProject = projectService.getProjectById(id);
            return ResponseEntity.ok(updatedProject);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Integer id) {
        if (projectService.deleteProject(id)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().build();
        }
    }


}


