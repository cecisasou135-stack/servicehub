package com.servicehub.api.models;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_catalog_services")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CatalogService {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String title;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal price;
    @Column(nullable = false) private String category;
    @Column(nullable = false) private Long providerId;
}