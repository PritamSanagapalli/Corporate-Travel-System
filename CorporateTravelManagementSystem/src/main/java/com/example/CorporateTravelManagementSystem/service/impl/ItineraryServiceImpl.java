package com.example.CorporateTravelManagementSystem.service.impl;

import com.example.CorporateTravelManagementSystem.dto.request.CreateItineraryRequest;
import com.example.CorporateTravelManagementSystem.dto.response.ItineraryResponse;
import com.example.CorporateTravelManagementSystem.entity.Itinerary;
import com.example.CorporateTravelManagementSystem.entity.TravelRequest;
import com.example.CorporateTravelManagementSystem.enums.ItineraryStatus;
import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import com.example.CorporateTravelManagementSystem.exception.BusinessRuleViolationException;
import com.example.CorporateTravelManagementSystem.exception.ResourceNotFoundException;
import com.example.CorporateTravelManagementSystem.mapper.EntityMapper;
import com.example.CorporateTravelManagementSystem.repository.ItineraryRepository;
import com.example.CorporateTravelManagementSystem.repository.TravelRequestRepository;
import com.example.CorporateTravelManagementSystem.service.ItineraryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ItineraryServiceImpl implements ItineraryService {

    private final ItineraryRepository itineraryRepository;
    private final TravelRequestRepository requestRepository;
    private final EntityMapper mapper;

    @Override
    @Transactional
    public ItineraryResponse addSegment(CreateItineraryRequest request) {
        TravelRequest travelRequest = requestRepository.findById(request.getTravelRequestId())
                .orElseThrow(() -> new ResourceNotFoundException("TravelRequest", request.getTravelRequestId()));

        // Only add segments to FINANCE_APPROVED requests
        if (travelRequest.getStatus() != TravelStatus.FINANCE_APPROVED
                && travelRequest.getStatus() != TravelStatus.MANAGER_APPROVED) {
            throw new BusinessRuleViolationException(
                    "Segments can only be added to FINANCE_APPROVED or MANAGER_APPROVED requests. " +
                    "Current status: " + travelRequest.getStatus());
        }

        Itinerary itinerary = Itinerary.builder()
                .travelRequest(travelRequest)
                .segmentType(request.getSegmentType())
                .providerName(request.getProviderName())
                .bookingReference(request.getBookingReference())
                .departureDateTime(request.getDepartureDateTime())
                .arrivalDateTime(request.getArrivalDateTime())
                .fromLocation(request.getFromLocation())
                .toLocation(request.getToLocation())
                .cost(request.getCost())
                .status(ItineraryStatus.PENDING)
                .build();

        Itinerary saved = itineraryRepository.save(itinerary);
        log.info("Itinerary segment [{}] added to request {}", request.getSegmentType(),
                travelRequest.getRequestNumber());
        return mapper.toItineraryResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItineraryResponse> getSegmentsByRequest(Long requestId) {
        return itineraryRepository.findByTravelRequestId(requestId).stream()
                .map(mapper::toItineraryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ItineraryResponse confirmSegment(Long itineraryId) {
        Itinerary itinerary = itineraryRepository.findById(itineraryId)
                .orElseThrow(() -> new ResourceNotFoundException("Itinerary", itineraryId));
        if (itinerary.getStatus() != ItineraryStatus.PENDING) {
            throw new BusinessRuleViolationException(
                    "Only PENDING segments can be confirmed. Current: " + itinerary.getStatus());
        }
        itinerary.setStatus(ItineraryStatus.CONFIRMED);
        Itinerary saved = itineraryRepository.save(itinerary);
        log.info("Itinerary segment {} confirmed", itineraryId);
        return mapper.toItineraryResponse(saved);
    }

    @Override
    @Transactional
    public ItineraryResponse cancelSegment(Long itineraryId) {
        Itinerary itinerary = itineraryRepository.findById(itineraryId)
                .orElseThrow(() -> new ResourceNotFoundException("Itinerary", itineraryId));
        if (itinerary.getStatus() == ItineraryStatus.CANCELLED) {
            throw new BusinessRuleViolationException("Segment is already CANCELLED");
        }
        itinerary.setStatus(ItineraryStatus.CANCELLED);
        Itinerary saved = itineraryRepository.save(itinerary);
        log.info("Itinerary segment {} cancelled", itineraryId);
        return mapper.toItineraryResponse(saved);
    }
}
