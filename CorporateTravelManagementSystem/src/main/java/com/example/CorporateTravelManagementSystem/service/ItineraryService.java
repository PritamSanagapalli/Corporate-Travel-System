package com.example.CorporateTravelManagementSystem.service;

import com.example.CorporateTravelManagementSystem.dto.request.CreateItineraryRequest;
import com.example.CorporateTravelManagementSystem.dto.response.ItineraryResponse;

import java.util.List;

public interface ItineraryService {
    ItineraryResponse addSegment(CreateItineraryRequest request);
    List<ItineraryResponse> getSegmentsByRequest(Long requestId);
    ItineraryResponse confirmSegment(Long itineraryId);
    ItineraryResponse cancelSegment(Long itineraryId);
}
