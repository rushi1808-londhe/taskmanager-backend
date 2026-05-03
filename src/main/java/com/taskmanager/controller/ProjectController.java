package com.taskmanager.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.taskmanager.entities.Project;
import com.taskmanager.security.JwtUtil;
import com.taskmanager.services.ProjectService;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    
    @Autowired
    private ProjectService projectService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/create")
    public ResponseEntity<?> createProject(@RequestBody Project project, @RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.extractUserId(token.substring(7));
        return projectService.createProject(project, userId);
    }
    
    @GetMapping("/all")
    public ResponseEntity<?> getAllProjects() {
        return projectService.getAllProjects();
    }
    
    @GetMapping("/{projectId}")
    public ResponseEntity<?> getProjectById(@PathVariable("projectId") Long projectId) {
        return projectService.getProjectById(projectId);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getProjectsByUser(@PathVariable("userId") Long userId) {
        return projectService.getProjectsByUser(userId);
    }
    
    @GetMapping("/myprojects")
    public ResponseEntity<?> getMyProjects(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.extractUserId(token.substring(7));
        return projectService.getProjectsByUser(userId);
    }
    
    @PutMapping("/update/{projectId}")
    public ResponseEntity<?> updateProject(@PathVariable("projectId") Long projectId, @RequestBody Project project) {
        return projectService.updateProject(projectId, project);
    }
    
    @PutMapping("/{projectId}/addMember/{memberId}")
    public ResponseEntity<?> addMemberToProject(@PathVariable("projectId") Long projectId, @PathVariable("memberId") Long memberId) {
        return projectService.addMemberToProject(projectId, memberId);
    }
    
    @DeleteMapping("/delete/{projectId}")
    public ResponseEntity<?> deleteProject(@PathVariable("projectId") Long projectId) {
        return projectService.deleteProject(projectId);
    }
}
