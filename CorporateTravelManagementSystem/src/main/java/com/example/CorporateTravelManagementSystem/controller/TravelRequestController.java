package com.example.CorporateTravelManagementSystem.controller;

import com.example.CorporateTravelManagementSystem.dto.ApiResponse;
import com.example.CorporateTravelManagementSystem.dto.request.ApprovalActionRequest;
import com.example.CorporateTravelManagementSystem.dto.request.BookTravelRequest;
import com.example.CorporateTravelManagementSystem.dto.request.CreateTravelRequestDto;
import com.example.CorporateTravelManagementSystem.dto.response.TravelRequestResponse;
import com.example.CorporateTravelManagementSystem.service.ApprovalService;
import com.example.CorporateTravelManagementSystem.service.BookingService;
import com.example.CorporateTravelManagementSystem.service.TravelRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/travel-requests")
@RequiredArgsConstructor
@Tag(name = "Travel Requests", description = "Travel request lifecycle management")
public class TravelRequestController {

    private final TravelRequestService travelRequestService;
    private final ApprovalService approvalService;
    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Create a new travel request (DRAFT)")
    public ResponseEntity<ApiResponse<TravelRequestResponse>> create(
            @Valid @RequestBody CreateTravelRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Travel request created", travelRequestService.createRequest(dto)));
    }

    @GetMapping
    @Operation(summary = "List all travel requests (ADMIN view)")
    public ResponseEntity<ApiResponse<Page<TravelRequestResponse>>> getAll(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Requests retrieved",
                travelRequestService.getAllRequests(pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full travel request detail (with approvals, itinerary, expenses)")
    public ResponseEntity<ApiResponse<TravelRequestResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Request retrieved",
                travelRequestService.getRequestById(id)));
    }

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Get travel requests for a specific employee")
    public ResponseEntity<ApiResponse<Page<TravelRequestResponse>>> getByEmployee(
            @PathVariable Long employeeId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Employee requests retrieved",
                travelRequestService.getRequestsByEmployee(employeeId, pageable)));
    }

    @PutMapping("/{id}/submit")
    @Operation(summary = "Submit a DRAFT travel request for approval")
    public ResponseEntity<ApiResponse<TravelRequestResponse>> submit(
            @PathVariable Long id, @RequestParam Long actorId) {
        return ResponseEntity.ok(ApiResponse.success("Request submitted",
                travelRequestService.submitRequest(id, actorId)));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel a travel request")
    public ResponseEntity<ApiResponse<TravelRequestResponse>> cancel(
            @PathVariable Long id, @RequestParam Long actorId) {
        return ResponseEntity.ok(ApiResponse.success("Request cancelled",
                travelRequestService.cancelRequest(id, actorId)));
    }

    // -------------------------------------------------------
    // Approval endpoints (grouped under /travel-requests as per spec)
    // -------------------------------------------------------

    @PutMapping("/{id}/manager-approve")
    @Operation(summary = "Manager approves travel request")
    public ResponseEntity<ApiResponse<TravelRequestResponse>> managerApprove(
            @PathVariable Long id, @RequestBody ApprovalActionRequest action) {
        return ResponseEntity.ok(ApiResponse.success("Manager approved",
                approvalService.managerApprove(id, action)));
    }

    @PutMapping("/{id}/manager-reject")
    @Operation(summary = "Manager rejects travel request")
    public ResponseEntity<ApiResponse<TravelRequestResponse>> managerReject(
            @PathVariable Long id, @RequestBody ApprovalActionRequest action) {
        return ResponseEntity.ok(ApiResponse.success("Manager rejected",
                approvalService.managerReject(id, action)));
    }

    @PutMapping("/{id}/finance-approve")
    @Operation(summary = "Finance approves travel request")
    public ResponseEntity<ApiResponse<TravelRequestResponse>> financeApprove(
            @PathVariable Long id, @RequestBody ApprovalActionRequest action) {
        return ResponseEntity.ok(ApiResponse.success("Finance approved",
                approvalService.financeApprove(id, action)));
    }

    @PutMapping("/{id}/finance-reject")
    @Operation(summary = "Finance rejects travel request")
    public ResponseEntity<ApiResponse<TravelRequestResponse>> financeReject(
            @PathVariable Long id, @RequestBody ApprovalActionRequest action) {
        return ResponseEntity.ok(ApiResponse.success("Finance rejected",
                approvalService.financeReject(id, action)));
    }

    // -------------------------------------------------------
    // Booking endpoint
    // -------------------------------------------------------

    @PutMapping("/{id}/book")
    @Operation(summary = "Mark request as BOOKED after all segments confirmed (Travel Desk)")
    public ResponseEntity<ApiResponse<TravelRequestResponse>> book(
            @PathVariable Long id, @RequestBody BookTravelRequest bookRequest) {
        return ResponseEntity.ok(ApiResponse.success("Travel request booked",
                bookingService.bookTravelRequest(id, bookRequest)));
    }

    @GetMapping("/booked")
    @Operation(summary = "List all BOOKED travel requests")
    public ResponseEntity<ApiResponse<Page<TravelRequestResponse>>> getBooked(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success("Booked requests retrieved",
                bookingService.getBookedRequests(pageable)));
    }
}
