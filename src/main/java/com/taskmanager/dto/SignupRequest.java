package com.taskmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.taskmanager.entities.User.Role;

@Data
public class SignupRequest {
    
    @NotNull
    private String username;
    
    @Email
    @NotNull
    private String email;
    
    @NotNull
    private String password;
    
    @NotNull
    private Role role;
}
