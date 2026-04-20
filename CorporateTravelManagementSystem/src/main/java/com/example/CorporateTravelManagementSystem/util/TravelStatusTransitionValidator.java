package com.example.CorporateTravelManagementSystem.util;

import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import com.example.CorporateTravelManagementSystem.exception.InvalidStatusTransitionException;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Enum-driven state machine for TravelRequest status transitions.
 * All allowed transitions are defined in ALLOWED_TRANSITIONS.
 * Any move not listed here throws InvalidStatusTransitionException.
 */
public final class TravelStatusTransitionValidator {

    private TravelStatusTransitionValidator() {}

    private static final Map<TravelStatus, Set<TravelStatus>> ALLOWED_TRANSITIONS;

    static {
        ALLOWED_TRANSITIONS = new EnumMap<>(TravelStatus.class);

        // From DRAFT: can submit or cancel
        ALLOWED_TRANSITIONS.put(TravelStatus.DRAFT,
                EnumSet.of(TravelStatus.SUBMITTED, TravelStatus.CANCELLED));

        // From SUBMITTED: manager decision or cancel
        ALLOWED_TRANSITIONS.put(TravelStatus.SUBMITTED,
                EnumSet.of(TravelStatus.MANAGER_APPROVED, TravelStatus.MANAGER_REJECTED, TravelStatus.CANCELLED));

        // From MANAGER_APPROVED: finance decision
        ALLOWED_TRANSITIONS.put(TravelStatus.MANAGER_APPROVED,
                EnumSet.of(TravelStatus.FINANCE_APPROVED, TravelStatus.FINANCE_REJECTED));

        // From MANAGER_REJECTED: employee revises → back to DRAFT
        ALLOWED_TRANSITIONS.put(TravelStatus.MANAGER_REJECTED,
                EnumSet.of(TravelStatus.DRAFT));

        // From FINANCE_APPROVED: Travel Desk books
        ALLOWED_TRANSITIONS.put(TravelStatus.FINANCE_APPROVED,
                EnumSet.of(TravelStatus.BOOKED));

        // From FINANCE_REJECTED: employee revises → back to DRAFT
        ALLOWED_TRANSITIONS.put(TravelStatus.FINANCE_REJECTED,
                EnumSet.of(TravelStatus.DRAFT));

        // From BOOKED: complete or cancel
        ALLOWED_TRANSITIONS.put(TravelStatus.BOOKED,
                EnumSet.of(TravelStatus.COMPLETED, TravelStatus.CANCELLED));

        // Terminal states — no outgoing transitions
        ALLOWED_TRANSITIONS.put(TravelStatus.COMPLETED, EnumSet.noneOf(TravelStatus.class));
        ALLOWED_TRANSITIONS.put(TravelStatus.CANCELLED, EnumSet.noneOf(TravelStatus.class));
    }

    /**
     * Validates that the transition from {@code current} to {@code next} is allowed.
     *
     * @throws InvalidStatusTransitionException if the transition is illegal
     */
    public static void validate(TravelStatus current, TravelStatus next) {
        Set<TravelStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(TravelStatus.class));
        if (!allowed.contains(next)) {
            throw new InvalidStatusTransitionException(current, next);
        }
    }

    public static Set<TravelStatus> allowedFrom(TravelStatus current) {
        return ALLOWED_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(TravelStatus.class));
    }
}
