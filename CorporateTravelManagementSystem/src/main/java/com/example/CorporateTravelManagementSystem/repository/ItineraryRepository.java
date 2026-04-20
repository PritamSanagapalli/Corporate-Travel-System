package com.example.CorporateTravelManagementSystem.repository;

import com.example.CorporateTravelManagementSystem.entity.Itinerary;
import com.example.CorporateTravelManagementSystem.enums.ItineraryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ItineraryRepository extends JpaRepository<Itinerary, Long> {

    List<Itinerary> findByTravelRequestId(Long travelRequestId);

    List<Itinerary> findByTravelRequestIdAndStatus(Long travelRequestId, ItineraryStatus status);

    @Query("SELECT COUNT(i) FROM Itinerary i WHERE i.travelRequest.id = :requestId AND i.status <> 'CONFIRMED'")
    long countUnconfirmedSegments(@Param("requestId") Long requestId);

    @Query("SELECT COUNT(i) FROM Itinerary i WHERE i.travelRequest.id = :requestId")
    long countSegments(@Param("requestId") Long requestId);
}
