package com.example.CorporateTravelManagementSystem.service;

import com.example.CorporateTravelManagementSystem.dto.request.BookTravelRequest;
import com.example.CorporateTravelManagementSystem.dto.response.BookingResponse;
import com.example.CorporateTravelManagementSystem.dto.response.TravelRequestResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BookingService {
    TravelRequestResponse bookTravelRequest(Long requestId, BookTravelRequest bookRequest);
    Page<TravelRequestResponse> getBookedRequests(Pageable pageable);
    List<BookingResponse> getBookingsByRequest(Long requestId);
}
