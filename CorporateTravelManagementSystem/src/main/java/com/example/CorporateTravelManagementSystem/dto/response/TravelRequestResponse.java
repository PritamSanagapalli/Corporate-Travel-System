package com.example.CorporateTravelManagementSystem.dto.response;

import com.example.CorporateTravelManagementSystem.enums.TravelPurpose;
import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import com.example.CorporateTravelManagementSystem.enums.TravelType;
import com.example.CorporateTravelManagementSystem.util.CostEstimatorUtil;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TravelRequestResponse {
    private Long id;
    private String requestNumber;
    private UserResponse employee;
    private TravelType travelType;
    private TravelPurpose purpose;
    private LocalDate fromDate;
    private LocalDate toDate;
    private String fromCity;
    private String toCity;
    private BigDecimal estimatedCost;
    private BigDecimal actualCost;
    private TravelStatus status;
    private List<ApprovalResponse> approvals;
    private List<ItineraryResponse> itineraries;
    private List<ExpenseResponse> expenses;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Policy violation flag from CostEstimator
    private boolean policyViolation;
    private String violationReason;
    private CostEstimatorUtil.CostBreakdown costBreakdown;
}
