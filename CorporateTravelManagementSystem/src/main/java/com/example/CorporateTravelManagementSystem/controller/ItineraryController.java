package com.example.CorporateTravelManagementSystem.controller;

import com.example.CorporateTravelManagementSystem.dto.ApiResponse;
import com.example.CorporateTravelManagementSystem.dto.request.CreateItineraryRequest;
import com.example.CorporateTravelManagementSystem.dto.response.ItineraryResponse;
import com.example.CorporateTravelManagementSystem.service.ItineraryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/itineraries")
@RequiredArgsConstructor
@Tag(name = "Itinerary", description = "Travel itinerary segment management")
public class ItineraryController {

    private final ItineraryService itineraryService;

    @PostMapping
    @Operation(summary = "Add an itinerary segment to a travel request (TRAVEL_DESK)")
    public ResponseEntity<ApiResponse<ItineraryResponse>> addSegment(
            @Valid @RequestBody CreateItineraryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Itinerary segment added",
                        itineraryService.addSegment(request)));
    }

    @GetMapping("/travel-request/{requestId}")
    @Operation(summary = "Get all itinerary segments for a travel request")
    public ResponseEntity<ApiResponse<List<ItineraryResponse>>> getByRequest(
            @PathVariable Long requestId) {
        return ResponseEntity.ok(ApiResponse.success("Itineraries retrieved",
                itineraryService.getSegmentsByRequest(requestId)));
    }

    @PutMapping("/{id}/confirm")
    @Operation(summary = "Confirm an itinerary segment (PENDING → CONFIRMED)")
    public ResponseEntity<ApiResponse<ItineraryResponse>> confirm(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Segment confirmed",
                itineraryService.confirmSegment(id)));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "Cancel an itinerary segment")
    public ResponseEntity<ApiResponse<ItineraryResponse>> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Segment cancelled",
                itineraryService.cancelSegment(id)));
    }
}
