package com.servicehub.api.controllers;

import com.servicehub.api.exceptions.ApiException;
import com.servicehub.api.models.CatalogService;
import com.servicehub.api.models.Review;
import com.servicehub.api.repositories.CatalogServiceRepository;
import com.servicehub.api.repositories.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
public class CatalogServiceController {
    private final CatalogServiceRepository serviceRepository;
    private final ReviewRepository reviewRepository;

    @PostMapping
    public ResponseEntity<CatalogService> create(@RequestBody Map<String, Object> body, Authentication auth) {
        boolean isProvider = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PROVIDER"));
        if (!isProvider) {
            throw new ApiException(HttpStatus.FORBIDDEN, "forbidden", "Apenas prestadores podem publicar servicos");
        }
        CatalogService service = CatalogService.builder()
                .title(String.valueOf(body.get("title")))
                .description(body.get("description") != null ? String.valueOf(body.get("description")) : null)
                .price(new BigDecimal(String.valueOf(body.get("price"))))
                .category(String.valueOf(body.get("category")))
                .providerId((Long) auth.getPrincipal())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceRepository.save(service));
    }

    @GetMapping
    public Page<CatalogService> list(Pageable pageable) {
        return serviceRepository.findAll(pageable);
    }

    @GetMapping("/{id}/reviews")
    public Page<Review> listReviews(@PathVariable Long id, Pageable pageable) {
        return reviewRepository.findByServiceId(id, pageable);
    }
}