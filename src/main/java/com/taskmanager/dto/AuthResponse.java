package com.taskmanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import com.taskmanager.entities.User.Role;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Long userId;
    private String username;
    private String email;
    private Role role;
}
