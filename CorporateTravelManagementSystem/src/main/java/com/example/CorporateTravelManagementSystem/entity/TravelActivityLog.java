package com.example.CorporateTravelManagementSystem.entity;

import com.example.CorporateTravelManagementSystem.enums.TravelStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "travel_activity_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TravelActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "travel_request_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_log_request"))
    private TravelRequest travelRequest;

    @Column(nullable = false)
    private String action;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "performed_by_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_log_actor"))
    private User performedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status")
    private TravelStatus oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status")
    private TravelStatus newStatus;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime timestamp;
}
