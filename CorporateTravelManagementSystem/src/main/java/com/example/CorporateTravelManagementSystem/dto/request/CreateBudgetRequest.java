package com.example.CorporateTravelManagementSystem.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CreateBudgetRequest {

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Cost center is required")
    private String costCenter;

    @NotNull(message = "Financial year is required")
    private Integer financialYear;

    @NotNull(message = "Total allocated budget is required")
    @DecimalMin(value = "1.00", message = "Allocated budget must be positive")
    private BigDecimal totalAllocated;
}
