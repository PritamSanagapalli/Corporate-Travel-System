package com.example.CorporateTravelManagementSystem.service.impl;

import com.example.CorporateTravelManagementSystem.dto.request.CreateUserRequest;
import com.example.CorporateTravelManagementSystem.dto.response.UserResponse;
import com.example.CorporateTravelManagementSystem.entity.User;
import com.example.CorporateTravelManagementSystem.enums.UserRole;
import com.example.CorporateTravelManagementSystem.exception.BusinessRuleViolationException;
import com.example.CorporateTravelManagementSystem.exception.ResourceNotFoundException;
import com.example.CorporateTravelManagementSystem.mapper.EntityMapper;
import com.example.CorporateTravelManagementSystem.repository.UserRepository;
import com.example.CorporateTravelManagementSystem.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EntityMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        // Business rule: unique email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleViolationException("Email already in use: " + request.getEmail());
        }

        // Business rule: managerId ≠ the new user's own ID (can't self-manage at creation)
        // We validate managerId exists if provided
        if (request.getManagerId() != null) {
            User manager = userRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager", request.getManagerId()));
            if (manager.getRole() != UserRole.MANAGER && manager.getRole() != UserRole.ADMIN) {
                throw new BusinessRuleViolationException(
                        "Assigned manager must have MANAGER or ADMIN role, got: " + manager.getRole());
            }
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(
                        request.getPassword() != null ? request.getPassword() : "Password@123"
                ))
                .role(request.getRole())
                .department(request.getDepartment())
                .costCenter(request.getCostCenter())
                .managerId(request.getManagerId())
                .build();

        User saved = userRepository.save(user);
        log.info("Created user: {} [{}]", saved.getEmail(), saved.getRole());
        return enrichWithManagerName(mapper.toUserResponse(saved));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return enrichWithManagerName(mapper.toUserResponse(user));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(UserRole role, String department, String costCenter, Pageable pageable) {
        return userRepository.findByFilters(role, department, costCenter, pageable)
                .map(u -> enrichWithManagerName(mapper.toUserResponse(u)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getTeamByManager(Long managerId) {
        userRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", managerId));
        return userRepository.findByManagerId(managerId).stream()
                .map(u -> enrichWithManagerName(mapper.toUserResponse(u)))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse assignManager(Long userId, Long managerId) {
        if (userId.equals(managerId)) {
            throw new BusinessRuleViolationException("A user cannot be their own manager");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        User manager = userRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager", managerId));
        if (manager.getRole() != UserRole.MANAGER && manager.getRole() != UserRole.ADMIN) {
            throw new BusinessRuleViolationException("Target user is not a MANAGER or ADMIN");
        }
        user.setManagerId(managerId);
        User saved = userRepository.save(user);
        log.info("Assigned manager {} to user {}", managerId, userId);
        return enrichWithManagerName(mapper.toUserResponse(saved));
    }

    private UserResponse enrichWithManagerName(UserResponse response) {
        if (response.getManagerId() != null) {
            userRepository.findById(response.getManagerId())
                    .ifPresent(m -> response.setManagerName(m.getName()));
        }
        return response;
    }
}
