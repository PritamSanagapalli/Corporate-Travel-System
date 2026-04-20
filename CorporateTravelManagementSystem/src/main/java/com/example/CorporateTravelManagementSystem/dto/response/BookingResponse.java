package com.example.CorporateTravelManagementSystem.dto.response;

import com.example.CorporateTravelManagementSystem.enums.PaymentStatus;
import lombok.Data;

import java.time.LocalDate;

@Data
public class BookingResponse {
    private Long id;
    private Long travelRequestId;
    private ItineraryResponse itinerary;
    private UserResponse bookedBy;
    private LocalDate bookingDate;
    private PaymentStatus paymentStatus;
    private String invoiceUrl;
}
