package com.example.CorporateTravelManagementSystem.service.impl;

import com.example.CorporateTravelManagementSystem.dto.request.ApprovalActionRequest;
import com.example.CorporateTravelManagementSystem.dto.response.ApprovalResponse;
import com.example.CorporateTravelManagementSystem.dto.response.TravelRequestResponse;
import com.example.CorporateTravelManagementSystem.entity.TravelApproval;
import com.example.CorporateTravelManagementSystem.entity.TravelRequest;
import com.example.CorporateTravelManagementSystem.entity.User;
import com.example.CorporateTravelManagementSystem.enums.*;
import com.example.CorporateTravelManagementSystem.exception.BusinessRuleViolationException;
import com.example.CorporateTravelManagementSystem.exception.ResourceNotFoundException;
import com.example.CorporateTravelManagementSystem.exception.UnauthorizedActionException;
import com.example.CorporateTravelManagementSystem.mapper.EntityMapper;
import com.example.CorporateTravelManagementSystem.repository.TravelApprovalRepository;
import com.example.CorporateTravelManagementSystem.repository.TravelRequestRepository;
import com.example.CorporateTravelManagementSystem.repository.UserRepository;
import com.example.CorporateTravelManagementSystem.service.ActivityLogService;
import com.example.CorporateTravelManagementSystem.service.ApprovalService;
import com.example.CorporateTravelManagementSystem.util.TravelStatusTransitionValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApprovalServiceImpl implements ApprovalService {

    private static final BigDecimal FINANCE_APPROVAL_THRESHOLD = new BigDecimal("50000");

    private final TravelRequestRepository requestRepository;
    private final TravelApprovalRepository approvalRepository;
    private final UserRepository userRepository;
    private final ActivityLogService activityLogService;
    private final EntityMapper mapper;

    @Override
    @Transactional
    public TravelRequestResponse managerApprove(Long requestId, ApprovalActionRequest action) {
        TravelRequest request = getRequestOrThrow(requestId);
        User approver = getApproverOrThrow(action.getApproverId());

        // Business rule: must be SUBMITTED
        if (request.getStatus() != TravelStatus.SUBMITTED) {
            throw new BusinessRuleViolationException(
                    "Request must be SUBMITTED before manager approval. Current: " + request.getStatus());
        }

        // Business rule: manager cannot approve their own request
        if (request.getEmployee().getId().equals(approver.getId())) {
            throw new UnauthorizedActionException("Manager cannot approve their own travel request");
        }

        // Business rule: approver must be the actual manager of the employee
        if (!approver.getId().equals(request.getEmployee().getManagerId())) {
            throw new UnauthorizedActionException(
                    "Only the direct manager of the employee can perform manager approval");
        }

        TravelStatusTransitionValidator.validate(request.getStatus(), TravelStatus.MANAGER_APPROVED);
        TravelStatus oldStatus = request.getStatus();

        // Create approval record
        TravelApproval approval = TravelApproval.builder()
                .travelRequest(request)
                .approverType(ApproverType.MANAGER)
                .approver(approver)
                .status(ApprovalStatus.APPROVED)
                .remarks(action.getRemarks())
                .approvedAt(LocalDateTime.now())
                .build();
        approvalRepository.save(approval);

        request.setStatus(TravelStatus.MANAGER_APPROVED);
        requestRepository.save(request);

        activityLogService.logActivity(request, approver, oldStatus,
                TravelStatus.MANAGER_APPROVED, "Manager approved");

        mockEmail(request.getEmployee().getEmail(), request.getRequestNumber(), "MANAGER_APPROVED");

        // Check if finance approval is needed
        boolean needsFinance = request.getTravelType() == TravelType.INTERNATIONAL
                || request.getEstimatedCost().compareTo(FINANCE_APPROVAL_THRESHOLD) > 0;
        log.info("Request {} manager approved. Finance approval needed: {}", request.getRequestNumber(), needsFinance);

        return mapper.toTravelRequestResponse(request);
    }

    @Override
    @Transactional
    public TravelRequestResponse managerReject(Long requestId, ApprovalActionRequest action) {
        TravelRequest request = getRequestOrThrow(requestId);
        User approver = getApproverOrThrow(action.getApproverId());

        if (request.getEmployee().getId().equals(approver.getId())) {
            throw new UnauthorizedActionException("Manager cannot reject their own travel request");
        }

        TravelStatusTransitionValidator.validate(request.getStatus(), TravelStatus.MANAGER_REJECTED);
        TravelStatus oldStatus = request.getStatus();

        TravelApproval approval = TravelApproval.builder()
                .travelRequest(request)
                .approverType(ApproverType.MANAGER)
                .approver(approver)
                .status(ApprovalStatus.REJECTED)
                .remarks(action.getRemarks())
                .approvedAt(LocalDateTime.now())
                .build();
        approvalRepository.save(approval);

        request.setStatus(TravelStatus.MANAGER_REJECTED);
        requestRepository.save(request);

        activityLogService.logActivity(request, approver, oldStatus,
                TravelStatus.MANAGER_REJECTED, "Manager rejected: " + action.getRemarks());

        mockEmail(request.getEmployee().getEmail(), request.getRequestNumber(), "MANAGER_REJECTED");
        return mapper.toTravelRequestResponse(request);
    }

    @Override
    @Transactional
    public TravelRequestResponse financeApprove(Long requestId, ApprovalActionRequest action) {
        TravelRequest request = getRequestOrThrow(requestId);
        User approver = getApproverOrThrow(action.getApproverId());

        if (approver.getRole() != UserRole.FINANCE && approver.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedActionException("Only FINANCE or ADMIN users can perform finance approval");
        }

        // Business rule: finance approval required for INTERNATIONAL or cost > 50,000
        boolean requiresFinance = request.getTravelType() == TravelType.INTERNATIONAL
                || request.getEstimatedCost().compareTo(FINANCE_APPROVAL_THRESHOLD) > 0;
        if (!requiresFinance) {
            throw new BusinessRuleViolationException(
                    "Finance approval is only required for INTERNATIONAL trips or estimated cost > ₹50,000");
        }

        TravelStatusTransitionValidator.validate(request.getStatus(), TravelStatus.FINANCE_APPROVED);
        TravelStatus oldStatus = request.getStatus();

        TravelApproval approval = TravelApproval.builder()
                .travelRequest(request)
                .approverType(ApproverType.FINANCE)
                .approver(approver)
                .status(ApprovalStatus.APPROVED)
                .remarks(action.getRemarks())
                .approvedAt(LocalDateTime.now())
                .build();
        approvalRepository.save(approval);

        request.setStatus(TravelStatus.FINANCE_APPROVED);
        requestRepository.save(request);

        activityLogService.logActivity(request, approver, oldStatus,
                TravelStatus.FINANCE_APPROVED, "Finance approved");

        mockEmail(request.getEmployee().getEmail(), request.getRequestNumber(), "FINANCE_APPROVED");
        return mapper.toTravelRequestResponse(request);
    }

    @Override
    @Transactional
    public TravelRequestResponse financeReject(Long requestId, ApprovalActionRequest action) {
        TravelRequest request = getRequestOrThrow(requestId);
        User approver = getApproverOrThrow(action.getApproverId());

        if (approver.getRole() != UserRole.FINANCE && approver.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedActionException("Only FINANCE or ADMIN users can perform finance rejection");
        }

        TravelStatusTransitionValidator.validate(request.getStatus(), TravelStatus.FINANCE_REJECTED);
        TravelStatus oldStatus = request.getStatus();

        TravelApproval approval = TravelApproval.builder()
                .travelRequest(request)
                .approverType(ApproverType.FINANCE)
                .approver(approver)
                .status(ApprovalStatus.REJECTED)
                .remarks(action.getRemarks())
                .approvedAt(LocalDateTime.now())
                .build();
        approvalRepository.save(approval);

        request.setStatus(TravelStatus.FINANCE_REJECTED);
        requestRepository.save(request);

        activityLogService.logActivity(request, approver, oldStatus,
                TravelStatus.FINANCE_REJECTED, "Finance rejected: " + action.getRemarks());

        mockEmail(request.getEmployee().getEmail(), request.getRequestNumber(), "FINANCE_REJECTED");
        return mapper.toTravelRequestResponse(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TravelRequestResponse> getPendingManagerApprovals(Long managerId) {
        return requestRepository.findPendingManagerApproval(managerId)
                .stream().map(mapper::toTravelRequestResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TravelRequestResponse> getPendingFinanceApprovals(Pageable pageable) {
        return requestRepository.findPendingFinanceApproval(pageable)
                .map(mapper::toTravelRequestResponse);
    }

    // -------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------

    private TravelRequest getRequestOrThrow(Long requestId) {
        TravelRequest request = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("TravelRequest", requestId));
        // Fetch remaining bags separately to avoid MultipleBagFetchException
        requestRepository.findByIdWithItineraries(requestId);
        requestRepository.findByIdWithExpenses(requestId);
        return request;
    }

    private User getApproverOrThrow(Long approverId) {
        return userRepository.findById(approverId)
                .orElseThrow(() -> new ResourceNotFoundException("Approver user", approverId));
    }

    private void mockEmail(String toEmail, String requestNumber, String status) {
        log.info("[EMAIL] To: {} | Subject: Travel Request {} — Status: {}", toEmail, requestNumber, status);
    }
}
