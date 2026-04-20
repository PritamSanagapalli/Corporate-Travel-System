package com.example.CorporateTravelManagementSystem.service;

import com.example.CorporateTravelManagementSystem.dto.request.ApprovalActionRequest;
import com.example.CorporateTravelManagementSystem.dto.response.ApprovalResponse;
import com.example.CorporateTravelManagementSystem.dto.response.TravelRequestResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ApprovalService {
    TravelRequestResponse managerApprove(Long requestId, ApprovalActionRequest action);
    TravelRequestResponse managerReject(Long requestId, ApprovalActionRequest action);
    TravelRequestResponse financeApprove(Long requestId, ApprovalActionRequest action);
    TravelRequestResponse financeReject(Long requestId, ApprovalActionRequest action);
    List<TravelRequestResponse> getPendingManagerApprovals(Long managerId);
    Page<TravelRequestResponse> getPendingFinanceApprovals(Pageable pageable);
}
