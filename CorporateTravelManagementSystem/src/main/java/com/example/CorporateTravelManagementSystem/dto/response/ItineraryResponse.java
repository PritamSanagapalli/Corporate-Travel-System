package com.example.CorporateTravelManagementSystem.dto.response;

import com.example.CorporateTravelManagementSystem.enums.ItineraryStatus;
import com.example.CorporateTravelManagementSystem.enums.SegmentType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ItineraryResponse {
    private Long id;
    private Long travelRequestId;
    private SegmentType segmentType;
    private String providerName;
    private String bookingReference;
    private LocalDateTime departureDateTime;
    private LocalDateTime arrivalDateTime;
    private String fromLocation;
    private String toLocation;
    private BigDecimal cost;
    private ItineraryStatus status;
}
