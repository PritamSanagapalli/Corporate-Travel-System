package com.example.CorporateTravelManagementSystem.service.impl;

import com.example.CorporateTravelManagementSystem.dto.request.CreateExpenseRequest;
import com.example.CorporateTravelManagementSystem.dto.request.ExpenseActionRequest;
import com.example.CorporateTravelManagementSystem.dto.response.ExpenseResponse;
import com.example.CorporateTravelManagementSystem.entity.TravelExpense;
import com.example.CorporateTravelManagementSystem.entity.TravelRequest;
import com.example.CorporateTravelManagementSystem.entity.User;
import com.example.CorporateTravelManagementSystem.enums.ExpenseStatus;
import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import com.example.CorporateTravelManagementSystem.enums.UserRole;
import com.example.CorporateTravelManagementSystem.exception.BusinessRuleViolationException;
import com.example.CorporateTravelManagementSystem.exception.ResourceNotFoundException;
import com.example.CorporateTravelManagementSystem.exception.UnauthorizedActionException;
import com.example.CorporateTravelManagementSystem.mapper.EntityMapper;
import com.example.CorporateTravelManagementSystem.repository.TravelExpenseRepository;
import com.example.CorporateTravelManagementSystem.repository.TravelRequestRepository;
import com.example.CorporateTravelManagementSystem.repository.UserRepository;
import com.example.CorporateTravelManagementSystem.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseServiceImpl implements ExpenseService {

    private static final BigDecimal RECEIPT_REQUIRED_THRESHOLD = new BigDecimal("1000");
    private static final int EXPENSE_SUBMISSION_WINDOW_DAYS = 7;

    private final TravelExpenseRepository expenseRepository;
    private final TravelRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final EntityMapper mapper;

    @Override
    @Transactional
    public ExpenseResponse submitExpense(CreateExpenseRequest request) {
        TravelRequest travelRequest = requestRepository.findById(request.getTravelRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("TravelRequest", request.getTravelRequestId()));
        User claimant = userRepository.findById(request.getClaimedById())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getClaimedById()));

        // Business rule: request must be BOOKED or COMPLETED to submit expenses
        if (travelRequest.getStatus() != TravelStatus.BOOKED
                && travelRequest.getStatus() != TravelStatus.COMPLETED) {
            throw new BusinessRuleViolationException(
                    "Expenses can only be submitted for BOOKED or COMPLETED requests. " +
                    "Current: " + travelRequest.getStatus());
        }

        // Business rule: expenses must be submitted within 7 days of travel completion
        if (travelRequest.getToDate() != null) {
            long daysSinceTravel = ChronoUnit.DAYS.between(travelRequest.getToDate(), LocalDate.now());
            if (daysSinceTravel > EXPENSE_SUBMISSION_WINDOW_DAYS) {
                throw new BusinessRuleViolationException(
                        "Expenses must be submitted within " + EXPENSE_SUBMISSION_WINDOW_DAYS +
                        " days of travel completion. " + daysSinceTravel + " days have passed.");
            }
        }

        // Business rule: receipt URL mandatory for amounts > ₹1,000
        if (request.getAmount().compareTo(RECEIPT_REQUIRED_THRESHOLD) > 0
                && (request.getReceiptUrl() == null || request.getReceiptUrl().isBlank())) {
            throw new BusinessRuleViolationException(
                    "Receipt URL is mandatory for expenses above ₹1,000");
        }

        TravelExpense expense = TravelExpense.builder()
                .travelRequest(travelRequest)
                .expenseType(request.getExpenseType())
                .amount(request.getAmount())
                .receiptUrl(request.getReceiptUrl())
                .claimedBy(claimant)
                .status(ExpenseStatus.PENDING)
                .remarks(request.getRemarks())
                .build();

        TravelExpense saved = expenseRepository.save(expense);
        log.info("Expense submitted: {} ₹{} by {}", request.getExpenseType(),
                request.getAmount(), claimant.getEmail());
        return mapper.toExpenseResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpensesByRequest(Long requestId) {
        return expenseRepository.findByTravelRequestId(requestId).stream()
                .map(mapper::toExpenseResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ExpenseResponse verifyExpense(Long expenseId, ExpenseActionRequest action) {
        TravelExpense expense = getExpenseOrThrow(expenseId);
        if (expense.getStatus() != ExpenseStatus.PENDING) {
            throw new BusinessRuleViolationException("Only PENDING expenses can be verified");
        }
        User verifier = getFinanceUserOrThrow(action.getVerifierId());
        expense.setStatus(ExpenseStatus.VERIFIED);
        expense.setVerifiedBy(verifier);
        expense.setRemarks(action.getRemarks());
        return mapper.toExpenseResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional
    public ExpenseResponse reimburseExpense(Long expenseId, ExpenseActionRequest action) {
        TravelExpense expense = getExpenseOrThrow(expenseId);
        if (expense.getStatus() != ExpenseStatus.VERIFIED) {
            throw new BusinessRuleViolationException("Only VERIFIED expenses can be reimbursed");
        }
        expense.setStatus(ExpenseStatus.REIMBURSED);
        return mapper.toExpenseResponse(expenseRepository.save(expense));
    }

    @Override
    @Transactional
    public ExpenseResponse rejectExpense(Long expenseId, ExpenseActionRequest action) {
        TravelExpense expense = getExpenseOrThrow(expenseId);
        if (expense.getStatus() == ExpenseStatus.REIMBURSED) {
            throw new BusinessRuleViolationException("Cannot reject an already REIMBURSED expense");
        }
        User verifier = getFinanceUserOrThrow(action.getVerifierId());
        expense.setStatus(ExpenseStatus.REJECTED);
        expense.setVerifiedBy(verifier);
        expense.setRemarks(action.getRemarks());
        return mapper.toExpenseResponse(expenseRepository.save(expense));
    }

    private TravelExpense getExpenseOrThrow(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TravelExpense", id));
    }

    private User getFinanceUserOrThrow(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (user.getRole() != UserRole.FINANCE && user.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedActionException("Only FINANCE users can verify/reimburse expenses");
        }
        return user;
    }
}
