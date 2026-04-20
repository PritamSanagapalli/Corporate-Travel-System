package com.example.CorporateTravelManagementSystem.dto.response;

import com.example.CorporateTravelManagementSystem.enums.ApprovalStatus;
import com.example.CorporateTravelManagementSystem.enums.ApproverType;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApprovalResponse {
    private Long id;
    private Long travelRequestId;
    private ApproverType approverType;
    private UserResponse approver;
    private ApprovalStatus status;
    private String remarks;
    private LocalDateTime approvedAt;
}
