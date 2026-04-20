package com.example.CorporateTravelManagementSystem.controller;

import com.example.CorporateTravelManagementSystem.dto.ApiResponse;
import com.example.CorporateTravelManagementSystem.dto.request.CreateUserRequest;
import com.example.CorporateTravelManagementSystem.dto.response.UserResponse;
import com.example.CorporateTravelManagementSystem.enums.UserRole;
import com.example.CorporateTravelManagementSystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "APIs for user creation and management")
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Create a new user with role")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("User retrieved", userService.getUserById(id)));
    }

    @GetMapping
    @Operation(summary = "List all users with optional role/department/costCenter filters")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String costCenter,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Users retrieved",
                userService.getAllUsers(role, department, costCenter, pageable)));
    }

    @GetMapping("/{id}/team")
    @Operation(summary = "Get all employees under a manager")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getTeamByManager(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Team retrieved", userService.getTeamByManager(id)));
    }

    @PutMapping("/{id}/manager/{managerId}")
    @Operation(summary = "Assign a manager to a user")
    public ResponseEntity<ApiResponse<UserResponse>> assignManager(
            @PathVariable Long id, @PathVariable Long managerId) {
        return ResponseEntity.ok(ApiResponse.success("Manager assigned",
                userService.assignManager(id, managerId)));
    }
}
