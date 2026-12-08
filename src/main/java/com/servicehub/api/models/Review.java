package com.servicehub.api.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tb_reviews")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Review {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Long requestId;
    @Column(nullable = false) private Long serviceId;
    @Column(nullable = false) private Long clientId;
    @Column(nullable = false) private Integer rating;
    private String comment;
}