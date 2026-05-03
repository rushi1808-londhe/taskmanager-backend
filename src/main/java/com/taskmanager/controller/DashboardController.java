package com.taskmanager.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.taskmanager.entities.Task;
import com.taskmanager.repositories.ProjectRepository;
import com.taskmanager.repositories.TaskRepository;
import com.taskmanager.repositories.UserRepository;
import com.taskmanager.security.JwtUtil;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.extractUserId(token.substring(7));
        
        Map<String, Object> stats = new HashMap<>();
        
        // Get user's tasks
        List<Task> userTasks = taskRepository.findByAssignedToId(userId);
        
        // Count by status
        long todoCount = userTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.TODO).count();
        long inProgressCount = userTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.IN_PROGRESS).count();
        long completedCount = userTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.COMPLETED).count();
        
        // Count overdue tasks
        long overdueCount = userTasks.stream()
            .filter(t -> t.getDueDate() != null && 
                        t.getDueDate().isBefore(LocalDateTime.now()) && 
                        t.getStatus() != Task.TaskStatus.COMPLETED)
            .count();
        
        // Get user's projects
        List<?> userProjects = (List<?>) projectRepository.findByMemberId(userId);
        
        stats.put("totalTasks", userTasks.size());
        stats.put("todoTasks", todoCount);
        stats.put("inProgressTasks", inProgressCount);
        stats.put("completedTasks", completedCount);
        stats.put("overdueTasks", overdueCount);
        stats.put("totalProjects", userProjects.size());
        
        return new ResponseEntity<>(stats, HttpStatus.OK);
    }
    
    @GetMapping("/admin/stats")
    public ResponseEntity<?> getAdminDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalUsers = userRepository.count();
        long totalProjects = projectRepository.count();
        long totalTasks = taskRepository.count();
        
        List<Task> allTasks = taskRepository.findAll();
        long todoCount = allTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.TODO).count();
        long inProgressCount = allTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.IN_PROGRESS).count();
        long completedCount = allTasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.COMPLETED).count();
        
        long overdueCount = allTasks.stream()
            .filter(t -> t.getDueDate() != null && 
                        t.getDueDate().isBefore(LocalDateTime.now()) && 
                        t.getStatus() != Task.TaskStatus.COMPLETED)
            .count();
        
        stats.put("totalUsers", totalUsers);
        stats.put("totalProjects", totalProjects);
        stats.put("totalTasks", totalTasks);
        stats.put("todoTasks", todoCount);
        stats.put("inProgressTasks", inProgressCount);
        stats.put("completedTasks", completedCount);
        stats.put("overdueTasks", overdueCount);
        
        return new ResponseEntity<>(stats, HttpStatus.OK);
    }
}
