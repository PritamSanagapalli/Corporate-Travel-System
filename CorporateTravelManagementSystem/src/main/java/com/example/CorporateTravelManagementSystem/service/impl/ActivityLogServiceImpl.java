package com.example.CorporateTravelManagementSystem.service.impl;

import com.example.CorporateTravelManagementSystem.entity.TravelActivityLog;
import com.example.CorporateTravelManagementSystem.entity.TravelRequest;
import com.example.CorporateTravelManagementSystem.entity.User;
import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import com.example.CorporateTravelManagementSystem.repository.TravelActivityLogRepository;
import com.example.CorporateTravelManagementSystem.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityLogServiceImpl implements ActivityLogService {

    private final TravelActivityLogRepository logRepository;

    @Override
    @Transactional
    public void logActivity(TravelRequest request, User actor, TravelStatus oldStatus,
                             TravelStatus newStatus, String action) {
        TravelActivityLog entry = TravelActivityLog.builder()
                .travelRequest(request)
                .action(action)
                .performedBy(actor)
                .oldStatus(oldStatus)
                .newStatus(newStatus)
                .build();
        logRepository.save(entry);
        log.info("[ACTIVITY] Request={} | Action={} | {} → {} | Actor={}",
                request.getRequestNumber(), action, oldStatus, newStatus, actor.getEmail());
    }
}
