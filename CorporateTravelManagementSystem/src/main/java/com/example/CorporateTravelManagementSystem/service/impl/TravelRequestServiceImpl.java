package com.example.CorporateTravelManagementSystem.service.impl;

import com.example.CorporateTravelManagementSystem.dto.request.CreateTravelRequestDto;
import com.example.CorporateTravelManagementSystem.dto.response.TravelRequestResponse;
import com.example.CorporateTravelManagementSystem.entity.TravelBudget;
import com.example.CorporateTravelManagementSystem.entity.TravelRequest;
import com.example.CorporateTravelManagementSystem.entity.User;
import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import com.example.CorporateTravelManagementSystem.exception.BusinessRuleViolationException;
import com.example.CorporateTravelManagementSystem.exception.ResourceNotFoundException;
import com.example.CorporateTravelManagementSystem.mapper.EntityMapper;
import com.example.CorporateTravelManagementSystem.repository.TravelBudgetRepository;
import com.example.CorporateTravelManagementSystem.repository.TravelRequestRepository;
import com.example.CorporateTravelManagementSystem.repository.UserRepository;
import com.example.CorporateTravelManagementSystem.service.ActivityLogService;
import com.example.CorporateTravelManagementSystem.service.TravelRequestService;
import com.example.CorporateTravelManagementSystem.util.BudgetCalculatorUtil;
import com.example.CorporateTravelManagementSystem.util.RequestNumberGenerator;
import com.example.CorporateTravelManagementSystem.util.TravelStatusTransitionValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class TravelRequestServiceImpl implements TravelRequestService {

    private final TravelRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final TravelBudgetRepository budgetRepository;
    private final ActivityLogService activityLogService;
    private final RequestNumberGenerator requestNumberGenerator;
    private final EntityMapper mapper;

    @Override
    @Transactional
    public TravelRequestResponse createRequest(CreateTravelRequestDto dto) {
        User employee = userRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee", dto.getEmployeeId()));

        // Validate date ordering
        if (dto.getToDate().isBefore(dto.getFromDate())) {
            throw new BusinessRuleViolationException("toDate must be on or after fromDate");
        }

        TravelRequest request = TravelRequest.builder()
                .requestNumber(requestNumberGenerator.generate())
                .employee(employee)
                .travelType(dto.getTravelType())
                .purpose(dto.getPurpose())
                .fromDate(dto.getFromDate())
                .toDate(dto.getToDate())
                .fromCity(dto.getFromCity())
                .toCity(dto.getToCity())
                .estimatedCost(dto.getEstimatedCost())
                .status(TravelStatus.DRAFT)
                .build();

        TravelRequest saved = requestRepository.save(request);
        log.info("Travel request {} created (DRAFT) for employee {}", saved.getRequestNumber(), employee.getEmail());
        return mapper.toTravelRequestResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TravelRequestResponse getRequestById(Long id) {
        TravelRequest request = findWithAllDetails(id);
        return mapper.toTravelRequestResponse(request);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TravelRequestResponse> getAllRequests(Pageable pageable) {
        return requestRepository.findAll(pageable).map(mapper::toTravelRequestResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TravelRequestResponse> getRequestsByEmployee(Long employeeId, Pageable pageable) {
        userRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));
        return requestRepository.findByEmployeeId(employeeId, pageable)
                .map(mapper::toTravelRequestResponse);
    }

    @Override
    @Transactional
    public TravelRequestResponse submitRequest(Long requestId, Long actorId) {
        TravelRequest request = findWithAllDetails(requestId);
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", actorId));

        // Validate state transition
        TravelStatusTransitionValidator.validate(request.getStatus(), TravelStatus.SUBMITTED);

        // Budget check on submission
        TravelBudget budget = budgetRepository.findByDepartmentAndFinancialYear(
                request.getEmployee().getDepartment(), LocalDate.now().getYear())
                .orElseThrow(() -> new BusinessRuleViolationException(
                        "No budget found for department: " + request.getEmployee().getDepartment()
                        + " in year: " + LocalDate.now().getYear()));
        BudgetCalculatorUtil.assertSufficientBudget(budget, request.getEstimatedCost());

        TravelStatus oldStatus = request.getStatus();
        request.setStatus(TravelStatus.SUBMITTED);
        requestRepository.save(request);

        activityLogService.logActivity(request, actor, oldStatus, TravelStatus.SUBMITTED,
                "Travel request submitted for approval");

        log.info("Request {} submitted by {}", request.getRequestNumber(), actor.getEmail());
        return mapper.toTravelRequestResponse(request);
    }

    @Override
    @Transactional
    public TravelRequestResponse cancelRequest(Long requestId, Long actorId) {
        TravelRequest request = findWithAllDetails(requestId);
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", actorId));

        // CANCELLED is a terminal state — no reactivation
        if (request.getStatus() == TravelStatus.CANCELLED) {
            throw new BusinessRuleViolationException("Request is already CANCELLED and cannot be reactivated");
        }

        TravelStatusTransitionValidator.validate(request.getStatus(), TravelStatus.CANCELLED);

        // If BOOKED, restore budget
        if (request.getStatus() == TravelStatus.BOOKED) {
            budgetRepository.findByDepartmentAndFinancialYear(
                    request.getEmployee().getDepartment(), LocalDate.now().getYear())
                    .ifPresent(b -> {
                        BudgetCalculatorUtil.restoreToBudget(b, request.getEstimatedCost());
                        budgetRepository.save(b);
                        log.info("Restored ₹{} to budget on cancellation of {}", 
                                request.getEstimatedCost(), request.getRequestNumber());
                    });
        }

        TravelStatus oldStatus = request.getStatus();
        request.setStatus(TravelStatus.CANCELLED);
        requestRepository.save(request);

        activityLogService.logActivity(request, actor, oldStatus, TravelStatus.CANCELLED,
                "Travel request cancelled");

        return mapper.toTravelRequestResponse(request);
    }

    /**
     * Loads a TravelRequest with all three bag collections initialized via
     * separate queries to avoid Hibernate MultipleBagFetchException.
     */
    private TravelRequest findWithAllDetails(Long id) {
        TravelRequest request = requestRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("TravelRequest", id));
        // Trigger secondary fetches — Hibernate merges into the same 1st-level cache entry
        requestRepository.findByIdWithItineraries(id);
        requestRepository.findByIdWithExpenses(id);
        return request;
    }
}
