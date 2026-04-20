package com.example.CorporateTravelManagementSystem.repository;

import com.example.CorporateTravelManagementSystem.entity.TravelActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TravelActivityLogRepository extends JpaRepository<TravelActivityLog, Long> {

    List<TravelActivityLog> findByTravelRequestIdOrderByTimestampAsc(Long travelRequestId);
}
