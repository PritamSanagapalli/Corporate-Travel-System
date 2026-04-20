package com.example.CorporateTravelManagementSystem.controller;

import com.example.CorporateTravelManagementSystem.dto.ApiResponse;
import com.example.CorporateTravelManagementSystem.dto.request.CreateExpenseRequest;
import com.example.CorporateTravelManagementSystem.dto.request.ExpenseActionRequest;
import com.example.CorporateTravelManagementSystem.dto.response.ExpenseResponse;
import com.example.CorporateTravelManagementSystem.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
@Tag(name = "Expenses", description = "Travel expense submission and reconciliation")
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    @Operation(summary = "Submit a travel expense")
    public ResponseEntity<ApiResponse<ExpenseResponse>> submitExpense(
            @Valid @RequestBody CreateExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Expense submitted", expenseService.submitExpense(request)));
    }

    @GetMapping("/travel-request/{requestId}")
    @Operation(summary = "Get all expenses for a travel request")
    public ResponseEntity<ApiResponse<List<ExpenseResponse>>> getByRequest(
            @PathVariable Long requestId) {
        return ResponseEntity.ok(ApiResponse.success("Expenses retrieved",
                expenseService.getExpensesByRequest(requestId)));
    }

    @PutMapping("/{id}/verify")
    @Operation(summary = "Finance verifies an expense (PENDING → VERIFIED)")
    public ResponseEntity<ApiResponse<ExpenseResponse>> verify(
            @PathVariable Long id, @RequestBody ExpenseActionRequest action) {
        return ResponseEntity.ok(ApiResponse.success("Expense verified",
                expenseService.verifyExpense(id, action)));
    }

    @PutMapping("/{id}/reimburse")
    @Operation(summary = "Finance marks an expense as REIMBURSED")
    public ResponseEntity<ApiResponse<ExpenseResponse>> reimburse(
            @PathVariable Long id, @RequestBody ExpenseActionRequest action) {
        return ResponseEntity.ok(ApiResponse.success("Expense reimbursed",
                expenseService.reimburseExpense(id, action)));
    }

    @PutMapping("/{id}/reject")
    @Operation(summary = "Finance rejects an expense")
    public ResponseEntity<ApiResponse<ExpenseResponse>> reject(
            @PathVariable Long id, @RequestBody ExpenseActionRequest action) {
        return ResponseEntity.ok(ApiResponse.success("Expense rejected",
                expenseService.rejectExpense(id, action)));
    }
}
