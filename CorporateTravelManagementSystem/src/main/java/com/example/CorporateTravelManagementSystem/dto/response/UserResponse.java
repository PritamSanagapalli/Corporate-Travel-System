package com.example.CorporateTravelManagementSystem.dto.response;

import com.example.CorporateTravelManagementSystem.enums.UserRole;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private UserRole role;
    private String department;
    private String costCenter;
    private Long managerId;
    private String managerName;
    private LocalDateTime createdAt;
}
