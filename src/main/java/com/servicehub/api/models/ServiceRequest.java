package com.servicehub.api.models;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "tb_service_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ServiceRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long serviceId;    @Column(nullable = false) private Long clientId;
    @Column(nullable = false) private Long providerId;
    private LocalDateTime scheduledAt;
    private String notes;
    @Column(nullable = false) private String status;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal totalPrice;
}