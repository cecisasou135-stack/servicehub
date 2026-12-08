package com.servicehub.api.repositories;
import com.servicehub.api.models.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ReviewRepository extends JpaRepository<Review, Long> { Page<Review> findByServiceId(Long serviceId, Pageable pageable); }