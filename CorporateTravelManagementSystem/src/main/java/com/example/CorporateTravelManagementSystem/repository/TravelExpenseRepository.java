package com.example.CorporateTravelManagementSystem.repository;

import com.example.CorporateTravelManagementSystem.entity.TravelExpense;
import com.example.CorporateTravelManagementSystem.enums.ExpenseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TravelExpenseRepository extends JpaRepository<TravelExpense, Long> {

    List<TravelExpense> findByTravelRequestId(Long travelRequestId);

    List<TravelExpense> findByStatus(ExpenseStatus status);

    List<TravelExpense> findByClaimedById(Long userId);
}
