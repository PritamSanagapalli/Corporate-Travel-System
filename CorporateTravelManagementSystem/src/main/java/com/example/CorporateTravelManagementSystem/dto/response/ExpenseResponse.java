package com.example.CorporateTravelManagementSystem.dto.response;

import com.example.CorporateTravelManagementSystem.enums.ExpenseStatus;
import com.example.CorporateTravelManagementSystem.enums.ExpenseType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExpenseResponse {
    private Long id;
    private Long travelRequestId;
    private ExpenseType expenseType;
    private BigDecimal amount;
    private String receiptUrl;
    private UserResponse claimedBy;
    private ExpenseStatus status;
    private UserResponse verifiedBy;
    private String remarks;
}
