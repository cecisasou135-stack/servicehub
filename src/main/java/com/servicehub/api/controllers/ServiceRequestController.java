package com.servicehub.api.controllers;

import com.servicehub.api.exceptions.ApiException;
import com.servicehub.api.models.CatalogService;
import com.servicehub.api.models.Review;
import com.servicehub.api.models.ServiceRequest;
import com.servicehub.api.repositories.CatalogServiceRepository;
import com.servicehub.api.repositories.ReviewRepository;
import com.servicehub.api.repositories.ServiceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/service-requests")
@RequiredArgsConstructor
public class ServiceRequestController {
    private final ServiceRequestRepository requestRepository;
    private final CatalogServiceRepository serviceRepository;
    private final ReviewRepository reviewRepository;
    private static final List<String> ORDER = List.of("PENDING", "ACCEPTED", "IN_PROGRESS", "COMPLETED");

    @PostMapping
    public ResponseEntity<ServiceRequest> create(@RequestBody Map<String, Object> body, Authentication auth) {
        Long serviceId = Long.valueOf(String.valueOf(body.get("serviceId")));
        CatalogService service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not-found", "Servico nao encontrado"));
        ServiceRequest req = ServiceRequest.builder()
                .serviceId(serviceId)
                .clientId((Long) auth.getPrincipal())
                .providerId(service.getProviderId())
                .scheduledAt(body.get("scheduledAt") != null ? LocalDateTime.parse(String.valueOf(body.get("scheduledAt"))) : null)
                .notes(body.get("notes") != null ? String.valueOf(body.get("notes")) : null)
                .status("PENDING")
                .totalPrice(service.getPrice())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(requestRepository.save(req));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ServiceRequest> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        ServiceRequest req = requestRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not-found", "Ordem nao encontrada"));
        String nextStatus = body.get("status");
        int currentIdx = ORDER.indexOf(req.getStatus());
        int nextIdx = ORDER.indexOf(nextStatus);
        if (nextIdx == -1 || nextIdx != currentIdx + 1) {
            throw new ApiException(HttpStatus.CONFLICT, "invalid-transition", "Transicao invalida");
        }
        req.setStatus(nextStatus);
        return ResponseEntity.ok(requestRepository.save(req));
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<Review> review(@PathVariable Long id, @RequestBody Map<String, Object> body, Authentication auth) {
        ServiceRequest req = requestRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not-found", "Ordem nao encontrada"));
        if (!"COMPLETED".equals(req.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "invalid-transition", "Ordem nao concluida");
        }
        Review review = Review.builder()
                .requestId(id)
                .serviceId(req.getServiceId())
                .clientId((Long) auth.getPrincipal())
                .rating(Integer.valueOf(String.valueOf(body.get("rating"))))
                .comment(body.get("comment") != null ? String.valueOf(body.get("comment")) : null)
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewRepository.save(review));
    }
}