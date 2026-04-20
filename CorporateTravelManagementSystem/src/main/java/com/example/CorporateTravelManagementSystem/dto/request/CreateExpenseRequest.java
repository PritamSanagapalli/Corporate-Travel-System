package com.example.CorporateTravelManagementSystem.dto.request;

import com.example.CorporateTravelManagementSystem.enums.ExpenseType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateExpenseRequest {

    @NotNull(message = "Travel request ID is required")
    private Long travelRequestId;

    @NotNull(message = "Expense type is required")
    private ExpenseType expenseType;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    private String receiptUrl;

    @NotNull(message = "Claimant user ID is required")
    private Long claimedById;

    private String remarks;
}
