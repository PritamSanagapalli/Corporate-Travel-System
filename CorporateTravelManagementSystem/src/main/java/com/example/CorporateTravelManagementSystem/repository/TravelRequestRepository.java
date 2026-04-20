package com.example.CorporateTravelManagementSystem.repository;

import com.example.CorporateTravelManagementSystem.entity.TravelRequest;
import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TravelRequestRepository extends JpaRepository<TravelRequest, Long> {

    /**
     * Fetch core entity + employee + approvals (one bag only).
     */
    @Query("SELECT DISTINCT tr FROM TravelRequest tr " +
           "JOIN FETCH tr.employee e " +
           "LEFT JOIN FETCH tr.approvals ta " +
           "LEFT JOIN FETCH ta.approver " +
           "WHERE tr.id = :id")
    Optional<TravelRequest> findByIdWithDetails(@Param("id") Long id);

    /**
     * Secondary fetch: initializes itineraries collection for a request already loaded.
     * Called after findByIdWithDetails to avoid MultipleBagFetchException.
     */
    @Query("SELECT DISTINCT tr FROM TravelRequest tr " +
           "LEFT JOIN FETCH tr.itineraries " +
           "WHERE tr.id = :id")
    Optional<TravelRequest> findByIdWithItineraries(@Param("id") Long id);

    /**
     * Secondary fetch: initializes expenses collection for a request already loaded.
     */
    @Query("SELECT DISTINCT tr FROM TravelRequest tr " +
           "LEFT JOIN FETCH tr.expenses " +
           "WHERE tr.id = :id")
    Optional<TravelRequest> findByIdWithExpenses(@Param("id") Long id);

    Page<TravelRequest> findByEmployeeId(Long employeeId, Pageable pageable);

    Page<TravelRequest> findByStatus(TravelStatus status, Pageable pageable);

    List<TravelRequest> findByEmployeeIdAndStatus(Long employeeId, TravelStatus status);

    /**
     * Returns department, fromDate, and actualCost for COMPLETED requests.
     * Quarter grouping is computed at application level for H2/MySQL compatibility.
     */
    @Query("SELECT u.department, tr.fromDate, tr.actualCost " +
           "FROM TravelRequest tr JOIN tr.employee u " +
           "WHERE tr.status = 'COMPLETED' AND tr.actualCost IS NOT NULL")
    List<Object[]> totalCostByDepartmentAndQuarter();

    /**
     * Aggregate: requests awaiting manager approval — statuses SUBMITTED
     * where the employee's managerId matches.
     */
    @Query("SELECT tr FROM TravelRequest tr " +
           "JOIN FETCH tr.employee e " +
           "WHERE tr.status = 'SUBMITTED' AND e.managerId = :managerId")
    List<TravelRequest> findPendingManagerApproval(@Param("managerId") Long managerId);

    /**
     * Aggregate: requests awaiting finance approval — MANAGER_APPROVED status.
     */
    @Query("SELECT tr FROM TravelRequest tr JOIN FETCH tr.employee " +
           "WHERE tr.status = 'MANAGER_APPROVED'")
    Page<TravelRequest> findPendingFinanceApproval(Pageable pageable);
}
