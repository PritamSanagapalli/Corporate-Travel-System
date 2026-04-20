package com.example.CorporateTravelManagementSystem.dto.response;

import com.example.CorporateTravelManagementSystem.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private Long userId;
    private String name;
    private String email;
    private UserRole role;
    private String department;
    private String costCenter;
    private Long managerId;
}
