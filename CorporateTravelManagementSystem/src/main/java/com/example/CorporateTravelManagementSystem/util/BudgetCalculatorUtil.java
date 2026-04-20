package com.example.CorporateTravelManagementSystem.util;

import com.example.CorporateTravelManagementSystem.entity.TravelBudget;
import com.example.CorporateTravelManagementSystem.exception.BudgetExceededException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utility for budget calculations and validation.
 */
public final class BudgetCalculatorUtil {

    private BudgetCalculatorUtil() {}

    /**
     * Checks that estimatedCost ≤ remainingBalance.
     * Throws BudgetExceededException if the check fails.
     */
    public static void assertSufficientBudget(TravelBudget budget, BigDecimal estimatedCost) {
        if (estimatedCost.compareTo(budget.getRemainingBalance()) > 0) {
            throw new BudgetExceededException(
                    String.format("Estimated cost ₹%.2f exceeds available budget of ₹%.2f for department [%s] in FY %d",
                            estimatedCost, budget.getRemainingBalance(),
                            budget.getDepartment(), budget.getFinancialYear()));
        }
    }

    /**
     * Deducts amount from totalUtilized and recomputes remainingBalance.
     * Call this atomically with booking confirmation.
     */
    public static void deductFromBudget(TravelBudget budget, BigDecimal amount) {
        budget.setTotalUtilized(budget.getTotalUtilized().add(amount));
        budget.setRemainingBalance(budget.getTotalAllocated().subtract(budget.getTotalUtilized()));
    }

    /**
     * Restores amount to remainingBalance (e.g. on cancellation after booking).
     */
    public static void restoreToBudget(TravelBudget budget, BigDecimal amount) {
        budget.setTotalUtilized(budget.getTotalUtilized().subtract(amount));
        budget.setRemainingBalance(budget.getTotalAllocated().subtract(budget.getTotalUtilized()));
    }

    /**
     * Returns utilization percentage rounded to 2 decimal places.
     */
    public static BigDecimal utilizationPercent(TravelBudget budget) {
        if (budget.getTotalAllocated().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return budget.getTotalUtilized()
                .multiply(new BigDecimal("100"))
                .divide(budget.getTotalAllocated(), 2, RoundingMode.HALF_UP);
    }
}
