package com.example.CorporateTravelManagementSystem.repository;

import com.example.CorporateTravelManagementSystem.entity.User;
import com.example.CorporateTravelManagementSystem.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findByManagerId(Long managerId);

    Page<User> findByRole(UserRole role, Pageable pageable);

    Page<User> findByDepartment(String department, Pageable pageable);

    Page<User> findByCostCenter(String costCenter, Pageable pageable);

    @Query("SELECT u FROM User u WHERE " +
           "(:role IS NULL OR u.role = :role) AND " +
           "(:department IS NULL OR u.department = :department) AND " +
           "(:costCenter IS NULL OR u.costCenter = :costCenter)")
    Page<User> findByFilters(@Param("role") UserRole role,
                              @Param("department") String department,
                              @Param("costCenter") String costCenter,
                              Pageable pageable);
}
