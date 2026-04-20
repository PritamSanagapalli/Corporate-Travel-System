package com.example.CorporateTravelManagementSystem.service.impl;

import com.example.CorporateTravelManagementSystem.dto.request.BookTravelRequest;
import com.example.CorporateTravelManagementSystem.dto.response.BookingResponse;
import com.example.CorporateTravelManagementSystem.dto.response.TravelRequestResponse;
import com.example.CorporateTravelManagementSystem.entity.*;
import com.example.CorporateTravelManagementSystem.enums.ItineraryStatus;
import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import com.example.CorporateTravelManagementSystem.enums.UserRole;
import com.example.CorporateTravelManagementSystem.exception.BusinessRuleViolationException;
import com.example.CorporateTravelManagementSystem.exception.ResourceNotFoundException;
import com.example.CorporateTravelManagementSystem.exception.UnauthorizedActionException;
import com.example.CorporateTravelManagementSystem.mapper.EntityMapper;
import com.example.CorporateTravelManagementSystem.repository.*;
import com.example.CorporateTravelManagementSystem.service.ActivityLogService;
import com.example.CorporateTravelManagementSystem.service.BookingService;
import com.example.CorporateTravelManagementSystem.util.BudgetCalculatorUtil;
import com.example.CorporateTravelManagementSystem.util.TravelStatusTransitionValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final TravelRequestRepository requestRepository;
    private final TravelBookingRepository bookingRepository;
    private final ItineraryRepository itineraryRepository;
    private final UserRepository userRepository;
    private final TravelBudgetRepository budgetRepository;
    private final ActivityLogService activityLogService;
    private final EntityMapper mapper;

    @Override
    @Transactional
    public TravelRequestResponse bookTravelRequest(Long requestId, BookTravelRequest bookRequest) {
        TravelRequest request = requestRepository.findByIdWithDetails(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("TravelRequest", requestId));
        // Fetch remaining bags separately to avoid MultipleBagFetchException
        requestRepository.findByIdWithItineraries(requestId);
        requestRepository.findByIdWithExpenses(requestId);

        User travelDeskAgent = userRepository.findById(bookRequest.getBookedById())
                .orElseThrow(() -> new ResourceNotFoundException("Travel Desk User", bookRequest.getBookedById()));

        if (travelDeskAgent.getRole() != UserRole.TRAVEL_DESK && travelDeskAgent.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedActionException("Only TRAVEL_DESK users can book travel requests");
        }

        // Business rule: must be FINANCE_APPROVED
        if (request.getStatus() != TravelStatus.FINANCE_APPROVED) {
            throw new BusinessRuleViolationException(
                    "Request must be FINANCE_APPROVED before booking. Current: " + request.getStatus());
        }

        // Business rule: ALL itinerary segments must be CONFIRMED
        long unconfirmed = itineraryRepository.countUnconfirmedSegments(requestId);
        long total = itineraryRepository.countSegments(requestId);
        if (total == 0) {
            throw new BusinessRuleViolationException("At least one itinerary segment must exist before booking");
        }
        if (unconfirmed > 0) {
            throw new BusinessRuleViolationException(
                    "All itinerary segments must be CONFIRMED before booking. " +
                    unconfirmed + " segment(s) still PENDING or CANCELLED");
        }

        TravelStatusTransitionValidator.validate(request.getStatus(), TravelStatus.BOOKED);
        TravelStatus oldStatus = request.getStatus();

        // Atomically deduct from budget
        TravelBudget budget = budgetRepository.findByDepartmentAndFinancialYear(
                request.getEmployee().getDepartment(), LocalDate.now().getYear())
                .orElseThrow(() -> new BusinessRuleViolationException(
                        "Budget not found for department: " + request.getEmployee().getDepartment()));
        BudgetCalculatorUtil.deductFromBudget(budget, request.getEstimatedCost());
        budgetRepository.save(budget);
        log.info("Deducted ₹{} from budget for {}", request.getEstimatedCost(), request.getEmployee().getDepartment());

        // Create booking records for each confirmed segment
        List<Itinerary> confirmedSegments = itineraryRepository
                .findByTravelRequestIdAndStatus(requestId, ItineraryStatus.CONFIRMED);
        for (Itinerary segment : confirmedSegments) {
            TravelBooking booking = TravelBooking.builder()
                    .travelRequest(request)
                    .itinerary(segment)
                    .bookedBy(travelDeskAgent)
                    .bookingDate(LocalDate.now())
                    .build();
            bookingRepository.save(booking);
        }

        request.setStatus(TravelStatus.BOOKED);
        requestRepository.save(request);

        activityLogService.logActivity(request, travelDeskAgent, oldStatus, TravelStatus.BOOKED,
                "Travel request booked by Travel Desk");

        log.info("Request {} booked by {}", request.getRequestNumber(), travelDeskAgent.getEmail());
        return mapper.toTravelRequestResponse(request);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TravelRequestResponse> getBookedRequests(Pageable pageable) {
        return requestRepository.findByStatus(TravelStatus.BOOKED, pageable)
                .map(mapper::toTravelRequestResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByRequest(Long requestId) {
        return bookingRepository.findByTravelRequestId(requestId).stream()
                .map(mapper::toBookingResponse).collect(Collectors.toList());
    }
}
