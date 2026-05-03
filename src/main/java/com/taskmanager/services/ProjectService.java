package com.taskmanager.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.taskmanager.entities.Project;
import com.taskmanager.entities.User;
import com.taskmanager.repositories.ProjectRepository;
import com.taskmanager.repositories.UserRepository;

@Service
public class ProjectService {
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public ResponseEntity<?> createProject(Project project, Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
        }
        
        project.setCreatedBy(user.get());
        
        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }
        project.getMembers().add(user.get());
        
        Project savedProject = projectRepository.save(project);
        return new ResponseEntity<>(savedProject, HttpStatus.CREATED);
    }
    
    public ResponseEntity<?> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        return new ResponseEntity<>(projects, HttpStatus.OK);
    }
    
    public ResponseEntity<?> getProjectById(Long projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        if (project.isEmpty()) {
            return new ResponseEntity<>("Project not found with id " + projectId, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(project.get(), HttpStatus.OK);
    }
    
    public ResponseEntity<?> getProjectsByUser(Long userId) {
        List<Project> createdProjects = projectRepository.findByCreatedById(userId);
        List<Project> memberProjects = projectRepository.findByMemberId(userId);
        
        List<Project> allProjects = new ArrayList<>();
        allProjects.addAll(createdProjects);
        
        for (Project project : memberProjects) {
            if (!allProjects.contains(project)) {
                allProjects.add(project);
            }
        }
        
        return new ResponseEntity<>(allProjects, HttpStatus.OK);
    }
    
    public ResponseEntity<?> updateProject(Long projectId, Project project) {
        Optional<Project> existingProject = projectRepository.findById(projectId);
        if (existingProject.isEmpty()) {
            return new ResponseEntity<>("Project not found with id " + projectId, HttpStatus.NOT_FOUND);
        }
        
        existingProject.get().setProjectName(project.getProjectName());
        existingProject.get().setDescription(project.getDescription());
        
        Project updatedProject = projectRepository.save(existingProject.get());
        return new ResponseEntity<>(updatedProject, HttpStatus.OK);
    }
    
    public ResponseEntity<?> addMemberToProject(Long projectId, Long memberId) {
        Optional<Project> project = projectRepository.findById(projectId);
        if (project.isEmpty()) {
            return new ResponseEntity<>("Project not found with id " + projectId, HttpStatus.NOT_FOUND);
        }
        
        Optional<User> user = userRepository.findById(memberId);
        if (user.isEmpty()) {
            return new ResponseEntity<>("User not found with id " + memberId, HttpStatus.NOT_FOUND);
        }
        
        if (!project.get().getMembers().contains(user.get())) {
            project.get().getMembers().add(user.get());
            projectRepository.save(project.get());
        }
        
        return new ResponseEntity<>("Member added successfully", HttpStatus.OK);
    }
    
    public ResponseEntity<?> deleteProject(Long projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        if (project.isEmpty()) {
            return new ResponseEntity<>("Project not found with id " + projectId, HttpStatus.NOT_FOUND);
        }
        
        projectRepository.delete(project.get());
        return new ResponseEntity<>("Project deleted successfully", HttpStatus.OK);
    }
}
