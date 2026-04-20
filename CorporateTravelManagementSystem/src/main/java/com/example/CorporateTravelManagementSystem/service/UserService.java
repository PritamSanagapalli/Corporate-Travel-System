package com.example.CorporateTravelManagementSystem.service;

import com.example.CorporateTravelManagementSystem.dto.request.CreateUserRequest;
import com.example.CorporateTravelManagementSystem.dto.response.UserResponse;
import com.example.CorporateTravelManagementSystem.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
    UserResponse createUser(CreateUserRequest request);
    UserResponse getUserById(Long id);
    Page<UserResponse> getAllUsers(UserRole role, String department, String costCenter, Pageable pageable);
    List<UserResponse> getTeamByManager(Long managerId);
    UserResponse assignManager(Long userId, Long managerId);
}
