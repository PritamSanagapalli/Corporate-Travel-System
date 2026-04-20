package com.example.CorporateTravelManagementSystem.service;

import com.example.CorporateTravelManagementSystem.dto.request.CreateExpenseRequest;
import com.example.CorporateTravelManagementSystem.dto.request.ExpenseActionRequest;
import com.example.CorporateTravelManagementSystem.dto.response.ExpenseResponse;

import java.util.List;

public interface ExpenseService {
    ExpenseResponse submitExpense(CreateExpenseRequest request);
    List<ExpenseResponse> getExpensesByRequest(Long requestId);
    ExpenseResponse verifyExpense(Long expenseId, ExpenseActionRequest action);
    ExpenseResponse reimburseExpense(Long expenseId, ExpenseActionRequest action);
    ExpenseResponse rejectExpense(Long expenseId, ExpenseActionRequest action);
}
