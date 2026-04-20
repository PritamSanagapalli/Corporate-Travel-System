package com.example.CorporateTravelManagementSystem.service;

import com.example.CorporateTravelManagementSystem.dto.request.CreateBudgetRequest;
import com.example.CorporateTravelManagementSystem.dto.response.BudgetResponse;

import java.util.List;

public interface BudgetService {
    BudgetResponse createBudget(CreateBudgetRequest request);
    BudgetResponse getBudgetByDepartment(String department);
    BudgetResponse getBudgetByCostCenter(String costCenter);
    List<BudgetResponse> getAllBudgets();
    List<Object[]> getUtilizationSummary();
}
