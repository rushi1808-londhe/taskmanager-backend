package com.taskmanager.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.taskmanager.entities.Task;
import com.taskmanager.security.JwtUtil;
import com.taskmanager.services.TaskService;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    
    @Autowired
    private TaskService taskService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/create")
    public ResponseEntity<?> createTask(@RequestBody Task task, @RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.extractUserId(token.substring(7));
        return taskService.createTask(task, userId);
    }
    
    @GetMapping("/all")
    public ResponseEntity<?> getAllTasks() {
        return taskService.getAllTasks();
    }
    
    @GetMapping("/{taskId}")
    public ResponseEntity<?> getTaskById(@PathVariable("taskId") Long taskId) {
        return taskService.getTaskById(taskId);
    }
    
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getTasksByProject(@PathVariable("projectId") Long projectId) {
        return taskService.getTasksByProject(projectId);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getTasksByUser(@PathVariable("userId") Long userId) {
        return taskService.getTasksByUser(userId);
    }
    
    @GetMapping("/mytasks")
    public ResponseEntity<?> getMyTasks(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.extractUserId(token.substring(7));
        return taskService.getTasksByUser(userId);
    }
    
    @GetMapping("/overdue")
    public ResponseEntity<?> getOverdueTasks() {
        return taskService.getOverdueTasks();
    }
    
    @PutMapping("/update/{taskId}")
    public ResponseEntity<?> updateTask(@PathVariable("taskId") Long taskId, @RequestBody Task task) {
        return taskService.updateTask(taskId, task);
    }
    
    @PutMapping("/updateStatus/{taskId}/{status}")
    public ResponseEntity<?> updateTaskStatus(@PathVariable("taskId") Long taskId, @PathVariable("status") String status) {
        return taskService.updateTaskStatus(taskId, status);
    }
    
    @DeleteMapping("/delete/{taskId}")
    public ResponseEntity<?> deleteTask(@PathVariable("taskId") Long taskId) {
        return taskService.deleteTask(taskId);
    }
}
