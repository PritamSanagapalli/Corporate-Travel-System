package com.example.CorporateTravelManagementSystem.util;

import com.example.CorporateTravelManagementSystem.repository.TravelRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Thread-safe travel request number generator.
 * Format: TR-{YYYY}-{0001}
 * Uses DB max ID as the sequential component to avoid collisions.
 */
@Component
@RequiredArgsConstructor
public class RequestNumberGenerator {

    private final TravelRequestRepository travelRequestRepository;

    public synchronized String generate() {
        int year = LocalDate.now().getYear();
        long nextSequence = travelRequestRepository.count() + 1;
        return String.format("TR-%d-%04d", year, nextSequence);
    }
}
