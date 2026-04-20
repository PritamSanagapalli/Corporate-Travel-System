package com.example.CorporateTravelManagementSystem.util;

import com.example.CorporateTravelManagementSystem.enums.TravelType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Utility to compute estimated travel costs based on official daily allowances.
 *
 * Daily Allowance Limits:
 *   Domestic Hotel        : ₹5,000/day
 *   International Hotel   : ₹15,000/day
 *   Domestic Food         : ₹800/day
 *   International Food    : ₹3,000/day
 *   Local Conveyance      : ₹500/day (both)
 */
public final class CostEstimatorUtil {

    private CostEstimatorUtil() {}

    // Daily limits
    public static final BigDecimal DOMESTIC_HOTEL_PER_DAY      = new BigDecimal("5000");
    public static final BigDecimal INTERNATIONAL_HOTEL_PER_DAY = new BigDecimal("15000");
    public static final BigDecimal DOMESTIC_FOOD_PER_DAY       = new BigDecimal("800");
    public static final BigDecimal INTERNATIONAL_FOOD_PER_DAY  = new BigDecimal("3000");
    public static final BigDecimal CONVEYANCE_PER_DAY          = new BigDecimal("500");

    @Data
    @Builder
    public static class CostBreakdown {
        private long travelDays;
        private BigDecimal hotelAllowance;
        private BigDecimal foodAllowance;
        private BigDecimal conveyanceAllowance;
        private BigDecimal totalEstimate;
        private boolean policyViolation;
        private String violationReason;
    }

    /**
     * Estimates total cost + flags policy violations.
     *
     * @param travelType  DOMESTIC or INTERNATIONAL
     * @param fromDate    start date
     * @param toDate      end date
     * @param actualEstimatedCost the cost the user entered (for violation check)
     */
    public static CostBreakdown calculate(TravelType travelType, LocalDate fromDate, LocalDate toDate,
                                          BigDecimal actualEstimatedCost) {
        long days = Math.max(1, ChronoUnit.DAYS.between(fromDate, toDate));

        BigDecimal hotelRate = travelType == TravelType.INTERNATIONAL
                ? INTERNATIONAL_HOTEL_PER_DAY : DOMESTIC_HOTEL_PER_DAY;
        BigDecimal foodRate = travelType == TravelType.INTERNATIONAL
                ? INTERNATIONAL_FOOD_PER_DAY : DOMESTIC_FOOD_PER_DAY;

        BigDecimal hotel      = hotelRate.multiply(BigDecimal.valueOf(days));
        BigDecimal food       = foodRate.multiply(BigDecimal.valueOf(days));
        BigDecimal conveyance = CONVEYANCE_PER_DAY.multiply(BigDecimal.valueOf(days));
        BigDecimal total      = hotel.add(food).add(conveyance);

        boolean violation = false;
        String reason = null;
        if (actualEstimatedCost != null && actualEstimatedCost.compareTo(total) > 0) {
            violation = true;
            reason = String.format(
                    "Estimated cost ₹%.2f exceeds daily policy limit of ₹%.2f for %d days",
                    actualEstimatedCost, total, days);
        }

        return CostBreakdown.builder()
                .travelDays(days)
                .hotelAllowance(hotel)
                .foodAllowance(food)
                .conveyanceAllowance(conveyance)
                .totalEstimate(total)
                .policyViolation(violation)
                .violationReason(reason)
                .build();
    }
}
