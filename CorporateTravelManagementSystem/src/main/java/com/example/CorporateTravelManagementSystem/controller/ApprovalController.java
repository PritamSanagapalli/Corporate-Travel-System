package com.example.CorporateTravelManagementSystem.controller;

import com.example.CorporateTravelManagementSystem.dto.ApiResponse;
import com.example.CorporateTravelManagementSystem.dto.response.TravelRequestResponse;
import com.example.CorporateTravelManagementSystem.service.ApprovalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
@Tag(name = "Approvals", description = "Approval queue views — pending manager and finance approvals")
public class ApprovalController {

    private final ApprovalService approvalService;

    @GetMapping("/pending/manager/{managerId}")
    @Operation(summary = "Get all requests awaiting a specific manager's approval")
    public ResponseEntity<ApiResponse<List<TravelRequestResponse>>> getPendingManagerApprovals(
            @PathVariable Long managerId) {
        return ResponseEntity.ok(ApiResponse.success("Pending manager approvals",
                approvalService.getPendingManagerApprovals(managerId)));
    }

    @GetMapping("/pending/finance")
    @Operation(summary = "Get all requests awaiting finance approval")
    public ResponseEntity<ApiResponse<Page<TravelRequestResponse>>> getPendingFinanceApprovals(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Pending finance approvals",
                approvalService.getPendingFinanceApprovals(pageable)));
    }
}
