package com.example.CorporateTravelManagementSystem.mapper;

import com.example.CorporateTravelManagementSystem.dto.response.*;
import com.example.CorporateTravelManagementSystem.entity.*;
import com.example.CorporateTravelManagementSystem.util.BudgetCalculatorUtil;
import com.example.CorporateTravelManagementSystem.util.CostEstimatorUtil;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class EntityMapper {

    // -------------------------------------------------------
    // User
    // -------------------------------------------------------
    public UserResponse toUserResponse(User user) {
        if (user == null) return null;
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setDepartment(user.getDepartment());
        response.setCostCenter(user.getCostCenter());
        response.setManagerId(user.getManagerId());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    // -------------------------------------------------------
    // TravelRequest (summary — without nested collections)
    // -------------------------------------------------------
    public TravelRequestResponse toTravelRequestResponse(TravelRequest tr) {
        if (tr == null) return null;
        TravelRequestResponse response = new TravelRequestResponse();
        response.setId(tr.getId());
        response.setRequestNumber(tr.getRequestNumber());
        response.setEmployee(toUserResponse(tr.getEmployee()));
        response.setTravelType(tr.getTravelType());
        response.setPurpose(tr.getPurpose());
        response.setFromDate(tr.getFromDate());
        response.setToDate(tr.getToDate());
        response.setFromCity(tr.getFromCity());
        response.setToCity(tr.getToCity());
        response.setEstimatedCost(tr.getEstimatedCost());
        response.setActualCost(tr.getActualCost());
        response.setStatus(tr.getStatus());
        response.setCreatedAt(tr.getCreatedAt());
        response.setUpdatedAt(tr.getUpdatedAt());

        // Compute cost breakdown and policy violation
        if (tr.getTravelType() != null && tr.getFromDate() != null && tr.getToDate() != null) {
            CostEstimatorUtil.CostBreakdown breakdown = CostEstimatorUtil.calculate(
                    tr.getTravelType(), tr.getFromDate(), tr.getToDate(), tr.getEstimatedCost());
            response.setCostBreakdown(breakdown);
            response.setPolicyViolation(breakdown.isPolicyViolation());
            response.setViolationReason(breakdown.getViolationReason());
        }

        // Map nested collections only if initialized (avoids LazyInitializationException)
        if (tr.getApprovals() != null) {
            response.setApprovals(tr.getApprovals().stream()
                    .map(this::toApprovalResponse).collect(Collectors.toList()));
        }
        if (tr.getItineraries() != null) {
            response.setItineraries(tr.getItineraries().stream()
                    .map(this::toItineraryResponse).collect(Collectors.toList()));
        }
        if (tr.getExpenses() != null) {
            response.setExpenses(tr.getExpenses().stream()
                    .map(this::toExpenseResponse).collect(Collectors.toList()));
        }
        return response;
    }

    // -------------------------------------------------------
    // TravelApproval
    // -------------------------------------------------------
    public ApprovalResponse toApprovalResponse(TravelApproval approval) {
        if (approval == null) return null;
        ApprovalResponse response = new ApprovalResponse();
        response.setId(approval.getId());
        response.setTravelRequestId(approval.getTravelRequest() != null
                ? approval.getTravelRequest().getId() : null);
        response.setApproverType(approval.getApproverType());
        response.setApprover(toUserResponse(approval.getApprover()));
        response.setStatus(approval.getStatus());
        response.setRemarks(approval.getRemarks());
        response.setApprovedAt(approval.getApprovedAt());
        return response;
    }

    // -------------------------------------------------------
    // Itinerary
    // -------------------------------------------------------
    public ItineraryResponse toItineraryResponse(Itinerary itinerary) {
        if (itinerary == null) return null;
        ItineraryResponse response = new ItineraryResponse();
        response.setId(itinerary.getId());
        response.setTravelRequestId(itinerary.getTravelRequest() != null
                ? itinerary.getTravelRequest().getId() : null);
        response.setSegmentType(itinerary.getSegmentType());
        response.setProviderName(itinerary.getProviderName());
        response.setBookingReference(itinerary.getBookingReference());
        response.setDepartureDateTime(itinerary.getDepartureDateTime());
        response.setArrivalDateTime(itinerary.getArrivalDateTime());
        response.setFromLocation(itinerary.getFromLocation());
        response.setToLocation(itinerary.getToLocation());
        response.setCost(itinerary.getCost());
        response.setStatus(itinerary.getStatus());
        return response;
    }

    // -------------------------------------------------------
    // TravelBooking
    // -------------------------------------------------------
    public BookingResponse toBookingResponse(TravelBooking booking) {
        if (booking == null) return null;
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setTravelRequestId(booking.getTravelRequest() != null
                ? booking.getTravelRequest().getId() : null);
        response.setItinerary(toItineraryResponse(booking.getItinerary()));
        response.setBookedBy(toUserResponse(booking.getBookedBy()));
        response.setBookingDate(booking.getBookingDate());
        response.setPaymentStatus(booking.getPaymentStatus());
        response.setInvoiceUrl(booking.getInvoiceUrl());
        return response;
    }

    // -------------------------------------------------------
    // TravelExpense
    // -------------------------------------------------------
    public ExpenseResponse toExpenseResponse(TravelExpense expense) {
        if (expense == null) return null;
        ExpenseResponse response = new ExpenseResponse();
        response.setId(expense.getId());
        response.setTravelRequestId(expense.getTravelRequest() != null
                ? expense.getTravelRequest().getId() : null);
        response.setExpenseType(expense.getExpenseType());
        response.setAmount(expense.getAmount());
        response.setReceiptUrl(expense.getReceiptUrl());
        response.setClaimedBy(toUserResponse(expense.getClaimedBy()));
        response.setStatus(expense.getStatus());
        response.setVerifiedBy(toUserResponse(expense.getVerifiedBy()));
        response.setRemarks(expense.getRemarks());
        return response;
    }

    // -------------------------------------------------------
    // TravelBudget
    // -------------------------------------------------------
    public BudgetResponse toBudgetResponse(TravelBudget budget) {
        if (budget == null) return null;
        BudgetResponse response = new BudgetResponse();
        response.setId(budget.getId());
        response.setDepartment(budget.getDepartment());
        response.setCostCenter(budget.getCostCenter());
        response.setFinancialYear(budget.getFinancialYear());
        response.setTotalAllocated(budget.getTotalAllocated());
        response.setTotalUtilized(budget.getTotalUtilized());
        response.setRemainingBalance(budget.getRemainingBalance());
        response.setUtilizationPercent(BudgetCalculatorUtil.utilizationPercent(budget));
        return response;
    }

    // -------------------------------------------------------
    // TravelActivityLog
    // -------------------------------------------------------
    public ActivityLogResponse toActivityLogResponse(TravelActivityLog log) {
        if (log == null) return null;
        ActivityLogResponse response = new ActivityLogResponse();
        response.setId(log.getId());
        response.setTravelRequestId(log.getTravelRequest() != null
                ? log.getTravelRequest().getId() : null);
        response.setAction(log.getAction());
        response.setPerformedBy(toUserResponse(log.getPerformedBy()));
        response.setOldStatus(log.getOldStatus());
        response.setNewStatus(log.getNewStatus());
        response.setTimestamp(log.getTimestamp());
        return response;
    }
}
