package com.taskmanager.entities;

import java.util.List;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Data
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @Column(unique = true)
    private String username;
    
    @Email
    @NotNull
    @Column(unique = true)
    private String email;
    
    @NotNull
    @JsonIgnore
    private String password;
    
    @Enumerated(EnumType.STRING)
    @NotNull
    private Role role; // ADMIN or MEMBER
    
    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Project> createdProjects;
    
    @ManyToMany(mappedBy = "members")
    @JsonIgnore
    private List<Project> assignedProjects;
    
    @OneToMany(mappedBy = "assignedTo")
    @JsonIgnore
    private List<Task> assignedTasks;
    
    public enum Role {
        ADMIN,
        MEMBER
    }
}
