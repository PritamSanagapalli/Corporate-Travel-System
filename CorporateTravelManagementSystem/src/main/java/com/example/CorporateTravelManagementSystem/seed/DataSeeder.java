package com.example.CorporateTravelManagementSystem.seed;

import com.example.CorporateTravelManagementSystem.entity.*;
import com.example.CorporateTravelManagementSystem.enums.*;
import com.example.CorporateTravelManagementSystem.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TravelBudgetRepository budgetRepository;
    private final TravelRequestRepository requestRepository;
    private final TravelApprovalRepository approvalRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String DEFAULT_PASSWORD = "Password@123";

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            log.info("[SEEDER] Data already exists — skipping seed.");
            return;
        }
        log.info("[SEEDER] Seeding initial data...");
        seedUsers();
        log.info("[SEEDER] Seed completed successfully.");
    }

    private void seedUsers() {
        String encodedPassword = passwordEncoder.encode(DEFAULT_PASSWORD);

        // -------------------------------------------------------
        // 1 ADMIN
        // -------------------------------------------------------
        User admin = userRepository.save(User.builder()
                .name("System Admin")
                .email("admin@corporate.com")
                .password(encodedPassword)
                .role(UserRole.ADMIN)
                .department("IT")
                .costCenter("CC-IT-001")
                .build());

        // -------------------------------------------------------
        // 2 MANAGERs
        // -------------------------------------------------------
        User managerEng = userRepository.save(User.builder()
                .name("Rajesh Kumar")
                .email("rajesh.kumar@corporate.com")
                .password(encodedPassword)
                .role(UserRole.MANAGER)
                .department("Engineering")
                .costCenter("CC-ENG-001")
                .managerId(admin.getId())
                .build());

        User managerSales = userRepository.save(User.builder()
                .name("Priya Sharma")
                .email("priya.sharma@corporate.com")
                .password(encodedPassword)
                .role(UserRole.MANAGER)
                .department("Sales")
                .costCenter("CC-SALES-001")
                .managerId(admin.getId())
                .build());

        // -------------------------------------------------------
        // 4 EMPLOYEEs
        // -------------------------------------------------------
        User emp1 = userRepository.save(User.builder()
                .name("Arjun Mehta")
                .email("arjun.mehta@corporate.com")
                .password(encodedPassword)
                .role(UserRole.EMPLOYEE)
                .department("Engineering")
                .costCenter("CC-ENG-001")
                .managerId(managerEng.getId())
                .build());

        User emp2 = userRepository.save(User.builder()
                .name("Divya Reddy")
                .email("divya.reddy@corporate.com")
                .password(encodedPassword)
                .role(UserRole.EMPLOYEE)
                .department("Engineering")
                .costCenter("CC-ENG-001")
                .managerId(managerEng.getId())
                .build());

        User emp3 = userRepository.save(User.builder()
                .name("Kiran Patel")
                .email("kiran.patel@corporate.com")
                .password(encodedPassword)
                .role(UserRole.EMPLOYEE)
                .department("Sales")
                .costCenter("CC-SALES-001")
                .managerId(managerSales.getId())
                .build());

        User emp4 = userRepository.save(User.builder()
                .name("Sneha Iyer")
                .email("sneha.iyer@corporate.com")
                .password(encodedPassword)
                .role(UserRole.EMPLOYEE)
                .department("Sales")
                .costCenter("CC-SALES-001")
                .managerId(managerSales.getId())
                .build());

        // -------------------------------------------------------
        // 1 FINANCE
        // -------------------------------------------------------
        User finance = userRepository.save(User.builder()
                .name("Vikram Singh")
                .email("vikram.singh@corporate.com")
                .password(encodedPassword)
                .role(UserRole.FINANCE)
                .department("Finance")
                .costCenter("CC-FIN-001")
                .managerId(admin.getId())
                .build());

        // -------------------------------------------------------
        // 1 TRAVEL_DESK
        // -------------------------------------------------------
        User travelDesk = userRepository.save(User.builder()
                .name("Meera Nair")
                .email("meera.nair@corporate.com")
                .password(encodedPassword)
                .role(UserRole.TRAVEL_DESK)
                .department("Operations")
                .costCenter("CC-OPS-001")
                .managerId(admin.getId())
                .build());

        log.info("[SEEDER] Created {} users (default password: {})", userRepository.count(), DEFAULT_PASSWORD);

        // -------------------------------------------------------
        // Budget records for FY 2025 & 2026
        // -------------------------------------------------------
        int currentYear = LocalDate.now().getYear();
        for (int year : new int[]{2025, currentYear}) {
            createBudgetIfAbsent("Engineering", "CC-ENG-001", year, new BigDecimal("500000"));
            createBudgetIfAbsent("Sales",       "CC-SALES-001", year, new BigDecimal("750000"));
            createBudgetIfAbsent("Finance",     "CC-FIN-001", year, new BigDecimal("200000"));
            createBudgetIfAbsent("IT",          "CC-IT-001", year, new BigDecimal("300000"));
            createBudgetIfAbsent("Operations",  "CC-OPS-001", year, new BigDecimal("150000"));
        }
        log.info("[SEEDER] Budget records seeded");

        // -------------------------------------------------------
        // Sample travel requests
        // -------------------------------------------------------
        TravelRequest draft = requestRepository.save(TravelRequest.builder()
                .requestNumber("TR-" + currentYear + "-0001")
                .employee(emp1)
                .travelType(TravelType.DOMESTIC)
                .purpose(TravelPurpose.CLIENT_MEETING)
                .fromDate(LocalDate.now().plusDays(10))
                .toDate(LocalDate.now().plusDays(12))
                .fromCity("Bengaluru")
                .toCity("Mumbai")
                .estimatedCost(new BigDecimal("25000"))
                .status(TravelStatus.DRAFT)
                .build());

        TravelRequest submitted = requestRepository.save(TravelRequest.builder()
                .requestNumber("TR-" + currentYear + "-0002")
                .employee(emp2)
                .travelType(TravelType.DOMESTIC)
                .purpose(TravelPurpose.TRAINING)
                .fromDate(LocalDate.now().plusDays(15))
                .toDate(LocalDate.now().plusDays(17))
                .fromCity("Bengaluru")
                .toCity("Pune")
                .estimatedCost(new BigDecimal("18000"))
                .status(TravelStatus.SUBMITTED)
                .build());

        TravelRequest managerApproved = requestRepository.save(TravelRequest.builder()
                .requestNumber("TR-" + currentYear + "-0003")
                .employee(emp3)
                .travelType(TravelType.INTERNATIONAL)
                .purpose(TravelPurpose.CONFERENCE)
                .fromDate(LocalDate.now().plusDays(20))
                .toDate(LocalDate.now().plusDays(25))
                .fromCity("Mumbai")
                .toCity("Singapore")
                .estimatedCost(new BigDecimal("180000"))
                .status(TravelStatus.MANAGER_APPROVED)
                .build());

        approvalRepository.save(TravelApproval.builder()
                .travelRequest(managerApproved)
                .approverType(ApproverType.MANAGER)
                .approver(managerSales)
                .status(ApprovalStatus.APPROVED)
                .remarks("Approved for Singapore conference")
                .approvedAt(LocalDateTime.now().minusDays(1))
                .build());

        log.info("[SEEDER] Travel requests seeded: {}, {}, {}",
                draft.getRequestNumber(), submitted.getRequestNumber(), managerApproved.getRequestNumber());
        log.info("[SEEDER] === SYSTEM READY ===");
        log.info("[SEEDER] Swagger UI : http://localhost:8080/swagger-ui.html");
        log.info("[SEEDER] Login with : admin@corporate.com / {}", DEFAULT_PASSWORD);
    }

    private void createBudgetIfAbsent(String dept, String costCenter, int year, BigDecimal allocated) {
        budgetRepository.findByDepartmentAndFinancialYear(dept, year).orElseGet(() ->
                budgetRepository.save(TravelBudget.builder()
                        .department(dept)
                        .costCenter(costCenter)
                        .financialYear(year)
                        .totalAllocated(allocated)
                        .totalUtilized(BigDecimal.ZERO)
                        .remainingBalance(allocated)
                        .build()));
    }
}
