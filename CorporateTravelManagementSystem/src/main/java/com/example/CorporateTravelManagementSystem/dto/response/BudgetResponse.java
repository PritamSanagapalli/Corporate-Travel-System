package com.example.CorporateTravelManagementSystem.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetResponse {
    private Long id;
    private String department;
    private String costCenter;
    private Integer financialYear;
    private BigDecimal totalAllocated;
    private BigDecimal totalUtilized;
    private BigDecimal remainingBalance;
    private BigDecimal utilizationPercent;
}
