package com.example.CorporateTravelManagementSystem.dto.request;

import com.example.CorporateTravelManagementSystem.enums.SegmentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateItineraryRequest {

    @NotNull(message = "Travel request ID is required")
    private Long travelRequestId;

    @NotNull(message = "Segment type is required")
    private SegmentType segmentType;

    private String providerName;
    private String bookingReference;
    private LocalDateTime departureDateTime;
    private LocalDateTime arrivalDateTime;
    private String fromLocation;
    private String toLocation;

    @NotNull(message = "Cost is required")
    @DecimalMin(value = "0.01", message = "Cost must be greater than 0")
    private BigDecimal cost;
}
