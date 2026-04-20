package com.example.CorporateTravelManagementSystem.repository;

import com.example.CorporateTravelManagementSystem.entity.TravelApproval;
import com.example.CorporateTravelManagementSystem.enums.ApproverType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TravelApprovalRepository extends JpaRepository<TravelApproval, Long> {

    List<TravelApproval> findByTravelRequestIdAndApproverType(Long travelRequestId, ApproverType approverType);

    Optional<TravelApproval> findByTravelRequestIdAndApproverTypeAndApproverId(
            Long travelRequestId, ApproverType approverType, Long approverId);

    /**
     * Returns approver name, approvedAt, and request createdAt for average approval time calculation.
     * Date difference is computed at application level for H2/MySQL compatibility.
     */
    @Query("SELECT ta.approver.name, ta.approvedAt, tr.createdAt " +
           "FROM TravelApproval ta JOIN ta.travelRequest tr " +
           "WHERE ta.status = 'APPROVED' AND ta.approvedAt IS NOT NULL")
    List<Object[]> avgApprovalTimeByApprover();

    List<TravelApproval> findByTravelRequestId(Long travelRequestId);
}
