package com.example.CorporateTravelManagementSystem.service;

import com.example.CorporateTravelManagementSystem.dto.request.CreateTravelRequestDto;
import com.example.CorporateTravelManagementSystem.dto.response.TravelRequestResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TravelRequestService {
    TravelRequestResponse createRequest(CreateTravelRequestDto request);
    TravelRequestResponse getRequestById(Long id);
    Page<TravelRequestResponse> getAllRequests(Pageable pageable);
    Page<TravelRequestResponse> getRequestsByEmployee(Long employeeId, Pageable pageable);
    TravelRequestResponse submitRequest(Long requestId, Long actorId);
    TravelRequestResponse cancelRequest(Long requestId, Long actorId);
}
