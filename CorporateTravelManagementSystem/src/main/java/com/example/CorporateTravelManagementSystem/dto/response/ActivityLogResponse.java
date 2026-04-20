package com.example.CorporateTravelManagementSystem.dto.response;

import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityLogResponse {
    private Long id;
    private Long travelRequestId;
    private String action;
    private UserResponse performedBy;
    private TravelStatus oldStatus;
    private TravelStatus newStatus;
    private LocalDateTime timestamp;
}
