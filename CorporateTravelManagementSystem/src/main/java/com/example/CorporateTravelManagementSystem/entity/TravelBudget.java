package com.example.CorporateTravelManagementSystem.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "travel_budgets",
        uniqueConstraints = @UniqueConstraint(columnNames = {"department", "cost_center", "financial_year"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TravelBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String department;

    @Column(name = "cost_center", nullable = false)
    private String costCenter;

    @Column(name = "financial_year", nullable = false)
    private Integer financialYear;

    @Column(name = "total_allocated", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAllocated;

    @Column(name = "total_utilized", nullable = false, precision = 14, scale = 2)
    @Builder.Default
    private BigDecimal totalUtilized = BigDecimal.ZERO;

    /**
     * Computed field maintained on each booking/cancellation.
     * remainingBalance = totalAllocated - totalUtilized
     */
    @Column(name = "remaining_balance", nullable = false, precision = 14, scale = 2)
    private BigDecimal remainingBalance;
}
