package com.example.CorporateTravelManagementSystem.repository;

import com.example.CorporateTravelManagementSystem.entity.TravelBudget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TravelBudgetRepository extends JpaRepository<TravelBudget, Long> {

    Optional<TravelBudget> findByDepartmentAndFinancialYear(String department, Integer financialYear);

    Optional<TravelBudget> findByCostCenterAndFinancialYear(String costCenter, Integer financialYear);

    List<TravelBudget> findByDepartment(String department);

    List<TravelBudget> findByFinancialYear(Integer financialYear);

    /**
     * Aggregate: budget utilization % by cost center.
     */
    @Query("SELECT tb.costCenter, tb.department, tb.totalAllocated, tb.totalUtilized, " +
           "(tb.totalUtilized * 100.0 / tb.totalAllocated) " +
           "FROM TravelBudget tb WHERE tb.totalAllocated > 0")
    List<Object[]> utilizationByCostCenter();
}
