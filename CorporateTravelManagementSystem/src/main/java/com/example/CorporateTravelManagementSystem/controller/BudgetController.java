package com.example.CorporateTravelManagementSystem.controller;

import com.example.CorporateTravelManagementSystem.dto.ApiResponse;
import com.example.CorporateTravelManagementSystem.dto.request.CreateBudgetRequest;
import com.example.CorporateTravelManagementSystem.dto.response.BudgetResponse;
import com.example.CorporateTravelManagementSystem.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
@Tag(name = "Budget Management", description = "Department travel budget tracking and reporting")
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    @Operation(summary = "Create/seed a budget for a department and financial year")
    public ResponseEntity<ApiResponse<BudgetResponse>> createBudget(
            @Valid @RequestBody CreateBudgetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Budget created", budgetService.createBudget(request)));
    }

    @GetMapping("/department/{department}")
    @Operation(summary = "Get current FY budget for a department")
    public ResponseEntity<ApiResponse<BudgetResponse>> getByDepartment(
            @PathVariable String department) {
        return ResponseEntity.ok(ApiResponse.success("Budget retrieved",
                budgetService.getBudgetByDepartment(department)));
    }

    @GetMapping("/cost-center/{costCenter}")
    @Operation(summary = "Get current FY budget for a cost center")
    public ResponseEntity<ApiResponse<BudgetResponse>> getByCostCenter(
            @PathVariable String costCenter) {
        return ResponseEntity.ok(ApiResponse.success("Budget retrieved",
                budgetService.getBudgetByCostCenter(costCenter)));
    }

    @GetMapping("/utilization")
    @Operation(summary = "Get utilization summary across all departments")
    public ResponseEntity<ApiResponse<List<BudgetResponse>>> getUtilization() {
        return ResponseEntity.ok(ApiResponse.success("Utilization retrieved",
                budgetService.getAllBudgets()));
    }
}
