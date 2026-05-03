package com.taskmanager.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.taskmanager.entities.Project;
import com.taskmanager.entities.Task;
import com.taskmanager.entities.User;
import com.taskmanager.repositories.ProjectRepository;
import com.taskmanager.repositories.TaskRepository;
import com.taskmanager.repositories.UserRepository;

@Service
public class TaskService {
    
    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public ResponseEntity<?> createTask(Task task, Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            return new ResponseEntity<>("User not found", HttpStatus.NOT_FOUND);
        }
        
        if (task.getProject() != null && task.getProject().getId() != null) {
            Optional<Project> project = projectRepository.findById(task.getProject().getId());
            if (project.isEmpty()) {
                return new ResponseEntity<>("Project not found", HttpStatus.NOT_FOUND);
            }
            task.setProject(project.get());
        }
        
        if (task.getAssignedTo() != null && task.getAssignedTo().getId() != null) {
            Optional<User> assignedUser = userRepository.findById(task.getAssignedTo().getId());
            if (assignedUser.isEmpty()) {
                return new ResponseEntity<>("Assigned user not found", HttpStatus.NOT_FOUND);
            }
            task.setAssignedTo(assignedUser.get());
        }
        
        task.setCreatedBy(user.get());
        Task savedTask = taskRepository.save(task);
        return new ResponseEntity<>(savedTask, HttpStatus.CREATED);
    }
    
    public ResponseEntity<?> getAllTasks() {
        List<Task> tasks = taskRepository.findAll();
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }
    
    public ResponseEntity<?> getTaskById(Long taskId) {
        Optional<Task> task = taskRepository.findById(taskId);
        if (task.isEmpty()) {
            return new ResponseEntity<>("Task not found with id " + taskId, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(task.get(), HttpStatus.OK);
    }
    
    public ResponseEntity<?> getTasksByProject(Long projectId) {
        List<Task> tasks = taskRepository.findByProjectId(projectId);
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }
    
    public ResponseEntity<?> getTasksByUser(Long userId) {
        List<Task> tasks = taskRepository.findByAssignedToId(userId);
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }
    
    public ResponseEntity<?> getOverdueTasks() {
        List<Task> tasks = taskRepository.findOverdueTasks(LocalDateTime.now());
        return new ResponseEntity<>(tasks, HttpStatus.OK);
    }
    
    public ResponseEntity<?> updateTask(Long taskId, Task task) {
        Optional<Task> existingTask = taskRepository.findById(taskId);
        if (existingTask.isEmpty()) {
            return new ResponseEntity<>("Task not found with id " + taskId, HttpStatus.NOT_FOUND);
        }
        
        existingTask.get().setTaskName(task.getTaskName());
        existingTask.get().setDescription(task.getDescription());
        existingTask.get().setStatus(task.getStatus());
        existingTask.get().setPriority(task.getPriority());
        existingTask.get().setDueDate(task.getDueDate());
        
        if (task.getAssignedTo() != null && task.getAssignedTo().getId() != null) {
            Optional<User> assignedUser = userRepository.findById(task.getAssignedTo().getId());
            if (assignedUser.isPresent()) {
                existingTask.get().setAssignedTo(assignedUser.get());
            }
        }
        
        Task updatedTask = taskRepository.save(existingTask.get());
        return new ResponseEntity<>(updatedTask, HttpStatus.OK);
    }
    
    public ResponseEntity<?> updateTaskStatus(Long taskId, String status) {
        Optional<Task> existingTask = taskRepository.findById(taskId);
        if (existingTask.isEmpty()) {
            return new ResponseEntity<>("Task not found with id " + taskId, HttpStatus.NOT_FOUND);
        }
        
        try {
            Task.TaskStatus taskStatus = Task.TaskStatus.valueOf(status);
            existingTask.get().setStatus(taskStatus);
            Task updatedTask = taskRepository.save(existingTask.get());
            return new ResponseEntity<>(updatedTask, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Invalid status value", HttpStatus.BAD_REQUEST);
        }
    }
    
    public ResponseEntity<?> deleteTask(Long taskId) {
        Optional<Task> task = taskRepository.findById(taskId);
        if (task.isEmpty()) {
            return new ResponseEntity<>("Task not found with id " + taskId, HttpStatus.NOT_FOUND);
        }
        
        taskRepository.delete(task.get());
        return new ResponseEntity<>("Task deleted successfully", HttpStatus.OK);
    }
}
