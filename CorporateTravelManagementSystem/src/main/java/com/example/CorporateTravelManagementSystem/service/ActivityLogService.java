package com.example.CorporateTravelManagementSystem.service;

import com.example.CorporateTravelManagementSystem.entity.TravelRequest;
import com.example.CorporateTravelManagementSystem.entity.User;
import com.example.CorporateTravelManagementSystem.enums.TravelStatus;

public interface ActivityLogService {
    void logActivity(TravelRequest request, User actor, TravelStatus oldStatus, TravelStatus newStatus, String action);
}
