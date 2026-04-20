package com.example.CorporateTravelManagementSystem.service.impl;

import com.example.CorporateTravelManagementSystem.dto.request.CreateBudgetRequest;
import com.example.CorporateTravelManagementSystem.dto.response.BudgetResponse;
import com.example.CorporateTravelManagementSystem.entity.TravelBudget;
import com.example.CorporateTravelManagementSystem.exception.BusinessRuleViolationException;
import com.example.CorporateTravelManagementSystem.exception.ResourceNotFoundException;
import com.example.CorporateTravelManagementSystem.mapper.EntityMapper;
import com.example.CorporateTravelManagementSystem.repository.TravelBudgetRepository;
import com.example.CorporateTravelManagementSystem.service.BudgetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BudgetServiceImpl implements BudgetService {

    private final TravelBudgetRepository budgetRepository;
    private final EntityMapper mapper;

    @Override
    @Transactional
    public BudgetResponse createBudget(CreateBudgetRequest request) {
        budgetRepository.findByDepartmentAndFinancialYear(request.getDepartment(), request.getFinancialYear())
                .ifPresent(b -> {
                    throw new BusinessRuleViolationException(
                            "Budget already exists for department " + request.getDepartment()
                            + " in FY " + request.getFinancialYear());
                });

        TravelBudget budget = TravelBudget.builder()
                .department(request.getDepartment())
                .costCenter(request.getCostCenter())
                .financialYear(request.getFinancialYear())
                .totalAllocated(request.getTotalAllocated())
                .totalUtilized(BigDecimal.ZERO)
                .remainingBalance(request.getTotalAllocated())
                .build();

        TravelBudget saved = budgetRepository.save(budget);
        log.info("Budget created: {} | FY {} | ₹{}", request.getDepartment(),
                request.getFinancialYear(), request.getTotalAllocated());
        return mapper.toBudgetResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getBudgetByDepartment(String department) {
        // Return current FY budget
        int currentYear = java.time.LocalDate.now().getYear();
        return budgetRepository.findByDepartmentAndFinancialYear(department, currentYear)
                .map(mapper::toBudgetResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Budget not found for department: " + department + " in FY " + currentYear));
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetResponse getBudgetByCostCenter(String costCenter) {
        int currentYear = java.time.LocalDate.now().getYear();
        return budgetRepository.findByCostCenterAndFinancialYear(costCenter, currentYear)
                .map(mapper::toBudgetResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Budget not found for cost center: " + costCenter + " in FY " + currentYear));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> getAllBudgets() {
        return budgetRepository.findAll().stream()
                .map(mapper::toBudgetResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getUtilizationSummary() {
        return budgetRepository.utilizationByCostCenter();
    }
}
